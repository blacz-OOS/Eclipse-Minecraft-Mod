package com.soldierskull.eclipse.client.book;

import com.mojang.blaze3d.matrix.MatrixStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.inventory.InventoryScreen;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.registries.ForgeRegistries;

/** Página do Bestiário com a criatura desenhada em 3D (segue o mouse, como o retrato do inventário). */
@OnlyIn(Dist.CLIENT)
public final class EntityBookPage implements CustomPage {

    private final String key;
    private LivingEntity entity;
    private boolean failed;

    public EntityBookPage(String key) {
        this.key = key;
    }

    private LivingEntity entity() {
        if (this.entity == null && !this.failed) {
            try {
                EntityType<?> type = ForgeRegistries.ENTITIES.getValue(new ResourceLocation("eclipse", this.key));
                Entity created = type == null || Minecraft.getInstance().level == null ? null : type.create(Minecraft.getInstance().level);
                if (created instanceof LivingEntity) {
                    this.entity = (LivingEntity) created;
                } else {
                    this.failed = true;
                }
            } catch (RuntimeException e) {
                this.failed = true;
            }
        }
        return this.entity;
    }

    @Override
    public void render(MatrixStack ms, EclipseBookScreen screen, int x, int y, int mouseX, int mouseY, float pt) {
        LivingEntity living = entity();
        if (living == null) {
            return;
        }
        try {
            int cx = x + EclipseBookScreen.PAGE_W / 2;
            int feetY = y + EclipseBookScreen.PAGE_H - 18;
            float h = Math.max(0.6F, living.getBbHeight());
            float w = Math.max(0.6F, living.getBbWidth());
            float byHeight = (EclipseBookScreen.PAGE_H - 34) / h;
            float byWidth = (EclipseBookScreen.PAGE_W - 6) / (w * 1.5F);
            int scale = Math.max(6, Math.min(56, Math.round(Math.min(byHeight, byWidth))));
            InventoryScreen.renderEntityInInventory(cx, feetY, scale, (float) (cx - mouseX), (float) (feetY - h * scale * 0.6F - mouseY), living);
        } catch (RuntimeException e) {
            this.failed = true;
            this.entity = null;
        }
    }
}
