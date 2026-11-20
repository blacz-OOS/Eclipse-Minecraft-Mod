package com.soldierskull.eclipse.entity.supernatural.brasilianwerewolf;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.client.renderer.entity.model.EntityModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.util.math.MathHelper;

import java.util.HashMap;
import java.util.Map;

/**
 * Modelo do Brasilian Werewolf (boss) - GERADO a partir de
 * brasilian_werewolf_corrigido.bbmodel (Blockbench, textura 128x128).
 *
 * Atualizado com o export brasilian_werewolf_rig_cotovelos (Blockbench 5.2.2) e a textura 128x128 nova:
 * UVs novas, olhos em 2 cubos cada, sem os 5 cubos soltos do queixo.
 *
 * Diferencas em relacao ao export original (brasilian_werewolf_rig_cotovelos):
 *  - cotovelos: os cubos DISTAIS (antebraco/pata) agora sao filhos das
 *    dobradicas (hinges) e os PROXIMAIS ficam na pata dianteira. Antes era
 *    invertido e a "parte de baixo" do membro se descolava ao animar;
 *  - tufos de pelo do rosto/queixo seguem a cabeca; espinhos da espinha
 *    seguem o tronco/cauda (antes o grupo "pcc" ficava fora do rig e
 *    ficava parado no ar quando o corpo se mexia);
 *  - patas dianteiras ficam no tronco (antes seguiam a cabeca);
 *  - dedos/almofada traseiros no lado correto; pivo da cauda na garupa;
 *  - orelhas em 3 segmentos (base/meio/ponta) para bater uma na outra.
 *
 * As animacoes (IDLE, SNIFF, RUN, ATTACK, HURT, DEATH) sao tabelas de
 * keyframes (rotacao/posicao, interpolacao catmull-rom ou linear) lidas do
 * Blockbench; setupAnim escolhe e mistura as animacoes conforme o estado.
 */
public class BrasilianWerewolfModel extends EntityModel<BrasilianWerewolfEntity> {

    // ------------------------------------------------------------------
    // Rig
    // ------------------------------------------------------------------

    private ModelRenderer root;
    private final Map<String, ModelRenderer> parts = new HashMap<>();
    private final Map<String, float[]> rest = new HashMap<>();

    public BrasilianWerewolfModel() {
        texWidth = 128;
        texHeight = 128;
        build();
    }

    private ModelRenderer group(String name, String parent, float x, float y, float z, float rx, float ry, float rz) {
        ModelRenderer r = new ModelRenderer(this);
        r.setPos(x, y, z);
        r.xRot = rx;
        r.yRot = ry;
        r.zRot = rz;
        if (parent == null) {
            root = r;
        } else {
            parts.get(parent).addChild(r);
        }
        parts.put(name, r);
        rest.put(name, new float[] {x, y, z, rx, ry, rz});
        return r;
    }

    private void cube(String group, int u, int v, float x, float y, float z, float w, float h, float d, boolean mirror) {
        parts.get(group).texOffs(u, v).addBox(x, y, z, w, h, d, 0.0F, mirror);
    }

    private void rcube(String group, float px, float py, float pz, float rx, float ry, float rz,
                       int u, int v, float x, float y, float z, float w, float h, float d, boolean mirror) {
        ModelRenderer r = new ModelRenderer(this);
        r.setPos(px, py, pz);
        r.xRot = rx;
        r.yRot = ry;
        r.zRot = rz;
        parts.get(group).addChild(r);
        r.texOffs(u, v).addBox(x, y, z, w, h, d, 0.0F, mirror);
    }

