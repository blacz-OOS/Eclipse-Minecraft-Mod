package com.soldierskull.eclipse.entity.npc.dialogue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.soldierskull.eclipse.entity.npc.cultist.CultistDialogue;
import com.soldierskull.eclipse.entity.npc.cultist.CultistNPCEntity;
import com.soldierskull.eclipse.entity.npc.hunter.HunterDialogue;
import com.soldierskull.eclipse.entity.npc.hunter.HunterNPCEntity;
import com.soldierskull.eclipse.entity.npc.vampire.VampireDukeDialogue;
import com.soldierskull.eclipse.entity.npc.vampire.VampireDukeNPCEntity;
import com.soldierskull.eclipse.entity.npc.werewolf.WerewolfDialogue;
import com.soldierskull.eclipse.entity.npc.werewolf.WerewolfNPCEntity;
import com.soldierskull.eclipse.network.PacketHandler;
import com.soldierskull.eclipse.network.PacketOpenNpcScreen;
import com.soldierskull.eclipse.player.faction.FactionProgression;
import com.soldierskull.eclipse.player.faction.FactionType;
import com.soldierskull.eclipse.player.race.RaceType;
import com.soldierskull.eclipse.player.stats.AffinityType;
import com.soldierskull.eclipse.player.stats.PlayerStats;
import com.soldierskull.eclipse.player.stats.PlayerStatsProvider;
import com.soldierskull.eclipse.player.stats.ReputationFaction;
import com.soldierskull.eclipse.quests.Quest;
import com.soldierskull.eclipse.quests.QuestManager;
import com.soldierskull.eclipse.quests.QuestObjective;
import com.soldierskull.eclipse.quests.QuestObjectiveType;
import com.soldierskull.eclipse.quests.QuestRegistry;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.fml.network.PacketDistributor;

/**
 * Lado do SERVIDOR das telas de conversa com NPCs (Duque Vampiro, Caçador, Cultista e, se um dia
 * voltar, o Lobisomem). Monta os dados da tela (assuntos, informações, missões), valida cada ação
 * pedida pelo cliente (NPC existe, está vivo e perto; missão pertence a este NPC) e reenvia a tela
 * atualizada. As regras de missão são as mesmas de antes: uma missão por NPC por vez, as de
 * progressão antes das repetíveis, entrega só com objetivos cumpridos.
 */
public final class NpcScreens {

    public static final int ACTION_TOPIC = 0;
    public static final int ACTION_ACCEPT = 1;
    public static final int ACTION_DELIVER = 2;

    /** Distância máxima (ao quadrado) entre jogador e NPC para a conversa continuar valendo. */
    public static final double MAX_DISTANCE_SQ = 64.0D;

    /** Respostas em captura por jogador enquanto uma ação da tela roda (ver {@link #say}). */
    private static final Map<UUID, List<ITextComponent>> CAPTURE = new HashMap<>();

    private NpcScreens() {
    }

    /**
     * Fala/mensagem do NPC para o jogador. Durante uma ação da tela, a mensagem é guardada e vai junto
     * com a atualização da tela (aparece na caixa de conversa); fora disso, vai para o chat.
     */
    public static void say(ServerPlayerEntity player, ITextComponent message) {
        List<ITextComponent> captured = CAPTURE.get(player.getUUID());
        if (captured != null) {
            captured.add(message);
        } else {
            player.displayClientMessage(message, false);
        }
    }

    /** Id do NPC de conversa (ex.: "hunter") ou null se a entidade não é um NPC de conversa. */
    public static String npcIdOf(Entity entity) {
        if (entity instanceof HunterNPCEntity) {
            return HunterDialogue.NPC_ID;
        }
        if (entity instanceof CultistNPCEntity) {
            return CultistDialogue.NPC_ID;
        }
        if (entity instanceof VampireDukeNPCEntity) {
            return VampireDukeDialogue.NPC_ID;
        }
        if (entity instanceof WerewolfNPCEntity) {
            return WerewolfDialogue.NPC_ID;
        }
        return null;
    }

