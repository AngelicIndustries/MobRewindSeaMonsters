package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.IEntityMultiPart;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.boss.EntityDragonPart;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.passive.EntityWaterMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.state.ModelPose;
import com.geckolib.util.GeckoLibUtil;

import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import industries.angelic.behavioral.compat.alexsmobs.goal.EntityAINearestTarget3D;
import industries.angelic.behavioral.compat.modern.ModernGoals;
import industries.angelic.behavioral.compat.modern.goal.TargetGoals;
import industries.angelic.behavioral.core.nav.Footprint;
import industries.angelic.behavioral.core.nav.Free;
import industries.angelic.behavioral.core.nav.Level;
import industries.angelic.behavioral.core.node.Nodes;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.behavioral.entity.body.BodyClearance;
import industries.angelic.behavioral.entity.body.BodyPose;
import industries.angelic.behavioral.entity.body.BodyShape;
import industries.angelic.behavioral.entity.body.Tail;
import industries.angelic.behavioral.entity.nav.NavProfile;
import industries.angelic.behavioral.host.Hosts;
import industries.angelic.mobrewind.common.entity.EntityCachalotWhale;
import industries.angelic.mobrewind.common.entity.EntityOrca;
import industries.angelic.mobrewindseamonsters.common.entity.ai.ColossoteusCombatRules;
import industries.angelic.mobrewindseamonsters.common.entity.ai.ColossoteusGoals;
import industries.angelic.mobrewindseamonsters.common.entity.ai.ColossoteusMotor;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;
import industries.angelic.mobrewindseamonsters.config.SeaMonstersConfig;
import industries.angelic.mobrewindseamonsters.thirdparty.ThirdPartyAssets;
import io.netty.buffer.ByteBuf;