    private void build() {
        group("all", null, 0F, 24F, 0F, 0F, 0F, 0F);
        group("head_assembly", "all", 0F, -11F, -12F, 0F, 0F, 0F);
        group("head", "head_assembly", 0F, 0F, 0F, 0.7418F, 0F, 0F);
        cube("head", 0, 37, -3F, -7F, -6F, 7F, 7F, 8F, false);
        cube("head", 30, 37, -2F, -3F, -8F, 5F, 4F, 9F, false);
        rcube("head", 2.9F, 1F, -5F, -0.1309F, -0.0873F, 0F, 10, 66, -1F, -2F, -4F, 1F, 2F, 4F, false);
        rcube("head", 3.2F, 1F, -8F, -0.8727F, -0.0436F, 0F, 66, 57, -1F, -1F, -4F, 1F, 1F, 3F, false);
        rcube("head", -2.2F, 0F, -9F, -0.8727F, 0.0436F, 0F, 66, 69, 0F, -1F, -3F, 1F, 1F, 3F, false);
        rcube("head", -2F, 1F, -5F, -0.1309F, 0.0436F, 0F, 0, 66, 0F, -2F, -4F, 1F, 2F, 4F, false);
        group("right_appendage", "head_assembly", -4F, -2F, -4F, 0F, 0F, 0F);
        group("right_ear", "right_appendage", 0F, 0F, 0F, 0F, 0F, 0F);
        rcube("right_ear", 0F, 0F, 0F, -0.6545F, 0F, 0F, 44, 15, -5F, -2F, -2F, 6F, 1F, 3F, false);
        group("right_ear_middle", "right_ear", -5F, -1.49F, 0.52F, 0F, 0F, 0F);
        group("right_ear_tip", "right_ear_middle", -5F, 0F, 0F, 0F, 0F, 0F);
        rcube("right_ear_tip", 2F, 1.49F, -0.52F, -0.6545F, 0F, 0F, 0, 62, -8F, -2F, -2F, 6F, 1F, 3F, false);
        rcube("right_ear_middle", 0F, 1.49F, -0.52F, -0.6545F, 0F, 0F, 62, 31, -5F, -2F, -2F, 5F, 1F, 3F, false);
        group("left_appendage", "head_assembly", 4F, -2F, -4F, 0F, 0F, 0F);
        group("left_ear", "left_appendage", 0F, 0F, 0F, 0F, 0F, 0F);
        rcube("left_ear", 0F, 0F, 0F, -0.6545F, 0F, 0F, 44, 15, -1F, -2F, -2F, 6F, 1F, 3F, true);
        group("left_ear_middle", "left_ear", 5F, -1.49F, 0.52F, 0F, 0F, 0F);
        group("left_ear_tip", "left_ear_middle", 5F, 0F, 0F, 0F, 0F, 0F);
        rcube("left_ear_tip", -2F, 1.49F, -0.52F, -0.6545F, 0F, 0F, 0, 62, 2F, -2F, -2F, 6F, 1F, 3F, true);
        rcube("left_ear_middle", 0F, 1.49F, -0.52F, -0.6545F, 0F, 0F, 62, 31, 0F, -2F, -2F, 5F, 1F, 3F, true);
        rcube("head_assembly", 6F, 0F, -1.33F, 1.0036F, 0F, 0F, 66, 51, -2F, -3F, -3F, 1F, 3F, 3F, false);
        rcube("head_assembly", 6F, -2.774F, -4.78F, 2.4871F, 0F, 0F, 66, 65, -2F, -3.626F, -3.4803F, 1F, 1F, 3F, false);
        rcube("head_assembly", 6F, -3.22F, -3.1F, 2.138F, 0F, 0F, 66, 65, -2F, -3F, -3F, 1F, 1F, 3F, false);
        rcube("head_assembly", 6F, -3F, -0.57F, 1.6581F, 0F, 0F, 66, 65, -2F, -3F, -3F, 1F, 1F, 3F, false);
        rcube("head_assembly", 6F, 0F, -4.57F, -2.2253F, 0F, 0F, 66, 65, -2F, -3F, -3F, 1F, 1F, 3F, false);
        rcube("head_assembly", 6F, 1F, -1.33F, 1.0036F, 0F, 0F, 66, 51, -2F, -3F, -3F, 1F, 3F, 3F, false);
        rcube("head_assembly", -5F, -2.774F, -4.78F, 2.4871F, 0F, 0F, 66, 65, 1F, -3.626F, -3.4803F, 1F, 1F, 3F, true);
        rcube("head_assembly", -5F, 1F, -1.33F, 1.0036F, 0F, 0F, 66, 51, 1F, -3F, -3F, 1F, 3F, 3F, true);
        rcube("head_assembly", -5F, -3.22F, -3.1F, 2.138F, 0F, 0F, 66, 65, 1F, -3F, -3F, 1F, 1F, 3F, true);
        rcube("head_assembly", -5F, -3F, -0.57F, 1.6581F, 0F, 0F, 66, 65, 1F, -3F, -3F, 1F, 1F, 3F, true);
        rcube("head_assembly", -5F, 0F, -1.33F, 1.0036F, 0F, 0F, 66, 51, 1F, -3F, -3F, 1F, 3F, 3F, true);
        rcube("head_assembly", -5F, 0F, -4.57F, -2.2253F, 0F, 0F, 66, 65, 1F, -3F, -3F, 1F, 1F, 3F, true);
        group("chestplate", "all", 0F, -15F, 1F, 0F, 0F, 0F);
        rcube("chestplate", 0F, 0F, 0F, 0.1745F, 0F, 0F, 0, 0, -4F, -4F, -13F, 9F, 9F, 13F, false);
        rcube("chestplate", 0F, -3F, 10F, 0.2182F, 0F, 0F, 0, 22, -5F, -3F, -11F, 11F, 6F, 9F, false);
        group("front_right_leg", "chestplate", -5F, 5F, -10F, 0F, 0F, 0F);
        group("front_right_elbow", "front_right_leg", 0F, 0F, 0F, 0F, 0F, 0F);
        group("right_elbow_main_hinge", "front_right_elbow", -1.0187F, 4.7702F, -0.865F, 0F, 0F, 0F);
        rcube("right_elbow_main_hinge", 1.0187F, -3.7702F, 0.865F, -0.218F, 0.0189F, 0.2597F, 58, 37, -2F, 4F, -2F, 4F, 6F, 4F, false);
        group("right_elbow_overlay_hinge", "front_right_elbow", -0.4767F, 5.3373F, -5.514F, 0F, 0F, 0F);
        rcube("right_elbow_overlay_hinge", -1.9233F, 5.6627F, 1.514F, 0F, 0F, 0.2182F, 62, 15, -1F, -4F, -1F, 2F, 4F, 4F, false);
        rcube("right_elbow_overlay_hinge", -1.5233F, 3.6627F, 0.514F, 0.1289F, -0.0227F, 0.3912F, 58, 65, -1F, -4F, -1F, 2F, 6F, 2F, false);
        rcube("front_right_leg", 0F, 1F, 0F, -0.218F, 0.0189F, 0.2597F, 58, 37, -2F, -2F, -2F, 4F, 6F, 4F, false);
        rcube("front_right_leg", -2F, 9F, -5F, 0.1289F, -0.0227F, 0.3912F, 58, 65, -1F, -10F, -1F, 2F, 6F, 2F, false);
        group("front_left_leg", "chestplate", 5F, 5F, -10F, 0F, 0F, 0F);
        group("front_left_elbow", "front_left_leg", 0F, 0F, 0F, 0F, 0F, 0F);
        group("left_elbow_main_hinge", "front_left_elbow", 0.8491F, 4.8119F, -0.8651F, 0F, 0F, 0F);
        rcube("left_elbow_main_hinge", -0.8491F, -3.8119F, 0.8651F, -0.218F, -0.0094F, -0.2171F, 32, 61, -2F, 4F, -2F, 4F, 6F, 4F, false);
        group("left_elbow_overlay_hinge", "front_left_elbow", 0.9705F, 5.1699F, -5.5201F, 0F, 0F, 0F);
        rcube("left_elbow_overlay_hinge", 1.4295F, 5.8301F, 1.5201F, 0F, 0F, -0.2182F, 62, 23, -1F, -4F, -1F, 2F, 4F, 4F, false);
        rcube("left_elbow_overlay_hinge", 1.0295F, 3.8301F, 0.5201F, 0.1304F, 0.0114F, -0.2611F, 66, 0, -1F, -4F, -1F, 2F, 6F, 2F, false);
        rcube("front_left_leg", 0F, 1F, 0F, -0.218F, -0.0094F, -0.2171F, 32, 61, -2F, -2F, -2F, 4F, 6F, 4F, false);
        rcube("front_left_leg", 2F, 9F, -5F, 0.1304F, 0.0114F, -0.2611F, 66, 0, -1F, -10F, -1F, 2F, 6F, 2F, false);
        rcube("chestplate", 0.5F, -2F, -11F, -0.8177F, 0.6867F, -0.5621F, 66, 61, -1F, -2F, -1F, 2F, 2F, 2F, false);
        rcube("chestplate", 0.5F, -3F, -9F, -0.8177F, 0.6867F, -0.5621F, 66, 61, -1F, -2F, -1F, 2F, 2F, 2F, false);
        rcube("chestplate", 0.5F, -2F, -9F, -0.8177F, 0.6867F, -0.5621F, 66, 61, -1F, -2F, -1F, 2F, 2F, 2F, false);
        rcube("chestplate", 0.5F, -3F, -7F, -0.8177F, 0.6867F, -0.5621F, 66, 61, -1F, -2F, -1F, 2F, 2F, 2F, false);
        rcube("chestplate", 0.5F, -3F, -5F, -0.8177F, 0.6867F, -0.5621F, 66, 61, -1F, -2F, -1F, 2F, 2F, 2F, false);
        rcube("chestplate", 0.5F, -3F, -3F, -0.8177F, 0.6867F, -0.5621F, 66, 61, -1F, -2F, -1F, 2F, 2F, 2F, false);
        rcube("chestplate", 0.5F, -3F, -1F, -0.8177F, 0.6867F, -0.5621F, 66, 61, -1F, -2F, -1F, 2F, 2F, 2F, false);
        rcube("chestplate", 0.5F, -3F, 1F, -0.8177F, 0.6867F, -0.5621F, 66, 61, -1F, -2F, -1F, 2F, 2F, 2F, false);
        rcube("chestplate", 0.5F, -3F, 3F, -0.8177F, 0.6867F, -0.5621F, 66, 61, -1F, -2F, -1F, 2F, 2F, 2F, false);
        rcube("chestplate", 0.5F, -3F, 5F, -0.8177F, 0.6867F, -0.5621F, 66, 61, -1F, -2F, -1F, 2F, 2F, 2F, false);
        rcube("chestplate", 0.5F, -3F, 6F, -0.8177F, 0.6867F, -0.5621F, 66, 61, -1F, -2F, -1F, 2F, 2F, 2F, false);
        rcube("chestplate", 0.5F, -3F, 8F, -0.8177F, 0.6867F, -0.5621F, 44, 19, -1F, -2F, -1F, 2F, 1F, 2F, false);
        rcube("chestplate", 0.5F, -3F, 7F, -0.8177F, 0.6867F, -0.5621F, 44, 19, -1F, -2F, -1F, 2F, 1F, 2F, false);
        rcube("chestplate", 0.5F, -1F, -13F, -0.8177F, 0.6867F, -0.5621F, 66, 61, -1F, -2F, -1F, 2F, 2F, 2F, false);
        rcube("chestplate", 0.5F, -1F, -14F, -0.8177F, 0.6867F, -0.5621F, 66, 61, -1F, -2F, -1F, 2F, 2F, 2F, false);
        rcube("chestplate", 0.5F, 0F, -14F, -0.8177F, 0.6867F, -0.5621F, 66, 61, -1F, -2F, -1F, 2F, 2F, 2F, false);
        group("back_right_leg", "all", 6F, -11F, 6F, 0F, 0F, 0F);
        rcube("back_right_leg", 0F, -6F, 0F, -0.2618F, 0F, 0.0436F, 40, 22, -2F, -2F, -1F, 5F, 9F, 6F, false);
        rcube("back_right_leg", 1F, 6F, 5F, 0.9599F, 0F, 0F, 54, 50, -2F, -9F, -1F, 3F, 12F, 3F, false);
        rcube("back_right_leg", 1F, 11F, 6F, -0.6109F, 0F, 0F, 20, 52, -2F, -5F, -1F, 3F, 5F, 2F, false);
        cube("back_right_leg", 66, 8, -1F, 10F, 4F, 3F, 1F, 3F, false);
        group("back_left_leg", "all", -6F, -11F, 6F, 0F, 0F, 0F);
        rcube("back_left_leg", 2F, 1F, -2F, -0.2618F, 0F, -0.0436F, 44, 0, -4F, -9F, -1F, 5F, 9F, 6F, false);
        rcube("back_left_leg", 1F, 8F, 7.7F, 0.9599F, 0F, 0F, 20, 61, -2F, -12F, -1F, 3F, 12F, 3F, false);
        rcube("back_left_leg", 1F, 11F, 6F, -0.6109F, 0F, 0F, 48, 65, -2F, -5F, -1F, 3F, 5F, 2F, false);
        cube("back_left_leg", 66, 47, -1F, 10F, 4F, 3F, 1F, 3F, false);
        group("tail", "all", 0F, -18.5F, 9F, 0F, 0F, 0F);
        cube("tail", 30, 50, -1F, -1.5F, -1F, 3F, 2F, 9F, false);
        rcube("tail", -0.5F, 1F, 14F, 0F, 0F, -0.6109F, 0, 52, 1F, -1F, -8F, 1F, 1F, 9F, false);
        rcube("tail", -0.5F, 0.5F, 12F, 0F, 0F, -0.6109F, 0, 52, 1F, -1F, -8F, 1F, 1F, 9F, false);
        rcube("tail", -1F, 1F, 12F, 0F, 0F, -0.6109F, 0, 52, 1F, -1F, -8F, 1F, 1F, 9F, false);
        rcube("tail", 0F, 1F, 12F, 0F, 0F, -0.6109F, 0, 52, 1F, -1F, -8F, 1F, 1F, 9F, false);
        rcube("tail", 0.5F, 0.5F, 1F, -0.8177F, 0.6867F, -0.5621F, 44, 19, -1F, -2F, -1F, 2F, 1F, 2F, false);
        rcube("tail", 0.5F, 0.5F, 2F, -0.8177F, 0.6867F, -0.5621F, 44, 19, -1F, -2F, -1F, 2F, 1F, 2F, false);
        rcube("tail", 0.5F, 0.5F, 3F, -0.8177F, 0.6867F, -0.5621F, 44, 19, -1F, -2F, -1F, 2F, 1F, 2F, false);
        rcube("tail", 0.5F, 0.5F, 4F, -0.8177F, 0.6867F, -0.5621F, 44, 19, -1F, -2F, -1F, 2F, 1F, 2F, false);
        rcube("tail", 0.5F, 0.5F, 5F, -0.8177F, 0.6867F, -0.5621F, 44, 19, -1F, -2F, -1F, 2F, 1F, 2F, false);
        rcube("tail", 0.5F, 0.5F, 15F, -0.7304F, 0.6867F, -0.5621F, 52, 19, 0F, -2F, -1F, 1F, 2F, 1F, false);
        rcube("tail", 0.5F, 0.5F, 6F, -0.8177F, 0.6867F, -0.5621F, 44, 19, -1F, -2F, -1F, 2F, 1F, 2F, false);
    }

