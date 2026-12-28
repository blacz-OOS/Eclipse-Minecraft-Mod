package com.soldierskull.eclipse.alchemy;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;

import com.soldierskull.eclipse.ritual.altar.AltarTileEntity;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CampfireBlock;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.tileentity.ITickableTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.server.ServerWorld;

/** Estado do Caldeirao do Eclipse: ingredientes, mistura em andamento e consumo de poder do altar. */
public class EclipseCauldronTileEntity extends TileEntity implements ITickableTileEntity {

    private static final int MAX_ITEMS = 12;
    private static final int ALTAR_RANGE = 12;

    private final List<ItemStack> contents = new ArrayList<>();
    private boolean brewing;
    private int progress;
    @Nullable
    private ResourceLocation recipeId;

    public EclipseCauldronTileEntity() {
        super(AlchemyTileEntities.ECLIPSE_CAULDRON.get());
    }

    public boolean isBrewing() {
        return this.brewing;
    }

    public boolean isEmpty() {
        return this.contents.isEmpty();
    }

    public int getItemCount() {
        int total = 0;
        for (ItemStack stack : this.contents) {
            total += stack.getCount();
        }
        return total;
    }

    /** Acrescenta 1 unidade do item (nao consome da mao - quem chama faz o shrink). */
    public boolean addItem(ItemStack held) {
        if (this.brewing || this.getItemCount() >= MAX_ITEMS) {
            return false;
        }
        for (ItemStack stack : this.contents) {
            if (ItemStack.isSame(stack, held) && ItemStack.tagMatches(stack, held)) {
                stack.grow(1);
                this.setChanged();
                return true;
            }
        }
        ItemStack one = held.copy();
        one.setCount(1);
        this.contents.add(one);
        this.setChanged();
        return true;
    }

    public void returnContents(PlayerEntity player) {
        for (ItemStack stack : this.contents) {
            if (!player.inventory.add(stack)) {
                player.drop(stack, false);
            }
        }
        this.contents.clear();
        this.setChanged();
    }

    /** Ao quebrar o bloco: devolve os ingredientes no chao (se a mistura estava em andamento, eles ja foram consumidos). */
    public void dropContentsIfIdle(World world, BlockPos pos) {
        if (!this.brewing) {
            for (ItemStack stack : this.contents) {
                world.addFreshEntity(new ItemEntity(world, pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D, stack));
            }
        }
        this.contents.clear();
    }

    /** Fonte de calor embaixo: fogueira acesa (comum ou das almas), fogo, magma ou lava (fonte ou fluxo). */
    public boolean hasHeat() {
        if (this.level == null) {
            return false;
        }
        BlockState below = this.level.getBlockState(this.worldPosition.below());
        Block b = below.getBlock();
        if (b == Blocks.FIRE || b == Blocks.SOUL_FIRE || b == Blocks.MAGMA_BLOCK || b == Blocks.LAVA
                || below.getFluidState().is(net.minecraft.tags.FluidTags.LAVA)) {
            return true;
        }
        return b instanceof CampfireBlock && below.getValue(CampfireBlock.LIT);
    }

