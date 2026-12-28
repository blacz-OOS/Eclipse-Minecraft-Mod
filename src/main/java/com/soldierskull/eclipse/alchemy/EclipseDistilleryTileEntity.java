package com.soldierskull.eclipse.alchemy;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import com.soldierskull.eclipse.container.DistilleryContainer;
import com.soldierskull.eclipse.ritual.altar.AltarTileEntity;

import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.container.Container;
import net.minecraft.inventory.container.INamedContainerProvider;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.tileentity.ITickableTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Direction;
import net.minecraft.util.IIntArray;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.ItemStackHandler;

/**
 * Destilaria do Eclipse: 2 entradas, garrafas, combustivel e 2 saidas. Receitas em data/eclipse/distillery.
 * O custo de poder e retirado de um altar proximo (12 blocos) ao INICIAR; o combustivel queima enquanto destila.
 */
public class EclipseDistilleryTileEntity extends TileEntity implements ITickableTileEntity, INamedContainerProvider {

    public static final int SLOT_A = 0;
    public static final int SLOT_B = 1;
    public static final int SLOT_JAR = 2;
    public static final int SLOT_FUEL = 3;
    public static final int SLOT_OUT1 = 4;
    public static final int SLOT_OUT2 = 5;
    public static final int SLOTS = 6;

    public static final int STATUS_IDLE = 0;
    public static final int STATUS_WORKING = 1;
    public static final int STATUS_NO_FUEL = 2;
    public static final int STATUS_NO_POWER = 3;
    public static final int STATUS_BLOCKED = 4;

    private static final int ALTAR_RANGE = 12;

    /** Tempo de queima (ticks) dos combustiveis aceitos. */
    public static int fuelTicks(ItemStack stack) {
        if (stack.isEmpty()) {
            return 0;
        }
        if (stack.getItem() == Items.COAL || stack.getItem() == Items.CHARCOAL) {
            return 1600;
        }
        if (stack.getItem() == Items.COAL_BLOCK) {
            return 16000;
        }
        if (stack.getItem() == Items.BLAZE_ROD) {
            return 2400;
        }
        if (stack.getItem() == Items.DRIED_KELP_BLOCK) {
            return 4000;
        }
        return 0;
    }

    private final ItemStackHandler inventory = new ItemStackHandler(SLOTS) {
        @Override
        protected void onContentsChanged(int slot) {
            EclipseDistilleryTileEntity.this.setChanged();
        }

        @Override
        public boolean isItemValid(int slot, @Nonnull ItemStack stack) {
            switch (slot) {
                case SLOT_A:
                case SLOT_B:
                    return true;
                case SLOT_JAR:
                    return stack.getItem() == Items.GLASS_BOTTLE;
                case SLOT_FUEL:
                    return fuelTicks(stack) > 0;
                default:
                    return false; // saidas: so retirar
            }
        }
    };
    private final LazyOptional<ItemStackHandler> handlerOptional = LazyOptional.of(() -> this.inventory);

    private boolean working;
    private int progress;
    private int duration;
    private int burn;
    private int burnTotal;
    private int status = STATUS_IDLE;
    private int needPower;
    @Nullable
    private ResourceLocation recipeId;

    /** Sincronizado com o Container (barra de progresso, chama, status). */
    private final IIntArray data = new IIntArray() {
        @Override
        public int get(int index) {
            switch (index) {
                case 0: return EclipseDistilleryTileEntity.this.progress;
                case 1: return EclipseDistilleryTileEntity.this.duration;
                case 2: return EclipseDistilleryTileEntity.this.burn;
                case 3: return EclipseDistilleryTileEntity.this.burnTotal;
                case 4: return EclipseDistilleryTileEntity.this.status;
                case 5: return EclipseDistilleryTileEntity.this.needPower;
                default: return 0;
            }
        }

        @Override
        public void set(int index, int value) {
            // so leitura no servidor
        }

        @Override
        public int getCount() {
            return DistilleryContainer.DATA_COUNT;
        }
    };