    // ------------------------------------------------------------------
    // Animacao (tabelas de keyframes vindas do Blockbench)
    // ------------------------------------------------------------------

    private static final class Track {
        final String part;
        final int channel; // 0 = rotacao (graus), 1 = posicao (pixels)
        final float[] times;
        final float[] values; // 3 floats por keyframe
        final boolean[] smooth;

        Track(String part, int channel, float[] times, float[] values, boolean[] smooth) {
            this.part = part;
            this.channel = channel;
            this.times = times;
            this.values = values;
            this.smooth = smooth;
        }
    }

    private static final class Clip {
        final float length;
        final boolean loop;
        final Track[] tracks;

        Clip(float length, boolean loop, Track... tracks) {
            this.length = length;
            this.loop = loop;
            this.tracks = tracks;
        }
    }

    private static Track track(String part, int channel, float[] t, float[] v, boolean[] s) {
        return new Track(part, channel, t, v, s);
    }

    private static final Clip IDLE = new Clip(3F, true,
            track("chestplate", 0, new float[]{0F, 0.75F, 1.5F, 2.25F, 3F}, new float[]{0F, 0F, 0F, 1.8F, 0F, 0F, 0F, 0F, 0F, -1.4F, 0F, 0F, 0F, 0F, 0F}, new boolean[]{true, true, true, true, true}),
            track("head_assembly", 0, new float[]{0F, 0.75F, 1.5F, 2.25F, 3F}, new float[]{0F, 0F, 0F, 1.1F, 0F, 0F, 0F, 0F, 0F, -0.6F, 0F, 0F, 0F, 0F, 0F}, new boolean[]{true, true, true, true, true}),
            track("right_ear", 0, new float[]{0F, 0.75F, 1.5F, 2.25F, 3F}, new float[]{0F, 0F, 0F, 0F, 0F, 2.5F, 0F, 0F, 0F, 0F, 0F, -2F, 0F, 0F, 0F}, new boolean[]{true, true, true, true, true}),
            track("left_ear", 0, new float[]{0F, 0.75F, 1.5F, 2.25F, 3F}, new float[]{0F, 0F, 0F, 0F, 0F, -2.5F, 0F, 0F, 0F, 0F, 0F, 2F, 0F, 0F, 0F}, new boolean[]{true, true, true, true, true}),
            track("tail", 0, new float[]{0F, 0.75F, 1.5F, 2.25F, 3F}, new float[]{0F, 0F, 0F, 0F, -2.1F, 0F, 0F, 0F, 0F, 0F, 2.1F, 0F, 0F, 0F, 0F}, new boolean[]{true, true, true, true, true}));

