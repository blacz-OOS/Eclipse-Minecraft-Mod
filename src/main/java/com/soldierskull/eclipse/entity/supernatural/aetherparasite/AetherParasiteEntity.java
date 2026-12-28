package com.soldierskull.eclipse.entity.supernatural.aetherparasite;

import com.soldierskull.eclipse.entity.supernatural.ISupernaturalMob;
import com.soldierskull.eclipse.entity.supernatural.SupernaturalOrigin;
import com.soldierskull.eclipse.entity.supernatural.SupernaturalRank;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.ai.controller.FlyingMovementController;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;

/**
 * Parasita de Éter.
 *
 * Comportamento:
 * - Voa livremente quando não encontra jogadores.
 * - Procura jogadores em um raio de 10 blocos.
 * - Persegue o jogador quando o encontra.
 * - Ao chegar a 1,5 bloco, tenta se fixar.
 * - Cada jogador pode ter no máximo 3 parasitas fixados simultaneamente.
 * - Cada parasita fixado causa 0,5 HP de dano por segundo.
 * - Qualquer golpe que ele sobreviva solta e faz fugir; um golpe letal
 *   remove normalmente via die().
 *
 * ATUALIZADO (hitbox acertavel quando preso): antes o parasita era colocado
 * no CENTRO do jogador (dentro do corpo dele). A hitbox ficava abaixo da
 * linha dos olhos, entao so dava pra acerta-lo olhando quase reto pra baixo.
 * Agora ele se fixa em um de 3 pontos na frente do peito/ombros (-40, 0 e
 * +40 graus em relacao ao corpo do jogador), com a hitbox fora do jogador
 * e a cabeca virada pra dentro (mordendo). O jogador acerta olhando pro
 * ponto onde o parasita aparece.
 *
 * Outras correcoes:
 * - Posicao do parasita tambem e atualizada no CLIENTE (id do jogador e slot
 *   sincronizados), pra ele nao ficar tremendo/atrasado no corpo do jogador.
 * - Preso, ele nao empurra mais o jogador (isPushable/doPush).
 * - Depois de acertado, foge e ganha um cooldown antes de poder grudar de
 *   novo (antes recolava no tick seguinte, ainda a menos de 1,5 bloco).
 * - Solta se o jogador sair do mundo/dimensao/mudar pra criativo.
 * - Removido o mapa estatico de contagem (vazava vagas ao descarregar
 *   chunks ou reabrir o mundo): os slots ocupados agora sao calculados
 *   olhando os parasitas proximos.
 */
public class AetherParasiteEntity extends MonsterEntity implements ISupernaturalMob {

    private static final int MAX_ATTACHED_PER_PLAYER = 3;
    private static final int RECOIL_DURATION = 6; // ~0.3s de fuga rapida apos ser acertado
    private static final int REATTACH_COOLDOWN = 60; // 3s ate poder grudar de novo

    /** Angulos (graus, relativos ao corpo do jogador) dos pontos de fixacao. */
    private static final float[] SLOT_ANGLES = {-40.0F, 0.0F, 40.0F};
    /** Distancia do centro do jogador ate o centro do parasita (cabeca fica "enterrada"). */
    private static final double ANCHOR_RADIUS = 0.55D;
    /** Altura de fixacao como fracao da altura do jogador (~ombro/peito). */
    private static final double ANCHOR_HEIGHT_FACTOR = 0.72D;
    /** O centro do modelo fica ~0.2 bloco acima da origem da entidade. */
    private static final double MODEL_CENTER_OFFSET = 0.2D;