    /** Procura o altar mais proximo (ate ALTAR_RANGE blocos) com poder suficiente. */
    @Nullable
    private AltarTileEntity findAltar(int needed) {
        if (!(this.level instanceof ServerWorld)) {
            return null;
        }
        ServerWorld world = (ServerWorld) this.level;
        AltarTileEntity best = null;
        double bestDist = Double.MAX_VALUE;
        int cx = this.worldPosition.getX() >> 4;
        int cz = this.worldPosition.getZ() >> 4;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                Chunk chunk = world.getChunkSource().getChunkNow(cx + dx, cz + dz);
                if (chunk == null) {
                    continue;
                }
                for (Map.Entry<BlockPos, TileEntity> entry : chunk.getBlockEntities().entrySet()) {
                    if (!(entry.getValue() instanceof AltarTileEntity)) {
                        continue;
                    }
                    AltarTileEntity altar = (AltarTileEntity) entry.getValue();
                    double dist = entry.getKey().distSqr(this.worldPosition);
                    if (dist <= ALTAR_RANGE * ALTAR_RANGE && altar.getRitualPower() >= needed && dist < bestDist) {
                        best = altar;
                        bestDist = dist;
                    }
                }
            }
        }
        return best;
    }

    /** Clique de mao vazia: valida tudo e inicia a mistura. */
    public void tryStart(PlayerEntity player, BlockState state) {
        if (this.level == null) {
            return;
        }
        if (this.contents.isEmpty()) {
            player.displayClientMessage(new TranslationTextComponent("message.eclipse.cauldron.empty"), true);
            return;
        }
        CauldronRecipe recipe = CauldronRecipeManager.INSTANCE.find(this.contents);
        if (recipe == null) {
            player.displayClientMessage(new TranslationTextComponent("message.eclipse.cauldron.no_recipe"), true);
            return;
        }
        if (!this.hasHeat()) {
            player.displayClientMessage(new TranslationTextComponent("message.eclipse.cauldron.no_heat"), true);
            return;
        }
        if (recipe.isNightOnly()) {
            long dayTime = this.level.getDayTime() % 24000L;
            if (dayTime < 13000L || dayTime > 23000L) {
                player.displayClientMessage(new TranslationTextComponent("message.eclipse.cauldron.night"), true);
                return;
            }
        }
        AltarTileEntity altar = this.findAltar(recipe.getPower());
        if (altar == null) {
            player.displayClientMessage(new TranslationTextComponent("message.eclipse.cauldron.no_power",
                    recipe.getPower(), ALTAR_RANGE), true);
            return;
        }
        altar.removeRitualPower(recipe.getPower()); // gasta no inicio: dois caldeiroes nao gastam o mesmo poder
        this.brewing = true;
        this.progress = 0;
        this.recipeId = recipe.getId();
        this.level.setBlock(this.worldPosition, state.setValue(EclipseCauldronBlock.BREWING, true), 3);
        this.level.playSound(null, this.worldPosition, SoundEvents.BREWING_STAND_BREW, SoundCategory.BLOCKS, 1.0F, 0.8F);
        player.displayClientMessage(new TranslationTextComponent("message.eclipse.cauldron.started"), true);
        this.setChanged();
    }

    @Override
    public void tick() {
        if (this.level == null || this.level.isClientSide || !(this.level instanceof ServerWorld)) {
            return;
        }
        ServerWorld world = (ServerWorld) this.level;
        // agua aquecida: borbulha (sinal visual de que o caldeirao esta "ligado")
        if (!this.brewing && world.getGameTime() % 20L == 0L && this.hasHeat()) {
            BlockState state = world.getBlockState(this.worldPosition);
            if (state.getBlock() instanceof EclipseCauldronBlock && state.getValue(EclipseCauldronBlock.LEVEL) > 0) {
                world.sendParticles(ParticleTypes.BUBBLE_POP, this.worldPosition.getX() + 0.5D,
                        this.worldPosition.getY() + 0.9D, this.worldPosition.getZ() + 0.5D, 3, 0.25D, 0.05D, 0.25D, 0.0D);
            }
        }
        if (!this.brewing) {
            return;
        }
        CauldronRecipe recipe = this.recipeId == null ? null : CauldronRecipeManager.INSTANCE.get(this.recipeId);
        if (recipe == null) { // receita removida por /reload durante a mistura
            this.finish(world, null);
            return;
        }
        if (!this.hasHeat()) {
            if (world.getGameTime() % 20L == 0L) {
                world.sendParticles(ParticleTypes.SMOKE, this.worldPosition.getX() + 0.5D,
                        this.worldPosition.getY() + 1.0D, this.worldPosition.getZ() + 0.5D, 2, 0.2D, 0.1D, 0.2D, 0.01D);
            }
            return; // a mistura esfria sem calor; nao avanca
        }
        this.progress++;
        if (this.progress % 5 == 0) {
            world.sendParticles(ParticleTypes.WITCH, this.worldPosition.getX() + 0.5D,
                    this.worldPosition.getY() + 0.9D, this.worldPosition.getZ() + 0.5D, 2, 0.25D, 0.1D, 0.25D, 0.02D);
        }
        if (this.progress % 40 == 0) {
            world.playSound(null, this.worldPosition, SoundEvents.BUBBLE_COLUMN_BUBBLE_POP, SoundCategory.BLOCKS, 0.6F, 0.7F);
        }
        if (this.progress >= recipe.getTimeTicks()) {
            this.finish(world, recipe);
        }
    }

    private void finish(ServerWorld world, @Nullable CauldronRecipe recipe) {
        this.brewing = false;
        this.progress = 0;
        this.recipeId = null;
        this.contents.clear();
        BlockState state = world.getBlockState(this.worldPosition);
        if (state.getBlock() instanceof EclipseCauldronBlock) {
            int level = Math.max(0, state.getValue(EclipseCauldronBlock.LEVEL) - 1);
            world.setBlock(this.worldPosition, state.setValue(EclipseCauldronBlock.BREWING, false)
                    .setValue(EclipseCauldronBlock.LEVEL, level), 3);
        }
        if (recipe != null) {
            ItemStack out = recipe.createOutput();
            if (!out.isEmpty()) {
                world.addFreshEntity(new ItemEntity(world, this.worldPosition.getX() + 0.5D,
                        this.worldPosition.getY() + 1.1D, this.worldPosition.getZ() + 0.5D, out));
            }
            world.playSound(null, this.worldPosition, SoundEvents.BREWING_STAND_BREW, SoundCategory.BLOCKS, 1.0F, 1.3F);
            world.sendParticles(ParticleTypes.ENCHANT, this.worldPosition.getX() + 0.5D, this.worldPosition.getY() + 1.2D,
                    this.worldPosition.getZ() + 0.5D, 20, 0.3D, 0.3D, 0.3D, 0.5D);
        }
        this.setChanged();
    }

    @Override
    public CompoundNBT save(CompoundNBT tag) {
        super.save(tag);
        ListNBT list = new ListNBT();
        for (ItemStack stack : this.contents) {
            list.add(stack.save(new CompoundNBT()));
        }
        tag.put("Contents", list);
        tag.putBoolean("Brewing", this.brewing);
        tag.putInt("Progress", this.progress);
        if (this.recipeId != null) {
            tag.putString("Recipe", this.recipeId.toString());
        }
        return tag;
    }

    @Override
    public void load(BlockState state, CompoundNBT tag) {
        super.load(state, tag);
        this.contents.clear();
        ListNBT list = tag.getList("Contents", 10);
        for (int i = 0; i < list.size(); i++) {
            ItemStack stack = ItemStack.of(list.getCompound(i));
            if (!stack.isEmpty()) {
                this.contents.add(stack);
            }
        }
        this.brewing = tag.getBoolean("Brewing");
        this.progress = tag.getInt("Progress");
        this.recipeId = tag.contains("Recipe") ? new ResourceLocation(tag.getString("Recipe")) : null;
    }
}