    private static final Clip SNIFF = new Clip(1.6F, true,
            track("head_assembly", 0, new float[]{0F, 0.2F, 0.4F, 0.65F, 0.85F, 1.15F, 1.6F}, new float[]{0F, 0F, 0F, 3.5F, -1F, 0F, 1F, 1.5F, 0F, 5.5F, -1.5F, 0F, 0F, 0F, 0F, 2.2F, 1F, 0F, 0F, 0F, 0F}, new boolean[]{true, true, true, true, true, true, true}),
            track("right_ear", 0, new float[]{0F, 0.2F, 0.4F, 0.65F, 0.85F, 1.15F, 1.6F}, new float[]{0F, 0F, 0F, 0F, 0F, 6F, 0F, 0F, -3F, 0F, 0F, 8F, 0F, 0F, 0F, 0F, 0F, 4F, 0F, 0F, 0F}, new boolean[]{true, true, true, true, true, true, true}),
            track("left_ear", 0, new float[]{0F, 0.2F, 0.4F, 0.65F, 0.85F, 1.15F, 1.6F}, new float[]{0F, 0F, 0F, 0F, 0F, -6F, 0F, 0F, 3F, 0F, 0F, -8F, 0F, 0F, 0F, 0F, 0F, -4F, 0F, 0F, 0F}, new boolean[]{true, true, true, true, true, true, true}),
            track("tail", 0, new float[]{0F, 0.4F, 0.85F, 1.15F, 1.6F}, new float[]{0F, 0F, 0F, 0F, -1.4F, 0F, 0F, 0F, 0F, 0F, 1.4F, 0F, 0F, 0F, 0F}, new boolean[]{true, true, true, true, true}));