    public EclipseDistilleryTileEntity() {
        super(AlchemyTileEntities.ECLIPSE_DISTILLERY.get());
    }

    public ItemStackHandler getInventory() {
        return this.inventory;
    }

    // ---- menu ----
    @Override
    public ITextComponent getDisplayName() {
        return new TranslationTextComponent("container.eclipse.distillery");
    }

    @Nullable
    @Override
    public Container createMenu(int windowId, PlayerInventory playerInventory, PlayerEntity player) {
        return new DistilleryContainer(windowId, playerInventory, this.inventory, this.data, this.worldPosition);
    }

    // ---- logica ----
    private boolean outputsFit(DistilleryRecipe recipe) {
        ItemStack[] sim = {this.inventory.getStackInSlot(SLOT_OUT1).copy(), this.inventory.getStackInSlot(SLOT_OUT2).copy()};
        for (DistilleryRecipe.Stack out : recipe.getOutputs()) {
            ItemStack stack = out.create();
            if (stack.isEmpty()) {
                continue;
            }
            boolean placed = false;
            for (int i = 0; i < 2 && !placed; i++) {
                if (sim[i].isEmpty()) {
                    sim[i] = stack.copy();
                    placed = true;
                } else if (ItemStack.isSame(sim[i], stack) && ItemStack.tagMatches(sim[i], stack)
                        && sim[i].getCount() + stack.getCount() <= sim[i].getMaxStackSize()) {
                    sim[i].grow(stack.getCount());
                    placed = true;
                }
            }
            if (!placed) {
                return false;
            }
        }
        return true;
    }

    private boolean tryIgnite() {
        ItemStack fuel = this.inventory.getStackInSlot(SLOT_FUEL);
        int ticks = fuelTicks(fuel);
        if (ticks <= 0) {
            return false;
        }
        this.inventory.extractItem(SLOT_FUEL, 1, false);
        this.burn = ticks;
        this.burnTotal = ticks;
        return true;
    }

    private void setLit(boolean lit) {
        if (this.level == null) {
            return;
        }
        BlockState state = this.level.getBlockState(this.worldPosition);
        if (state.getBlock() instanceof EclipseDistilleryBlock && state.getValue(EclipseDistilleryBlock.LIT) != lit) {
            this.level.setBlock(this.worldPosition, state.setValue(EclipseDistilleryBlock.LIT, lit), 3);
        }
    }

    private void stopWorking() {
        this.working = false;
        this.progress = 0;
        this.duration = 0;
        this.recipeId = null;
        this.setLit(false);
        this.setChanged();
    }

    private void scanForRecipe(ServerWorld world) {
        ItemStack a = this.inventory.getStackInSlot(SLOT_A);
        ItemStack b = this.inventory.getStackInSlot(SLOT_B);
        ItemStack jar = this.inventory.getStackInSlot(SLOT_JAR);
        DistilleryRecipe recipe = DistilleryRecipeManager.INSTANCE.find(a, b, jar);
        this.status = STATUS_IDLE;
        this.needPower = 0;
        if (recipe == null) {
            return;
        }
        this.needPower = recipe.getPower();
        if (!this.outputsFit(recipe)) {
            this.status = STATUS_BLOCKED;
            return;
        }
        if (this.burn <= 0 && fuelTicks(this.inventory.getStackInSlot(SLOT_FUEL)) <= 0) {
            this.status = STATUS_NO_FUEL;
            return;
        }
        AltarTileEntity altar = AlchemyUtil.findAltar(world, this.worldPosition, recipe.getPower(), ALTAR_RANGE);
        if (altar == null) {
            this.status = STATUS_NO_POWER;
            return;
        }
        altar.removeRitualPower(recipe.getPower()); // gasta no inicio
        this.working = true;
        this.progress = 0;
        this.duration = recipe.getTimeTicks();
        this.recipeId = recipe.getId();
        this.status = STATUS_WORKING;
        this.setLit(true);
        world.playSound(null, this.worldPosition, SoundEvents.BREWING_STAND_BREW, SoundCategory.BLOCKS, 0.8F, 0.9F);
        this.setChanged();
    }

