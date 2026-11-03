package com.soldierskull.eclipse.client;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import com.soldierskull.eclipse.network.PacketActivateSkill;
import com.soldierskull.eclipse.network.PacketHandler;
import com.soldierskull.eclipse.player.faction.FactionType;
import com.soldierskull.eclipse.player.race.RaceType;
import com.soldierskull.eclipse.skills.Skill;
import com.soldierskull.eclipse.skills.SkillTree;
import com.soldierskull.eclipse.skills.SkillType;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.text.StringTextComponent;
import net.minecraftforge.fml.loading.FMLPaths;

/**
 * As 5 teclas de habilidade (key.eclipse.skill_1..5).
 *
 * TECLA 1 = FIXA: sempre a habilidade-assinatura da raca (ou, se humano, da
 * faccao). Antes era a tecla "Ataque Basico" que so disparava Presas
 * Vampiricas; agora as Presas sao a assinatura do Vampiro e a tecla troca
 * sozinha quando o jogador vira outra raca. Nao pode ser reatribuida.
 *
 * TECLAS 2 A 5 = ATRIBUIVEIS: cada uma tem um padrao por raca/faccao (abaixo) e o
 * jogador troca na Arvore de Habilidades (passe o mouse numa habilidade ativa
 * desbloqueada e aperte 2-5; Delete/Backspace desfaz). A atribuicao fica salva
 * no cliente em config/eclipse_hotkeys.properties (como o resto das teclas) e
 * so vale enquanto a habilidade existir e estiver desbloqueada: ao mudar de
 * raca, as atribuicoes que deixam de valer voltam ao padrao sozinhas.
 *
 * Quem decide se a habilidade pode mesmo ser usada continua sendo o servidor
 * (SkillManager.activate); o cliente so manda o id.
 */
public final class SkillHotkeys {

    public static final int SLOTS = 5;

    private static final String FILE_NAME = "eclipse_hotkeys.properties";

    /** slot (2..5) -> id da habilidade atribuida pelo jogador. */
    private static final Map<Integer, String> ASSIGNED = new HashMap<>();
    private static boolean loaded = false;

    private SkillHotkeys() {
    }

    // ---------------------------------------------------------------- padroes

    /** Raca nao-humana manda; sendo humano, vale a faccao. */
    private enum Identity { VAMPIRE, WEREWOLF, HUNTERS, CULTISTS, NONE }

    private static Identity identity() {
        RaceType race = ClientStatsCache.getRace();
        if (race == RaceType.VAMPIRE) {
            return Identity.VAMPIRE;
        }
        if (race == RaceType.WEREWOLF) {
            return Identity.WEREWOLF;
        }
        FactionType faction = ClientStatsCache.getFaction();
        if (faction == FactionType.HUNTERS) {
            return Identity.HUNTERS;
        }
        if (faction == FactionType.CULTISTS) {
            return Identity.CULTISTS;
        }
        return Identity.NONE;
    }

    /** Tecla 1: habilidade-assinatura (fixa). */
    private static String signature(Identity id) {
        switch (id) {
            case VAMPIRE:
                return "vampiro_presas_vampiricas";
            case WEREWOLF:
                return "lobisomem_investida";
            case HUNTERS:
                return "cacadores_golpe_preciso";
            case CULTISTS:
                return "cultistas_sacrificio";
            default:
                return null;
        }
    }

    /** Teclas 2..5: padrao quando o jogador nao atribuiu nada. */
    private static String defaultFor(Identity id, int slot) {
        String[] list;
        switch (id) {
            case VAMPIRE:
                list = new String[]{"vampiro_passo_sombrio", "vampiro_flecha_de_sangue", "vampiro_fome_de_sangue", "vampiro_forma_de_nevoa"};
                break;
            case WEREWOLF:
                list = new String[]{"lobisomem_salto_predatorio", "lobisomem_rugido_intimidador", "lobisomem_furia", "lobisomem_transformacao_parcial"};
                break;
            case HUNTERS:
                list = new String[]{"cacadores_marca_do_cacador", "cacadores_armadilha_de_cacador", "cacadores_armadilha_de_prata", "cacadores_ritual_de_contencao"};
                break;
            case CULTISTS:
                list = new String[]{"cultistas_pequeno_ritual", "cultistas_ritual_de_invocacao", "cultistas_pacto_abissal", "cultistas_ritual_maior"};
                break;
            default:
                return null;
        }
        return list[slot - 2];
    }

    // ---------------------------------------------------------------- consulta

    /** Habilidade existe, e ativa/transformacao e esta desbloqueada neste jogador? */
    public static boolean isUsable(String skillId) {
        if (skillId == null) {
            return false;
        }
        Skill skill = SkillTree.find(skillId);
        return skill != null
                && (skill.getType() == SkillType.ACTIVE || skill.getType() == SkillType.TRANSFORMATION)
                && ClientStatsCache.unlockedSkills.contains(skillId);
    }

