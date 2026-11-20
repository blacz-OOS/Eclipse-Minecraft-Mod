package com.soldierskull.eclipse.entity.npc.dialogue;

import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;

/** Um assunto de conversa: o texto mostrado + o que acontece se o jogador escolher (Etapa 3). */
public class DialogueOption {

    private final ITextComponent label;
    private final DialogueAction action;

    public DialogueOption(ITextComponent label, DialogueAction action) {
        this.label = label;
        this.action = action;
    }

    public DialogueOption(String label, DialogueAction action) {
        this(new StringTextComponent(label), action);
    }

    /** Texto do assunto (traduzido no cliente quando for uma chave de lang). */
    public ITextComponent getLabelComponent() {
        return this.label;
    }

    public DialogueAction getAction() {
        return this.action;
    }
}
