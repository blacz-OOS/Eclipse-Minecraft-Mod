package com.soldierskull.eclipse.quests;

import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.soldierskull.eclipse.player.faction.FactionType;
import com.soldierskull.eclipse.player.race.RaceType;
import com.soldierskull.eclipse.player.stats.AffinityType;
import com.soldierskull.eclipse.player.stats.ReputationFaction;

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
                objectives(new QuestObjective(QuestObjectiveType.COLLECT_ITEM, "eclipse:pure_silver_ingot", 4, "quest.eclipse.cacadores_entrega_prata.obj.0")),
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
                        .item("eclipse:pure_silver_ingot", 1)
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
                        .item("eclipse:pure_silver_ingot", 2)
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
                objectives(new QuestObjective(QuestObjectiveType.KILL_MOB, "minecraft:spider", 3, "quest.eclipse.vampiro_sede_inicial.obj.0")),
                QuestReward.builder()
                        .racialXp(15)
                        .affinity(AffinityType.VAMPIRIC, 7)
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
                        .affinity(AffinityType.LUPINE, 7)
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

        // ====================================================================
        // LINHAS RACIAIS - VAMPIROS e LOBISOMENS (exigem a RAÇA, nao facção).
        // As 3 primeiras de cada linha tambem sao abertas a HUMANOS com
        // Afinidade >= 15 (humanAccess, no fim do bloco) e dao +7 de Afinidade.
        // Ordem de registro importa: o Grimório aceita a PRIMEIRA missão
        // disponível, então todas as missões de progressão vêm antes das
        // repetíveis (que ficam no fim, depois da linha ser desbloqueada).
        // Vampiros: sede/alimentação -> clã -> Abismo -> tributo -> guerra.
        // Lobisomens: instinto/caça -> matilha -> força -> lua -> desafio do Alfa.
        // ====================================================================

        register(new Quest(
                "vampiro_primeiro_banquete",
                "quest.eclipse.vampiro_primeiro_banquete.title",
                "quest.eclipse.vampiro_primeiro_banquete.desc",
                RaceType.VAMPIRE, null,
                objectives(new QuestObjective(QuestObjectiveType.KILL_MOB, "minecraft:cow", 4, "quest.eclipse.vampiro_primeiro_banquete.obj.0"),
                        new QuestObjective(QuestObjectiveType.KILL_MOB, "minecraft:pig", 4, "quest.eclipse.vampiro_primeiro_banquete.obj.1"),
                        new QuestObjective(QuestObjectiveType.COMPLETE_RITUAL, "eclipse:vampire_blood_offering", 1, "quest.eclipse.vampiro_primeiro_banquete.obj.2")),
                QuestReward.builder()
                        .racialXp(20)
                        .item("eclipse:vampire_blood_bottle", 1)
                        .affinity(AffinityType.VAMPIRIC, 7)
                        .build(),
                prereqs("vampiro_sede_inicial"),
                false
        ));

        register(new Quest(
                "vampiro_asas_da_noite",
                "quest.eclipse.vampiro_asas_da_noite.title",
                "quest.eclipse.vampiro_asas_da_noite.desc",
                RaceType.VAMPIRE, null,
                objectives(new QuestObjective(QuestObjectiveType.COLLECT_ITEM, "eclipse:bat_wing", 4, "quest.eclipse.vampiro_asas_da_noite.obj.0")),
                QuestReward.builder()
                        .racialXp(25)
                        .affinity(AffinityType.VAMPIRIC, 7)
                        .reputation(ReputationFaction.VAMPIRES, 3)
                        .build(),
                prereqs("vampiro_primeiro_banquete"),
                false
        ));

        register(new Quest(
                "vampiro_rastro_de_sangue",
                "quest.eclipse.vampiro_rastro_de_sangue.title",
                "quest.eclipse.vampiro_rastro_de_sangue.desc",
                RaceType.VAMPIRE, null,
                objectives(new QuestObjective(QuestObjectiveType.KILL_MOB, "minecraft:zombie", 10, "quest.eclipse.vampiro_rastro_de_sangue.obj.0"),
                        new QuestObjective(QuestObjectiveType.KILL_MOB, "minecraft:skeleton", 6, "quest.eclipse.vampiro_rastro_de_sangue.obj.1")),
                QuestReward.builder()
                        .affinity(AffinityType.VAMPIRIC, 3)
                        .racialXp(35)
                        .reputation(ReputationFaction.VAMPIRES, 3)
                        .build(),
                prereqs("vampiro_asas_da_noite"),
                false
        ));

        register(new Quest(
                "vampiro_glandulas_do_abismo",
                "quest.eclipse.vampiro_glandulas_do_abismo.title",
                "quest.eclipse.vampiro_glandulas_do_abismo.desc",
                RaceType.VAMPIRE, null,
                objectives(new QuestObjective(QuestObjectiveType.KILL_MOB, "eclipse:blood_worm", 5, "quest.eclipse.vampiro_glandulas_do_abismo.obj.0"),
                        new QuestObjective(QuestObjectiveType.COLLECT_ITEM, "eclipse:sanguine_gland", 3, "quest.eclipse.vampiro_glandulas_do_abismo.obj.1")),
                QuestReward.builder()
                        .racialXp(45)
                        .item("eclipse:vampire_blood_bottle", 1)
                        .affinity(AffinityType.VAMPIRIC, 4)
                        .reputation(ReputationFaction.VAMPIRES, 4)
                        .build(),
                prereqs("vampiro_rastro_de_sangue"),
                false
        ));

        register(new Quest(
                "vampiro_dentes_do_cla",
                "quest.eclipse.vampiro_dentes_do_cla.title",
                "quest.eclipse.vampiro_dentes_do_cla.desc",
                RaceType.VAMPIRE, null,
                objectives(new QuestObjective(QuestObjectiveType.COLLECT_ITEM, "eclipse:vampire_fang", 2, "quest.eclipse.vampiro_dentes_do_cla.obj.0"),
                        new QuestObjective(QuestObjectiveType.COMPLETE_RITUAL, "eclipse:vampire_blood_communion", 1, "quest.eclipse.vampiro_dentes_do_cla.obj.1")),
                QuestReward.builder()
                        .racialXp(55)
                        .affinity(AffinityType.VAMPIRIC, 4)
                        .reputation(ReputationFaction.VAMPIRES, 4)
                        .build(),
                prereqs("vampiro_glandulas_do_abismo"),
                false
        ));

        register(new Quest(
                "vampiro_noite_sem_fim",
                "quest.eclipse.vampiro_noite_sem_fim.title",
                "quest.eclipse.vampiro_noite_sem_fim.desc",
                RaceType.VAMPIRE, null,
                objectives(new QuestObjective(QuestObjectiveType.KILL_MOB, "eclipse:ghost", 4, "quest.eclipse.vampiro_noite_sem_fim.obj.0"),
                        new QuestObjective(QuestObjectiveType.KILL_MOB, "eclipse:forest_specter", 3, "quest.eclipse.vampiro_noite_sem_fim.obj.1")),
                QuestReward.builder()
                        .racialXp(70)
                        .item("eclipse:specter_elixir", 1)
                        .affinity(AffinityType.VAMPIRIC, 4)
                        .build(),
                prereqs("vampiro_glandulas_do_abismo"),
                false
        ));

        register(new Quest(
                "vampiro_assalto_aos_cacadores",
                "quest.eclipse.vampiro_assalto_aos_cacadores.title",
                "quest.eclipse.vampiro_assalto_aos_cacadores.desc",
                RaceType.VAMPIRE, null,
                objectives(new QuestObjective(QuestObjectiveType.KILL_MOB, "eclipse:hunter_npc", 3, "quest.eclipse.vampiro_assalto_aos_cacadores.obj.0")),
                QuestReward.builder()
                        .affinity(AffinityType.VAMPIRIC, 3)
                        .racialXp(90)
                        .skillPoints(1)
                        .reputation(ReputationFaction.VAMPIRES, 8)
                        .reputation(ReputationFaction.HUNTERS, -15)
                        .build(),
                prereqs("vampiro_dentes_do_cla", "vampiro_noite_sem_fim"),
                false
        ));

        register(new Quest(
                "vampiro_coracao_pulsante",
                "quest.eclipse.vampiro_coracao_pulsante.title",
                "quest.eclipse.vampiro_coracao_pulsante.desc",
                RaceType.VAMPIRE, null,
                objectives(new QuestObjective(QuestObjectiveType.COLLECT_ITEM, "eclipse:vampire_heart", 2, "quest.eclipse.vampiro_coracao_pulsante.obj.0")),
                QuestReward.builder()
                        .racialXp(110)
                        .item("eclipse:vampire_blood_bottle", 2)
                        .affinity(AffinityType.VAMPIRIC, 5)
                        .reputation(ReputationFaction.VAMPIRES, 5)
                        .build(),
                prereqs("vampiro_assalto_aos_cacadores"),
                false
        ));

        register(new Quest(
                "vampiro_descida_ao_abismo",
                "quest.eclipse.vampiro_descida_ao_abismo.title",
                "quest.eclipse.vampiro_descida_ao_abismo.desc",
                RaceType.VAMPIRE, null,
                objectives(new QuestObjective(QuestObjectiveType.KILL_MOB, "eclipse:ash_ghoul", 5, "quest.eclipse.vampiro_descida_ao_abismo.obj.0"),
                        new QuestObjective(QuestObjectiveType.KILL_MOB, "eclipse:void_observer", 3, "quest.eclipse.vampiro_descida_ao_abismo.obj.1"),
                        new QuestObjective(QuestObjectiveType.KILL_MOB, "eclipse:ember_imp", 4, "quest.eclipse.vampiro_descida_ao_abismo.obj.2")),
                QuestReward.builder()
                        .affinity(AffinityType.VAMPIRIC, 2)
                        .racialXp(140)
                        .skillPoints(1)
                        .item("eclipse:abyss_shard", 2)
                        .reputation(ReputationFaction.VAMPIRES, 6)
                        .build(),
                prereqs("vampiro_assalto_aos_cacadores"),
                false
        ));

        register(new Quest(
                "vampiro_tributo_do_duque",
                "quest.eclipse.vampiro_tributo_do_duque.title",
                "quest.eclipse.vampiro_tributo_do_duque.desc",
                RaceType.VAMPIRE, null,
                objectives(new QuestObjective(QuestObjectiveType.COLLECT_ITEM, "eclipse:vampire_heart", 3, "quest.eclipse.vampiro_tributo_do_duque.obj.0"),
                        new QuestObjective(QuestObjectiveType.COLLECT_ITEM, "eclipse:vampire_blood_bottle", 3, "quest.eclipse.vampiro_tributo_do_duque.obj.1"),
                        new QuestObjective(QuestObjectiveType.COLLECT_ITEM, "eclipse:sanguine_gland", 4, "quest.eclipse.vampiro_tributo_do_duque.obj.2")),
                QuestReward.builder()
                        .racialXp(180)
                        .skillPoints(1)
                        .item("eclipse:blood_talisman", 1)
                        .affinity(AffinityType.VAMPIRIC, 5)
                        .reputation(ReputationFaction.VAMPIRES, 10)
                        .build(),
                prereqs("vampiro_coracao_pulsante", "vampiro_descida_ao_abismo"),
                false
        ));

        register(new Quest(
                "vampiro_guerra_de_sangue",
                "quest.eclipse.vampiro_guerra_de_sangue.title",
                "quest.eclipse.vampiro_guerra_de_sangue.desc",
                RaceType.VAMPIRE, null,
                objectives(new QuestObjective(QuestObjectiveType.KILL_MOB, "eclipse:brasilian_werewolf", 1, "quest.eclipse.vampiro_guerra_de_sangue.obj.0")),
                QuestReward.builder()
                        .racialXp(250)
                        .skillPoints(2)
                        .item("eclipse:tenebrium_ingot", 3)
                        .affinity(AffinityType.VAMPIRIC, 5)
                        .reputation(ReputationFaction.VAMPIRES, 15)
                        .reputation(ReputationFaction.WEREWOLFS, -15)
                        .build(),
                prereqs("vampiro_tributo_do_duque"),
                false
        ));

        register(new Quest(
                "lobisomem_instinto_selvagem",
                "quest.eclipse.lobisomem_instinto_selvagem.title",
                "quest.eclipse.lobisomem_instinto_selvagem.desc",
                RaceType.WEREWOLF, null,
                objectives(new QuestObjective(QuestObjectiveType.KILL_MOB, "minecraft:rabbit", 8, "quest.eclipse.lobisomem_instinto_selvagem.obj.0"),
                        new QuestObjective(QuestObjectiveType.KILL_MOB, "minecraft:fox", 3, "quest.eclipse.lobisomem_instinto_selvagem.obj.1"),
                        new QuestObjective(QuestObjectiveType.COMPLETE_RITUAL, "eclipse:werewolf_moon_offering", 1, "quest.eclipse.lobisomem_instinto_selvagem.obj.2")),
                QuestReward.builder()
                        .racialXp(20)
                        .item("minecraft:cooked_beef", 6)
                        .affinity(AffinityType.LUPINE, 7)
                        .build(),
                prereqs("lobisomem_primeira_presa"),
                false
        ));

        register(new Quest(
                "lobisomem_caca_sob_a_lua",
                "quest.eclipse.lobisomem_caca_sob_a_lua.title",
                "quest.eclipse.lobisomem_caca_sob_a_lua.desc",
                RaceType.WEREWOLF, null,
                objectives(new QuestObjective(QuestObjectiveType.KILL_MOB, "minecraft:zombie", 10, "quest.eclipse.lobisomem_caca_sob_a_lua.obj.0"),
                        new QuestObjective(QuestObjectiveType.KILL_MOB, "minecraft:spider", 6, "quest.eclipse.lobisomem_caca_sob_a_lua.obj.1")),
                QuestReward.builder()
                        .racialXp(25)
                        .affinity(AffinityType.LUPINE, 7)
                        .reputation(ReputationFaction.WEREWOLFS, 3)
                        .build(),
                prereqs("lobisomem_instinto_selvagem"),
                false
        ));

        register(new Quest(
                "lobisomem_matilha_de_enxofre",
                "quest.eclipse.lobisomem_matilha_de_enxofre.title",
                "quest.eclipse.lobisomem_matilha_de_enxofre.desc",
                RaceType.WEREWOLF, null,
                objectives(new QuestObjective(QuestObjectiveType.KILL_MOB, "eclipse:sulfur_hound", 6, "quest.eclipse.lobisomem_matilha_de_enxofre.obj.0")),
                QuestReward.builder()
                        .racialXp(35)
                        .item("eclipse:lunar_essence", 1)
                        .affinity(AffinityType.LUPINE, 3)
                        .build(),
                prereqs("lobisomem_caca_sob_a_lua"),
                false
        ));

        register(new Quest(
                "lobisomem_rastro_na_nevoa",
                "quest.eclipse.lobisomem_rastro_na_nevoa.title",
                "quest.eclipse.lobisomem_rastro_na_nevoa.desc",
                RaceType.WEREWOLF, null,
                objectives(new QuestObjective(QuestObjectiveType.KILL_MOB, "eclipse:mist_ghoulin", 4, "quest.eclipse.lobisomem_rastro_na_nevoa.obj.0"),
                        new QuestObjective(QuestObjectiveType.KILL_MOB, "eclipse:corrupted_saci", 3, "quest.eclipse.lobisomem_rastro_na_nevoa.obj.1")),
                QuestReward.builder()
                        .racialXp(45)
                        .affinity(AffinityType.LUPINE, 4)
                        .reputation(ReputationFaction.WEREWOLFS, 4)
                        .build(),
                prereqs("lobisomem_matilha_de_enxofre"),
                false
        ));

        register(new Quest(
                "lobisomem_forca_bruta",
                "quest.eclipse.lobisomem_forca_bruta.title",
                "quest.eclipse.lobisomem_forca_bruta.desc",
                RaceType.WEREWOLF, null,
                objectives(new QuestObjective(QuestObjectiveType.KILL_MOB, "eclipse:ash_ghoul", 6, "quest.eclipse.lobisomem_forca_bruta.obj.0"),
                        new QuestObjective(QuestObjectiveType.KILL_MOB, "eclipse:ember_imp", 4, "quest.eclipse.lobisomem_forca_bruta.obj.1")),
                QuestReward.builder()
                        .racialXp(55)
                        .affinity(AffinityType.LUPINE, 4)
                        .reputation(ReputationFaction.WEREWOLFS, 4)
                        .build(),
                prereqs("lobisomem_matilha_de_enxofre"),
                false
        ));

        register(new Quest(
                "lobisomem_territorio_marcado",
                "quest.eclipse.lobisomem_territorio_marcado.title",
                "quest.eclipse.lobisomem_territorio_marcado.desc",
                RaceType.WEREWOLF, null,
                objectives(new QuestObjective(QuestObjectiveType.KILL_MOB, "eclipse:vampire", 4, "quest.eclipse.lobisomem_territorio_marcado.obj.0")),
                QuestReward.builder()
                        .racialXp(70)
                        .skillPoints(1)
                        .reputation(ReputationFaction.WEREWOLFS, 8)
                        .reputation(ReputationFaction.VAMPIRES, -10)
                        .build(),
                prereqs("lobisomem_rastro_na_nevoa", "lobisomem_forca_bruta"),
                false
        ));

        register(new Quest(
                "lobisomem_luz_da_lua",
                "quest.eclipse.lobisomem_luz_da_lua.title",
                "quest.eclipse.lobisomem_luz_da_lua.desc",
                RaceType.WEREWOLF, null,
                objectives(new QuestObjective(QuestObjectiveType.COLLECT_ITEM, "eclipse:lunar_ingot", 2, "quest.eclipse.lobisomem_luz_da_lua.obj.0"),
                        new QuestObjective(QuestObjectiveType.COMPLETE_RITUAL, "eclipse:werewolf_pack_howl", 1, "quest.eclipse.lobisomem_luz_da_lua.obj.1")),
                QuestReward.builder()
                        .racialXp(90)
                        .item("eclipse:lunar_elixir", 1)
                        .affinity(AffinityType.LUPINE, 4)
                        .reputation(ReputationFaction.WEREWOLFS, 5)
                        .build(),
                prereqs("lobisomem_territorio_marcado"),
                false
        ));

        register(new Quest(
                "lobisomem_presas_da_matilha",
                "quest.eclipse.lobisomem_presas_da_matilha.title",
                "quest.eclipse.lobisomem_presas_da_matilha.desc",
                RaceType.WEREWOLF, null,
                objectives(new QuestObjective(QuestObjectiveType.COLLECT_ITEM, "eclipse:werewolf_fang", 3, "quest.eclipse.lobisomem_presas_da_matilha.obj.0"),
                        new QuestObjective(QuestObjectiveType.COLLECT_ITEM, "eclipse:werewolf_fur", 2, "quest.eclipse.lobisomem_presas_da_matilha.obj.1")),
                QuestReward.builder()
                        .racialXp(110)
                        .skillPoints(1)
                        .affinity(AffinityType.LUPINE, 5)
                        .reputation(ReputationFaction.WEREWOLFS, 6)
                        .build(),
                prereqs("lobisomem_territorio_marcado"),
                false
        ));

        register(new Quest(
                "lobisomem_lobo_voraz",
                "quest.eclipse.lobisomem_lobo_voraz.title",
                "quest.eclipse.lobisomem_lobo_voraz.desc",
                RaceType.WEREWOLF, null,
                objectives(new QuestObjective(QuestObjectiveType.KILL_MOB, "eclipse:wendigo", 1, "quest.eclipse.lobisomem_lobo_voraz.obj.0")),
                QuestReward.builder()
                        .racialXp(140)
                        .item("eclipse:lunar_ingot", 3)
                        .affinity(AffinityType.LUPINE, 5)
                        .reputation(ReputationFaction.WEREWOLFS, 10)
                        .build(),
                prereqs("lobisomem_luz_da_lua", "lobisomem_presas_da_matilha"),
                false
        ));

        register(new Quest(
                "lobisomem_descida_ao_abismo",
                "quest.eclipse.lobisomem_descida_ao_abismo.title",
                "quest.eclipse.lobisomem_descida_ao_abismo.desc",
                RaceType.WEREWOLF, null,
                objectives(new QuestObjective(QuestObjectiveType.KILL_MOB, "eclipse:abyssal_hand", 4, "quest.eclipse.lobisomem_descida_ao_abismo.obj.0"),
                        new QuestObjective(QuestObjectiveType.KILL_MOB, "eclipse:void_observer", 3, "quest.eclipse.lobisomem_descida_ao_abismo.obj.1"),
                        new QuestObjective(QuestObjectiveType.KILL_MOB, "eclipse:aether_parasite", 6, "quest.eclipse.lobisomem_descida_ao_abismo.obj.2")),
                QuestReward.builder()
                        .racialXp(180)
                        .skillPoints(1)
                        .item("eclipse:lunar_talisman", 1)
                        .affinity(AffinityType.LUPINE, 5)
                        .reputation(ReputationFaction.WEREWOLFS, 8)
                        .build(),
                prereqs("lobisomem_lobo_voraz"),
                false
        ));

        register(new Quest(
                "lobisomem_desafio_do_alfa",
                "quest.eclipse.lobisomem_desafio_do_alfa.title",
                "quest.eclipse.lobisomem_desafio_do_alfa.desc",
                RaceType.WEREWOLF, null,
                objectives(new QuestObjective(QuestObjectiveType.KILL_MOB, "eclipse:brasilian_werewolf", 1, "quest.eclipse.lobisomem_desafio_do_alfa.obj.0")),
                QuestReward.builder()
                        .racialXp(250)
                        .skillPoints(2)
                        .item("eclipse:tenebrium_ingot", 3)
                        .affinity(AffinityType.LUPINE, 5)
                        .reputation(ReputationFaction.WEREWOLFS, 15)
                        .reputation(ReputationFaction.VAMPIRES, -15)
                        .build(),
                prereqs("lobisomem_descida_ao_abismo"),
                false
        ));

        register(new Quest(
                "vampiro_rebanho_faminto",
                "quest.eclipse.vampiro_rebanho_faminto.title",
                "quest.eclipse.vampiro_rebanho_faminto.desc",
                RaceType.VAMPIRE, null,
                objectives(new QuestObjective(QuestObjectiveType.KILL_MOB, "minecraft:cow", 3, "quest.eclipse.vampiro_rebanho_faminto.obj.0"),
                        new QuestObjective(QuestObjectiveType.KILL_MOB, "minecraft:pig", 3, "quest.eclipse.vampiro_rebanho_faminto.obj.1"),
                        new QuestObjective(QuestObjectiveType.KILL_MOB, "minecraft:sheep", 3, "quest.eclipse.vampiro_rebanho_faminto.obj.2")),
                QuestReward.builder()
                        .racialXp(8)
                        .item("eclipse:vampire_blood_bottle", 1)
                        .build(),
                prereqs("vampiro_primeiro_banquete"),
                true
        ));

        register(new Quest(
                "vampiro_tributo_de_glandulas",
                "quest.eclipse.vampiro_tributo_de_glandulas.title",
                "quest.eclipse.vampiro_tributo_de_glandulas.desc",
                RaceType.VAMPIRE, null,
                objectives(new QuestObjective(QuestObjectiveType.COLLECT_ITEM, "eclipse:sanguine_gland", 4, "quest.eclipse.vampiro_tributo_de_glandulas.obj.0")),
                QuestReward.builder()
                        .racialXp(15)
                        .item("minecraft:gold_ingot", 3)
                        .reputation(ReputationFaction.VAMPIRES, 2)
                        .build(),
                prereqs("vampiro_glandulas_do_abismo"),
                true
        ));

        register(new Quest(
                "vampiro_disputa_de_linhagem",
                "quest.eclipse.vampiro_disputa_de_linhagem.title",
                "quest.eclipse.vampiro_disputa_de_linhagem.desc",
                RaceType.VAMPIRE, null,
                objectives(new QuestObjective(QuestObjectiveType.KILL_MOB, "eclipse:vampire", 4, "quest.eclipse.vampiro_disputa_de_linhagem.obj.0")),
                QuestReward.builder()
                        .racialXp(20)
                        .item("eclipse:vampire_blood_bottle", 1)
                        .reputation(ReputationFaction.VAMPIRES, 1)
                        .build(),
                prereqs("vampiro_dentes_do_cla"),
                true
        ));

        register(new Quest(
                "vampiro_ordem_do_duque",
                "quest.eclipse.vampiro_ordem_do_duque.title",
                "quest.eclipse.vampiro_ordem_do_duque.desc",
                RaceType.VAMPIRE, null,
                objectives(new QuestObjective(QuestObjectiveType.KILL_MOB, "eclipse:brasilian_werewolf", 1, "quest.eclipse.vampiro_ordem_do_duque.obj.0")),
                QuestReward.builder()
                        .racialXp(100)
                        .item("eclipse:vampire_heart", 1)
                        .item("eclipse:vampire_fang", 1)
                        .reputation(ReputationFaction.VAMPIRES, 5)
                        .build(),
                prereqs("vampiro_guerra_de_sangue"),
                true
        ));

        register(new Quest(
                "lobisomem_cacada_da_matilha",
                "quest.eclipse.lobisomem_cacada_da_matilha.title",
                "quest.eclipse.lobisomem_cacada_da_matilha.desc",
                RaceType.WEREWOLF, null,
                objectives(new QuestObjective(QuestObjectiveType.KILL_MOB, "minecraft:cow", 3, "quest.eclipse.lobisomem_cacada_da_matilha.obj.0"),
                        new QuestObjective(QuestObjectiveType.KILL_MOB, "minecraft:sheep", 3, "quest.eclipse.lobisomem_cacada_da_matilha.obj.1"),
                        new QuestObjective(QuestObjectiveType.KILL_MOB, "minecraft:pig", 3, "quest.eclipse.lobisomem_cacada_da_matilha.obj.2")),
                QuestReward.builder()
                        .racialXp(8)
                        .item("minecraft:cooked_beef", 6)
                        .build(),
                prereqs("lobisomem_instinto_selvagem"),
                true
        ));

        register(new Quest(
                "lobisomem_oferenda_lunar",
                "quest.eclipse.lobisomem_oferenda_lunar.title",
                "quest.eclipse.lobisomem_oferenda_lunar.desc",
                RaceType.WEREWOLF, null,
                objectives(new QuestObjective(QuestObjectiveType.COLLECT_ITEM, "eclipse:lunar_ingot", 2, "quest.eclipse.lobisomem_oferenda_lunar.obj.0")),
                QuestReward.builder()
                        .racialXp(15)
                        .item("eclipse:lunar_essence", 1)
                        .reputation(ReputationFaction.WEREWOLFS, 2)
                        .build(),
                prereqs("lobisomem_luz_da_lua"),
                true
        ));

        register(new Quest(
                "lobisomem_expulsar_invasores",
                "quest.eclipse.lobisomem_expulsar_invasores.title",
                "quest.eclipse.lobisomem_expulsar_invasores.desc",
                RaceType.WEREWOLF, null,
                objectives(new QuestObjective(QuestObjectiveType.KILL_MOB, "eclipse:vampire", 4, "quest.eclipse.lobisomem_expulsar_invasores.obj.0")),
                QuestReward.builder()
                        .racialXp(20)
                        .item("minecraft:iron_ingot", 3)
                        .reputation(ReputationFaction.WEREWOLFS, 1)
                        .reputation(ReputationFaction.VAMPIRES, -1)
                        .build(),
                prereqs("lobisomem_territorio_marcado"),
                true
        ));

        register(new Quest(
                "lobisomem_ordem_da_matilha",
                "quest.eclipse.lobisomem_ordem_da_matilha.title",
                "quest.eclipse.lobisomem_ordem_da_matilha.desc",
                RaceType.WEREWOLF, null,
                objectives(new QuestObjective(QuestObjectiveType.KILL_MOB, "eclipse:brasilian_werewolf", 1, "quest.eclipse.lobisomem_ordem_da_matilha.obj.0")),
                QuestReward.builder()
                        .racialXp(100)
                        .item("eclipse:werewolf_liver", 1)
                        .item("eclipse:werewolf_fur", 1)
                        .reputation(ReputationFaction.WEREWOLFS, 5)
                        .build(),
                prereqs("lobisomem_desafio_do_alfa"),
                true
        ));

        register(new Quest(
                "vampiro_oferenda_noturna",
                "quest.eclipse.vampiro_oferenda_noturna.title",
                "quest.eclipse.vampiro_oferenda_noturna.desc",
                RaceType.VAMPIRE, null,
                objectives(new QuestObjective(QuestObjectiveType.COMPLETE_RITUAL, "eclipse:vampire_blood_offering", 2, "quest.eclipse.vampiro_oferenda_noturna.obj.0")),
                QuestReward.builder()
                        .racialXp(12)
                        .item("eclipse:blood_chalk", 2)
                        .reputation(ReputationFaction.VAMPIRES, 1)
                        .build(),
                prereqs("vampiro_primeiro_banquete"),
                true
        ));

        register(new Quest(
                "lobisomem_uivo_a_lua",
                "quest.eclipse.lobisomem_uivo_a_lua.title",
                "quest.eclipse.lobisomem_uivo_a_lua.desc",
                RaceType.WEREWOLF, null,
                objectives(new QuestObjective(QuestObjectiveType.COMPLETE_RITUAL, "eclipse:werewolf_moon_offering", 2, "quest.eclipse.lobisomem_uivo_a_lua.obj.0")),
                QuestReward.builder()
                        .racialXp(12)
                        .item("eclipse:ritual_chalk", 2)
                        .reputation(ReputationFaction.WEREWOLFS, 1)
                        .build(),
                prereqs("lobisomem_instinto_selvagem"),
                true
        ));

        // Humanos (nao transformados) com Afinidade >= 15 podem fazer as 3 primeiras missoes de cada linha.
        for (String humanQuest : new String[] {"vampiro_sede_inicial", "vampiro_primeiro_banquete", "vampiro_asas_da_noite"}) {
            get(humanQuest).humanAccess(AffinityType.VAMPIRIC, 15);
        }
        for (String humanQuest : new String[] {"lobisomem_primeira_presa", "lobisomem_instinto_selvagem", "lobisomem_caca_sob_a_lua"}) {
            get(humanQuest).humanAccess(AffinityType.LUPINE, 15);
        }

        // ====================================================================
        // LINHA DOS CULTISTAS (facção CULTISTS). A 1a missão (cultistas_primeiro_sacrificio,
        // acima) é o ponto de entrada: qualquer um sem facção oposta aceita e ingressa.
        // O resto exige já ser Cultista. Segue a mesma lógica das linhas raciais:
        // progressão (com rituais do Altar do Abismo) primeiro, repetíveis no fim.
        // Iniciado -> Cultista -> Bispo -> Arcebispo -> Líder (Ritual do Eclipse).
        // ====================================================================

        register(new Quest(
                "cultistas_corpos_secos",
                "quest.eclipse.cultistas_corpos_secos.title",
                "quest.eclipse.cultistas_corpos_secos.desc",
                null, FactionType.CULTISTS,
                objectives(new QuestObjective(QuestObjectiveType.KILL_MOB, "eclipse:dry_body", 4, "quest.eclipse.cultistas_corpos_secos.obj.0"),
                        new QuestObjective(QuestObjectiveType.COLLECT_ITEM, "eclipse:corrupted_leather", 2, "quest.eclipse.cultistas_corpos_secos.obj.1")),
                QuestReward.builder()
                        .factionXp(20)
                        .item("eclipse:abyss_dust", 2)
                        .reputation(ReputationFaction.CULTISTS, 3)
                        .build(),
                prereqs("cultistas_primeiro_sacrificio"),
                false
        ));

        register(new Quest(
                "cultistas_pacto_dos_ossos",
                "quest.eclipse.cultistas_pacto_dos_ossos.title",
                "quest.eclipse.cultistas_pacto_dos_ossos.desc",
                null, FactionType.CULTISTS,
                objectives(new QuestObjective(QuestObjectiveType.COLLECT_ITEM, "eclipse:corrupted_bone", 3, "quest.eclipse.cultistas_pacto_dos_ossos.obj.0"),
                        new QuestObjective(QuestObjectiveType.COMPLETE_RITUAL, "eclipse:cultist_bone_offering", 1, "quest.eclipse.cultistas_pacto_dos_ossos.obj.1")),
                QuestReward.builder()
                        .factionXp(25)
                        .reputation(ReputationFaction.CULTISTS, 3)
                        .build(),
                prereqs("cultistas_corpos_secos"),
                false
        ));

        register(new Quest(
                "cultistas_ligadura_de_couro",
                "quest.eclipse.cultistas_ligadura_de_couro.title",
                "quest.eclipse.cultistas_ligadura_de_couro.desc",
                null, FactionType.CULTISTS,
                objectives(new QuestObjective(QuestObjectiveType.KILL_MOB, "eclipse:mist_ghoulin", 3, "quest.eclipse.cultistas_ligadura_de_couro.obj.0"),
                        new QuestObjective(QuestObjectiveType.COMPLETE_RITUAL, "eclipse:cultist_leather_binding", 1, "quest.eclipse.cultistas_ligadura_de_couro.obj.1")),
                QuestReward.builder()
                        .factionXp(30)
                        .item("eclipse:abyss_dust", 3)
                        .reputation(ReputationFaction.CULTISTS, 3)
                        .build(),
                prereqs("cultistas_pacto_dos_ossos"),
                false
        ));

        register(new Quest(
                "cultistas_sacrificio_de_lobos",
                "quest.eclipse.cultistas_sacrificio_de_lobos.title",
                "quest.eclipse.cultistas_sacrificio_de_lobos.desc",
                null, FactionType.CULTISTS,
                objectives(new QuestObjective(QuestObjectiveType.COMPLETE_RITUAL, "eclipse:cultist_wolf_sacrifice", 1, "quest.eclipse.cultistas_sacrificio_de_lobos.obj.0")),
                QuestReward.builder()
                        .factionXp(40)
                        .item("eclipse:abyss_dust", 4)
                        .reputation(ReputationFaction.CULTISTS, 4)
                        .build(),
                prereqs("cultistas_ligadura_de_couro"),
                false
        ));

        register(new Quest(
                "cultistas_renovacao_da_marca",
                "quest.eclipse.cultistas_renovacao_da_marca.title",
                "quest.eclipse.cultistas_renovacao_da_marca.desc",
                null, FactionType.CULTISTS,
                objectives(new QuestObjective(QuestObjectiveType.COMPLETE_RITUAL, "eclipse:cultist_mark_renewal", 1, "quest.eclipse.cultistas_renovacao_da_marca.obj.0")),
                QuestReward.builder()
                        .factionXp(45)
                        .item("eclipse:abyss_dust", 2)
                        .reputation(ReputationFaction.CULTISTS, 4)
                        .build(),
                prereqs("cultistas_sacrificio_de_lobos"),
                false
        ));

        register(new Quest(
                "cultistas_sombras_do_abismo",
                "quest.eclipse.cultistas_sombras_do_abismo.title",
                "quest.eclipse.cultistas_sombras_do_abismo.desc",
                null, FactionType.CULTISTS,
                objectives(new QuestObjective(QuestObjectiveType.KILL_MOB, "eclipse:ash_ghoul", 6, "quest.eclipse.cultistas_sombras_do_abismo.obj.0"),
                        new QuestObjective(QuestObjectiveType.KILL_MOB, "eclipse:ember_imp", 4, "quest.eclipse.cultistas_sombras_do_abismo.obj.1"),
                        new QuestObjective(QuestObjectiveType.KILL_MOB, "eclipse:void_observer", 3, "quest.eclipse.cultistas_sombras_do_abismo.obj.2")),
                QuestReward.builder()
                        .factionXp(55)
                        .item("eclipse:abyss_shard", 1)
                        .reputation(ReputationFaction.CULTISTS, 5)
                        .build(),
                prereqs("cultistas_ligadura_de_couro"),
                false
        ));

        register(new Quest(
                "cultistas_cacada_de_fragmentos",
                "quest.eclipse.cultistas_cacada_de_fragmentos.title",
                "quest.eclipse.cultistas_cacada_de_fragmentos.desc",
                null, FactionType.CULTISTS,
                objectives(new QuestObjective(QuestObjectiveType.KILL_MOB, "eclipse:corrupted_saci", 3, "quest.eclipse.cultistas_cacada_de_fragmentos.obj.0"),
                        new QuestObjective(QuestObjectiveType.COLLECT_ITEM, "eclipse:eclipse_fragment", 3, "quest.eclipse.cultistas_cacada_de_fragmentos.obj.1")),
                QuestReward.builder()
                        .factionXp(60)
                        .item("eclipse:abyss_shard", 2)
                        .reputation(ReputationFaction.CULTISTS, 5)
                        .build(),
                prereqs("cultistas_ligadura_de_couro"),
                false
        ));

        register(new Quest(
                "cultistas_cristal_do_eclipse",
                "quest.eclipse.cultistas_cristal_do_eclipse.title",
                "quest.eclipse.cultistas_cristal_do_eclipse.desc",
                null, FactionType.CULTISTS,
                objectives(new QuestObjective(QuestObjectiveType.COMPLETE_RITUAL, "eclipse:cultist_fragment_fusion", 1, "quest.eclipse.cultistas_cristal_do_eclipse.obj.0")),
                QuestReward.builder()
                        .factionXp(80)
                        .factionSkillPoints(1)
                        .item("eclipse:abyss_core", 1)
                        .reputation(ReputationFaction.CULTISTS, 6)
                        .build(),
                prereqs("cultistas_renovacao_da_marca", "cultistas_sombras_do_abismo", "cultistas_cacada_de_fragmentos"),
                false
        ));

        register(new Quest(
                "cultistas_purga_dos_cacadores",
                "quest.eclipse.cultistas_purga_dos_cacadores.title",
                "quest.eclipse.cultistas_purga_dos_cacadores.desc",
                null, FactionType.CULTISTS,
                objectives(new QuestObjective(QuestObjectiveType.KILL_MOB, "eclipse:hunter_npc", 3, "quest.eclipse.cultistas_purga_dos_cacadores.obj.0")),
                QuestReward.builder()
                        .factionXp(90)
                        .item("eclipse:abyss_shard", 2)
                        .reputation(ReputationFaction.CULTISTS, 8)
                        .reputation(ReputationFaction.HUNTERS, -15)
                        .build(),
                prereqs("cultistas_cristal_do_eclipse"),
                false
        ));

        register(new Quest(
                "cultistas_consagracao_do_idolo",
                "quest.eclipse.cultistas_consagracao_do_idolo.title",
                "quest.eclipse.cultistas_consagracao_do_idolo.desc",
                null, FactionType.CULTISTS,
                objectives(new QuestObjective(QuestObjectiveType.COMPLETE_RITUAL, "eclipse:cultist_idol_consecration", 1, "quest.eclipse.cultistas_consagracao_do_idolo.obj.0")),
                QuestReward.builder()
                        .factionXp(110)
                        .factionSkillPoints(1)
                        .item("eclipse:abyss_dust", 4)
                        .reputation(ReputationFaction.CULTISTS, 8)
                        .build(),
                prereqs("cultistas_cristal_do_eclipse"),
                false
        ));

        register(new Quest(
                "cultistas_destilacao_da_essencia",
                "quest.eclipse.cultistas_destilacao_da_essencia.title",
                "quest.eclipse.cultistas_destilacao_da_essencia.desc",
                null, FactionType.CULTISTS,
                objectives(new QuestObjective(QuestObjectiveType.COMPLETE_RITUAL, "eclipse:cultist_essence_distillation", 1, "quest.eclipse.cultistas_destilacao_da_essencia.obj.0")),
                QuestReward.builder()
                        .factionXp(130)
                        .item("eclipse:eclipse_essence", 1)
                        .reputation(ReputationFaction.CULTISTS, 8)
                        .build(),
                prereqs("cultistas_purga_dos_cacadores", "cultistas_consagracao_do_idolo"),
                false
        ));

        register(new Quest(
                "cultistas_pacto_de_sangue",
                "quest.eclipse.cultistas_pacto_de_sangue.title",
                "quest.eclipse.cultistas_pacto_de_sangue.desc",
                null, FactionType.CULTISTS,
                objectives(new QuestObjective(QuestObjectiveType.COMPLETE_RITUAL, "eclipse:cultist_blood_covenant", 1, "quest.eclipse.cultistas_pacto_de_sangue.obj.0")),
                QuestReward.builder()
                        .factionXp(100)
                        .item("eclipse:eclipse_fragment", 2)
                        .reputation(ReputationFaction.CULTISTS, 8)
                        .build(),
                prereqs("cultistas_consagracao_do_idolo"),
                false
        ));

        register(new Quest(
                "cultistas_ascensao_do_cristal",
                "quest.eclipse.cultistas_ascensao_do_cristal.title",
                "quest.eclipse.cultistas_ascensao_do_cristal.desc",
                null, FactionType.CULTISTS,
                objectives(new QuestObjective(QuestObjectiveType.COMPLETE_RITUAL, "eclipse:cultist_crystal_ascension", 1, "quest.eclipse.cultistas_ascensao_do_cristal.obj.0")),
                QuestReward.builder()
                        .factionXp(200)
                        .factionSkillPoints(1)
                        .item("eclipse:abyss_core", 2)
                        .reputation(ReputationFaction.CULTISTS, 10)
                        .build(),
                prereqs("cultistas_destilacao_da_essencia", "cultistas_pacto_de_sangue"),
                false
        ));

        register(new Quest(
                "cultistas_o_eclipse",
                "quest.eclipse.cultistas_o_eclipse.title",
                "quest.eclipse.cultistas_o_eclipse.desc",
                null, FactionType.CULTISTS,
                objectives(new QuestObjective(QuestObjectiveType.COMPLETE_RITUAL, "eclipse:eclipse_ritual", 1, "quest.eclipse.cultistas_o_eclipse.obj.0")),
                QuestReward.builder()
                        .factionXp(250)
                        .factionSkillPoints(2)
                        .item("eclipse:eclipse_essence", 2)
                        .reputation(ReputationFaction.CULTISTS, 15)
                        .build(),
                prereqs("cultistas_ascensao_do_cristal"),
                false
        ));

        register(new Quest(
                "cultistas_colheita_de_ossos",
                "quest.eclipse.cultistas_colheita_de_ossos.title",
                "quest.eclipse.cultistas_colheita_de_ossos.desc",
                null, FactionType.CULTISTS,
                objectives(new QuestObjective(QuestObjectiveType.COLLECT_ITEM, "eclipse:corrupted_bone", 6, "quest.eclipse.cultistas_colheita_de_ossos.obj.0")),
                QuestReward.builder()
                        .factionXp(8)
                        .item("eclipse:abyss_dust", 2)
                        .build(),
                prereqs("cultistas_corpos_secos"),
                true
        ));

        register(new Quest(
                "cultistas_iniciacao_continua",
                "quest.eclipse.cultistas_iniciacao_continua.title",
                "quest.eclipse.cultistas_iniciacao_continua.desc",
                null, FactionType.CULTISTS,
                objectives(new QuestObjective(QuestObjectiveType.COMPLETE_RITUAL, "eclipse:cultist_initiation", 1, "quest.eclipse.cultistas_iniciacao_continua.obj.0")),
                QuestReward.builder()
                        .factionXp(12)
                        .reputation(ReputationFaction.CULTISTS, 1)
                        .build(),
                prereqs("cultistas_pacto_dos_ossos"),
                true
        ));

        register(new Quest(
                "cultistas_cacada_aos_cacadores",
                "quest.eclipse.cultistas_cacada_aos_cacadores.title",
                "quest.eclipse.cultistas_cacada_aos_cacadores.desc",
                null, FactionType.CULTISTS,
                objectives(new QuestObjective(QuestObjectiveType.KILL_MOB, "eclipse:hunter_npc", 2, "quest.eclipse.cultistas_cacada_aos_cacadores.obj.0")),
                QuestReward.builder()
                        .factionXp(20)
                        .item("eclipse:abyss_dust", 3)
                        .reputation(ReputationFaction.HUNTERS, -5)
                        .build(),
                prereqs("cultistas_purga_dos_cacadores"),
                true
        ));

        register(new Quest(
                "cultistas_poder_do_eclipse",
                "quest.eclipse.cultistas_poder_do_eclipse.title",
                "quest.eclipse.cultistas_poder_do_eclipse.desc",
                null, FactionType.CULTISTS,
                objectives(new QuestObjective(QuestObjectiveType.COMPLETE_RITUAL, "eclipse:cultist_essence_distillation", 1, "quest.eclipse.cultistas_poder_do_eclipse.obj.0")),
                QuestReward.builder()
                        .factionXp(20)
                        .build(),
                prereqs("cultistas_destilacao_da_essencia"),
                true
        ));

        register(new Quest(
                "cultistas_rito_de_sangue",
                "quest.eclipse.cultistas_rito_de_sangue.title",
                "quest.eclipse.cultistas_rito_de_sangue.desc",
                null, FactionType.CULTISTS,
                objectives(new QuestObjective(QuestObjectiveType.COMPLETE_RITUAL, "eclipse:cultist_blood_covenant", 1, "quest.eclipse.cultistas_rito_de_sangue.obj.0")),
                QuestReward.builder()
                        .factionXp(15)
                        .reputation(ReputationFaction.CULTISTS, 2)
                        .build(),
                prereqs("cultistas_pacto_de_sangue"),
                true
        ));

        // =====================================================================
        // MARCOS DE AFINIDADE (25 / 60 / 75) - um trio por raça, espelhado (mesmos objetivos em
        // número, mesmas recompensas). A de 25 também abre para humanos com Afinidade 25+ e é uma
        // fonte limitada de afinidade (+4, única); as de 60 e 75 são só para quem já é da raça.
        // =====================================================================

        register(new Quest(
                "vampiro_investigacao_de_linhagem",
                "quest.eclipse.vampiro_investigacao_de_linhagem.title",
                "quest.eclipse.vampiro_investigacao_de_linhagem.desc",
                RaceType.VAMPIRE, null,
                objectives(new QuestObjective(QuestObjectiveType.KILL_MOB, "eclipse:vampire", 3, "quest.eclipse.vampiro_investigacao_de_linhagem.obj.0"),
                        new QuestObjective(QuestObjectiveType.COLLECT_ITEM, "eclipse:sanguine_gland", 2, "quest.eclipse.vampiro_investigacao_de_linhagem.obj.1")),
                QuestReward.builder()
                        .racialXp(60)
                        .affinity(AffinityType.VAMPIRIC, 4)
                        .reputation(ReputationFaction.VAMPIRES, 2)
                        .build(),
                prereqs(),
                false
        ).requireAffinity(AffinityType.VAMPIRIC, 25).humanAccess(AffinityType.VAMPIRIC, 25));

        register(new Quest(
                "lobisomem_cacada_sobrenatural",
                "quest.eclipse.lobisomem_cacada_sobrenatural.title",
                "quest.eclipse.lobisomem_cacada_sobrenatural.desc",
                RaceType.WEREWOLF, null,
                objectives(new QuestObjective(QuestObjectiveType.KILL_MOB, "eclipse:hispo_werewolf", 2, "quest.eclipse.lobisomem_cacada_sobrenatural.obj.0"),
                        new QuestObjective(QuestObjectiveType.COLLECT_ITEM, "eclipse:werewolf_fur", 2, "quest.eclipse.lobisomem_cacada_sobrenatural.obj.1")),
                QuestReward.builder()
                        .racialXp(60)
                        .affinity(AffinityType.LUPINE, 4)
                        .reputation(ReputationFaction.WEREWOLFS, 2)
                        .build(),
                prereqs(),
                false
        ).requireAffinity(AffinityType.LUPINE, 25).humanAccess(AffinityType.LUPINE, 25));

        register(new Quest(
                "vampiro_sangue_antigo",
                "quest.eclipse.vampiro_sangue_antigo.title",
                "quest.eclipse.vampiro_sangue_antigo.desc",
                RaceType.VAMPIRE, null,
                objectives(new QuestObjective(QuestObjectiveType.KILL_MOB, "eclipse:vampire", 8, "quest.eclipse.vampiro_sangue_antigo.obj.0"),
                        new QuestObjective(QuestObjectiveType.COMPLETE_RITUAL, "eclipse:vampire_blood_communion", 2, "quest.eclipse.vampiro_sangue_antigo.obj.1")),
                QuestReward.builder()
                        .racialXp(300)
                        .skillPoints(1)
                        .reputation(ReputationFaction.VAMPIRES, 6)
                        .build(),
                prereqs(),
                false
        ).requireAffinity(AffinityType.VAMPIRIC, 60));

        register(new Quest(
                "lobisomem_chamado_ancestral",
                "quest.eclipse.lobisomem_chamado_ancestral.title",
                "quest.eclipse.lobisomem_chamado_ancestral.desc",
                RaceType.WEREWOLF, null,
                objectives(new QuestObjective(QuestObjectiveType.KILL_MOB, "eclipse:hispo_werewolf", 4, "quest.eclipse.lobisomem_chamado_ancestral.obj.0"),
                        new QuestObjective(QuestObjectiveType.COMPLETE_RITUAL, "eclipse:werewolf_pack_howl", 2, "quest.eclipse.lobisomem_chamado_ancestral.obj.1")),
                QuestReward.builder()
                        .racialXp(300)
                        .skillPoints(1)
                        .reputation(ReputationFaction.WEREWOLFS, 6)
                        .build(),
                prereqs(),
                false
        ).requireAffinity(AffinityType.LUPINE, 60));

        register(new Quest(
                "vampiro_dominio_de_sangue",
                "quest.eclipse.vampiro_dominio_de_sangue.title",
                "quest.eclipse.vampiro_dominio_de_sangue.desc",
                RaceType.VAMPIRE, null,
                objectives(new QuestObjective(QuestObjectiveType.COMPLETE_RITUAL, "eclipse:vampire_ancestral_feast", 2, "quest.eclipse.vampiro_dominio_de_sangue.obj.0"),
                        new QuestObjective(QuestObjectiveType.KILL_MOB, "eclipse:vampire", 10, "quest.eclipse.vampiro_dominio_de_sangue.obj.1")),
                QuestReward.builder()
                        .racialXp(400)
                        .skillPoints(2)
                        .item("eclipse:tenebrium_ingot", 2)
                        .reputation(ReputationFaction.VAMPIRES, 8)
                        .build(),
                prereqs("vampiro_sangue_antigo"),
                false
        ).requireAffinity(AffinityType.VAMPIRIC, 75));

        register(new Quest(
                "lobisomem_dominio_da_matilha",
                "quest.eclipse.lobisomem_dominio_da_matilha.title",
                "quest.eclipse.lobisomem_dominio_da_matilha.desc",
                RaceType.WEREWOLF, null,
                objectives(new QuestObjective(QuestObjectiveType.COMPLETE_RITUAL, "eclipse:werewolf_full_moon_hunt", 2, "quest.eclipse.lobisomem_dominio_da_matilha.obj.0"),
                        new QuestObjective(QuestObjectiveType.KILL_MOB, "eclipse:hispo_werewolf", 6, "quest.eclipse.lobisomem_dominio_da_matilha.obj.1")),
                QuestReward.builder()
                        .racialXp(400)
                        .skillPoints(2)
                        .item("eclipse:tenebrium_ingot", 2)
                        .reputation(ReputationFaction.WEREWOLFS, 8)
                        .build(),
                prereqs("lobisomem_chamado_ancestral"),
                false
        ).requireAffinity(AffinityType.LUPINE, 75));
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