    /** Abre a tela de conversa com {@code npc} para o jogador. */
    public static void open(ServerPlayerEntity player, Entity npc) {
        String npcId = npcIdOf(npc);
        if (npcId == null) {
            return;
        }
        player.getCapability(PlayerStatsProvider.PLAYER_STATS_CAP).ifPresent(stats ->
                send(player, build(player, stats, npcId, npc.getId()), false));
    }

    /** Ação pedida pela tela (assunto, aceitar ou entregar missão). */
    public static void handleAction(ServerPlayerEntity player, int entityId, int type, String arg) {
        Entity npc = player.level.getEntity(entityId);
        String npcId = npcIdOf(npc);
        if (npcId == null || !npc.isAlive() || player.distanceToSqr(npc) > MAX_DISTANCE_SQ || !canTalk(player, npcId)) {
            return;
        }
        player.getCapability(PlayerStatsProvider.PLAYER_STATS_CAP).ifPresent(stats -> {
            List<ITextComponent> replies = new ArrayList<>();
            CAPTURE.put(player.getUUID(), replies);
            try {
                if (type == ACTION_TOPIC) {
                    int index;
                    try {
                        index = Integer.parseInt(arg);
                    } catch (NumberFormatException e) {
                        return;
                    }
                    NPCDialogue.runTopic(player, stats, npcId, index);
                } else if (type == ACTION_ACCEPT) {
                    accept(player, stats, npcId, arg);
                } else if (type == ACTION_DELIVER) {
                    deliver(player, stats, npcId, arg);
                } else {
                    return;
                }
            } finally {
                CAPTURE.remove(player.getUUID());
            }
            NpcScreenData data = build(player, stats, npcId, entityId);
            data.replies.addAll(replies);
            send(player, data, true);
        });
    }

    private static boolean canTalk(ServerPlayerEntity player, String npcId) {
        if (VampireDukeDialogue.NPC_ID.equals(npcId)) {
            return VampireDukeDialogue.canTalk(player);
        }
        if (WerewolfDialogue.NPC_ID.equals(npcId)) {
            return WerewolfDialogue.canTalk(player);
        }
        return true;
    }

    private static void send(ServerPlayerEntity player, NpcScreenData data, boolean refresh) {
        PacketHandler.INSTANCE.send(PacketDistributor.PLAYER.with(() -> player), new PacketOpenNpcScreen(data, refresh));
    }

    // ---- missões --------------------------------------------------------------

    /** Missões que este NPC distribui (mesmos filtros do antigo menu de missões). */
    private static boolean inScope(String npcId, Quest quest) {
        if (HunterDialogue.NPC_ID.equals(npcId)) {
            return quest.getFactionRequirement() == FactionType.HUNTERS;
        }
        if (CultistDialogue.NPC_ID.equals(npcId)) {
            return quest.getFactionRequirement() == FactionType.CULTISTS;
        }
        if (VampireDukeDialogue.NPC_ID.equals(npcId)) {
            return quest.getRaceRequirement() == RaceType.VAMPIRE;
        }
        return false;
    }

    /** O Duque só passa tarefas a vampiros e a humanos (os de outra linhagem são recusados). */
    private static boolean raceBlocked(String npcId, PlayerStats stats) {
        return VampireDukeDialogue.NPC_ID.equals(npcId)
                && stats.getRace() != RaceType.VAMPIRE && stats.getRace() != RaceType.HUMAN;
    }

