package com.soldierskull.eclipse.entity.npc.dialogue;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.network.PacketBuffer;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;

/**
 * Tudo que a tela de conversa precisa saber, montado no servidor e enviado ao cliente
 * (ver {@link NpcScreens} e PacketOpenNpcScreen). Textos vão como componentes/chaves de lang,
 * para o cliente traduzir no idioma dele.
 */
public final class NpcScreenData {

    public static final int Q_READY = 0;      // ativa e com objetivos cumpridos: pode entregar
    public static final int Q_ACTIVE = 1;     // ativa, em andamento
    public static final int Q_AVAILABLE = 2;  // pode ser aceita agora
    public static final int Q_DONE = 3;       // concluída (não repetível)

    /** Linha da aba Informações: barra (max > 0) ou texto (max == 0). */
    public static final class InfoRow {
        public final String labelKey;
        public final int value;
        public final int max;
        public final ITextComponent text;

        public InfoRow(String labelKey, int value, int max, ITextComponent text) {
            this.labelKey = labelKey;
            this.value = value;
            this.max = max;
            this.text = text;
        }

        public static InfoRow bar(String labelKey, int value, int max) {
            return new InfoRow(labelKey, value, max, StringTextComponent.EMPTY);
        }

        public static InfoRow text(String labelKey, ITextComponent text) {
            return new InfoRow(labelKey, 0, 0, text);
        }
    }

    /** Missão listada na aba Missões (os textos vêm do QuestRegistry, que o cliente também tem). */
    public static final class QuestEntry {
        public final String questId;
        public final int state;
        public final int[] progress;

        public QuestEntry(String questId, int state, int[] progress) {
            this.questId = questId;
            this.state = state;
            this.progress = progress;
        }
    }

    public final String npcId;
    public final int entityId;
    public final List<ITextComponent> topics = new ArrayList<>();
    public final List<InfoRow> info = new ArrayList<>();
    public final List<QuestEntry> quests = new ArrayList<>();
    /** Falas/mensagens geradas pela ação que acabou de ser feita (vão para a caixa de conversa). */
    public final List<ITextComponent> replies = new ArrayList<>();
    /** Chave de lang com a fala do NPC quando não há missão para fazer/entregar agora (ou vazio). */
    public String questNoticeKey = "";

    public NpcScreenData(String npcId, int entityId) {
        this.npcId = npcId;
        this.entityId = entityId;
    }

    public void write(PacketBuffer buf) {
        buf.writeUtf(this.npcId);
        buf.writeVarInt(this.entityId);
        buf.writeUtf(this.questNoticeKey);
        buf.writeVarInt(this.topics.size());
        for (ITextComponent topic : this.topics) {
            buf.writeComponent(topic);
        }
        buf.writeVarInt(this.info.size());
        for (InfoRow row : this.info) {
            buf.writeUtf(row.labelKey);
            buf.writeVarInt(row.value);
            buf.writeVarInt(row.max);
            buf.writeComponent(row.text);
        }
        buf.writeVarInt(this.replies.size());
        for (ITextComponent reply : this.replies) {
            buf.writeComponent(reply);
        }
        buf.writeVarInt(this.quests.size());
        for (QuestEntry entry : this.quests) {
            buf.writeUtf(entry.questId);
            buf.writeVarInt(entry.state);
            buf.writeVarInt(entry.progress.length);
            for (int value : entry.progress) {
                buf.writeVarInt(value);
            }
        }
    }

    public static NpcScreenData read(PacketBuffer buf) {
        String npcId = buf.readUtf(64);
        int entityId = buf.readVarInt();
        NpcScreenData data = new NpcScreenData(npcId, entityId);
        data.questNoticeKey = buf.readUtf(256);
        int topicCount = buf.readVarInt();
        for (int i = 0; i < topicCount; i++) {
            data.topics.add(buf.readComponent());
        }
        int infoCount = buf.readVarInt();
        for (int i = 0; i < infoCount; i++) {
            String key = buf.readUtf(256);
            int value = buf.readVarInt();
            int max = buf.readVarInt();
            data.info.add(new InfoRow(key, value, max, buf.readComponent()));
        }
        int replyCount = buf.readVarInt();
        for (int i = 0; i < replyCount; i++) {
            data.replies.add(buf.readComponent());
        }
        int questCount = buf.readVarInt();
        for (int i = 0; i < questCount; i++) {
            String id = buf.readUtf(256);
            int state = buf.readVarInt();
            int length = buf.readVarInt();
            int[] progress = new int[length];
            for (int j = 0; j < length; j++) {
                progress[j] = buf.readVarInt();
            }
            data.quests.add(new QuestEntry(id, state, progress));
        }
        return data;
    }
}