    private static final DataParameter<Boolean> ATTACHED =
            EntityDataManager.defineId(AetherParasiteEntity.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Integer> RECOIL_TICKS =
            EntityDataManager.defineId(AetherParasiteEntity.class, DataSerializers.INT);
    private static final DataParameter<Integer> ATTACHED_TO_ID =
            EntityDataManager.defineId(AetherParasiteEntity.class, DataSerializers.INT);
    private static final DataParameter<Integer> ATTACH_SLOT =
            EntityDataManager.defineId(AetherParasiteEntity.class, DataSerializers.INT);

    /** Jogador ao qual este parasita está atualmente preso (so no servidor). */
    private PlayerEntity attachedTo = null;
    private int attachSlot = 0;
    private int reattachCooldown = 0;

    /** Controla o intervalo entre mudanças de destino durante o voo aleatório. */
    private int randomFlightTimer = 0;

    public AetherParasiteEntity(
            EntityType<? extends MonsterEntity> type,
            World world
    ) {
        super(type, world);

        this.setNoGravity(true);

        this.moveControl = new FlyingMovementController(
                this,
                20,
                true
        );
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(ATTACHED, false);
        this.entityData.define(RECOIL_TICKS, 0);
        this.entityData.define(ATTACHED_TO_ID, -1);
        this.entityData.define(ATTACH_SLOT, 0);
    }

    /**
     * Atributos do Parasita de Éter.
     */
    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return MonsterEntity.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 2.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.30D)
                .add(Attributes.FLYING_SPEED, 0.30D)
                .add(Attributes.FOLLOW_RANGE, 16.0D);
    }

    /**
     * Não utilizamos RandomFlyingGoal porque essa Goal não existe
     * na API utilizada pelo Forge 1.16.5 deste projeto.
     * O voo é controlado manualmente pelo método aiStep().
     */
    @Override
    protected void registerGoals() {
        // preso ao jogador, nao olha pra lugares aleatorios (mexeria na rotacao fixada)
        this.goalSelector.addGoal(5, new LookRandomlyGoal(this) {
            @Override
            public boolean canUse() {
                return attachedTo == null && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return attachedTo == null && super.canContinueToUse();
            }
        });
    }

    /**
     * Lógica principal da entidade.
     */
    @Override
    public void aiStep() {
        super.aiStep();

        /*
         * No cliente so acompanhamos a posicao do jogador (suave, sem
         * depender dos pacotes de posicao do servidor).
         */
        if (this.level.isClientSide) {
            followPlayerOnClient();
            return;
        }

        if (reattachCooldown > 0) {
            reattachCooldown--;
        }

        int recoil = this.entityData.get(RECOIL_TICKS);
        if (recoil > 0) {
            this.entityData.set(RECOIL_TICKS, recoil - 1);
        }

        /*
         * =========================================================
         * PARASITA PRESO AO JOGADOR
         * =========================================================
         */
        if (attachedTo != null) {

            // jogador morreu, saiu do mundo/dimensao ou virou criativo/espectador
            if (attachedTo.isDeadOrDying()
                    || attachedTo.removed
                    || attachedTo.level != this.level
                    || attachedTo.isSpectator()
                    || attachedTo.isCreative()) {
                detach();
                return;
            }

            updateAttachedTransform(attachedTo, attachSlot);

            // 0,5 HP por segundo (20 ticks)
            if (this.tickCount % 20 == 0) {
                attachedTo.hurt(DamageSource.mobAttack(this), 0.5F);
            }

            // preso, nao executa a logica normal de perseguicao
            return;
        }

        /*
         * =========================================================
         * PROCURA POR JOGADORES
         * =========================================================
         */
        PlayerEntity nearestPlayer = this.level.getNearestPlayer(this, 10);

        if (nearestPlayer != null
                && !nearestPlayer.isSpectator()
                && !nearestPlayer.isCreative()) {

            // acabou de ser acertado: foge em vez de recolar na hora
            if (recoil > 0 || reattachCooldown > 0) {
                fleeFrom(nearestPlayer);
                return;
            }

            double distanceSquared = this.distanceToSqr(nearestPlayer);

            if (distanceSquared < 1.5D * 1.5D) {
                tryAttach(nearestPlayer);
            } else {
                this.getMoveControl().setWantedPosition(
                        nearestPlayer.getX(),
                        nearestPlayer.getY() + 1.0D,
                        nearestPlayer.getZ(),
                        1.0D
                );
                randomFlightTimer = 0;
            }

            return;
        }

        /*
         * =========================================================
         * NENHUM JOGADOR ENCONTRADO
         * =========================================================
         */
        randomFlight();
    }

    /**
     * Posiciona o parasita no ponto de fixacao do jogador, virado pra ele.
     * Chamado nos dois lados (servidor e cliente) com os mesmos dados.
     */
    private void updateAttachedTransform(PlayerEntity player, int slot) {
        int s = Math.max(0, Math.min(slot, SLOT_ANGLES.length - 1));
        float angle = player.yBodyRot + SLOT_ANGLES[s];
        double rad = Math.toRadians(angle);

        double x = player.getX() - Math.sin(rad) * ANCHOR_RADIUS;
        double z = player.getZ() + Math.cos(rad) * ANCHOR_RADIUS;
        double y = player.getY() + player.getBbHeight() * ANCHOR_HEIGHT_FACTOR - MODEL_CENTER_OFFSET;

        this.setPos(x, y, z);
        this.setDeltaMovement(Vector3d.ZERO);

        // cabeca virada pra dentro do jogador (mordendo)
        float yaw = angle + 180.0F;
        this.yRot = yaw;
        this.yRotO = yaw;
        this.yBodyRot = yaw;
        this.yBodyRotO = yaw;
        this.yHeadRot = yaw;
        this.yHeadRotO = yaw;
        this.xRot = 0.0F;
    }

    private void followPlayerOnClient() {
        int id = this.entityData.get(ATTACHED_TO_ID);
        if (id < 0) return;
        Entity e = this.level.getEntity(id);
        if (e instanceof PlayerEntity) {
            updateAttachedTransform((PlayerEntity) e, this.entityData.get(ATTACH_SLOT));
        }
    }

    /** Foge horizontalmente do jogador (apos ser acertado). */
    private void fleeFrom(PlayerEntity player) {
        Vector3d away = new Vector3d(
                this.getX() - player.getX(),
                0.0D,
                this.getZ() - player.getZ()
        );
        if (away.lengthSqr() < 1.0E-4D) {
            away = new Vector3d(1.0D, 0.0D, 0.0D);
        }
        away = away.normalize().scale(5.0D);

        this.getMoveControl().setWantedPosition(
                this.getX() + away.x,
                this.getY() + 1.0D,
                this.getZ() + away.z,
                1.6D
        );
        randomFlightTimer = 0;
    }

    /**
     * Faz o parasita escolher periodicamente uma nova posição
     * aleatória para voar.
     */
    private void randomFlight() {

        randomFlightTimer++;

        // novo destino a cada 30 ticks = 1,5 segundo
        if (randomFlightTimer < 30) {
            return;
        }

        randomFlightTimer = 0;

        double targetX = this.getX() + (this.random.nextDouble() - 0.5D) * 8.0D;
        double targetY = this.getY() + (this.random.nextDouble() - 0.5D) * 5.0D;
        double targetZ = this.getZ() + (this.random.nextDouble() - 0.5D) * 8.0D;

        // mantém a entidade dentro dos limites verticais normais do mundo
        targetY = Math.max(1.0D, Math.min(targetY, 255.0D));

        this.getMoveControl().setWantedPosition(targetX, targetY, targetZ, 0.8D);
    }

    /**
     * Primeiro slot livre do jogador (-1 se ja tem 3 parasitas presos).
     * Calculado olhando os parasitas proximos, sem estado estatico.
     */
    private int findFreeSlot(PlayerEntity player) {
        boolean[] used = new boolean[MAX_ATTACHED_PER_PLAYER];
        for (AetherParasiteEntity other : this.level.getEntitiesOfClass(
                AetherParasiteEntity.class, player.getBoundingBox().inflate(3.0D))) {
            if (other != this && other.attachedTo == player
                    && other.attachSlot >= 0 && other.attachSlot < used.length) {
                used[other.attachSlot] = true;
            }
        }
        for (int i = 0; i < used.length; i++) {
            if (!used[i]) return i;
        }
        return -1;
    }

    /**
     * Tenta prender o parasita ao jogador.
     */
    private void tryAttach(PlayerEntity player) {
        int slot = findFreeSlot(player);
        if (slot < 0) {
            return; // limite de 3 parasitas por jogador
        }

        this.attachedTo = player;
        this.attachSlot = slot;
        this.playSound(com.soldierskull.eclipse.entity.supernatural.ModMobSounds.AETHER_PARASITE_ATTACH.get(), 0.8F, 1.0F);
        this.entityData.set(ATTACHED, true);
        this.entityData.set(ATTACHED_TO_ID, player.getId());
        this.entityData.set(ATTACH_SLOT, slot);
        this.setNoGravity(true);
    }

    /** Solta o jogador. */
    private void detach() {
        attachedTo = null;
        attachSlot = 0;
        this.entityData.set(ATTACHED, false);
        this.entityData.set(ATTACHED_TO_ID, -1);
        this.entityData.set(ATTACH_SLOT, 0);
    }

    /**
     * Recebe dano normalmente. Se estiver preso e SOBREVIVER ao golpe
     * (item 3.6 da spec de animação: "corpo contrai; solta o jogador;
     * recua rapidamente; volta ao voo"), solta na hora e foge.
     */
    @Override
    public boolean hurt(
            DamageSource source,
            float amount
    ) {
        boolean wasAttached = attachedTo != null;
        boolean result = super.hurt(source, amount);
        if (result && wasAttached && this.isAlive() && !this.level.isClientSide) {
            detach();
            this.entityData.set(RECOIL_TICKS, RECOIL_DURATION);
            this.reattachCooldown = REATTACH_COOLDOWN;
        }
        return result;
    }

    /** Preso ao jogador, nao e empurrado nem empurra (a hitbox encosta no jogador). */
    @Override
    public boolean isPushable() {
        return !isAttached();
    }

    @Override
    protected void doPush(Entity entity) {
        if (!isAttached()) {
            super.doPush(entity);
        }
    }

    // ---------- Consultado pelo AetherParasiteModel (cliente) ----------

    public boolean isAttached() {
        return this.entityData.get(ATTACHED);
    }

    public boolean isRecoiling() {
        return this.entityData.get(RECOIL_TICKS) > 0;
    }

    public int getDeathTime() {
        return this.deathTime;
    }

    /**
     * Quando o parasita morre, solta o jogador.
     */
    @Override
    public void die(DamageSource source) {
        if (!this.level.isClientSide) {
            detach();
        }
        super.die(source);
    }

    @Override
    public SupernaturalOrigin getSupernaturalOrigin() {
        return SupernaturalOrigin.ABYSSAL;
    }

    @Override
    public SupernaturalRank getSupernaturalRank() {
        return SupernaturalRank.TRIVIAL;
    }

    @Override
    protected net.minecraft.util.SoundEvent getAmbientSound() {
        return com.soldierskull.eclipse.entity.supernatural.ModMobSounds.AETHER_PARASITE_AMBIENT.get();
    }

    @Override
    protected net.minecraft.util.SoundEvent getHurtSound(net.minecraft.util.DamageSource source) {
        return com.soldierskull.eclipse.entity.supernatural.ModMobSounds.AETHER_PARASITE_HURT.get();
    }

    @Override
    protected net.minecraft.util.SoundEvent getDeathSound() {
        return com.soldierskull.eclipse.entity.supernatural.ModMobSounds.AETHER_PARASITE_DEATH.get();
    }
}