    private static void accept(ServerPlayerEntity player, PlayerStats stats, String npcId, String questId) {
        Quest quest = QuestRegistry.get(questId);
        if (quest == null || !inScope(npcId, quest) || raceBlocked(npcId, stats)) {
            return;
        }
        for (Quest other : QuestRegistry.getAll()) {
            if (inScope(npcId, other) && stats.hasActiveQuest(other.getId())) {
                say(player, new TranslationTextComponent("gui.eclipse.npc.finish_current"));
                return;
            }
        }
        if (QuestManager.accept(stats, questId) == QuestManager.AcceptResult.OK) {
            say(player, new TranslationTextComponent("message.eclipse.quest.accepted",
                    quest.getDisplayName(), quest.getDescription()));
        } else {
            say(player, new TranslationTextComponent("gui.eclipse.npc.cannot_accept"));
        }
    }

    private static void deliver(ServerPlayerEntity player, PlayerStats stats, String npcId, String questId) {
        Quest quest = QuestRegistry.get(questId);
        if (quest == null || !inScope(npcId, quest) || raceBlocked(npcId, stats)) {
            return;
        }
        if (QuestManager.complete(player, stats, questId) == QuestManager.CompleteResult.OK) {
            say(player, new TranslationTextComponent("message.eclipse.quest.delivered", quest.getDisplayName()));
        } else {
            say(player, new TranslationTextComponent("gui.eclipse.npc.not_ready"));
        }
    }

    /** Progresso atual de cada objetivo (itens contados ao vivo no inventário). */
    private static int[] progressOf(ServerPlayerEntity player, PlayerStats stats, Quest quest) {
        List<QuestObjective> objectives = quest.getObjectives();
        int[] progress = new int[objectives.size()];
        for (int i = 0; i < progress.length; i++) {
            QuestObjective objective = objectives.get(i);
            if (objective.getType() == QuestObjectiveType.COLLECT_ITEM) {
                progress[i] = QuestManager.countItemInInventory(player, objective.getTargetId());
            } else {
                progress[i] = stats.getQuestObjectiveProgress(quest.getId(), i);
            }
        }
        return progress;
    }

    // ---- montagem dos dados ---------------------------------------------------

    private static NpcScreenData build(ServerPlayerEntity player, PlayerStats stats, String npcId, int entityId) {
        NpcScreenData data = new NpcScreenData(npcId, entityId);
        for (DialogueOption option : NPCDialogue.topics(player, stats, npcId)) {
            data.topics.add(option.getLabelComponent());
        }
        fillInfo(stats, npcId, data);
        fillQuests(player, stats, npcId, data);
        return data;
    }

    private static void fillInfo(PlayerStats stats, String npcId, NpcScreenData data) {
        data.info.add(NpcScreenData.InfoRow.text("gui.eclipse.npc.info.race", stats.getRace().getDisplayName()));
        if (VampireDukeDialogue.NPC_ID.equals(npcId)) {
            data.info.add(NpcScreenData.InfoRow.bar("gui.eclipse.npc.info.affinity_vampiric", stats.getAffinity(AffinityType.VAMPIRIC), 100));
            data.info.add(NpcScreenData.InfoRow.bar("gui.eclipse.npc.info.affinity_lupine", stats.getAffinity(AffinityType.LUPINE), 100));
            data.info.add(NpcScreenData.InfoRow.bar("gui.eclipse.npc.info.reputation", stats.getReputation(ReputationFaction.VAMPIRES), 100));
        } else if (WerewolfDialogue.NPC_ID.equals(npcId)) {
            data.info.add(NpcScreenData.InfoRow.bar("gui.eclipse.npc.info.affinity_lupine", stats.getAffinity(AffinityType.LUPINE), 100));
            data.info.add(NpcScreenData.InfoRow.bar("gui.eclipse.npc.info.affinity_vampiric", stats.getAffinity(AffinityType.VAMPIRIC), 100));
            data.info.add(NpcScreenData.InfoRow.bar("gui.eclipse.npc.info.reputation", stats.getReputation(ReputationFaction.WEREWOLFS), 100));
        } else {
            boolean hunters = HunterDialogue.NPC_ID.equals(npcId);
            FactionType faction = hunters ? FactionType.HUNTERS : FactionType.CULTISTS;
            ReputationFaction reputation = hunters ? ReputationFaction.HUNTERS : ReputationFaction.CULTISTS;
            data.info.add(NpcScreenData.InfoRow.bar("gui.eclipse.npc.info.reputation", stats.getReputation(reputation), 100));
            if (stats.getFaction() == faction) {
                ITextComponent rank = stats.getFactionRank();
                data.info.add(NpcScreenData.InfoRow.text("gui.eclipse.npc.info.rank",
                        rank == null ? StringTextComponent.EMPTY : rank));
                data.info.add(NpcScreenData.InfoRow.text("gui.eclipse.npc.info.level",
                        new StringTextComponent(String.valueOf(stats.getFactionLevel()))));
                if (stats.getFactionLevel() < FactionProgression.MAX_FACTION_LEVEL && stats.getFactionMaxXp() > 0) {
                    data.info.add(NpcScreenData.InfoRow.bar("gui.eclipse.npc.info.faction_xp", stats.getFactionXp(), stats.getFactionMaxXp()));
                }
            } else if (stats.getFaction() == FactionType.NONE) {
                data.info.add(NpcScreenData.InfoRow.text("gui.eclipse.npc.info.faction", FactionType.NONE.getDisplayName()));
            } else {
                data.info.add(NpcScreenData.InfoRow.text("gui.eclipse.npc.info.faction", stats.getFaction().getDisplayName()));
            }
        }
    }

