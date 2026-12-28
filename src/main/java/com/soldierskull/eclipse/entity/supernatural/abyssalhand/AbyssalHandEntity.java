package com.soldierskull.eclipse.entity.supernatural.abyssalhand;

import com.soldierskull.eclipse.entity.supernatural.ISupernaturalMob;
import com.soldierskull.eclipse.entity.supernatural.SupernaturalOrigin;
import com.soldierskull.eclipse.entity.supernatural.SupernaturalRank;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.network.play.server.SPlayerPositionLookPacket;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;

import java.util.EnumSet;

/**
 * Mao Abissal (item 13.1). Imovel, controle/armadilha via agarrao.
 * - alcance 3 blocos (distancia da borda da hitbox ate o jogador)
 * - ao agarrar, PUXA o jogador ate ficar a GRAB_HOLD_GAP (1 bloco) da mao
 *   e o IMOBILIZA por completo (frente, tras, lados, cima e baixo) por 4s,
 *   causando 0.5 HP/s (2.0 HP total)
 * - atacar a mao NAO reduz a duracao do agarrao (regra explicita), mas se a
 *   mao morrer o jogador e solto
 * - 40% menos dano recebido (resistencia media)
 * - cooldown de 5s entre agarroes
 * Sem IA de movimento nenhuma - fica presa ao ponto de spawn.
 *
 * IMOBILIZACAO: o movimento do jogador e client-authoritative, entao zerar o
 * deltaMovement no servidor nao basta. Enquanto agarrado, sempre que o jogador
 * sai da posicao travada, o servidor manda um teleport (rotacao relativa, a
 * camera continua livre); durante o teleport o servidor ignora os pacotes de
 * movimento do cliente ate ele confirmar, o que mantem o jogador preso.
 *
 * grabTicksRemaining/detectionTicks sao sincronizados via SynchedEntityData
 * (DataParameter) porque o AbyssalHandModel (cliente) precisa deles pra animar
 * o fechamento dos dedos.
 */
public class AbyssalHandEntity extends MonsterEntity implements ISupernaturalMob {

    private static final DataParameter<Integer> GRAB_TICKS_REMAINING =
            EntityDataManager.defineId(AbyssalHandEntity.class, DataSerializers.INT);
    private static final DataParameter<Integer> DETECTION_TICKS =
            EntityDataManager.defineId(AbyssalHandEntity.class, DataSerializers.INT);

    /** Alcance maximo (em blocos) ate a hitbox da mao pra comecar o agarrao. */
    private static final double GRAB_RANGE = 3.0D;
    /** Distancia final (em blocos, borda a borda) entre a mao e o jogador puxado. */
    private static final double GRAB_HOLD_GAP = 1.0D;
    /** Velocidade do puxao em blocos por tick. */
    private static final double PULL_SPEED = 0.6D;

    private static final int GRAB_DURATION_TICKS = 4 * 20;
    private static final int GRAB_COOLDOWN_TICKS = 5 * 20;
    private static final float GRAB_DAMAGE_PER_SECOND = 0.5F;
    // Pausa de antecipacao antes do agarrao (spec de animacao, item 1.2):
    // "pequena pausa de antecipacao de aproximadamente 0.2-0.3 segundos"
    private static final int DETECTION_DURATION_TICKS = 5; // 0.25s a 20 ticks/s

    private int grabCooldown = 0;
    private PlayerEntity grabbedPlayer = null;
    private int grabTicksRemaining = 0;
    private int detectionTicks = 0;
    private PlayerEntity detectingPlayer = null;

    /** Posicao em que o jogador esta travado agora (avanca durante o puxao). */
    private Vector3d lockPos = null;
    /** Posicao final onde o jogador fica segurado. */
    private Vector3d holdPos = null;

    public AbyssalHandEntity(EntityType<? extends MonsterEntity> type, World world) {
        super(type, world);
        this.setNoGravity(true);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(GRAB_TICKS_REMAINING, 0);
        this.entityData.define(DETECTION_TICKS, 0);
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return MonsterEntity.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 35.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.0D)
                .add(Attributes.FOLLOW_RANGE, 8.0D);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        // trava a entidade no lugar - sem gravidade nem empurroes
        this.setDeltaMovement(0, 0, 0);

        if (this.level.isClientSide) return;

        if (grabCooldown > 0) grabCooldown--;