    private static final Clip RUN = new Clip(0.6F, true,
            track("all", 1, new float[]{0F, 0.15F, 0.3F, 0.45F, 0.6F}, new float[]{0F, 0F, 0F, 0F, -0.9F, 0F, 0F, 0F, 0F, 0F, -0.9F, 0F, 0F, 0F, 0F}, new boolean[]{true, true, true, true, true}),
            track("chestplate", 0, new float[]{0F, 0.15F, 0.3F, 0.45F, 0.6F}, new float[]{0F, 0F, 0F, -3.5F, 0F, 0F, 0F, 0F, 0F, 3.5F, 0F, 0F, 0F, 0F, 0F}, new boolean[]{true, true, true, true, true}),
            track("head_assembly", 0, new float[]{0F, 0.15F, 0.3F, 0.45F, 0.6F}, new float[]{0F, 0F, 0F, -2.5F, 0F, 1.5F, 1.5F, 0F, 0F, -2.5F, 0F, -1.5F, 0F, 0F, 0F}, new boolean[]{true, true, true, true, true}),
            track("front_right_leg", 0, new float[]{0F, 0.15F, 0.3F, 0.45F, 0.6F}, new float[]{-34F, 0F, 0F, 0F, 0F, 0F, 34F, 0F, 0F, 0F, 0F, 0F, -34F, 0F, 0F}, new boolean[]{true, true, true, true, true}),
            track("front_left_leg", 0, new float[]{0F, 0.15F, 0.3F, 0.45F, 0.6F}, new float[]{34F, 0F, 0F, 0F, 0F, 0F, -34F, 0F, 0F, 0F, 0F, 0F, 34F, 0F, 0F}, new boolean[]{true, true, true, true, true}),
            track("right_elbow_main_hinge", 0, new float[]{0F, 0.15F, 0.3F, 0.45F, 0.6F}, new float[]{12F, 0F, 0F, 34F, 0F, 0F, 4F, 0F, 0F, 34F, 0F, 0F, 12F, 0F, 0F}, new boolean[]{true, true, true, true, true}),
            track("right_elbow_overlay_hinge", 0, new float[]{0F, 0.15F, 0.3F, 0.45F, 0.6F}, new float[]{12F, 0F, 0F, 34F, 0F, 0F, 4F, 0F, 0F, 34F, 0F, 0F, 12F, 0F, 0F}, new boolean[]{true, true, true, true, true}),
            track("left_elbow_main_hinge", 0, new float[]{0F, 0.15F, 0.3F, 0.45F, 0.6F}, new float[]{4F, 0F, 0F, 34F, 0F, 0F, 12F, 0F, 0F, 34F, 0F, 0F, 4F, 0F, 0F}, new boolean[]{true, true, true, true, true}),
            track("left_elbow_overlay_hinge", 0, new float[]{0F, 0.15F, 0.3F, 0.45F, 0.6F}, new float[]{4F, 0F, 0F, 34F, 0F, 0F, 12F, 0F, 0F, 34F, 0F, 0F, 4F, 0F, 0F}, new boolean[]{true, true, true, true, true}),
            track("back_right_leg", 0, new float[]{0F, 0.15F, 0.3F, 0.45F, 0.6F}, new float[]{24F, 0F, 0F, 0F, 0F, 0F, -24F, 0F, 0F, 0F, 0F, 0F, 24F, 0F, 0F}, new boolean[]{true, true, true, true, true}),
            track("back_left_leg", 0, new float[]{0F, 0.15F, 0.3F, 0.45F, 0.6F}, new float[]{-24F, 0F, 0F, 0F, 0F, 0F, 24F, 0F, 0F, 0F, 0F, 0F, -24F, 0F, 0F}, new boolean[]{true, true, true, true, true}),
            track("right_ear", 0, new float[]{0F, 0.15F, 0.3F, 0.45F, 0.6F}, new float[]{0F, 0F, -10F, 0F, 0F, 78F, 0F, 0F, -10F, 0F, 0F, 78F, 0F, 0F, -10F}, new boolean[]{true, true, true, true, true}),
            track("left_ear", 0, new float[]{0F, 0.15F, 0.3F, 0.45F, 0.6F}, new float[]{0F, 0F, 10F, 0F, 0F, -78F, 0F, 0F, 10F, 0F, 0F, -78F, 0F, 0F, 10F}, new boolean[]{true, true, true, true, true}),
            track("tail", 0, new float[]{0F, 0.15F, 0.3F, 0.45F, 0.6F}, new float[]{0F, -12.6F, 0F, 0F, 2.1F, 0F, 0F, 12.6F, 0F, 0F, 2.1F, 0F, 0F, -12.6F, 0F}, new boolean[]{true, true, true, true, true}),
            track("right_ear_middle", 0, new float[]{0F, 0.15F, 0.3F, 0.45F, 0.6F}, new float[]{0F, 0F, -8F, 0F, 0F, 26F, 0F, 0F, -8F, 0F, 0F, 26F, 0F, 0F, -8F}, new boolean[]{true, true, true, true, true}),
            track("right_ear_tip", 0, new float[]{0F, 0.15F, 0.3F, 0.45F, 0.6F}, new float[]{0F, 0F, -6F, 0F, 0F, 26F, 0F, 0F, -6F, 0F, 0F, 26F, 0F, 0F, -6F}, new boolean[]{true, true, true, true, true}),
            track("left_ear_middle", 0, new float[]{0F, 0.15F, 0.3F, 0.45F, 0.6F}, new float[]{0F, 0F, 8F, 0F, 0F, -26F, 0F, 0F, 8F, 0F, 0F, -26F, 0F, 0F, 8F}, new boolean[]{true, true, true, true, true}),
            track("left_ear_tip", 0, new float[]{0F, 0.15F, 0.3F, 0.45F, 0.6F}, new float[]{0F, 0F, 6F, 0F, 0F, -26F, 0F, 0F, 6F, 0F, 0F, -26F, 0F, 0F, 6F}, new boolean[]{true, true, true, true, true}));

