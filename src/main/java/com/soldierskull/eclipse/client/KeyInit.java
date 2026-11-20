package com.soldierskull.eclipse.client;

import net.minecraft.client.settings.KeyBinding;
import net.minecraft.client.util.InputMappings.Type;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.fml.client.registry.ClientRegistry;

public class KeyInit {

    public static KeyBinding openStatusKey;

    /**
     * As 5 teclas de habilidade (key.eclipse.skill_1..5).
     * A tecla 1 é fixa na habilidade-assinatura da raça/facção.
     * As teclas 2..5 são atribuídas pelo jogador na Árvore de Habilidades.
     */
    public static final KeyBinding[] skillKeys = new KeyBinding[SkillHotkeys.SLOTS];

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

        // Teclas de habilidades: G, H, J, V e B.
        // IN_GAME permite ativá-las somente quando nenhuma GUI estiver aberta.
        int[] defaultKeys = {71, 72, 74, 86, 66};

        for (int i = 0; i < SkillHotkeys.SLOTS; i++) {
            skillKeys[i] = new KeyBinding(
                    "key.eclipse.skill_" + (i + 1),
                    KeyConflictContext.IN_GAME,
                    Type.KEYSYM,
                    defaultKeys[i],
                    "key.categories.eclipse"
            );

            ClientRegistry.registerKeyBinding(skillKeys[i]);
        }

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