        if (grabbedPlayer != null) {
            if (!this.isAlive()
                    || grabbedPlayer.removed || grabbedPlayer.isDeadOrDying()
                    || grabbedPlayer.level != this.level
                    || grabbedPlayer.isSpectator() || grabbedPlayer.isCreative()) {
                // solta se a mao morreu, o jogador morreu/saiu da dimensao/mudou de modo
                releaseGrab();
                return;
            }

            holdPlayer(grabbedPlayer);

            grabTicksRemaining--;
            this.entityData.set(GRAB_TICKS_REMAINING, grabTicksRemaining);
            if (grabTicksRemaining % 20 == 0) {
                grabbedPlayer.hurt(DamageSource.mobAttack(this), GRAB_DAMAGE_PER_SECOND);
            }
            if (grabTicksRemaining <= 0) {
                releaseGrab();
                grabCooldown = GRAB_COOLDOWN_TICKS;
            }
            return;
        }

        if (grabCooldown <= 0) {
            PlayerEntity nearby = null;
            for (PlayerEntity player : this.level.getEntitiesOfClass(PlayerEntity.class,
                    this.getBoundingBox().inflate(GRAB_RANGE))) {
                if (!player.isSpectator() && !player.isCreative() && player.isAlive()
                        && edgeDistanceTo(player) <= GRAB_RANGE) {
                    nearby = player;
                    break;
                }
            }
            if (nearby != null) {
                if (detectingPlayer != nearby) {
                    detectingPlayer = nearby;
                    detectionTicks = 0;
                }
                detectionTicks++;
                this.entityData.set(DETECTION_TICKS, detectionTicks);
                if (detectionTicks >= DETECTION_DURATION_TICKS) {
                    startGrab(nearby);
                    detectingPlayer = null;
                    detectionTicks = 0;
                    this.entityData.set(DETECTION_TICKS, 0);
                }
            } else if (detectingPlayer != null) {
                detectingPlayer = null;
                detectionTicks = 0;
                this.entityData.set(DETECTION_TICKS, 0);
            }
        }
    }

    /** Distancia entre a hitbox da mao e a hitbox do jogador (0 se estiverem se tocando). */
    private double edgeDistanceTo(PlayerEntity player) {
        AxisAlignedBB a = this.getBoundingBox();
        AxisAlignedBB b = player.getBoundingBox();
        double dx = Math.max(0.0D, Math.max(a.minX - b.maxX, b.minX - a.maxX));
        double dy = Math.max(0.0D, Math.max(a.minY - b.maxY, b.minY - a.maxY));
        double dz = Math.max(0.0D, Math.max(a.minZ - b.maxZ, b.minZ - a.maxZ));
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    /**
     * Ponto onde o jogador fica segurado: na mesma direcao horizontal em que
     * ele estava, a GRAB_HOLD_GAP de distancia da borda da mao. Se ele ja
     * estiver mais perto que isso, nao e empurrado pra longe. A altura fica
     * dentro da faixa vertical da mao.
     */
    private Vector3d computeHoldPos(PlayerEntity player) {
        double dx = player.getX() - this.getX();
        double dz = player.getZ() - this.getZ();
        double len = Math.sqrt(dx * dx + dz * dz);
        if (len < 1.0E-4D) {
            dx = 1.0D;
            dz = 0.0D;
            len = 1.0D;
        }
        dx /= len;
        dz /= len;

        double targetDist = this.getBbWidth() / 2.0D + player.getBbWidth() / 2.0D + GRAB_HOLD_GAP;
        double dist = Math.min(len, targetDist);

        double minY = this.getY();
        double maxY = Math.max(minY, this.getY() + this.getBbHeight() - player.getBbHeight());
        double y = MathHelper.clamp(player.getY(), minY, maxY);

        return new Vector3d(this.getX() + dx * dist, y, this.getZ() + dz * dist);
    }

    private void startGrab(PlayerEntity player) {
        this.grabbedPlayer = player;
        this.grabTicksRemaining = GRAB_DURATION_TICKS;
        this.lockPos = player.position();
        this.holdPos = computeHoldPos(player);
        this.entityData.set(GRAB_TICKS_REMAINING, GRAB_DURATION_TICKS);
        this.playSound(com.soldierskull.eclipse.entity.supernatural.ModMobSounds.ABYSSAL_HAND_GRAB.get(), 1.0F, 1.0F);
        if (this.level instanceof net.minecraft.world.server.ServerWorld) {
            ((net.minecraft.world.server.ServerWorld) this.level).sendParticles(
                    net.minecraft.particles.ParticleTypes.SOUL,
                    player.getX(), player.getY() + 0.5, player.getZ(), 8, 0.3, 0.3, 0.3, 0.01);
        }
    }

    /**
     * Puxa o jogador ate holdPos e o mantem imovel nos tres eixos.
     * O puxao nao atravessa blocos: se o proximo passo colidir, ele fica
     * travado onde esta.
     */
    private void holdPlayer(PlayerEntity player) {
        // avanca a posicao travada em direcao ao ponto final
        Vector3d toHold = holdPos.subtract(lockPos);
        double dist = toHold.length();
        if (dist > 1.0E-4D) {
            Vector3d next = dist <= PULL_SPEED ? holdPos : lockPos.add(toHold.scale(PULL_SPEED / dist));
            AxisAlignedBB box = player.getDimensions(player.getPose()).makeBoundingBox(next.x, next.y, next.z);
            if (player.level.noCollision(player, box)) {
                lockPos = next;
            }
        }

        player.setDeltaMovement(Vector3d.ZERO);
        player.fallDistance = 0.0F;

        // se o jogador saiu da posicao travada (input do cliente), devolve
        if (player instanceof ServerPlayerEntity
                && player.position().distanceToSqr(lockPos) > 1.0E-4D) {
            ((ServerPlayerEntity) player).connection.teleport(
                    lockPos.x, lockPos.y, lockPos.z, 0.0F, 0.0F,
                    EnumSet.of(SPlayerPositionLookPacket.Flags.X_ROT, SPlayerPositionLookPacket.Flags.Y_ROT));
        }
    }

    private void releaseGrab() {
        this.grabbedPlayer = null;
        this.grabTicksRemaining = 0;
        this.lockPos = null;
        this.holdPos = null;
        this.entityData.set(GRAB_TICKS_REMAINING, 0);
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (!this.level.isClientSide) {
            releaseGrab(); // mao morta solta o jogador
        }
    }

    // ---------- Consultado pelo AbyssalHandModel (cliente) para animar ----------

    public boolean isGrabbing() {
        return this.entityData.get(GRAB_TICKS_REMAINING) > 0;
    }

    public boolean isDetecting() {
        return this.entityData.get(DETECTION_TICKS) > 0;
    }

    /** 0 = acabou de agarrar, 1 = prestes a soltar. */
    public float getGrabProgress() {
        return 1.0F - (this.entityData.get(GRAB_TICKS_REMAINING) / (float) GRAB_DURATION_TICKS);
    }

    /** 0 = acabou de perceber o jogador, 1 = prestes a agarrar. */
    public float getDetectionProgress() {
        return this.entityData.get(DETECTION_TICKS) / (float) DETECTION_DURATION_TICKS;
    }

    /** Ticks desde a morte começou (0 se viva) - usado pra animar a mão afundando no chão. */
    public int getDeathTime() {
        return this.deathTime;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        // 40% menos dano recebido - resistencia media, nao HP excessivo.
        // Atacar a mao durante o agarrao NAO reduz a duracao (nao ha logica
        // ligando dano recebido a grabTicksRemaining - e proposital).
        return super.hurt(source, amount * 0.6F);
    }

    @Override
    public boolean canBeAffected(net.minecraft.potion.EffectInstance effect) {
        return false; // mao nao anda, nao tem sentido receber a maioria dos efeitos
    }

    @Override
    protected void registerGoals() {
        // sem goals de movimento/perseguicao - a mao e completamente imovel
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public void knockback(float strength, double x, double z) {
        // ignora knockback - permanece presa ao local
    }

    @Override
    public SupernaturalOrigin getSupernaturalOrigin() {
        return SupernaturalOrigin.ABYSSAL;
    }

    @Override
    public SupernaturalRank getSupernaturalRank() {
        return SupernaturalRank.COMMON;
    }

    @Override
    protected net.minecraft.util.SoundEvent getHurtSound(net.minecraft.util.DamageSource source) {
        return com.soldierskull.eclipse.entity.supernatural.ModMobSounds.ABYSSAL_HAND_HURT.get();
    }

    @Override
    protected net.minecraft.util.SoundEvent getDeathSound() {
        return com.soldierskull.eclipse.entity.supernatural.ModMobSounds.ABYSSAL_HAND_DEATH.get();
    }
}