    private static final Clip ATTACK = new Clip(0.95F, false,
            track("all", 1, new float[]{0F, 0.15F, 0.4F, 0.55F, 0.75F, 0.95F}, new float[]{0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F, -2.5F, 0F, 0F, -1.4F, 0F, 0F, 0F, 0F, 0F, 0F}, new boolean[]{true, true, true, true, true, true}),
            track("chestplate", 0, new float[]{0F, 0.15F, 0.4F, 0.55F, 0.75F, 0.95F}, new float[]{0F, 0F, 0F, -6F, 0F, 0F, 8F, 0F, 0F, 3F, 0F, 0F, -2F, 0F, 0F, 0F, 0F, 0F}, new boolean[]{true, true, true, true, true, true}),
            track("head_assembly", 0, new float[]{0F, 0.15F, 0.4F, 0.55F, 0.75F, 0.95F}, new float[]{0F, 0F, 0F, -5F, 0F, 0F, 12F, 0F, 0F, 6F, 0F, 0F, -2F, 0F, 0F, 0F, 0F, 0F}, new boolean[]{true, true, true, true, true, true}),
            track("front_right_leg", 0, new float[]{0F, 0.15F, 0.4F, 0.55F, 0.75F, 0.95F}, new float[]{0F, 0F, 0F, -22F, 0F, 0F, -48F, 0F, 0F, 12F, 0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F}, new boolean[]{true, true, true, true, true, true}),
            track("front_left_leg", 0, new float[]{0F, 0.15F, 0.4F, 0.55F, 0.75F, 0.95F}, new float[]{0F, 0F, 0F, -14F, 0F, 0F, 34F, 0F, 0F, 9F, 0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F}, new boolean[]{true, true, true, true, true, true}),
            track("right_elbow_main_hinge", 0, new float[]{0F, 0.15F, 0.4F, 0.55F, 0.75F, 0.95F}, new float[]{0F, 0F, 0F, 20F, 0F, 0F, 32F, 0F, 0F, 18F, 0F, 0F, 5F, 0F, 0F, 0F, 0F, 0F}, new boolean[]{true, true, true, true, true, true}),
            track("right_elbow_overlay_hinge", 0, new float[]{0F, 0.15F, 0.4F, 0.55F, 0.75F, 0.95F}, new float[]{0F, 0F, 0F, 20F, 0F, 0F, 32F, 0F, 0F, 18F, 0F, 0F, 5F, 0F, 0F, 0F, 0F, 0F}, new boolean[]{true, true, true, true, true, true}),
            track("left_elbow_main_hinge", 0, new float[]{0F, 0.15F, 0.4F, 0.55F, 0.75F, 0.95F}, new float[]{0F, 0F, 0F, 16F, 0F, 0F, 5F, 0F, 0F, 15F, 0F, 0F, 5F, 0F, 0F, 0F, 0F, 0F}, new boolean[]{true, true, true, true, true, true}),
            track("left_elbow_overlay_hinge", 0, new float[]{0F, 0.15F, 0.4F, 0.55F, 0.75F, 0.95F}, new float[]{0F, 0F, 0F, 16F, 0F, 0F, 5F, 0F, 0F, 15F, 0F, 0F, 5F, 0F, 0F, 0F, 0F, 0F}, new boolean[]{true, true, true, true, true, true}),
            track("back_right_leg", 0, new float[]{0F, 0.15F, 0.4F, 0.55F, 0.75F, 0.95F}, new float[]{0F, 0F, 0F, 10F, 0F, 0F, -8F, 0F, 0F, -12F, 0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F}, new boolean[]{true, true, true, true, true, true}),
            track("back_left_leg", 0, new float[]{0F, 0.15F, 0.4F, 0.55F, 0.75F, 0.95F}, new float[]{0F, 0F, 0F, 10F, 0F, 0F, -8F, 0F, 0F, -12F, 0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F}, new boolean[]{true, true, true, true, true, true}),
            track("right_ear", 0, new float[]{0F, 0.15F, 0.4F, 0.55F, 0.75F, 0.95F}, new float[]{0F, 0F, 0F, 0F, 0F, -15F, 0F, 0F, 24F, 0F, 0F, 12F, 0F, 0F, 3F, 0F, 0F, 0F}, new boolean[]{true, true, true, true, true, true}),
            track("left_ear", 0, new float[]{0F, 0.15F, 0.4F, 0.55F, 0.75F, 0.95F}, new float[]{0F, 0F, 0F, 0F, 0F, 15F, 0F, 0F, -24F, 0F, 0F, -12F, 0F, 0F, -3F, 0F, 0F, 0F}, new boolean[]{true, true, true, true, true, true}),
            track("tail", 0, new float[]{0F, 0.15F, 0.4F, 0.55F, 0.75F, 0.95F}, new float[]{0F, 0F, 0F, 8.4F, 0F, 4.2F, 14F, 0F, 8.4F, 7F, 0F, -5.6F, 0F, 0F, 1.4F, 0F, 0F, 0F}, new boolean[]{true, true, true, true, true, true}));

    private static final Clip HURT = new Clip(0.5F, false,
            track("all", 1, new float[]{0F, 0.1F, 0.2F, 0.35F, 0.5F}, new float[]{0F, 0F, 0F, 0F, 0F, 1.2F, 0F, 0F, 0.7F, 0F, 0F, 0F, 0F, 0F, 0F}, new boolean[]{true, true, true, true, true}),
            track("chestplate", 0, new float[]{0F, 0.1F, 0.2F, 0.35F, 0.5F}, new float[]{0F, 0F, 0F, -5F, 0F, -3F, 2F, 0F, 3F, 0F, 0F, 1F, 0F, 0F, 0F}, new boolean[]{true, true, true, true, true}),
            track("head_assembly", 0, new float[]{0F, 0.1F, 0.2F, 0.35F, 0.5F}, new float[]{0F, 0F, 0F, -5F, 0F, 10F, 3F, 0F, -6F, 1F, 0F, 0F, 0F, 0F, 0F}, new boolean[]{true, true, true, true, true}),
            track("front_right_leg", 0, new float[]{0F, 0.1F, 0.2F, 0.35F, 0.5F}, new float[]{0F, 0F, 0F, -25F, 0F, 0F, -10F, 0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F}, new boolean[]{true, true, true, true, true}),
            track("front_left_leg", 0, new float[]{0F, 0.1F, 0.2F, 0.35F, 0.5F}, new float[]{0F, 0F, 0F, -18F, 0F, 0F, -7F, 0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F}, new boolean[]{true, true, true, true, true}),
            track("right_elbow_main_hinge", 0, new float[]{0F, 0.1F, 0.2F, 0.35F, 0.5F}, new float[]{0F, 0F, 0F, 30F, 0F, 0F, 18F, 0F, 0F, 4F, 0F, 0F, 0F, 0F, 0F}, new boolean[]{true, true, true, true, true}),
            track("right_elbow_overlay_hinge", 0, new float[]{0F, 0.1F, 0.2F, 0.35F, 0.5F}, new float[]{0F, 0F, 0F, 30F, 0F, 0F, 18F, 0F, 0F, 4F, 0F, 0F, 0F, 0F, 0F}, new boolean[]{true, true, true, true, true}),
            track("left_elbow_main_hinge", 0, new float[]{0F, 0.1F, 0.2F, 0.35F, 0.5F}, new float[]{0F, 0F, 0F, 25F, 0F, 0F, 15F, 0F, 0F, 3F, 0F, 0F, 0F, 0F, 0F}, new boolean[]{true, true, true, true, true}),
            track("left_elbow_overlay_hinge", 0, new float[]{0F, 0.1F, 0.2F, 0.35F, 0.5F}, new float[]{0F, 0F, 0F, 25F, 0F, 0F, 15F, 0F, 0F, 3F, 0F, 0F, 0F, 0F, 0F}, new boolean[]{true, true, true, true, true}),
            track("right_ear", 0, new float[]{0F, 0.1F, 0.2F, 0.35F, 0.5F}, new float[]{0F, 0F, 0F, 0F, 0F, 18F, 0F, 0F, -12F, 0F, 0F, 4F, 0F, 0F, 0F}, new boolean[]{true, true, true, true, true}),
            track("left_ear", 0, new float[]{0F, 0.1F, 0.2F, 0.35F, 0.5F}, new float[]{0F, 0F, 0F, 0F, 0F, -18F, 0F, 0F, 12F, 0F, 0F, -4F, 0F, 0F, 0F}, new boolean[]{true, true, true, true, true}),
            track("tail", 0, new float[]{0F, 0.1F, 0.2F, 0.35F, 0.5F}, new float[]{0F, 0F, 0F, 0F, 0F, 10.5F, 0F, -7F, -3.5F, 0F, 0F, 2.8F, 0F, 0F, 0F}, new boolean[]{true, true, true, true, true}));

