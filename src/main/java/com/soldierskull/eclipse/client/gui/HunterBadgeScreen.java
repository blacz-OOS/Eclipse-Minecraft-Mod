package com.soldierskull.eclipse.client.gui;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.soldierskull.eclipse.container.HunterBadgeContainer;

import net.minecraft.client.gui.screen.inventory.ContainerScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.util.text.ITextComponent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Tela da bolsa do caçador (Hunter Badge): painel escuro com relevo e slots no estilo vanilla (bordas escura e
 * clara), 7 slots da bolsa e o inventário do jogador logo abaixo, com a hotbar separada, como qualquer baú.
 */
@OnlyIn(Dist.CLIENT)
public class HunterBadgeScreen extends ContainerScreen<HunterBadgeContainer> {

    public HunterBadgeScreen(HunterBadgeContainer container, PlayerInventory inventory, ITextComponent title) {
        super(container, inventory, title);
        this.imageWidth = 176;
        this.imageHeight = 134;
        this.inventoryLabelY = this.imageHeight - 94;
    }

    @Override
    protected void renderBg(MatrixStack ms, float partialTicks, int mouseX, int mouseY) {
        int x0 = (this.width - this.imageWidth) / 2;
        int y0 = (this.height - this.imageHeight) / 2;
        GuiStyle.panel(ms, x0, y0, this.imageWidth, this.imageHeight, GuiStyle.HUNTER);
        GuiStyle.slots(ms, x0, y0, this.menu);
    }

    @Override
    protected void renderLabels(MatrixStack ms, int mouseX, int mouseY) {
        this.font.draw(ms, this.title, 8.0F, 6.0F, GuiStyle.HUNTER.label);
        this.font.draw(ms, this.inventory.getDisplayName(), 8.0F, (float) this.inventoryLabelY, GuiStyle.HUNTER.label);
    }

    @Override
    public void render(MatrixStack ms, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(ms);
        super.render(ms, mouseX, mouseY, partialTicks);
        this.renderTooltip(ms, mouseX, mouseY);
    }
}
