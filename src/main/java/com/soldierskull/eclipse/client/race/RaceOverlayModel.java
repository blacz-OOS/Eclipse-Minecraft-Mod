package com.soldierskull.eclipse.client.race;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.PlayerRenderer;
import net.minecraft.client.renderer.entity.model.BipedModel;
import net.minecraft.client.entity.player.AbstractClientPlayerEntity;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.model.PlayerModel;
import net.minecraft.client.renderer.model.Model;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.util.HandSide;

/**
 * Base dos modelos de aparência racial do jogador. Cada modelo é uma "casca" de peças que segue as
 * partes do PlayerModel vanilla (cabeça, corpo, braços, pernas): a cada quadro as partes-raiz
 * copiam posição/rotação das do jogador, então andar, correr, agachar, nadar, atacar e usar itens
 * continuam usando as animações do jogo, e as peças extras (focinho, cauda, orelhas, golpes de
 * garra) se movem junto. Textura 64x64.
 */
public abstract class RaceOverlayModel extends Model {

    protected final ModelRenderer head = new ModelRenderer(this);
    protected final ModelRenderer body = new ModelRenderer(this);
    protected final ModelRenderer rightArm = new ModelRenderer(this);
    protected final ModelRenderer leftArm = new ModelRenderer(this);
    protected final ModelRenderer rightLeg = new ModelRenderer(this);
    protected final ModelRenderer leftLeg = new ModelRenderer(this);
    /** Olhos brilhantes: desenhados à parte, em passe emissivo (sempre claros, como os de aranha). */
    protected final ModelRenderer eyes = new ModelRenderer(this);

    protected RaceOverlayModel() {
        super(RenderType::entityCutoutNoCull);
        this.texWidth = 64;
        this.texHeight = 64;
        // as peças acima foram criadas (inicializadores de campo) ANTES de texWidth/texHeight valerem 64:
        // cada ModelRenderer guarda o tamanho da textura no momento da criação (32x32 por padrão),
        // o que esticava o mapeamento de cabeça, corpo, braços e pernas.
        for (ModelRenderer part : new ModelRenderer[] { this.head, this.body, this.rightArm, this.leftArm,
                this.rightLeg, this.leftLeg, this.eyes }) {
            part.setTexSize(64, 64);
        }
        this.rightArm.setPos(-5.0F, 2.0F, 0.0F);
        this.leftArm.setPos(5.0F, 2.0F, 0.0F);
        this.rightLeg.setPos(-1.9F, 12.0F, 0.0F);
        this.leftLeg.setPos(1.9F, 12.0F, 0.0F);
    }

    /** Copia a pose atual do modelo do jogador e aplica animações extras próprias da raça. */
    public void setup(PlayerModel<AbstractClientPlayerEntity> parent, AbstractClientPlayerEntity player,
                      float limbSwing, float limbSwingAmount, float ageInTicks, float partialTicks) {
        this.head.copyFrom(parent.head);
        this.eyes.copyFrom(parent.head);
        this.body.copyFrom(parent.body);
        this.rightArm.copyFrom(parent.rightArm);
        this.leftArm.copyFrom(parent.leftArm);
        this.rightLeg.copyFrom(parent.rightLeg);
        this.leftLeg.copyFrom(parent.leftLeg);
        animate(player, limbSwing, limbSwingAmount, ageInTicks, partialTicks);
    }

    /** Animações extras (cauda, orelhas, mandíbula...). A pose-base já foi copiada. */
    protected void animate(AbstractClientPlayerEntity player, float limbSwing, float limbSwingAmount,
                           float ageInTicks, float partialTicks) {
    }

    /** Passe normal: tudo menos os olhos. */
    public void renderShell(MatrixStack stack, IVertexBuilder buffer, int light, int overlay) {
        this.head.render(stack, buffer, light, overlay);
        this.body.render(stack, buffer, light, overlay);
        this.rightArm.render(stack, buffer, light, overlay);
        this.leftArm.render(stack, buffer, light, overlay);
        this.rightLeg.render(stack, buffer, light, overlay);
        this.leftLeg.render(stack, buffer, light, overlay);
    }

    /**
     * Braço em primeira pessoa: usa exatamente a pose que o PlayerRenderer dá à mão do jogador (a
     * mesma configuração do modelo vanilla: posição do ombro, inclinação leve, altura da skin slim),
     * dentro da matriz que o jogo montou. Em skins "slim" (braço de 3 px) o braço de pelo é
     * afinado para o mesmo tamanho.
     */
    public void renderFirstPersonArm(MatrixStack stack, IVertexBuilder buffer, int light, int overlay,
                                     HandSide side, AbstractClientPlayerEntity player) {
        boolean right = side == HandSide.RIGHT;
        PlayerRenderer renderer = (PlayerRenderer) Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(player);
        PlayerModel<AbstractClientPlayerEntity> vanilla = renderer.getModel();
        vanilla.rightArmPose = BipedModel.ArmPose.EMPTY;
        vanilla.leftArmPose = BipedModel.ArmPose.EMPTY;
        vanilla.attackTime = 0.0F;
        vanilla.crouching = false;
        vanilla.swimAmount = 0.0F;
        vanilla.setupAnim(player, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F);

        ModelRenderer arm = right ? this.rightArm : this.leftArm;
        arm.copyFrom(right ? vanilla.rightArm : vanilla.leftArm);
        arm.xRot = 0.0F;

        stack.pushPose();
        if ("slim".equals(player.getModelName())) {
            // borda interna do braço fica no lugar; a externa encolhe 1 px (4 -> 3)
            float inner = (arm.x + (right ? 1.0F : -1.0F)) / 16.0F;
            stack.translate(inner, 0.0D, 0.0D);
            stack.scale(0.75F, 1.0F, 1.0F);
            stack.translate(-inner, 0.0D, 0.0D);
        }
        arm.render(stack, buffer, light, overlay);
        stack.popPose();
        arm.setPos(right ? -5.0F : 5.0F, 2.0F, 0.0F);
    }

    /** Passe emissivo: só os olhos. */
    public void renderEyes(MatrixStack stack, IVertexBuilder buffer, int light, int overlay) {
        this.eyes.render(stack, buffer, light, overlay);
    }

    @Override
    public void renderToBuffer(MatrixStack stack, IVertexBuilder buffer, int light, int overlay,
                               float red, float green, float blue, float alpha) {
        renderShell(stack, buffer, light, overlay);
    }

    /** Cubo com a textura nas coordenadas (u, v), para não repetir texOffs em cada peça. */
    protected static ModelRenderer part(RaceOverlayModel model, int u, int v) {
        return new ModelRenderer(model).texOffs(u, v);
    }
}
