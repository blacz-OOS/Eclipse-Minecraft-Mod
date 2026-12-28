package com.soldierskull.eclipse.alchemy;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tags.ITag;
import net.minecraft.tags.TagCollectionManager;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Receita do Caldeirao do Eclipse (data/eclipse/cauldron/*.json). Cada entrada de {@code inputs} pede
 * {@code count} itens de um item ou tag; o caldeirao precisa conter EXATAMENTE esses itens (nada a mais).
 */
public final class CauldronRecipe {

    /** Um ingrediente: item ou tag, com quantidade. */
    public static final class Input {
        @Nullable
        final ResourceLocation item;
        @Nullable
        final ResourceLocation tag;
        final int count;

        Input(@Nullable ResourceLocation item, @Nullable ResourceLocation tag, int count) {
            this.item = item;
            this.tag = tag;
            this.count = Math.max(1, count);
        }

        boolean matches(ItemStack stack) {
            if (stack.isEmpty()) {
                return false;
            }
            if (this.item != null) {
                Item wanted = ForgeRegistries.ITEMS.getValue(this.item);
                return wanted != null && stack.getItem() == wanted;
            }
            ITag<Item> t = TagCollectionManager.getInstance().getItems().getTag(this.tag);
            return t != null && t.contains(stack.getItem());
        }
    }

    private final ResourceLocation id;
    private final List<Input> inputs;
    private final ResourceLocation outputItem;
    private final int outputCount;
    private final int power;
    private final int timeTicks;
    private final boolean nightOnly;

    CauldronRecipe(ResourceLocation id, List<Input> inputs, ResourceLocation outputItem, int outputCount,
                   int power, int timeTicks, boolean nightOnly) {
        this.id = id;
        this.inputs = inputs;
        this.outputItem = outputItem;
        this.outputCount = Math.max(1, outputCount);
        this.power = Math.max(0, power);
        this.timeTicks = Math.max(20, timeTicks);
        this.nightOnly = nightOnly;
    }

    public ResourceLocation getId() {
        return this.id;
    }

    public int getPower() {
        return this.power;
    }

    public int getTimeTicks() {
        return this.timeTicks;
    }

    public boolean isNightOnly() {
        return this.nightOnly;
    }

    public List<Input> getInputs() {
        return this.inputs;
    }

    /** Novo ItemStack do resultado (vazio se o item da receita nao existe). */
    public ItemStack createOutput() {
        Item item = ForgeRegistries.ITEMS.getValue(this.outputItem);
        if (item == null || item == net.minecraft.item.Items.AIR) {
            return ItemStack.EMPTY;
        }
        return new ItemStack(item, this.outputCount);
    }

    /** Resumo para o Livro de Alquimia. */
    public AlchemyRecipeSummary summary() {
        AlchemyRecipeSummary s = new AlchemyRecipeSummary(AlchemyRecipeSummary.CAULDRON, this.id.getPath(),
                this.power, this.timeTicks, 0, this.nightOnly);
        for (Input input : this.inputs) {
            s.inputs.add(new String[] {input.item != null ? input.item.toString() : "#" + input.tag, String.valueOf(input.count)});
        }
        s.outputs.add(new String[] {this.outputItem.toString(), String.valueOf(this.outputCount)});
        return s;
    }

    /** True se o conteudo do caldeirao bate exatamente com os ingredientes. */
    public boolean matches(List<ItemStack> contents) {
        int[] remaining = new int[contents.size()];
        for (int i = 0; i < remaining.length; i++) {
            remaining[i] = contents.get(i).getCount();
        }
        for (Input input : this.inputs) {
            int need = input.count;
            for (int i = 0; i < remaining.length && need > 0; i++) {
                if (remaining[i] > 0 && input.matches(contents.get(i))) {
                    int take = Math.min(need, remaining[i]);
                    remaining[i] -= take;
                    need -= take;
                }
            }
            if (need > 0) {
                return false;
            }
        }
        for (int left : remaining) {
            if (left > 0) {
                return false;
            }
        }
        return true;
    }

    /** Copia usada so pelo parser (lista mutavel para montar). */
    static List<Input> newInputList() {
        return new ArrayList<>();
    }
}