/** Original 1.7.10 implementation. Geometry, animations and sounds come only from the user's original jar. */
public final class EntityColossoteus extends EntityMob
    implements GeoEntity, IEntityMultiPart, IEntityAdditionalSpawnData {

    public static final int ROAR = 1, BITE = 2, SONAR = 3;

    /**
     * It swims through water its whole body fits in, holding its depth unless the bed or the way makes it change, on
     * turns no tighter than it makes them at a cruise, 1.5 degrees a tick, backing up where it has to and keeping to
     * the middle of channels. Its head and body, and its fins out to either side, are checked against banks as it
     * plans; its tail follows its path.
     */
    private static final NavProfile NAV = NavProfile.of(Level.of(Free.swimmer()))
        .withBudget(600, 300)
        .turning(8, true)
        .rigid(
            Footprint.of(3.4, 11.9, 3.2)
                .and(-3.4, 11, 8.7))
        .roomy(6, 0, 1);

    public static final Behavior<EntityColossoteus> BEHAVIOR = Behavior.builder(
        Nodes.parallel(
            "ai",
            ModernGoals.<EntityColossoteus>targetSelector()
                .add(0, "reengage", p -> new ColossoteusGoals.Reengage(p, NAV))
                .add(1, "hurtBy", p -> new TargetGoals.HurtBy<>(p, NAV, false))
                .add(2, "players", p -> new Prey<EntityPlayer>(p, EntityPlayer.class, 10, target -> true) {

                    private boolean retaining;

                    @Override
                    public boolean canContinueToUse() {
                        retaining = true;
                        try {
                            return super.canContinueToUse();
                        } finally {
                            retaining = false;
                        }
                    }

                    @Override
                    protected double getFollowDistance() {
                        // It finds prey as far as it follows, but keeps it through a wide turn of its long body.
                        return retaining ? Math.max(64, super.getFollowDistance()) : super.getFollowDistance();
                    }
                })
                // Not in the original: it takes villagers as it takes players.
                .add(3, "villagers", p -> new Prey<>(p, EntityVillager.class, 10, target -> true))
                .add(
                    4,
                    "swimmers",
                    p -> new Prey<>(
                        p,
                        EntityLivingBase.class,
                        20,
                        e -> e instanceof EntityWaterMob || e instanceof EntityCachalotWhale
                            || e instanceof EntityOrca))
                .build(),
            ModernGoals.<EntityColossoteus>goalSelector()
                .add(0, "escapeShallows", p -> new ColossoteusGoals.EscapeShallows(p, NAV))
                .add(1, "retreat", p -> new ColossoteusGoals.Retreat(p, NAV))
                .add(2, "leap", p -> new ColossoteusGoals.Leap(p, NAV))
                .add(3, "sonar", p -> new ColossoteusGoals.Sonar(p, NAV))
                .add(4, "hunt", p -> new ColossoteusGoals.Hunt(p, NAV))
                .add(5, "wander", p -> new ColossoteusGoals.Wander(p, NAV))
                .build(),
            // Its motor stops within 0.6 blocks of where it is sent, not within its size as modern's would.
            ModernGoals.controls(EntityColossoteus::isNoAI, 0.6)))
        .motor((body, behavior) -> new ColossoteusMotor(body))
        .headAlongBody()
        .rotationOwnedByMob()
        .fullDetail()
        // Its long body keeps out of blocks: it turns, pitches and swims only so far as keeps every part clear.
        .body(new RigShape(), BodyClearance.Guard.TURNS, BodyClearance.Guard.MOVES)
        .build();

    /** How long it passes over prey it gave up on as out of its reach, as a villager standing back from the shore. */
    private static final int GIVE_UP_TIME = 400;

    /**
     * Its target goals, which pass over prey it gave up on for a while: the nearest prey is often one it can't reach,
     * and taking it again at once kept it waiting on it while others stood within a leap.
     */
    private static class Prey<T extends EntityLivingBase> extends EntityAINearestTarget3D<EntityColossoteus, T> {

        Prey(String path, Class<T> type, int chance, java.util.function.Predicate<T> which) {
            super(path, NAV, type, chance, false, false, which);
        }

        @Override
        protected boolean canAttack(EntityLivingBase target) {
            return !mob.gaveUpOn(target) && super.canAttack(target);
        }
    }

    private final java.util.Map<Entity, Integer> givenUp = new java.util.WeakHashMap<>();
    private final AnimatableInstanceCache animationCache = GeckoLibUtil.createInstanceCache(this);
    /** What its goals ask of its motor, and what the motor asks of its travel. */
    private ColossoteusMotor.Depth swimDepth = ColossoteusMotor.Depth.DEEP;
    private Float aimPitch;
    public float swimVertical, swimThrust;
    public double waterCeiling = Double.POSITIVE_INFINITY, waterFloor = Double.NEGATIVE_INFINITY;
    private int biteCooldown, sonarCooldown, leapCooldown;
    /** Its answer to being shot from where it can't reach: see {@link ColossoteusGoals.Retreat}. */
    private final ColossoteusCombatRules.RangedPressure pressure = new ColossoteusCombatRules.RangedPressure();
    private EntityLivingBase shooter;
    private Vec3 threat;
    private boolean retreating, hitWhileRetreating;
    private int reengageTicks, quietTicks = ColossoteusCombatRules.RETREAT_TIME;
    private final EntityColossoteusPart[] bodyParts = new EntityColossoteusPart[ColossoteusRig.PARTS.length];
    /** Its stroke never damps below this: it still swims, its tail beating a fifth as far. */
    private static final float MIN_STROKE = .2F;
    /** Blocks behind its head it turns about: the middle of its head and body; its tail follows its path. */
    private static final double PIVOT = 2.7;
    /**
     * Its tail's three bones trail its body through the water, steering round blocks, rather than swing round with it:
     * from where its model's tail starts, as long and thick as its bones, each bending at most 35 degrees, and easing
     * back toward its model's own shape and beat. Its renderer fits the bones to these joints.
     */
    private final Tail tail = new Tail(8.8, 4.7, new double[] { 5.58, 5.56, 6.59 }, new double[] { 2.4, 1.9, .8 }, 35)
        .straightens(.15);
    private float stroke = 1, prevStroke = 1;
    /**
     * How much of its swim it shows, blended in from its still pose: all of it swimming, a tenth holding still, as it
     * needn't beat then.
     */
    private float beat = 1, prevBeat = 1;
    /** The front of its gape and the way its head faces, in the world, as its model had them after its last move. */
    private double[] mouth;
    /** The fullest stroke that lets it make the move or turn it was held up making this tick. */
    private float room = 1;
    public final ColossoteusTrace diagnostics = new ColossoteusTrace(this);
    private int animationTicks;
    private boolean noAI, announced, killedByLiving;
    private int animationServerAnchor, animationClientAnchor;
    private boolean animationClockAnchored;

    public EntityColossoteus(World world) {
        super(world);
        setSize(6, 4);
        for (int i = 0; i < bodyParts.length; i++)
            bodyParts[i] = new EntityColossoteusPart(this, ColossoteusRig.PARTS[i]);
        stepHeight = 1;
        experienceValue = 60;
        ignoreFrustumCheck = true; // The authored tail extends well outside its 6x4 gameplay collider.
        renderDistanceWeight = 8;
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataWatcher.addObject(20, (byte) 0);
        dataWatcher.addObject(21, 0);
        dataWatcher.addObject(22, (byte) 0);
        dataWatcher.addObject(23, 0);
        dataWatcher.addObject(24, 0F); // Exact server yaw/pitch: byte look packets cancel turns on position-only
                                       // updates.
        dataWatcher.addObject(25, 0F);
        dataWatcher.addObject(26, (byte) 0); // Server-selected trace identity; client replica UUIDs can differ.
        dataWatcher.addObject(27, 1F); // Its stroke, damped where its tail beat would hit the bed or the roof.
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(600);
        getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(20);
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(7);
        getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(40);
        getEntityAttribute(SharedMonsterAttributes.knockbackResistance).setBaseValue(1);
    }

    @Override
    public boolean isAIEnabled() {
        return true;
    }

    @Override
    public int getTotalArmorValue() {
        return 10;
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    protected void despawnEntity() {
        // Skip vanilla's twitchy >32-block random despawn. This mini-boss only despawns once every player is
        // beyond the configured range (0 = never), so it stays put while you fight and swim around it.
        if (worldObj.isRemote) return;
        int range = SeaMonstersConfig.colossoteusDespawnRange;
        if (range <= 0) return;
        net.minecraft.entity.player.EntityPlayer closest = worldObj.getClosestPlayerToEntity(this, -1D);
        if (closest != null && closest.getDistanceSqToEntity(this) > (double) range * range) setDead();
    }

    @Override
    public float getEyeHeight() {
        // The imported head is above the 6x4 movement box. Its old belly-height ray hit the bank itself.
        return 6;
    }

    @Override
    protected void fall(float distance) {} // No legacy beach/fall damage loops for this large swimmer.

    @Override
    protected String getLivingSound() {
        return "thalassophobia:entity.colossoteus.ambient";
    }

    @Override
    protected String getHurtSound() {
        return null;
    }

    @Override
    protected String getDeathSound() {
        return null;
    }

    public boolean isNoAI() {
        return noAI;
    }

    /**
     * Shortens its stroke to the fullest that lets it pose so, held up by its own beat in a move or turn; at its
     * shortest, if even that is held up, it keeps its stroke.
     */
    public void squeezeFor(BodyPose to) {
        BodyClearance<EntityColossoteus> clearance = BEHAVIOR.clearance();
        BodyPose now = clearance.pose(this);
        for (float s = stroke - .1F; s >= MIN_STROKE - 1e-4F; s -= .1F) {
            if (clearance.fits(this, to.withLift(s), clearance.measure(this, now.withLift(s)))) {
                room = Math.min(room, s);
                return;
            }
        }
    }

    /** Whether even its shortest beat can't swim a block on ahead: its nose is up against something. */
    public boolean noseBlocked() {
        BodyClearance<EntityColossoteus> clearance = BEHAVIOR.clearance();
        BodyPose now = clearance.pose(this)
            .withLift(MIN_STROKE);
        double yaw = Math.toRadians(rotationYaw);
        return !clearance.fits(this, now.moved(-Math.sin(yaw), 0, Math.cos(yaw)), clearance.measure(this, now));
    }

    /** How much of its swim's beat it shows, interpolated between ticks; see {@link #beat}. */
    public float beat(float partial) {
        return prevBeat + (beat - prevBeat) * partial;
    }

    /** How full its stroke is, 1 its own beat, interpolated between ticks; see {@link ColossoteusRig#sample}. */
    public float stroke(float partial) {
        return prevStroke + (stroke - prevStroke) * partial;
    }

    public int getActionAnimation() {
        return dataWatcher.getWatchableObjectByte(20);
    }

    public int getActionStart() {
        return dataWatcher.getWatchableObjectInt(21);
    }

    public int getPreviousAction() {
        return dataWatcher.getWatchableObjectByte(22);
    }

    public int getPreviousActionStart() {
        return dataWatcher.getWatchableObjectInt(23);
    }

    @Override
    public Entity[] getParts() {
        return bodyParts;
    }

    public EntityColossoteusPart[] getBodyParts() {
        return bodyParts;
    }

    @Override
    public World func_82194_d() {
        return worldObj;
    }

    @Override
    public boolean attackEntityFromPart(EntityDragonPart part, DamageSource source, float amount) {
        trace("PART_HIT", "part=" + part.field_146032_b + " projectile=" + source.isProjectile());
        return part instanceof EntityColossoteusPart && ((EntityColossoteusPart) part).getParent() == this
            && part.canBeCollidedWith()
            && attackEntityFrom(source, amount);
    }

    public void updateBodyParts() {
        if (bodyParts == null || bodyParts[0] == null) return;
        ColossoteusRig rig = ColossoteusRig.get();
        double[][] boxes = rig == null ? null : rig.bounds(rig.pose(this, 1), rotationYaw);
        for (int i = 0; i < bodyParts.length; i++) bodyParts[i].place(boxes == null ? null : boxes[i]);
    }

    @Override
    public void setPosition(double x, double y, double z) {
        super.setPosition(x, y, z);
        updateBodyParts();
    }

    /** Its tail, whose joints its renderer fits the model's tail bones to. */
    public Tail tail() {
        return tail;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        // Its tail from where its model has it now: easing toward its model's own shape and beat, trailing its path.
        // Its
        // gape, where it bites, from the same pose.
        ColossoteusRig rig = ColossoteusRig.get();
        if (rig == null) tail.update(this);
        else {
            ModelPose pose = rig.pose(this, 1, false);
            tail.update(this, rig.drawnTail(this, pose));
            mouth = rig.mouth(this, pose);
        }
        if (!worldObj.isRemote) {
            dataWatcher.updateObject(24, rotationYaw);
            dataWatcher.updateObject(25, rotationPitch);
            dataWatcher.updateObject(26, (byte) (diagnostics.enabled() ? 1 : 0));
        }
        updateBodyParts();
        if (diagnostics.enabled()) diagnostics.tick(diagnosticState());
    }

    @Override
    @cpw.mods.fml.relauncher.SideOnly(cpw.mods.fml.relauncher.Side.CLIENT)
    public void setPositionAndRotation2(double x, double y, double z, float yaw, float pitch, int steps) {
        if (diagnostics.enabled()) diagnostics.event(
            "PACKET",
            "destination=" + ColossoteusTrace.point(x, y, z)
                + " yaw="
                + yaw
                + " pitch="
                + pitch
                + " steps="
                + steps
                + " error="
                + ColossoteusTrace.point(x - posX, y - posY, z - posZ)
                + " yawError="
                + MathHelper.wrapAngleTo180_float(yaw - rotationYaw));
        // Vanilla still owns position interpolation. Orientation comes from the precise watched values below.
        super.setPositionAndRotation2(x, y, z, rotationYaw, rotationPitch, steps);
    }

    @Override
    public void writeSpawnData(ByteBuf buffer) {
        buffer.writeInt((int) worldObj.getTotalWorldTime());
        buffer.writeFloat(rotationYaw);
        buffer.writeFloat(rotationPitch);
        buffer.writeBoolean(diagnostics.enabled());
    }

    @Override
    public void readSpawnData(ByteBuf buffer) {
        animationServerAnchor = buffer.readInt();
        animationClientAnchor = ticksExisted;
        animationClockAnchored = true;
        rotationYaw = prevRotationYaw = renderYawOffset = prevRenderYawOffset = buffer.readFloat();
        rotationYawHead = prevRotationYawHead = rotationYaw;
        rotationPitch = prevRotationPitch = buffer.readFloat();
        dataWatcher.updateObject(24, rotationYaw);
        dataWatcher.updateObject(25, rotationPitch);
        dataWatcher.updateObject(26, (byte) (buffer.readBoolean() ? 1 : 0));
    }

    public double animationTime(float partial) {
        if (!worldObj.isRemote || !animationClockAnchored) return (int) worldObj.getTotalWorldTime() + (double) partial;
        return ColossoteusPresentation
            .animationTime(animationServerAnchor, animationClientAnchor, ticksExisted, partial);
    }

    /**
     * Which of its parts would sit in blocks at this heading, where its root is, one bit each: its body is far longer
     * than the box it moves by, and a turn sweeps the tail through whatever is beside it.
     */
    public int partsInBlocks(float yaw) {
        return partsInBlocks(yaw, rotationPitch);
    }

    /** {@link #partsInBlocks(float)} at a pitch too, which swings its tail up or down. */
    public int partsInBlocks(float yaw, float pitch) {
        return partsInBlocksAt(posX, posY, posZ, yaw, pitch);
    }

    /** {@link #partsInBlocks(float, float)} were its root at a point, posed as it is now. */
    public int partsInBlocksAt(double x, double y, double z, float yaw, float pitch) {
        return (int) BEHAVIOR.clearance()
            .blocked(this, new BodyPose(x, y, z, yaw, pitch, 0, stroke));
    }

    /**
     * Where its parts can be for a heading, pitch and stroke, the shape's lift: all its swim or idle loop sweeps them
     * through at that stroke, and its action's, and while it changes action the last one's, so its tail beat and its
     * bite keep clear of blocks too. One part a box, head and jaw first.
     */
    private static final class RigShape implements BodyShape<EntityColossoteus> {

        @Override
        public void parts(EntityColossoteus body, BodyPose pose, Parts out) {
            ColossoteusRig rig = ColossoteusRig.get();
            // Lunging, it rides up the bank, its chin and belly on it, as an orca does a beach.
            if (rig == null || body.isLunging()) return;
            boolean water = body.isInWater();
            double[][] bounds = rig.sweptBounds(ColossoteusRig.clip(0, water), pose.pitch, pose.yaw, pose.lift);
            int action = body.getActionAnimation(), previous = body.getPreviousAction();
            if (action != 0)
                union(bounds, rig.sweptBounds(ColossoteusRig.clip(action, water), pose.pitch, pose.yaw, pose.lift));
            if (previous != 0 && previous != action && body.animationTime(0) - body.getActionStart() < 4)
                union(bounds, rig.sweptBounds(ColossoteusRig.clip(previous, water), pose.pitch, pose.yaw, pose.lift));
            // Across, the pose it holds now, so it fits by banks as slim as it is; up and down, all its beat sweeps.
            float oldPitch = body.rotationPitch, oldPrevPitch = body.prevRotationPitch, oldStroke = body.stroke,
                oldPrevStroke = body.prevStroke;
            body.rotationPitch = body.prevRotationPitch = pose.pitch;
            body.stroke = body.prevStroke = pose.lift;
            // Its space is all its full beat sweeps, whether or not it shows it now.
            float oldBeat = body.beat, oldPrevBeat = body.prevBeat;
            body.beat = body.prevBeat = 1;
            double[][] posed;
            try {
                posed = rig.bounds(rig.pose(body, 1, false), pose.yaw);
            } finally {
                body.rotationPitch = oldPitch;
                body.prevRotationPitch = oldPrevPitch;
                body.stroke = oldStroke;
                body.prevStroke = oldPrevStroke;
                body.beat = oldBeat;
                body.prevBeat = oldPrevBeat;
            }
            // Head, jaw and body as posed; its tail where its path put it, up and down all its beat sweeps; its fins.
            for (int i = 0; i < 3; i++) front(out, bounds[i], posed[i]);
            body.tail.parts(pose, new double[][] { height(bounds[3]), height(bounds[4]), height(bounds[5]) }, out);
            for (int i = 6; i < 8; i++) front(out, bounds[i], posed[i]);
        }

        @Override
        public float lift(EntityColossoteus body) {
            return body.stroke;
        }

        /**
         * It turns about the middle of its head and body, its head swinging out as its body swings in; its tail
         * follows.
         */
        @Override
        public double pivot(EntityColossoteus body) {
            return PIVOT;
        }

        private static double[] height(double[] beat) {
            return beat == null ? null : new double[] { beat[1], beat[4] };
        }

        /** A part of its head or body: across as posed, up and down all its beat sweeps. */
        private static void front(Parts out, double[] beat, double[] now) {
            if (beat == null || now == null || !Double.isFinite(now[0]) || !Double.isFinite(now[5])) out.none();
            else out.add(now[0], beat[1], now[2], now[3], beat[4], now[5]);
        }

        private static void union(double[][] into, double[][] more) {
            for (int i = 0; i < into.length; i++) {
                if (more[i] == null) continue;
                if (into[i] == null) into[i] = more[i].clone();
                else for (int k = 0; k < 6; k++)
                    into[i][k] = k < 3 ? Math.min(into[i][k], more[i][k]) : Math.max(into[i][k], more[i][k]);
            }
        }
    }

    /** Whether swimming this far along its body, ahead or, negative, astern, would put a clear part in blocks. */
    public boolean wayBlocked(double distance) {
        double yaw = Math.toRadians(rotationYaw);
        return BEHAVIOR.clearance()
            .wayBlocked(this, -Math.sin(yaw) * distance, 0, Math.cos(yaw) * distance);
    }

    /** Gives up its prey as out of reach: its target goals pass over it for {@link #GIVE_UP_TIME} ticks. */
    public void giveUp(EntityLivingBase target) {
        if (target != null) givenUp.put(target, ticksExisted + GIVE_UP_TIME);
        traceCombat("GIVE_UP", "target=" + (target == null ? "none" : target.getEntityId()));
        setAttackTarget(null);
    }

    public boolean gaveUpOn(Entity target) {
        Integer until = givenUp.get(target);
        return until != null && ticksExisted < until;
    }

    public boolean isLunging() {
        return swimDepth == ColossoteusMotor.Depth.BREACH;
    }

    public void traceCombat(String event, String detail) {
        trace(event, detail);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        // ColossoteusRig samples the shared server-clock pose, including four-tick transitions. Rendering must
        // not start a separate tail animation when a late-tracking client first sees an existing adult.
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return animationCache;
    }

    public void playAction(int action, int duration) {
        if (worldObj.isRemote) return;
        if (getActionAnimation() != action) {
            dataWatcher.updateObject(22, (byte) getActionAnimation());
            dataWatcher.updateObject(23, getActionStart());
            dataWatcher.updateObject(21, (int) worldObj.getTotalWorldTime());
        }
        dataWatcher.updateObject(20, (byte) action);
        animationTicks = duration;
        trace("ANIMATION", "action=" + action + " duration=" + duration);
    }

    public void roar(boolean far) {
        if (worldObj.isRemote || !isEntityAlive()) return;
        playSound("thalassophobia:entity.colossoteus.roar_" + (far ? "far" : "near"), far ? 4 : 3, 1);
        playAction(ROAR, 60);
    }

    @Override
    public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
        announced = false;
        return super.onSpawnWithEgg(data);
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        prevStroke = stroke;
        prevBeat = beat;
        // Its full beat from three twentieths of a block a tick, or turning; it eases in quicker than it settles.
        double dx = posX - prevPosX, dy = posY - prevPosY, dz = posZ - prevPosZ;
        double moving = Math.sqrt(dx * dx + dy * dy + dz * dz)
            + Math.abs(MathHelper.wrapAngleTo180_float(rotationYaw - prevRotationYaw)) * .02;
        beat += MathHelper.clamp_float((float) MathHelper.clamp_double(moving / .15, .1, 1) - beat, -.02F, .05F);
        if (worldObj.isRemote) stroke = dataWatcher.getWatchableObjectFloat(27);
        else {
            // The fullest stroke that keeps its beat clear: cut back quickly near the bed or the roof, regained slowly.
            // Held up by its own beat, it beats shorter to get through.
            float fits = Math.min(
                room,
                BEHAVIOR.clearance()
                    .clearLift(this, 1, MIN_STROKE, 1, .1F));
            room = 1;
            stroke += MathHelper.clamp_float(fits - stroke, -.1F, .02F);
            dataWatcher.updateObject(27, stroke);
        }
        if (worldObj.isRemote) {
            rotationYaw = ColossoteusPresentation.followAngle(prevRotationYaw, dataWatcher.getWatchableObjectFloat(24));
            rotationPitch = ColossoteusPresentation
                .followAngle(prevRotationPitch, dataWatcher.getWatchableObjectFloat(25));
            return;
        }
        if (animationTicks > 0 && --animationTicks == 0) playAction(0, 0);
        if (biteCooldown > 0) biteCooldown--;
        if (sonarCooldown > 0) sonarCooldown--;
        if (leapCooldown > 0) leapCooldown--;
        if (reengageTicks > 0) reengageTicks--;
        if (quietTicks < ColossoteusCombatRules.RETREAT_TIME) quietTicks++;
        if (!announced && ticksExisted > 1) {
            announced = true;
            if (!noAI && isInWater() && getActionAnimation() == 0) roar(false);
        }
    }

    /** Bite whatever its goals lined up. Boats lose their hull and hand their riders half a bite. */
    public boolean bite(EntityLivingBase target, double reachSq) {
        if (worldObj.isRemote || target == null
            || target.worldObj != worldObj
            || !target.isEntityAlive()
            || target instanceof EntityPlayer && ((EntityPlayer) target).capabilities.isCreativeMode
            || mouthDistanceSq(target) > reachSq
            || !(isLunging() ? jawsSee(target) : canEntityBeSeen(target))) return false;
        Entity boat = ColossoteusBoatCombat.boat(target);
        boolean accepted = boat != null ? ColossoteusBoatCombat.bite(this, boat)
            : target.attackEntityFrom(
                DamageSource.causeMobDamage(this),
                (float) getEntityAttribute(SharedMonsterAttributes.attackDamage).getAttributeValue());
        if (accepted) playAction(BITE, 16);
        trace("BITE", "target=" + target.getEntityId() + " accepted=" + accepted);
        return accepted;
    }

    /**
     * Breaching, it bites what its jaws can see from over the bank. Its eyes, high on its root, can still be under the
     * bank's edge then, where the bank hides the shore.
     */
    private boolean jawsSee(Entity target) {
        return worldObj.rayTraceBlocks(
            Vec3.createVectorHelper(mouthX(), mouthY(), mouthZ()),
            Vec3.createVectorHelper(target.posX, target.posY + target.getEyeHeight(), target.posZ),
            false) == null;
    }

    /**
     * The front of its gape, where it bites, as its model has it after its last move; three blocks ahead without one.
     */
    public double mouthX() {
        return mouth != null ? mouth[0] : posX - Math.sin(Math.toRadians(rotationYaw)) * 3;
    }

    public double mouthY() {
        return mouth != null ? mouth[1] : posY + 4;
    }

    public double mouthZ() {
        return mouth != null ? mouth[2] : posZ + Math.cos(Math.toRadians(rotationYaw)) * 3;
    }

    /**
     * Whether its jaws are on prey: the front of its gape within {@link ColossoteusCombatRules#JAW_REACH} of them, and
     * they before its face rather than under its chin or by its side.
     */
    public boolean jawsOn(Entity target) {
        double r = ColossoteusCombatRules.JAW_REACH, mx = mouthX(), my = mouthY(), mz = mouthZ();
        AxisAlignedBB box = target.boundingBox;
        if (mx < box.minX - r || mx > box.maxX + r
            || my < box.minY - r
            || my > box.maxY + r
            || mz < box.minZ - r
            || mz > box.maxZ + r) return false;
        if (mouth == null) return true;
        double cx = (box.minX + box.maxX) / 2 - mx, cy = (box.minY + box.maxY) / 2 - my,
            cz = (box.minZ + box.maxZ) / 2 - mz;
        return cx * mouth[3] + cy * mouth[4] + cz * mouth[5] >= -.5;
    }

    public double mouthDistanceSq(EntityLivingBase target) {
        Entity boat = ColossoteusBoatCombat.boat(target);
        if (boat != null) return ColossoteusBoatCombat.mouthDistanceSq(this, boat);
        // To the middle of the prey, which its jaws close on, rather than its feet.
        double dx = target.posX - mouthX(), dy = target.posY + target.height / 2 - mouthY(),
            dz = target.posZ - mouthZ();
        return dx * dx + dy * dy + dz * dz;
    }

    @Override
    public void moveEntityWithHeading(float strafe, float forward) {
        if (worldObj.isRemote) {
            motionX = motionY = motionZ = 0;
            updateGait();
            return;
        }
        // Lunging, it never climbs out onto the bank, whose edge it stops at; swimming, it noses over a block.
        stepHeight = isLunging() ? 0 : 1;
        if (isInWater() || isLunging()) {
            // 1.7 zeros sub-.005 residual motion before travel. Restore neutral buoyancy instead of adding
            // .005 anew every idle tick (which would turn that legacy cutoff into a permanent upward drift).
            if (!noAI) motionY = Math.abs(motionY) < .005 ? 0 : motionY + .005;
            float up = noAI ? 0 : swimVertical * .98F;
            if (noAI) strafe = forward = 0;
            double norm = Math.max(1, Math.sqrt(strafe * strafe + up * up + forward * forward));
            double burst = isLunging() ? 1.8 : 1;
            double acceleration = industries.angelic.mobrewindseamonsters.common.entity.ai.ColossoteusCombatRules.SWIM_ACCEL
                * swimThrust
                * burst
                / norm;
            double yaw = Math.toRadians(rotationYaw);
            // A long fish swims along its body axis, including reverse withdrawal; it does not strafe like a boat.
            double axial = -motionX * Math.sin(yaw) + motionZ * Math.cos(yaw);
            motionX = -Math.sin(yaw) * axial;
            motionZ = Math.cos(yaw) * axial;
            strafe = 0;
            motionX += (strafe * Math.cos(yaw) - forward * Math.sin(yaw)) * acceleration;
            motionZ += (forward * Math.cos(yaw) + strafe * Math.sin(yaw)) * acceleration;
            motionY += up * acceleration;
            if (!noAI && motionY > 0) motionY = Math.min(motionY, Math.max(0, waterCeiling - posY));
            if (!noAI && motionY < 0) motionY = Math.max(motionY, Math.min(0, waterFloor - posY));
            // Its body is far bigger than the box it moves by. Behavioral keeps its parts from passing through walls
            // across; in water nothing holds it up, so it keeps them from passing through the floor and roof too.
            BodyClearance<EntityColossoteus> clearance = BEHAVIOR.clearance();
            if (motionY != 0 && clearance.wayBlocked(this, 0, motionY, 0)) {
                squeezeFor(
                    clearance.pose(this)
                        .moved(0, motionY, 0));
                motionY = 0;
            }
            if ((motionX != 0 || motionZ != 0) && clearance.wayBlocked(this, motionX, 0, motionZ)) squeezeFor(
                clearance.pose(this)
                    .moved(motionX, 0, motionZ));
            moveEntity(motionX, motionY, motionZ);
            // A bank may cancel only one world axis. Do not retain the other axis as a sideways wall-slide.
            if (isCollidedHorizontally) motionX = motionZ = 0;
            motionX *= .8;
            motionZ *= .8;
            motionY = motionY * .8 - (noAI ? 0 : .005);
        } else {
            // Stranded, a fish this big only flops back toward the water, slowly, whatever its swim asks: its swim's
            // drive on land would slide it off at a run.
            float speed = getAIMoveSpeed();
            setAIMoveSpeed(Math.min(speed, .08F));
            super.moveEntityWithHeading(noAI ? 0 : strafe, noAI ? 0 : forward);
            setAIMoveSpeed(speed);
        }
        updateGait();
    }

    private void updateGait() {
        double dx = posX - prevPosX, dz = posZ - prevPosZ;
        prevLimbSwingAmount = limbSwingAmount;
        limbSwingAmount += (Math.min(1, Math.sqrt(dx * dx + dz * dz) * 4) - limbSwingAmount) * .4F;
        limbSwing += limbSwingAmount;
    }

    @Override
    protected float func_110146_f(float yaw, float limb) {
        renderYawOffset = rotationYawHead = rotationYaw;
        prevRenderYawOffset = prevRotationYawHead = prevRotationYaw;
        return limb;
    }

    @Override
    @cpw.mods.fml.relauncher.SideOnly(cpw.mods.fml.relauncher.Side.CLIENT)
    public void setRotationYawHead(float ignored) {
        rotationYawHead = rotationYaw;
        prevRotationYawHead = prevRotationYaw;
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (diagnostics.enabled()) trace(
            "DAMAGE_REQUEST",
            "type=" + source.getDamageType()
                + " amount="
                + amount
                + " projectile="
                + source.isProjectile()
                + " attacker="
                + diagnostics.subject(source.getEntity())
                + " direct="
                + diagnostics.subject(source.getSourceOfDamage())
                + " hp="
                + getHealth()
                + " hurtResistant="
                + hurtResistantTime
                + " "
                + diagnosticState());
        if (source == DamageSource.drown || source == DamageSource.fall) {
            trace("DAMAGE_IGNORED", source.getDamageType());
            return false;
        }
        float before = getHealth();
        boolean accepted = super.attackEntityFrom(source, amount);
        if (accepted && isEntityAlive()) playSound("thalassophobia:entity.colossoteus.hurt", 3, 1);
        if (!worldObj.isRemote && accepted
            && isEntityAlive()
            && getHealth() < before
            && source.isProjectile()
            && source.getEntity() instanceof EntityLivingBase) rangedHit((EntityLivingBase) source.getEntity());
        if (diagnostics.enabled()) trace(
            "DAMAGE_RESULT",
            "accepted=" + accepted
                + " healthLost="
                + (before - getHealth())
                + " hp="
                + getHealth()
                + " "
                + diagnosticState());
        return accepted;
    }

    @Override
    public void onDeath(DamageSource source) {
        killedByLiving = source.getEntity() instanceof EntityLivingBase;
        super.onDeath(source);
        playSound("thalassophobia:entity.colossoteus.dies", 2, 1);
    }

    @Override
    protected void dropFewItems(boolean playerKill, int looting) {
        if (!playerKill && !killedByLiving) return;
        if (playerKill) {
            dropItem(SeaMonstersItems.COLOSSOTEUS_SONAR_ORGAN, 1);
            dropItem(SeaMonstersItems.COLOSSOTEUS_FOSSIL, 1);
        }
        dropItem(SeaMonstersItems.THALASSOPHOBIA_RAW_FISH, playerKill ? 13 : 8);
    }

    public int breakFragileBlocks() {
        if (worldObj.isRemote || !SeaMonstersConfig.colossoteusBlockBreaking
            || !worldObj.getGameRules()
                .getGameRuleBooleanValue("mobGriefing"))
            return 0;
        int changed = 0, cx = MathHelper.floor_double(posX), cy = MathHelper.floor_double(posY),
            cz = MathHelper.floor_double(posZ);
        for (int x = cx - 5; x <= cx + 5; x++)
            for (int y = cy - 1; y <= cy + 8; y++) for (int z = cz - 5; z <= cz + 5; z++) {
                if (!worldObj.blockExists(x, y, z) || worldObj.getTileEntity(x, y, z) != null) continue;
                Block block = worldObj.getBlock(x, y, z);
                Material material = block.getMaterial();
                if (block.getBlockHardness(worldObj, x, y, z) < 0
                    || !(material == Material.glass || material == Material.wood
                        || material == Material.leaves
                        || material == Material.ice
                        || block == Blocks.iron_bars
                        || block == Blocks.stonebrick))
                    continue;
                if (block.canEntityDestroy(worldObj, x, y, z, this) && worldObj.setBlockToAir(x, y, z)) changed++;
            }
        if (changed > 0) trace("BREAK", "count=" + changed);
        return changed;
    }

    @Override
    public boolean getCanSpawnHere() {
        return ThirdPartyAssets.has("thalassophobia") && SeaMonstersConfig.enableColossoteusSpawning
            && worldObj.difficultySetting != net.minecraft.world.EnumDifficulty.PEACEFUL
            && worldObj.checkNoEntityCollision(boundingBox)
            && worldObj.getCollidingBoundingBoxes(this, boundingBox)
                .isEmpty()
            && worldObj
                .getBlock(MathHelper.floor_double(posX), MathHelper.floor_double(posY), MathHelper.floor_double(posZ))
                .getMaterial() == Material.water
            && worldObj
                .getBlock(
                    MathHelper.floor_double(posX),
                    MathHelper.floor_double(posY + 1),
                    MathHelper.floor_double(posZ))
                .getMaterial() == Material.water;
    }

    @Override
    public int getMaxSpawnedInChunk() {
        return 1;
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setBoolean("NoAI", noAI);
        tag.setBoolean("Announced", announced);
        tag.setInteger("ColossoteusSonarCooldown", sonarCooldown);
        tag.setBoolean("TraceColossoteus", diagnostics.enabled());
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        noAI = tag.getBoolean("NoAI");
        Hosts.setNoAI(this, noAI);
        announced = tag.getBoolean("Announced");
        setSonarCooldown(tag.getInteger("ColossoteusSonarCooldown"));
        animationTicks = 0;
        dataWatcher.updateObject(20, (byte) 0);
    }

    // ---- what its goals and motor share --------------------------------

    public ColossoteusMotor.Depth swimDepth() {
        return swimDepth;
    }

    public void setSwimDepth(ColossoteusMotor.Depth depth) {
        swimDepth = depth;
    }

    /** The pitch its nose aims at while it swims, as for a sonar charge, or null for where it swims. */
    public Float aimPitch() {
        return aimPitch;
    }

    public void aim(Float pitch) {
        aimPitch = pitch;
    }

    public int biteCooldown() {
        return biteCooldown;
    }

    public void setBiteCooldown(int ticks) {
        biteCooldown = ticks;
    }

    public int leapCooldown() {
        return leapCooldown;
    }

    public void setLeapCooldown(int ticks) {
        leapCooldown = ticks;
    }

    public int sonarCooldown() {
        return sonarCooldown;
    }

    public void setSonarCooldown(int ticks) {
        sonarCooldown = MathHelper.clamp_int(ticks, 0, ColossoteusCombatRules.SONAR_COOLDOWN);
    }

    /** A sonar charge broken off: it waits at least two seconds for the next. */
    public void cancelSonar() {
        sonarCooldown = Math.max(40, sonarCooldown);
    }

    /** True when the root sits too near the surface to submerge the body, in shallows or beached on a shelf. */
    public boolean isBeachedShallow() {
        double surface = ColossoteusMotor.surface(this, posX, posZ);
        if (Double.isFinite(surface) && posY > surface - 5) return true;
        // Resting on a shelf well above the depth it wants: it can't sink through rock and would lie with its head
        // out.
        return isCollidedVertically && posY > waterCeiling + 2;
    }

    /** Every damaging arrow or other projectile that lands. */
    private void rangedHit(EntityLivingBase attacker) {
        if (noAI || attacker == this || !eligible(attacker)) return;
        shooter = attacker;
        threat = Vec3.createVectorHelper(attacker.posX, attacker.posY, attacker.posZ);
        quietTicks = 0;
        // A foe who comes into the water gets a fight, not another flight.
        if (ColossoteusCombatRules
            .swimmerEndsRetreat(true, ColossoteusBoatCombat.aquatic(attacker), getDistanceSqToEntity(attacker))) {
            pressure.reset();
            if (retreating) retreating = false;
            else {
                reengageTicks = ColossoteusCombatRules.REENGAGE_TIME;
                setAttackTarget(attacker);
            }
            return;
        }
        if (retreating) {
            hitWhileRetreating = true;
            return;
        }
        if (pressure.record(worldObj.getTotalWorldTime())) {
            retreating = true;
            reengageTicks = 0;
        }
    }

    public boolean retreatRequested() {
        return retreating;
    }

    /** Whether it was shot again since last asked, while fleeing. */
    public boolean consumeRangedHitDuringRetreat() {
        boolean hit = hitWhileRetreating;
        hitWhileRetreating = false;
        return hit;
    }

    /** The flight is over: it comes back for the shooter for the next thirty seconds. */
    public void finishRetreat() {
        pressure.reset();
        retreating = hitWhileRetreating = false;
        reengageTicks = ColossoteusCombatRules.REENGAGE_TIME;
        if (eligible(shooter)) setAttackTarget(shooter);
        traceCombat("RETREAT_END", "shooter=" + (shooter == null ? -1 : shooter.getEntityId()));
    }

    /** The shooter it is coming back for, while it still is and they are within 256 blocks. */
    public EntityLivingBase reengageTarget() {
        return reengageTicks > 0 && !retreating && eligible(shooter) && getDistanceSqToEntity(shooter) <= 256 * 256
            ? shooter
            : null;
    }

    public EntityLivingBase shooter() {
        return eligible(shooter) ? shooter : null;
    }

    public Vec3 threat() {
        if (eligible(shooter)) threat = Vec3.createVectorHelper(shooter.posX, shooter.posY, shooter.posZ);
        return threat;
    }

    public int quietTicks() {
        return quietTicks;
    }

    private boolean eligible(EntityLivingBase target) {
        return target != null && target.worldObj == worldObj
            && target.isEntityAlive()
            && (!(target instanceof EntityPlayer) || !((EntityPlayer) target).capabilities.isCreativeMode);
    }

    public String diagnosticState() {
        return "depth=" + swimDepth
            + " aim="
            + aimPitch
            + " forward="
            + moveForward
            + " vertical="
            + swimVertical
            + " thrust="
            + swimThrust
            + " ceiling="
            + waterCeiling
            + " floor="
            + waterFloor
            + " sonarCooldown="
            + sonarCooldown
            + " biteCooldown="
            + biteCooldown
            + " leapCooldown="
            + leapCooldown
            + " retreating="
            + retreating
            + " reengage="
            + reengageTicks
            + " shooter="
            + diagnostics.subject(shooter);
    }

    private void trace(String event, String detail) {
        diagnostics.event(event, detail);
    }
}