    private static void fillQuests(ServerPlayerEntity player, PlayerStats stats, String npcId, NpcScreenData data) {
        if (raceBlocked(npcId, stats)) {
            data.questNoticeKey = "dialogue.eclipse.vampire_duke.quest_need_race";
            return;
        }
        List<NpcScreenData.QuestEntry> ready = new ArrayList<>();
        List<NpcScreenData.QuestEntry> active = new ArrayList<>();
        List<NpcScreenData.QuestEntry> available = new ArrayList<>();
        List<NpcScreenData.QuestEntry> repeatable = new ArrayList<>();
        List<NpcScreenData.QuestEntry> done = new ArrayList<>();
        int[] none = new int[0];

        for (Quest quest : QuestRegistry.getAll()) {
            if (!inScope(npcId, quest)) {
                continue;
            }
            String id = quest.getId();
            if (stats.hasActiveQuest(id)) {
                int state = QuestManager.canComplete(player, stats, id) ? NpcScreenData.Q_READY : NpcScreenData.Q_ACTIVE;
                (state == NpcScreenData.Q_READY ? ready : active).add(
                        new NpcScreenData.QuestEntry(id, state, progressOf(player, stats, quest)));
            } else if (stats.hasCompletedQuest(id) && !quest.isRepeatable()) {
                done.add(new NpcScreenData.QuestEntry(id, NpcScreenData.Q_DONE, none));
            } else if (quest.meetsRequirements(stats)) {
                (quest.isRepeatable() ? repeatable : available).add(
                        new NpcScreenData.QuestEntry(id, NpcScreenData.Q_AVAILABLE, none));
            }
        }

        data.quests.addAll(ready);
        data.quests.addAll(active);
        data.quests.addAll(available);
        data.quests.addAll(repeatable);
        boolean actionable = !data.quests.isEmpty();
        data.quests.addAll(done);

        if (!actionable) {
            if (VampireDukeDialogue.NPC_ID.equals(npcId) && stats.getRace() == RaceType.HUMAN) {
                data.questNoticeKey = "dialogue.eclipse.vampire_duke.quest_human_limit";
            } else if (WerewolfDialogue.NPC_ID.equals(npcId)) {
                data.questNoticeKey = "gui.eclipse.npc.werewolf.no_quests";
            } else {
                data.questNoticeKey = "dialogue.eclipse." + npcId + ".no_quest_response";
            }
        }
    }
}
