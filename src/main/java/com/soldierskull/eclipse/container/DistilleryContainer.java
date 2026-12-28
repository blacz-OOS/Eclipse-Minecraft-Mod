package com.soldierskull.eclipse.container;

import com.soldierskull.eclipse.alchemy.EclipseDistilleryTileEntity;
import com.soldierskull.eclipse.block.ModBlocks;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.container.Container;
import net.minecraft.inventory.container.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIntArray;
import net.minecraft.util.IntArray;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.SlotItemHandler;

/** GUI da Destilaria: 6 slots da maquina + inventario do jogador. Posicoes usadas tambem pela Screen. */
public class DistilleryContainer extends Container {

    public static final int DATA_COUNT = 6;

    // posicoes (x, y) dos slots relativas ao painel
    public static final int[][] SLOT_POS = {
            {30, 18}, {54, 18}, {42, 50}, {8, 34}, {120, 24}, {120, 46}
    };
    public static final int INV_Y = 90;

    private final IIntArray data;
    private final BlockPos pos;

    /** Cliente: o servidor sincroniza os slots e os inteiros. */
    public DistilleryContainer(int windowId, PlayerInventory playerInventory, BlockPos pos) {
        this(windowId, playerInventory, new ItemStackHandler(EclipseDistilleryTileEntity.SLOTS), new IntArray(DATA_COUNT), pos);
    }

    public DistilleryContainer(int windowId, PlayerInventory playerInventory, IItemHandler handler, IIntArray data, BlockPos pos) {
        super(ModContainers.DISTILLERY.get(), windowId);
        this.data = data;
        this.pos = pos;
        for (int i = 0; i < EclipseDistilleryTileEntity.SLOTS; i++) {
            this.addSlot(new SlotItemHandler(handler, i, SLOT_POS[i][0], SLOT_POS[i][1]));
        }
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, INV_Y + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInventory, col, 8 + col * 18, INV_Y + 58));
        }
        this.addDataSlots(data);
    }

    public int getProgress() {
        return this.data.get(0);
    }

    public int getDuration() {
        return this.data.get(1);
    }

    public int getBurn() {
        return this.data.get(2);
    }

    public int getBurnTotal() {
        return this.data.get(3);
    }

    public int getStatus() {
        return this.data.get(4);
    }

    public int getNeedPower() {
        return this.data.get(5);
    }

    @Override
    public boolean stillValid(PlayerEntity player) {
        return player.level.getBlockState(this.pos).getBlock() == ModBlocks.ECLIPSE_DISTILLERY.get()
                && player.distanceToSqr(this.pos.getX() + 0.5D, this.pos.getY() + 0.5D, this.pos.getZ() + 0.5D) <= 64.0D;
    }

    @Override
    public ItemStack quickMoveStack(PlayerEntity player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack stack = slot.getItem();
            result = stack.copy();
            final int machine = EclipseDistilleryTileEntity.SLOTS;
            if (index < machine) {
                if (!this.moveItemStackTo(stack, machine, this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else {
                // jogador -> maquina: garrafa, combustivel ou entradas (as saidas recusam por isItemValid)
                if (!this.moveItemStackTo(stack, EclipseDistilleryTileEntity.SLOT_JAR, EclipseDistilleryTileEntity.SLOT_FUEL + 1, false)
                        && !this.moveItemStackTo(stack, EclipseDistilleryTileEntity.SLOT_A, EclipseDistilleryTileEntity.SLOT_B + 1, false)) {
                    return ItemStack.EMPTY;
                }
            }
            if (stack.isEmpty()) {
                slot.set(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }
        return result;
    }
}
