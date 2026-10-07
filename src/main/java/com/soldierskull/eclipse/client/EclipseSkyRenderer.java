package com.soldierskull.eclipse.client;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.vector.Matrix4f;
import net.minecraft.util.math.vector.Vector3f;
import net.minecraftforge.client.ISkyRenderHandler;
import org.lwjgl.opengl.GL11;

/**
 * Céu do Eclipse: domo vermelho muito escuro e uma lua nova (disco escuro
 * em pixels, como a do Minecraft) com aura roxa. Substitui o céu inteiro
 * enquanto estiver instalado (ver EclipseClientEvents). Tudo é geometria
 * procedural, sem textura nova.
 */
public final class EclipseSkyRenderer implements ISkyRenderHandler {

    public static final EclipseSkyRenderer INSTANCE = new EclipseSkyRenderer();

    // ---- Ajuste visual (mexa aqui) -------------------------------------------
    private static final float DOME_RADIUS = 90.0F;
    private static final int SEGMENTS = 24;

    private static final float[] SKY_TOP     = {0.03F, 0.00F, 0.02F};
    private static final float[] SKY_HORIZON = {0.28F, 0.02F, 0.04F};
    private static final float[] SKY_BELOW   = {0.10F, 0.00F, 0.02F};

    private static final float MOON_DISTANCE = 100.0F;
    private static final float MOON_HALF_SIZE = 18.0F;
    private static final int MOON_CELLS = 10;
    /** Quanto a lua está inclinada do zênite rumo ao horizonte (graus). 60 = ~30° acima do horizonte. */
    private static final float MOON_TILT_DEGREES = 60.0F;

    private static final float[] MOON_COLOR      = {0.015F, 0.000F, 0.030F};
    private static final float[] MOON_COLOR_SPOT = {0.050F, 0.020F, 0.070F};
    private static final float[] AURA_OUTER = {0.45F, 0.10F, 0.85F};
    private static final float[] AURA_INNER = {0.70F, 0.25F, 1.00F};
    private static final float AURA_OUTER_RADIUS = 64.0F;
    private static final float AURA_INNER_RADIUS = 36.0F;

    private EclipseSkyRenderer() { }

    @Override
    public void render(int ticks, float partialTicks, MatrixStack matrixStack, ClientWorld world, Minecraft mc) {
        float alpha = EclipseClientState.getIntensity();
        if (alpha <= 0.0F) return;

        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.getBuilder();

        RenderSystem.disableTexture();
        RenderSystem.disableFog();
        RenderSystem.disableCull();
        RenderSystem.disableAlphaTest();
        RenderSystem.depthMask(false);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        drawDome(tessellator, buffer, matrixStack.last().pose(), alpha);

        matrixStack.pushPose();
        matrixStack.mulPose(Vector3f.XP.rotationDegrees(180.0F + MOON_TILT_DEGREES));
        Matrix4f moon = matrixStack.last().pose();

        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
        drawGlow(tessellator, buffer, moon, AURA_OUTER_RADIUS, 0.50F * alpha, AURA_OUTER);
        drawGlow(tessellator, buffer, moon, AURA_INNER_RADIUS, 0.85F * alpha, AURA_INNER);

        RenderSystem.defaultBlendFunc();
        drawMoonDisc(tessellator, buffer, moon, alpha);
        matrixStack.popPose();

        RenderSystem.depthMask(true);
        RenderSystem.enableFog();
        RenderSystem.enableCull();
        RenderSystem.enableAlphaTest();
        RenderSystem.enableTexture();
        RenderSystem.disableBlend();
    }

    private static void drawDome(Tessellator tessellator, BufferBuilder buffer, Matrix4f m, float alpha) {
        fan(tessellator, buffer, m, DOME_RADIUS, SKY_TOP, alpha);
        fan(tessellator, buffer, m, -DOME_RADIUS, SKY_BELOW, alpha);
    }

    /** Leque que sai do ápice (cor própria) até o anel no horizonte (SKY_HORIZON). */
    private static void fan(Tessellator tessellator, BufferBuilder buffer, Matrix4f m, float apexY,
                            float[] apexColor, float alpha) {
        buffer.begin(GL11.GL_TRIANGLE_FAN, DefaultVertexFormats.POSITION_COLOR);
        buffer.vertex(m, 0.0F, apexY, 0.0F).color(apexColor[0], apexColor[1], apexColor[2], alpha).endVertex();
        for (int i = 0; i <= SEGMENTS; i++) {
            float angle = (float) (i * (Math.PI * 2.0D) / SEGMENTS);
            buffer.vertex(m, (float) Math.cos(angle) * DOME_RADIUS, 0.0F, (float) Math.sin(angle) * DOME_RADIUS)
                    .color(SKY_HORIZON[0], SKY_HORIZON[1], SKY_HORIZON[2], alpha).endVertex();
        }
        tessellator.end();
    }

    /** Brilho circular: centro opaco, borda transparente (usar com blend aditivo). */
    private static void drawGlow(Tessellator tessellator, BufferBuilder buffer, Matrix4f m, float radius,
                                 float centerAlpha, float[] color) {
        buffer.begin(GL11.GL_TRIANGLE_FAN, DefaultVertexFormats.POSITION_COLOR);
        buffer.vertex(m, 0.0F, -MOON_DISTANCE, 0.0F).color(color[0], color[1], color[2], centerAlpha).endVertex();
        for (int i = 0; i <= SEGMENTS; i++) {
            float angle = (float) (i * (Math.PI * 2.0D) / SEGMENTS);
            buffer.vertex(m, (float) Math.cos(angle) * radius, -MOON_DISTANCE, (float) Math.sin(angle) * radius)
                    .color(color[0], color[1], color[2], 0.0F).endVertex();
        }
        tessellator.end();
    }

    /** Lua nova: disco escuro feito de "pixels" quadrados, com algumas manchas levemente mais claras. */
    private static void drawMoonDisc(Tessellator tessellator, BufferBuilder buffer, Matrix4f m, float alpha) {
        float cell = MOON_HALF_SIZE * 2.0F / MOON_CELLS;
        float radiusCells = MOON_CELLS / 2.0F;
        buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
        for (int i = 0; i < MOON_CELLS; i++) {
            for (int j = 0; j < MOON_CELLS; j++) {
                float cx = i - (MOON_CELLS - 1) / 2.0F;
                float cz = j - (MOON_CELLS - 1) / 2.0F;
                if (cx * cx + cz * cz > radiusCells * radiusCells) continue;

                float[] c = ((i * 7 + j * 13) % 5 == 0) ? MOON_COLOR_SPOT : MOON_COLOR;
                float x0 = (i - MOON_CELLS / 2.0F) * cell;
                float z0 = (j - MOON_CELLS / 2.0F) * cell;
                float x1 = x0 + cell;
                float z1 = z0 + cell;
                buffer.vertex(m, x0, -MOON_DISTANCE, z1).color(c[0], c[1], c[2], alpha).endVertex();
                buffer.vertex(m, x1, -MOON_DISTANCE, z1).color(c[0], c[1], c[2], alpha).endVertex();
                buffer.vertex(m, x1, -MOON_DISTANCE, z0).color(c[0], c[1], c[2], alpha).endVertex();
                buffer.vertex(m, x0, -MOON_DISTANCE, z0).color(c[0], c[1], c[2], alpha).endVertex();
            }
        }
        tessellator.end();
    }
}
