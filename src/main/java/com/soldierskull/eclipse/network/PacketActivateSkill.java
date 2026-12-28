package com.soldierskull.eclipse.network;

import java.util.function.Supplier;

import com.soldierskull.eclipse.player.stats.PlayerStatsProvider;
import com.soldierskull.eclipse.skills.SkillManager;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.text.StringTextComponent;
import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraftforge.fml.network.PacketDistributor;

/**
 * Cliente -> servidor: "quero ativar a skill com este id". Usado pelo
 * seletor de habilidades da HUD (client/gui/SkillSelectorHud.java) e é o ponto de entrada
 * genérico pra qualquer gatilho (tecla, item, GUI) - toda a validação real
 * (raça/facção, desbloqueada, cooldown, energia) acontece no servidor via
 * SkillManager.activate(), nunca confiando no que o cliente mandou além
 * do id.
 */
public class PacketActivateSkill {

    private final String skillId;

    public PacketActivateSkill(String skillId) {
        this.skillId = skillId;
    }

    public static void encode(PacketActivateSkill msg, PacketBuffer buffer) {
        buffer.writeUtf(msg.skillId);
    }

    public static PacketActivateSkill decode(PacketBuffer buffer) {
        return new PacketActivateSkill(buffer.readUtf());
    }

    private static String feedbackFor(SkillManager.Result result) {
        switch (result) {
            case EM_COOLDOWN:
                return "\u00a7cHabilidade em recarga.";
            case ENERGIA_INSUFICIENTE:
                return "\u00a7cEnergia insuficiente.";
            default:
                return null;
        }
    }

    public static void handle(PacketActivateSkill msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayerEntity player = ctx.get().getSender();
            if (player == null) {
                return;
            }
            player.getCapability(PlayerStatsProvider.PLAYER_STATS_CAP).ifPresent(stats -> {
                SkillManager.Result result = SkillManager.activate(player, stats, msg.skillId);
                String feedback = feedbackFor(result);
                if (feedback != null) {
                    // antes o resultado era descartado: apertar a tecla em cooldown, sem energia ou com a
                    // habilidade bloqueada nao dizia nada. As pre-condicoes proprias de cada habilidade
                    // (sem alvo, sem corrupcao...) ja avisam sozinhas.
                    player.displayClientMessage(new StringTextComponent(feedback), true);
                }
                PacketHandler.INSTANCE.send(PacketDistributor.PLAYER.with(() -> player), new PacketSyncStats(stats));
            });
        });
        ctx.get().setPacketHandled(true);
    }
}
