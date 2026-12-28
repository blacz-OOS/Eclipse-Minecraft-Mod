package com.soldierskull.eclipse.client;

import net.minecraft.client.settings.KeyBinding;
import net.minecraft.client.util.InputMappings.Type;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.fml.client.registry.ClientRegistry;

public class KeyInit {

    public static KeyBinding openStatusKey;

    /** Ativa a habilidade selecionada no seletor da HUD (padrão: Alt esquerdo). */
    public static KeyBinding activateSkillKey;

    /** Segurar + rolar o scroll troca a habilidade selecionada (padrão: Ctrl esquerdo). */
    public static KeyBinding cycleSkillKey;

    /**
     * Abre/fecha a SkillTreeScreen.
     * UNIVERSAL permite que a tecla funcione mesmo com uma tela aberta.
     */
    public static KeyBinding openSkillTreeKey;

    public KeyInit() {
    }

    public static void register() {

        // K: abre/fecha a tela de status.
        // UNIVERSAL permite fechar a tela mesmo quando ela já está aberta.
        openStatusKey = new KeyBinding(
                "key.eclipse.open_status",
                KeyConflictContext.UNIVERSAL,
                Type.KEYSYM,
                75, // K
                "key.categories.eclipse"
        );
        ClientRegistry.registerKeyBinding(openStatusKey);

        // Seletor de habilidades: Ctrl esquerdo + scroll troca, Alt esquerdo ativa.
        // Lidas pelo evento cru de tecla/scroll (SkillSelectorHud), então funcionam mesmo
        // que o jogador troque as teclas em Opções > Controles.
        cycleSkillKey = new KeyBinding(
                "key.eclipse.skill_cycle",
                KeyConflictContext.IN_GAME,
                Type.KEYSYM,
                341, // GLFW_KEY_LEFT_CONTROL
                "key.categories.eclipse"
        );
        ClientRegistry.registerKeyBinding(cycleSkillKey);

        activateSkillKey = new KeyBinding(
                "key.eclipse.skill_activate",
                KeyConflictContext.IN_GAME,
                Type.KEYSYM,
                342, // GLFW_KEY_LEFT_ALT
                "key.categories.eclipse"
        );
        ClientRegistry.registerKeyBinding(activateSkillKey);

        // N: abre/fecha a árvore de habilidades.
        // UNIVERSAL permite fechar a tela mesmo quando ela já está aberta.
        openSkillTreeKey = new KeyBinding(
                "key.eclipse.open_skilltree",
                KeyConflictContext.UNIVERSAL,
                Type.KEYSYM,
                78, // N
                "key.categories.eclipse"
        );
        ClientRegistry.registerKeyBinding(openSkillTreeKey);
    }
}