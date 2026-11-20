package com.soldierskull.eclipse.event.eclipse;

/**
 * Fonte única de verdade para todo número do evento Eclipse.
 * Tudo em TICKS (20 ticks = 1 segundo), nunca em milissegundos.
 */
public final class EclipseBalance {

    // ---- Duração -------------------------------------------------------

    /** Duração de QUALQUER Eclipse (skill, ritual ou natural): 15 min * 60 s * 20 ticks. */
    public static final long DEFAULT_DURATION_TICKS = 15L * 60L * 20L;

    /** Eclipse natural usa a mesma duração padrão. */
    public static final long NATURAL_DURATION_TICKS = DEFAULT_DURATION_TICKS;

    /** 1 em X chance por noite de nascer um Eclipse natural (só no Overworld). */
    public static final int NATURAL_ECLIPSE_CHANCE = 28;

    // ---- Relógio do mundo ----------------------------------------------

    public static final int NIGHT_START = 13000;
    public static final int NIGHT_END = 23000;

    /** Se o relógio passar daqui durante o Eclipse, volta pra NIGHT_START (ainda é escuro antes do amanhecer). */
    public static final int NIGHT_HOLD_LIMIT = 22000;

    /** O manager só trabalha a cada N ticks (o resto do tempo é zero custo). */
    public static final int CHECK_INTERVAL_TICKS = 20;

    // ---- Mobs hostis (Overworld, durante o Eclipse) ----------------------

    public static final double MOB_HEALTH_MULTIPLIER = 2.0D;
    public static final double MOB_DAMAGE_MULTIPLIER = 2.0D;
    public static final double MOB_SPEED_MULTIPLIER = 1.3D;

    // ---- Jogadores ------------------------------------------------------

    /** Raça sobrenatural (Vampiro/Lobisomem): vida, dano, armadura e velocidade. */
    public static final double SUPERNATURAL_PLAYER_MULTIPLIER = 1.5D;

    /** Facção Caçadores ou Cultistas (humano ou não). Não acumula com o bônus de raça: vale o maior. */
    public static final double FACTION_PLAYER_MULTIPLIER = 1.3D;

    /** De quantos em quantos ticks o bônus do jogador é reavaliado (pega mudança de raça/facção no meio do Eclipse). */
    public static final int PLAYER_REFRESH_INTERVAL_TICKS = 40;

    // ---- Drops especiais ---------------------------------------------------

    /** Só dropa o loot especial do Eclipse se o último golpe veio de um jogador. */
    public static final boolean SPECIAL_DROPS_REQUIRE_PLAYER_KILL = true;

    /** Os mobs duplicados pelo Eclipse também dropam o loot especial? */
    public static final boolean DUPLICATES_DROP_SPECIAL = true;

    /** Bônus multiplicativo na chance de cada drop por nível de Saque (Looting): chance * (1 + nivel * X). */
    public static final float LOOTING_CHANCE_BONUS_PER_LEVEL = 0.25F;

    private EclipseBalance() {
    }
}