    private void complete(ServerWorld world, DistilleryRecipe recipe) {
        recipe.consume(this.inventory);
        for (DistilleryRecipe.Stack out : recipe.getOutputs()) {
            ItemStack rest = out.create();
            for (int slot = SLOT_OUT1; slot <= SLOT_OUT2 && !rest.isEmpty(); slot++) {
                rest = this.inventory.insertItem(slot, rest, false);
            }
        }
        world.playSound(null, this.worldPosition, SoundEvents.BREWING_STAND_BREW, SoundCategory.BLOCKS, 1.0F, 1.4F);
        world.sendParticles(ParticleTypes.ENCHANT, this.worldPosition.getX() + 0.5D, this.worldPosition.getY() + 1.2D,
                this.worldPosition.getZ() + 0.5D, 16, 0.3D, 0.3D, 0.3D, 0.4D);
        this.stopWorking();
        this.status = STATUS_IDLE;
    }

    @Override
    public void tick() {
        if (this.level == null || this.level.isClientSide || !(this.level instanceof ServerWorld)) {
            return;
        }
        ServerWorld world = (ServerWorld) this.level;
        if (!this.working) {
            if (world.getGameTime() % 10L == 0L) {
                this.scanForRecipe(world);
            }
            return;
        }
        DistilleryRecipe recipe = this.recipeId == null ? null : DistilleryRecipeManager.INSTANCE.get(this.recipeId);
        if (recipe == null || !recipe.matches(this.inventory.getStackInSlot(SLOT_A),
                this.inventory.getStackInSlot(SLOT_B), this.inventory.getStackInSlot(SLOT_JAR))) {
            this.stopWorking(); // ingrediente removido ou receita recarregada: cancela (o poder gasto se perde)
            this.status = STATUS_IDLE;
            return;
        }
        if (!this.outputsFit(recipe)) {
            this.status = STATUS_BLOCKED;
            return;
        }
        if (this.burn <= 0 && !this.tryIgnite()) {
            this.status = STATUS_NO_FUEL;
            return;
        }
        this.status = STATUS_WORKING;
        this.burn--;
        this.progress++;
        if (this.progress % 8 == 0) {
            world.sendParticles(ParticleTypes.SMOKE, this.worldPosition.getX() + 0.5D, this.worldPosition.getY() + 1.05D,
                    this.worldPosition.getZ() + 0.5D, 1, 0.15D, 0.05D, 0.15D, 0.01D);
        }
        if (this.progress >= this.duration) {
            this.complete(world, recipe);
        }
    }

    // ---- capability (funis) ----
    @Nonnull
    @Override
    public <T> LazyOptional<T> getCapability(@Nonnull Capability<T> cap, @Nullable Direction side) {
        if (cap == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY) {
            return this.handlerOptional.cast();
        }
        return super.getCapability(cap, side);
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        this.handlerOptional.invalidate();
    }

    // ---- NBT ----
    @Override
    public CompoundNBT save(CompoundNBT tag) {
        super.save(tag);
        tag.put("Inventory", this.inventory.serializeNBT());
        tag.putBoolean("Working", this.working);
        tag.putInt("Progress", this.progress);
        tag.putInt("Duration", this.duration);
        tag.putInt("Burn", this.burn);
        tag.putInt("BurnTotal", this.burnTotal);
        if (this.recipeId != null) {
            tag.putString("Recipe", this.recipeId.toString());
        }
        return tag;
    }

    @Override
    public void load(BlockState state, CompoundNBT tag) {
        super.load(state, tag);
        this.inventory.deserializeNBT(tag.getCompound("Inventory"));
        this.working = tag.getBoolean("Working");
        this.progress = tag.getInt("Progress");
        this.duration = tag.getInt("Duration");
        this.burn = tag.getInt("Burn");
        this.burnTotal = tag.getInt("BurnTotal");
        this.recipeId = tag.contains("Recipe") ? new ResourceLocation(tag.getString("Recipe")) : null;
    }
}
