package com.soldierskull.eclipse.client.gui;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.soldierskull.eclipse.alchemy.EclipseDistilleryTileEntity;
import com.soldierskull.eclipse.container.DistilleryContainer;

import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.gui.screen.inventory.ContainerScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.container.Slot;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Tela da Destilaria do Eclipse no estilo do Minecraft: painel roxo com relevo, slots vanilla (todos com borda
 * escura/clara, inclusive o inventário e a hotbar), canos ligando as entradas ao alambique e dele às duas saídas.
 * O líquido do alambique sobe com o progresso e a chama ao lado do combustível mostra a queima.
 */
@OnlyIn(Dist.CLIENT)
public class DistilleryScreen extends ContainerScreen<DistilleryContainer> {

    private static final int PIPE = 0xFF6A4A9A;
    private static final int PIPE_HI = 0xFF9A7BC0;
    private static final int GLASS = 0xFF8D6CC4;
    private static final int GLASS_IN = 0xFF150E20;
    private static final int LIQUID = 0xFFB07CFF;
    private static final int SLOT_OUT = 0xFF9A7BC0;
    private static final int FLAME_BG = 0xFF110A18;
    private static final int FLAME = 0xFFFF9A2E;

    public DistilleryScreen(DistilleryContainer container, PlayerInventory inventory, ITextComponent title) {
        super(container, inventory, title);
        this.imageWidth = 176;
        this.imageHeight = 172;
        this.inventoryLabelY = 78;
        this.titleLabelY = 6;
    }

    private void pipe(MatrixStack ms, int x0, int y0, int x, int y, int w, int h) {
        AbstractGui.fill(ms, x0 + x, y0 + y, x0 + x + w, y0 + y + h, PIPE);
        AbstractGui.fill(ms, x0 + x, y0 + y, x0 + x + w, y0 + y + 1, PIPE_HI);
    }

    @Override
    protected void renderBg(MatrixStack ms, float partialTicks, int mouseX, int mouseY) {
        int x0 = (this.width - this.imageWidth) / 2;
        int y0 = (this.height - this.imageHeight) / 2;
        GuiStyle.panel(ms, x0, y0, this.imageWidth, this.imageHeight, GuiStyle.ECLIPSE);

        // canos: entradas A/B -> alambique -> saidas
        pipe(ms, x0, y0, 37, 35, 2, 9);
        pipe(ms, x0, y0, 61, 35, 2, 9);
        pipe(ms, x0, y0, 37, 43, 47, 2);
        pipe(ms, x0, y0, 108, 31, 11, 2);
        pipe(ms, x0, y0, 108, 54, 11, 2);

        // alambique: vidro + liquido que sobe com o progresso
        AbstractGui.fill(ms, x0 + 84, y0 + 24, x0 + 108, y0 + 58, GLASS);
        AbstractGui.fill(ms, x0 + 85, y0 + 25, x0 + 107, y0 + 57, GLASS_IN);
        int duration = this.menu.getDuration();
        if (duration > 0) {
            int h = Math.min(30, 30 * this.menu.getProgress() / duration);
            AbstractGui.fill(ms, x0 + 86, y0 + 56 - h, x0 + 106, y0 + 56, LIQUID);
        }

        // slots vanilla (maquina + inventario + hotbar); as saidas ficam roxas
        for (int i = 0; i < this.menu.slots.size(); i++) {
            Slot slot = this.menu.slots.get(i);
            boolean out = i == EclipseDistilleryTileEntity.SLOT_OUT1 || i == EclipseDistilleryTileEntity.SLOT_OUT2;
            GuiStyle.slot(ms, x0 + slot.x - 1, y0 + slot.y - 1, out ? SLOT_OUT : GuiStyle.SLOT_FILL);
        }

        // chama do combustivel
        int fx = x0 + 11;
        int fy = y0 + 17;
        AbstractGui.fill(ms, fx, fy, fx + 8, fy + 14, FLAME_BG);
        int total = this.menu.getBurnTotal();
        if (total > 0 && this.menu.getBurn() > 0) {
            int h = Math.max(1, 14 * this.menu.getBurn() / total);
            AbstractGui.fill(ms, fx, fy + 14 - h, fx + 8, fy + 14, FLAME);
        }
    }

    @Override
    protected void renderLabels(MatrixStack ms, int mouseX, int mouseY) {
        int label = GuiStyle.ECLIPSE.label;
        this.font.draw(ms, this.title, 8.0F, 6.0F, label);
        this.font.draw(ms, this.inventory.getDisplayName(), 8.0F, (float) this.inventoryLabelY, label);
        String key;
        switch (this.menu.getStatus()) {
            case EclipseDistilleryTileEntity.STATUS_WORKING:
                key = "gui.eclipse.distillery.working";
                break;
            case EclipseDistilleryTileEntity.STATUS_NO_FUEL:
                key = "gui.eclipse.distillery.no_fuel";
                break;
            case EclipseDistilleryTileEntity.STATUS_NO_POWER:
                key = "gui.eclipse.distillery.no_power";
                break;
            case EclipseDistilleryTileEntity.STATUS_BLOCKED:
                key = "gui.eclipse.distillery.blocked";
                break;
            default:
                key = "gui.eclipse.distillery.idle";
        }
        ITextComponent status = this.menu.getStatus() == EclipseDistilleryTileEntity.STATUS_NO_POWER
                ? new TranslationTextComponent(key, this.menu.getNeedPower())
                : new TranslationTextComponent(key);
        this.font.draw(ms, status, 8.0F, 68.0F, 0xFFE9DDFF);
    }

    @Override
    public void render(MatrixStack ms, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(ms);
        super.render(ms, mouseX, mouseY, partialTicks);
        this.renderTooltip(ms, mouseX, mouseY);
    }
}
