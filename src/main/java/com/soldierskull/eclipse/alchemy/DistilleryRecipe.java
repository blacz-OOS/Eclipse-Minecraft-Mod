package com.soldierskull.eclipse.alchemy;

import java.util.List;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Receita da Destilaria do Eclipse (data/eclipse/distillery/*.json): 1-2 ingredientes (slots A/B, em qualquer
 * ordem), {@code jars} garrafas de vidro, 1-2 resultados, custo de poder do altar e tempo.
 */
public final class DistilleryRecipe {

    /** Item + quantidade (usado para entradas e saidas). */
    public static final class Stack {
        final ResourceLocation item;
        final int count;

        Stack(ResourceLocation item, int count) {
            this.item = item;
            this.count = Math.max(1, count);
        }

        Item resolve() {
            Item i = ForgeRegistries.ITEMS.getValue(this.item);
            return i == null ? net.minecraft.item.Items.AIR : i;
        }

        boolean matches(ItemStack stack) {
            return !stack.isEmpty() && stack.getItem() == resolve() && stack.getCount() >= this.count;
        }

        ItemStack create() {
            Item i = resolve();
            return i == net.minecraft.item.Items.AIR ? ItemStack.EMPTY : new ItemStack(i, this.count);
        }
    }

    private final ResourceLocation id;
    private final List<Stack> inputs;
    private final int jars;
    private final List<Stack> outputs;
    private final int power;
    private final int timeTicks;

    DistilleryRecipe(ResourceLocation id, List<Stack> inputs, int jars, List<Stack> outputs, int power, int timeTicks) {
        this.id = id;
        this.inputs = inputs;
        this.jars = Math.max(0, jars);
        this.outputs = outputs;
        this.power = Math.max(0, power);
        this.timeTicks = Math.max(20, timeTicks);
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

    public List<Stack> getOutputs() {
        return this.outputs;
    }

    /**
     * Tenta associar cada ingrediente a um dos slots A/B (todos os slots nao vazios precisam ser usados).
     * Retorna, para cada ingrediente, o indice do slot (0 ou 1), ou null se nao bate.
     */
    public int[] assign(ItemStack a, ItemStack b) {
        int n = this.inputs.size();
        if (n == 0 || n > 2) {
            return null;
        }
        ItemStack[] slots = {a, b};
        int nonEmpty = (a.isEmpty() ? 0 : 1) + (b.isEmpty() ? 0 : 1);
        if (nonEmpty != n) {
            return null;
        }
        if (n == 1) {
            int slot = a.isEmpty() ? 1 : 0;
            return this.inputs.get(0).matches(slots[slot]) ? new int[] {slot} : null;
        }
        if (this.inputs.get(0).matches(a) && this.inputs.get(1).matches(b)) {
            return new int[] {0, 1};
        }
        if (this.inputs.get(0).matches(b) && this.inputs.get(1).matches(a)) {
            return new int[] {1, 0};
        }
        return null;
    }

    /** Resumo para o Livro de Alquimia. */
    public AlchemyRecipeSummary summary() {
        AlchemyRecipeSummary s = new AlchemyRecipeSummary(AlchemyRecipeSummary.DISTILLERY, this.id.getPath(),
                this.power, this.timeTicks, this.jars, false);
        for (Stack input : this.inputs) {
            s.inputs.add(new String[] {input.item.toString(), String.valueOf(input.count)});
        }
        for (Stack output : this.outputs) {
            s.outputs.add(new String[] {output.item.toString(), String.valueOf(output.count)});
        }
        return s;
    }

    public boolean matches(ItemStack a, ItemStack b, ItemStack jar) {
        if (assign(a, b) == null) {
            return false;
        }
        return this.jars == 0 || (jar.getItem() == net.minecraft.item.Items.GLASS_BOTTLE && jar.getCount() >= this.jars);
    }

    /** Consome entradas e garrafas (chamar so depois de {@link #matches}). */
    public void consume(ItemStackHandler inv) {
        int[] assignment = assign(inv.getStackInSlot(EclipseDistilleryTileEntity.SLOT_A),
                inv.getStackInSlot(EclipseDistilleryTileEntity.SLOT_B));
        if (assignment == null) {
            return;
        }
        for (int i = 0; i < assignment.length; i++) {
            inv.extractItem(assignment[i], this.inputs.get(i).count, false);
        }
        if (this.jars > 0) {
            inv.extractItem(EclipseDistilleryTileEntity.SLOT_JAR, this.jars, false);
        }
    }
}