    /** Id da habilidade que a tecla {@code slot} (1..5) dispara agora, ou null se nenhuma estiver desbloqueada. */
    public static String resolve(int slot) {
        Identity id = identity();
        if (slot == 1) {
            String sig = signature(id);
            return isUsable(sig) ? sig : null;
        }
        ensureLoaded();
        String assigned = ASSIGNED.get(slot);
        if (isUsable(assigned)) {
            return assigned;
        }
        String def = defaultFor(id, slot);
        return isUsable(def) ? def : null;
    }

    /** Habilidade-assinatura da tecla 1 (mesmo que ainda bloqueada) - usada so em mensagens. */
    public static String signatureId() {
        return signature(identity());
    }

    /** skillId -> numero da tecla (1..5) que a dispara agora. Para desenhar o selo na arvore. */
    public static Map<String, Integer> currentBindings() {
        Map<String, Integer> map = new HashMap<>();
        for (int slot = 1; slot <= SLOTS; slot++) {
            String id = resolve(slot);
            if (id != null && !map.containsKey(id)) {
                map.put(id, slot);
            }
        }
        return map;
    }

    // ---------------------------------------------------------------- acao

    /** Aperto da tecla {@code slot} (1..5): manda o id pro servidor, que valida tudo. */
    public static void activate(int slot) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }
        String id = resolve(slot);
        if (id == null) {
            if (slot == 1 && signature(identity()) == null) {
                message("\u00a7cSem habilidade nesta tecla: voc\u00ea ainda n\u00e3o tem ra\u00e7a nem fac\u00e7\u00e3o.");
            } else {
                message("\u00a7cNenhuma habilidade desbloqueada na tecla " + slot + ".");
            }
            return;
        }
        long cooldown = ClientStatsCache.getSkillCooldownSecondsRemaining(id);
        if (cooldown > 0) {
            message("\u00a7cEm recarga: " + cooldown + "s");
            return;
        }
        PacketHandler.INSTANCE.sendToServer(new PacketActivateSkill(id));
    }

    // ---------------------------------------------------------------- atribuicao (arvore de habilidades)

    /**
     * Atribui {@code skillId} a uma tecla de 2 a 5. Se ela ja estava em outra tecla, sai de la
     * (uma habilidade por tecla). Devolve a mensagem de resultado pra mostrar ao jogador.
     */
    public static String assign(int slot, String skillId) {
        if (slot < 2 || slot > SLOTS) {
            return "\u00a7cA tecla 1 \u00e9 fixa na habilidade-assinatura e n\u00e3o pode ser trocada.";
        }
        if (!isUsable(skillId)) {
            return "\u00a7cS\u00f3 habilidades ativas j\u00e1 desbloqueadas podem ir para uma tecla.";
        }
        if (skillId.equals(signature(identity()))) {
            return "\u00a7cEsta habilidade j\u00e1 est\u00e1 fixa na tecla 1.";
        }
        ensureLoaded();
        ASSIGNED.values().removeIf(skillId::equals);
        ASSIGNED.put(slot, skillId);
        save();
        Skill skill = SkillTree.find(skillId);
        return "\u00a7a" + (skill != null ? I18n.get(skill.getDisplayName()) : skillId) + " \u2192 tecla " + slot;
    }

    /** Remove a atribuicao do jogador pra essa habilidade (a tecla volta ao padrao). Devolve a mensagem. */
    public static String clear(String skillId) {
        ensureLoaded();
        boolean removed = ASSIGNED.values().removeIf(skillId::equals);
        if (removed) {
            save();
            return "\u00a77Atribui\u00e7\u00e3o removida; a tecla voltou ao padr\u00e3o.";
        }
        return "\u00a77Esta habilidade n\u00e3o foi atribu\u00edda por voc\u00ea a nenhuma tecla.";
    }

    // ---------------------------------------------------------------- armazenamento

    private static Path file() {
        return FMLPaths.CONFIGDIR.get().resolve(FILE_NAME);
    }

    private static void ensureLoaded() {
        if (loaded) {
            return;
        }
        loaded = true;
        Path path = file();
        if (!Files.exists(path)) {
            return;
        }
        Properties props = new Properties();
        try (InputStream in = Files.newInputStream(path)) {
            props.load(in);
        } catch (IOException e) {
            return; // arquivo ilegivel: segue com os padroes
        }
        for (int slot = 2; slot <= SLOTS; slot++) {
            String value = props.getProperty("slot" + slot);
            if (value != null && !value.trim().isEmpty()) {
                ASSIGNED.put(slot, value.trim());
            }
        }
    }

    private static void save() {
        Properties props = new Properties();
        for (Map.Entry<Integer, String> e : ASSIGNED.entrySet()) {
            props.setProperty("slot" + e.getKey(), e.getValue());
        }
        try (OutputStream out = Files.newOutputStream(file())) {
            props.store(out, "Eclipse - habilidades atribuidas as teclas 2 a 5 (a tecla 1 e fixa)");
        } catch (IOException ignored) {
            // sem permissao de escrita: a atribuicao vale so nesta sessao
        }
    }

    private static void message(String text) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            mc.player.displayClientMessage(new StringTextComponent(text), true);
        }
    }
}
