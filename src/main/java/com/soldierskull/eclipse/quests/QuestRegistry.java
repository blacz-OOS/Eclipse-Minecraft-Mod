package com.soldierskull.eclipse.quests;

import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.soldierskull.eclipse.faction.FactionType;
import com.soldierskull.eclipse.race.RaceType;
import com.soldierskull.eclipse.stats.AffinityType;
import com.soldierskull.eclipse.stats.ReputationFaction;

public final class QuestRegistry {

    private static final Map<String, Quest> QUESTS = new LinkedHashMap<>();

    static {
        // CORREÇÃO: raceRequirement alterado de RaceType.HUMAN para null.
        // Assim, qualquer jogador sem facção oposta pode aceitar a missão inicial dos Caçadores.
        register(new Quest(
                "cacadores_primeira_cacada",
                "quest.eclipse.cacadores_primeira_cacada.title",
                "quest.eclipse.cacadores_primeira_cacada.desc",
                null, FactionType.HUNTERS,
                objectives(new QuestObjective(QuestObjectiveType.KILL_MOB, "minecraft:zombie", 5, "quest.eclipse.cacadores_primeira_cacada.obj.0")),
                QuestReward.builder()
                        .generalXp(20)
                        .factionXp(10)
                        .reputation(ReputationFaction.HUNTERS, 5)
                        .joinFaction(FactionType.HUNTERS)
                        .build(),
                null,
                false,
                true
        ));

        register(new Quest(
                "cacadores_cacada_sobrenatural",
                "quest.eclipse.cacadores_cacada_sobrenatural.title",
                "quest.eclipse.cacadores_cacada_sobrenatural.desc",
                null, FactionType.HUNTERS,
                objectives(new QuestObjective(QuestObjectiveType.KILL_MOB, "eclipse:dry_body", 1, "quest.eclipse.cacadores_cacada_sobrenatural.obj.0")),
                QuestReward.builder()
                        .factionXp(15)
                        .reputation(ReputationFaction.HUNTERS, 10)
                        .item("eclipse:holy_water", 2)
                        .build(),
                prereqs("cacadores_primeira_cacada"),
                false
        ));

        register(new Quest(
                "cacadores_entrega_prata",
                "quest.eclipse.cacadores_entrega_prata.title",
                "quest.eclipse.cacadores_entrega_prata.desc",
                null, FactionType.HUNTERS,
                objectives(new QuestObjective(QuestObjectiveType.COLLECT_ITEM, "eclipse:pure_silver", 4, "quest.eclipse.cacadores_entrega_prata.obj.0")),
                QuestReward.builder()
                        .factionXp(15)
                        .factionSkillPoints(1)
                        .reputation(ReputationFaction.HUNTERS, 10)
                        .reputation(ReputationFaction.VAMPIRES, -5)
                        .reputation(ReputationFaction.WEREWOLFS, -5)
                        .build(),
                prereqs("cacadores_cacada_sobrenatural"),
                false
        ));

        // ====================================================================
        // ETAPA "TERMINAR A LINHA DOS HUNTERS" - 13 missões novas abaixo.
        // Ordem: 3 repetíveis de caça básica (vanilla/manada) -> 7 de caça
        // sobrenatural específica (dificuldade crescente) -> Wendigo (elite,
        // única) -> Mapinguari (mini-boss, única, fecha a linha oficial) ->
        // "Recompensa do Mapinguari" (repetível, SEM o Hunter Badge - ver
        // nota abaixo).
        // ====================================================================

        // --- Caça básica (repetíveis - itens comuns, sem limite de vezes) ---

        register(new Quest(
                "cacadores_extermino_basico",
                "quest.eclipse.cacadores_extermino_basico.title",
                "quest.eclipse.cacadores_extermino_basico.desc",
                null, FactionType.HUNTERS,
                objectives(new QuestObjective(QuestObjectiveType.KILL_MOB, "minecraft:skeleton", 13, "quest.eclipse.cacadores_extermino_basico.obj.0")),
                QuestReward.builder()
                        .factionXp(10)
                        .reputation(ReputationFaction.HUNTERS, 5)
                        .item("eclipse:holy_water", 1)
                        .build(),
                prereqs("cacadores_entrega_prata"),
                true
        ));

        register(new Quest(
                "cacadores_pragas_da_noite",
                "quest.eclipse.cacadores_pragas_da_noite.title",
                "quest.eclipse.cacadores_pragas_da_noite.desc",
                null, FactionType.HUNTERS,
                objectives(new QuestObjective(QuestObjectiveType.KILL_MOB, "minecraft:zombie", 15, "quest.eclipse.cacadores_pragas_da_noite.obj.0")),
                QuestReward.builder()
                        .factionXp(10)
                        .reputation(ReputationFaction.HUNTERS, 5)
                        .item("eclipse:raw_silver", 2)
                        .build(),
                prereqs("cacadores_entrega_prata"),
                true
        ));

        register(new Quest(
                "cacadores_matilha_de_chofre",
                "quest.eclipse.cacadores_matilha_de_chofre.title",
                "quest.eclipse.cacadores_matilha_de_chofre.desc",
                null, FactionType.HUNTERS,
                objectives(new QuestObjective(QuestObjectiveType.KILL_MOB, "eclipse:sulfur_hound", 6, "quest.eclipse.cacadores_matilha_de_chofre.obj.0")),
                QuestReward.builder()
                        .factionXp(15)
                        .reputation(ReputationFaction.HUNTERS, 8)
                        .item("eclipse:pure_silver", 1)
                        .build(),
                prereqs("cacadores_entrega_prata"),
                true
        ));

        // --- Caça sobrenatural específica (únicas, dificuldade crescente) ---

        register(new Quest(
                "cacadores_saci_travesso",
                "quest.eclipse.cacadores_saci_travesso.title",
                "quest.eclipse.cacadores_saci_travesso.desc",
                null, FactionType.HUNTERS,
                objectives(new QuestObjective(QuestObjectiveType.KILL_MOB, "eclipse:corrupted_saci", 3, "quest.eclipse.cacadores_saci_travesso.obj.0")),
                QuestReward.builder()
                        .factionXp(18)
                        .reputation(ReputationFaction.HUNTERS, 10)
                        .build(),
                prereqs("cacadores_extermino_basico", "cacadores_pragas_da_noite", "cacadores_matilha_de_chofre"),
                false
        ));

        register(new Quest(
                "cacadores_nevoa_da_meia_noite",
                "quest.eclipse.cacadores_nevoa_da_meia_noite.title",
                "quest.eclipse.cacadores_nevoa_da_meia_noite.desc",
                null, FactionType.HUNTERS,
                objectives(new QuestObjective(QuestObjectiveType.KILL_MOB, "eclipse:mist_ghoulin", 4, "quest.eclipse.cacadores_nevoa_da_meia_noite.obj.0")),
                QuestReward.builder()
                        .factionXp(18)
                        .reputation(ReputationFaction.HUNTERS, 10)
                        .item("eclipse:holy_water", 2)
                        .build(),
                prereqs("cacadores_saci_travesso"),
                false
        ));

        register(new Quest(
                "cacadores_espectros_da_mata",
                "quest.eclipse.cacadores_espectros_da_mata.title",
                "quest.eclipse.cacadores_espectros_da_mata.desc",
                null, FactionType.HUNTERS,
                objectives(new QuestObjective(QuestObjectiveType.KILL_MOB, "eclipse:forest_specter", 3, "quest.eclipse.cacadores_espectros_da_mata.obj.0")),
                QuestReward.builder()
                        .factionXp(22)
                        .reputation(ReputationFaction.HUNTERS, 12)
                        .item("eclipse:silver_sword", 1)
                        .build(),
                prereqs("cacadores_nevoa_da_meia_noite"),
                false
        ));

        register(new Quest(
                "cacadores_cinzas_que_ouvem",
                "quest.eclipse.cacadores_cinzas_que_ouvem.title",
                "quest.eclipse.cacadores_cinzas_que_ouvem.desc",
                null, FactionType.HUNTERS,
                objectives(new QuestObjective(QuestObjectiveType.KILL_MOB, "eclipse:ash_ghoul", 4, "quest.eclipse.cacadores_cinzas_que_ouvem.obj.0")),
                QuestReward.builder()
                        .factionXp(22)
                        .reputation(ReputationFaction.HUNTERS, 12)
                        .build(),
                prereqs("cacadores_espectros_da_mata"),
                false
        ));

        register(new Quest(
                "cacadores_vermes_de_sangue",
                "quest.eclipse.cacadores_vermes_de_sangue.title",
                "quest.eclipse.cacadores_vermes_de_sangue.desc",
                null, FactionType.HUNTERS,
                objectives(new QuestObjective(QuestObjectiveType.KILL_MOB, "eclipse:blood_worm", 5, "quest.eclipse.cacadores_vermes_de_sangue.obj.0")),
                QuestReward.builder()
                        .factionXp(25)
                        .reputation(ReputationFaction.HUNTERS, 14)
                        .item("eclipse:pure_silver", 2)
                        .build(),
                prereqs("cacadores_cinzas_que_ouvem"),
                false
        ));

        register(new Quest(
                "cacadores_armamento_do_exterminador",
                "quest.eclipse.cacadores_armamento_do_exterminador.title",
                "quest.eclipse.cacadores_armamento_do_exterminador.desc",
                null, FactionType.HUNTERS,
                objectives(
                        new QuestObjective(QuestObjectiveType.KILL_MOB, "eclipse:void_observer", 3, "quest.eclipse.cacadores_armamento_do_exterminador.obj.0"),
                        new QuestObjective(QuestObjectiveType.KILL_MOB, "eclipse:aether_parasite", 9, "quest.eclipse.cacadores_armamento_do_exterminador.obj.1")
                ),
                QuestReward.builder()
                        .factionXp(28)
                        .factionSkillPoints(1)
                        .reputation(ReputationFaction.HUNTERS, 15)
                        .item("eclipse:hunter_trap", 2)
                        .build(),
                prereqs("cacadores_vermes_de_sangue"),
                false
        ));

        register(new Quest(
                "cacadores_maos_do_abismo",
                "quest.eclipse.cacadores_maos_do_abismo.title",
                "quest.eclipse.cacadores_maos_do_abismo.desc",
                null, FactionType.HUNTERS,
                objectives(new QuestObjective(QuestObjectiveType.KILL_MOB, "eclipse:abyssal_hand", 4, "quest.eclipse.cacadores_maos_do_abismo.obj.0")),
                QuestReward.builder()
                        .factionXp(30)
                        .reputation(ReputationFaction.HUNTERS, 16)
                        .build(),
                prereqs("cacadores_armamento_do_exterminador"),
                false
        ));

        // --- Fechamento da linha: elite -> mini-boss -> bounty repetível ---

        register(new Quest(
                "cacadores_lobo_voraz",
                "quest.eclipse.cacadores_lobo_voraz.title",
                "quest.eclipse.cacadores_lobo_voraz.desc",
                null, FactionType.HUNTERS,
                objectives(new QuestObjective(QuestObjectiveType.KILL_MOB, "eclipse:wendigo", 1, "quest.eclipse.cacadores_lobo_voraz.obj.0")),
                QuestReward.builder()
                        .factionXp(40)
                        .reputation(ReputationFaction.HUNTERS, 20)
                        .item("eclipse:hunter_special_bow", 1)
                        .build(),
                prereqs("cacadores_maos_do_abismo"),
                false
        ));

        // Fecha a linha oficial dos Hunters. Única - o Hunter Badge não pode
        // ser duplicado, então essa quest nunca repete (ver "recompensa do
        // mapinguari" logo abaixo pra caçadas repetidas ao mesmo mob).
        register(new Quest(
                "cacadores_abate_do_mapinguari",
                "quest.eclipse.cacadores_abate_do_mapinguari.title",
                "quest.eclipse.cacadores_abate_do_mapinguari.desc",
                null, FactionType.HUNTERS,
                objectives(new QuestObjective(QuestObjectiveType.KILL_MOB, "eclipse:mapinguari", 1, "quest.eclipse.cacadores_abate_do_mapinguari.obj.0")),
                QuestReward.builder()
                        .factionXp(60)
                        .reputation(ReputationFaction.HUNTERS, 30)
                        .item("eclipse:hunter_badge", 1)
                        .build(),
                prereqs("cacadores_lobo_voraz"),
                false
        ));

        // NÃO pedida explicitamente - adicionada pra resolver a contradição
        // entre "a última missão deve ser repetível" e "Hunter Badge não
        // pode se repetir": essa é a versão repetível da caçada ao
        // Mapinguari, só desbloqueada DEPOIS da missão acima, sem o badge
        // na recompensa (só material/reputação/XP a cada repetição).
        register(new Quest(
                "cacadores_recompensa_do_mapinguari",
                "quest.eclipse.cacadores_recompensa_do_mapinguari.title",
                "quest.eclipse.cacadores_recompensa_do_mapinguari.desc",
                null, FactionType.HUNTERS,
                objectives(new QuestObjective(QuestObjectiveType.KILL_MOB, "eclipse:mapinguari", 1, "quest.eclipse.cacadores_recompensa_do_mapinguari.obj.0")),
                QuestReward.builder()
                        .factionXp(30)
                        .reputation(ReputationFaction.HUNTERS, 15)
                        .item("eclipse:mapinguari_tongue", 1)
                        .build(),
                prereqs("cacadores_abate_do_mapinguari"),
                true
        ));

        register(new Quest(
                "vampiro_sede_inicial",
                "quest.eclipse.vampiro_sede_inicial.title",
                "quest.eclipse.vampiro_sede_inicial.desc",
                RaceType.VAMPIRE, null,
                objectives(new QuestObjective(QuestObjectiveType.KILL_MOB, "minecraft:spider", 5, "quest.eclipse.vampiro_sede_inicial.obj.0")),
                QuestReward.builder()
                        .racialXp(15)
                        .affinity(AffinityType.VAMPIRIC, 5)
                        .build(),
                null,
                false
        ));

        register(new Quest(
                "lobisomem_primeira_presa",
                "quest.eclipse.lobisomem_primeira_presa.title",
                "quest.eclipse.lobisomem_primeira_presa.desc",
                RaceType.WEREWOLF, null,
                objectives(new QuestObjective(QuestObjectiveType.KILL_MOB, "minecraft:skeleton", 3, "quest.eclipse.lobisomem_primeira_presa.obj.0")),
                QuestReward.builder()
                        .racialXp(15)
                        .affinity(AffinityType.LUPINE, 5)
                        .build(),
                null,
                false
        ));

        // CORREÇÃO: Quantidade ajustada para 3x Osso Corrompido (eclipse:corrupted_bone)
        register(new Quest(
                "cultistas_primeiro_sacrificio",
                "quest.eclipse.cultistas_primeiro_sacrificio.title",
                "quest.eclipse.cultistas_primeiro_sacrificio.desc",
                null, FactionType.CULTISTS,
                objectives(new QuestObjective(QuestObjectiveType.COLLECT_ITEM, "eclipse:corrupted_bone", 3, "quest.eclipse.cultistas_primeiro_sacrificio.obj.0")),
                QuestReward.builder()
                        .factionXp(15)
                        .reputation(ReputationFaction.CULTISTS, 10)
                        .reputation(ReputationFaction.HUNTERS, -5)
                        .joinFaction(FactionType.CULTISTS)
                        .build(),
                null,
                false,
                true
        ));
    }

    private static List<QuestObjective> objectives(QuestObjective... objectives) {
        return Arrays.asList(objectives);
    }

    private static List<String> prereqs(String... ids) {
        return Arrays.asList(ids);
    }

    private QuestRegistry() {
    }

    public static void register(Quest quest) {
        QUESTS.put(quest.getId(), quest);
    }

    public static Quest get(String id) {
        return QUESTS.get(id);
    }

    public static Collection<Quest> getAll() {
        return QUESTS.values();
    }
}