    private static final Clip DEATH = new Clip(1.6F, false,
            track("all", 0, new float[]{0F, 0.2F, 0.6F, 1F, 1.4F, 1.6F}, new float[]{0F, 0F, 0F, 0F, 0F, 12F, 0F, 0F, 42F, 0F, 0F, 62F, 0F, 0F, 62F, 0F, 0F, 62F}, new boolean[]{true, true, true, true, true, true}),
            track("all", 1, new float[]{0F, 0.2F, 0.6F, 1F, 1.4F, 1.6F}, new float[]{0F, 0F, 0F, 0F, 1F, 0F, 0F, 4F, 0F, 0F, 5F, 0F, 0F, 5F, 0F, 0F, 5F, 0F}, new boolean[]{true, true, true, true, true, true}),
            track("chestplate", 0, new float[]{0F, 0.2F, 0.6F, 1F, 1.4F, 1.6F}, new float[]{0F, 0F, 0F, 4F, 0F, 0F, 10F, 0F, 0F, 15F, 0F, 0F, 15F, 0F, 0F, 15F, 0F, 0F}, new boolean[]{true, true, true, true, true, true}),
            track("head_assembly", 0, new float[]{0F, 0.2F, 0.6F, 1F, 1.4F, 1.6F}, new float[]{0F, 0F, 0F, 8F, 0F, 0F, 20F, 0F, 0F, 25F, 0F, 0F, 25F, 0F, 0F, 25F, 0F, 0F}, new boolean[]{true, true, true, true, true, true}),
            track("front_right_leg", 0, new float[]{0F, 0.2F, 0.6F, 1F, 1.4F, 1.6F}, new float[]{0F, 0F, 0F, -25F, 0F, 0F, -55F, 0F, 0F, -70F, 0F, 0F, -70F, 0F, 0F, -70F, 0F, 0F}, new boolean[]{true, true, true, true, true, true}),
            track("front_left_leg", 0, new float[]{0F, 0.2F, 0.6F, 1F, 1.4F, 1.6F}, new float[]{0F, 0F, 0F, -25F, 0F, 0F, -55F, 0F, 0F, -70F, 0F, 0F, -70F, 0F, 0F, -70F, 0F, 0F}, new boolean[]{true, true, true, true, true, true}),
            track("right_elbow_main_hinge", 0, new float[]{0F, 0.2F, 0.6F, 1F, 1.4F, 1.6F}, new float[]{0F, 0F, 0F, 20F, 0F, 0F, 45F, 0F, 0F, 60F, 0F, 0F, 60F, 0F, 0F, 60F, 0F, 0F}, new boolean[]{true, true, true, true, true, true}),
            track("right_elbow_overlay_hinge", 0, new float[]{0F, 0.2F, 0.6F, 1F, 1.4F, 1.6F}, new float[]{0F, 0F, 0F, 20F, 0F, 0F, 45F, 0F, 0F, 60F, 0F, 0F, 60F, 0F, 0F, 60F, 0F, 0F}, new boolean[]{true, true, true, true, true, true}),
            track("left_elbow_main_hinge", 0, new float[]{0F, 0.2F, 0.6F, 1F, 1.4F, 1.6F}, new float[]{0F, 0F, 0F, 20F, 0F, 0F, 45F, 0F, 0F, 60F, 0F, 0F, 60F, 0F, 0F, 60F, 0F, 0F}, new boolean[]{true, true, true, true, true, true}),
            track("left_elbow_overlay_hinge", 0, new float[]{0F, 0.2F, 0.6F, 1F, 1.4F, 1.6F}, new float[]{0F, 0F, 0F, 20F, 0F, 0F, 45F, 0F, 0F, 60F, 0F, 0F, 60F, 0F, 0F, 60F, 0F, 0F}, new boolean[]{true, true, true, true, true, true}),
            track("back_right_leg", 0, new float[]{0F, 0.2F, 0.6F, 1F, 1.4F, 1.6F}, new float[]{0F, 0F, 0F, 20F, 0F, 0F, 45F, 0F, 0F, 52F, 0F, 0F, 52F, 0F, 0F, 52F, 0F, 0F}, new boolean[]{true, true, true, true, true, true}),
            track("back_left_leg", 0, new float[]{0F, 0.2F, 0.6F, 1F, 1.4F, 1.6F}, new float[]{0F, 0F, 0F, 20F, 0F, 0F, 45F, 0F, 0F, 52F, 0F, 0F, 52F, 0F, 0F, 52F, 0F, 0F}, new boolean[]{true, true, true, true, true, true}),
            track("right_ear", 0, new float[]{0F, 0.2F, 0.6F, 1F, 1.4F, 1.6F}, new float[]{0F, 0F, 0F, 0F, 0F, 14F, 0F, 0F, 28F, 0F, 0F, 35F, 0F, 0F, 35F, 0F, 0F, 35F}, new boolean[]{true, true, true, true, true, true}),
            track("left_ear", 0, new float[]{0F, 0.2F, 0.6F, 1F, 1.4F, 1.6F}, new float[]{0F, 0F, 0F, 0F, 0F, -14F, 0F, 0F, -28F, 0F, 0F, -35F, 0F, 0F, -35F, 0F, 0F, -35F}, new boolean[]{true, true, true, true, true, true}),
            track("tail", 0, new float[]{0F, 0.2F, 0.6F, 1F, 1.4F, 1.6F}, new float[]{0F, 0F, 0F, -3.5F, 0F, 0F, -14F, 0F, 0F, -24.5F, 0F, 0F, -24.5F, 0F, 0F, -24.5F, 0F, 0F}, new boolean[]{true, true, true, true, true, true}));

    private static void sample(Track tr, float time, float[] out) {
        int n = tr.times.length;
        if (time <= tr.times[0]) {
            System.arraycopy(tr.values, 0, out, 0, 3);
            return;
        }
        if (time >= tr.times[n - 1]) {
            System.arraycopy(tr.values, (n - 1) * 3, out, 0, 3);
            return;
        }
        int i = 0;
        while (i < n - 2 && time > tr.times[i + 1]) {
            i++;
        }
        float t0 = tr.times[i];
        float t1 = tr.times[i + 1];
        float u = (time - t0) / Math.max(t1 - t0, 1.0E-6F);
        boolean cat = tr.smooth[i] || tr.smooth[i + 1];
        for (int k = 0; k < 3; k++) {
            float p1 = tr.values[i * 3 + k];
            float p2 = tr.values[(i + 1) * 3 + k];
            if (cat) {
                float p0 = i > 0 ? tr.values[(i - 1) * 3 + k] : p1;
                float p3 = i + 2 < n ? tr.values[(i + 2) * 3 + k] : p2;
                out[k] = 0.5F * ((2.0F * p1) + (-p0 + p2) * u
                        + (2.0F * p0 - 5.0F * p1 + 4.0F * p2 - p3) * u * u
                        + (-p0 + 3.0F * p1 - 3.0F * p2 + p3) * u * u * u);
            } else {
                out[k] = p1 + (p2 - p1) * u;
            }
        }
    }

    private final float[] tmp = new float[3];

    /** Soma a animacao (peso 0..1) sobre a pose atual. Convencao Blockbench->Java: rot (-x,-y,+z), pos (+x,-y,+z). */
    private void apply(Clip clip, float time, float weight) {
        if (weight <= 0.001F) {
            return;
        }
        float t = clip.loop ? (time % clip.length) : Math.min(time, clip.length);
        for (Track tr : clip.tracks) {
            ModelRenderer p = parts.get(tr.part);
            if (p == null) {
                continue;
            }
            sample(tr, t, tmp);
            if (tr.channel == 0) {
                float k = weight * 0.017453292F;
                p.xRot += -tmp[0] * k;
                p.yRot += -tmp[1] * k;
                p.zRot += tmp[2] * k;
            } else {
                p.x += tmp[0] * weight;
                p.y += -tmp[1] * weight;
                p.z += tmp[2] * weight;
            }
        }
    }

    private void resetPose() {
        for (Map.Entry<String, float[]> e : rest.entrySet()) {
            ModelRenderer p = parts.get(e.getKey());
            float[] r = e.getValue();
            p.setPos(r[0], r[1], r[2]);
            p.xRot = r[3];
            p.yRot = r[4];
            p.zRot = r[5];
        }
    }

    private static float smooth(float x) {
        x = MathHelper.clamp(x, 0.0F, 1.0F);
        return x * x * (3.0F - 2.0F * x);
    }

    /** Fase do ciclo de corrida: 1 ciclo (0.6s de animacao) a cada RUN_CYCLE unidades de limbSwing. */
    private static final float RUN_CYCLE = 8.0F;

    @Override
    public void setupAnim(BrasilianWerewolfEntity e, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        resetPose();
        float partial = ageInTicks - (float) Math.floor(ageInTicks);

        // ---- morte: segura no ultimo quadro ----
        if (e.deathTime > 0) {
            apply(DEATH, (e.deathTime + partial) / 20.0F, 1.0F);
            return;
        }

        // ---- base: parado (respirando / farejando) ou correndo ----
        float runW = MathHelper.clamp(limbSwingAmount * 2.4F, 0.0F, 1.0F);
        float cyc = (ageInTicks / 20.0F + e.getId() * 1.7F) % 9.0F;
        float sniffW = 0.0F;
        if (cyc < SNIFF.length) {
            sniffW = smooth(cyc / 0.2F) * smooth((SNIFF.length - cyc) / 0.2F);
        }
        int atk = e.getAttackTicks();
        float atkW = 0.0F;
        float atkT = 0.0F;
        if (atk > 0) {
            atkT = (ATTACK.length * 20.0F - atk + partial) / 20.0F;
            atkW = smooth(atkT / 0.1F) * smooth((ATTACK.length - atkT) / 0.15F);
        }
        float baseW = 1.0F - atkW;

        apply(IDLE, ageInTicks / 20.0F, baseW * (1.0F - runW) * (1.0F - sniffW));
        apply(SNIFF, cyc, baseW * (1.0F - runW) * sniffW);
        apply(RUN, (limbSwing / RUN_CYCLE) * RUN.length, baseW * runW);
        apply(ATTACK, atkT, atkW);

        // ---- dano (aditivo, mais fraco se estiver atacando) ----
        if (e.hurtTime > 0) {
            float ht = (10.0F - e.hurtTime + partial) / 20.0F;
            apply(HURT, ht, atkW > 0.5F ? 0.5F : 0.9F);
        }

        // ---- pisada: empina as patas dianteiras e bate no chao ----
        int wind = e.getStompWindupTicks();
        if (wind > 0) {
            float q = 1.0F - (wind - partial) / 16.0F;
            float raise = q < 0.85F ? smooth(q / 0.85F) : 1.0F - smooth((q - 0.85F) / 0.15F);
            addRot("chestplate", -0.45F * raise, 0.0F, 0.0F);
            addRot("head_assembly", -0.35F * raise, 0.0F, 0.0F);
            addRot("front_right_leg", -1.2F * raise, 0.0F, 0.0F);
            addRot("front_left_leg", -1.2F * raise, 0.0F, 0.0F);
            addRot("back_right_leg", 0.25F * raise, 0.0F, 0.0F);
            addRot("back_left_leg", 0.25F * raise, 0.0F, 0.0F);
        }

        // ---- rugido: focinho para cima, orelhas coladas na cabeca, tremor ----
        if (e.isRoaring()) {
            float p = e.getRoarProgress();
            float s = (float) Math.sin(p * Math.PI);
            addRot("head_assembly", -0.75F * s, 0.0F, 0.0F);
            addRot("chestplate", -0.2F * s, 0.0F, 0.0F);
            addRot("front_right_leg", -0.5F * s, 0.0F, 0.0F);
            addRot("front_left_leg", -0.5F * s, 0.0F, 0.0F);
            addRot("all", 0.0F, 0.0F, MathHelper.sin(ageInTicks * 2.6F) * 0.03F * s);
        }

        // ---- olhar do jogador (so quando nao esta animando um golpe forte) ----
        ModelRenderer head = parts.get("head_assembly");
        if (head != null) {
            head.yRot += netHeadYaw * 0.017453292F * 0.45F * baseW;
            head.xRot += headPitch * 0.017453292F * 0.35F * baseW;
        }
    }

    private void addRot(String part, float x, float y, float z) {
        ModelRenderer p = parts.get(part);
        if (p != null) {
            p.xRot += x;
            p.yRot += y;
            p.zRot += z;
        }
    }

    @Override
    public void renderToBuffer(MatrixStack matrixStack, IVertexBuilder buffer, int packedLight, int packedOverlay,
                               float red, float green, float blue, float alpha) {
        root.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
