package industries.angelic.mobrewindseamonsters.common.entity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.IEntityMultiPart;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.boss.EntityDragonPart;
import net.minecraft.entity.monster.EntityMob;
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
import industries.angelic.behavioral.core.steer.Chain;
import industries.angelic.behavioral.core.tune.Relation;
import industries.angelic.behavioral.core.tune.Tuning;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.behavioral.entity.body.BodyClearance;
import industries.angelic.behavioral.entity.body.BodyPose;
import industries.angelic.behavioral.entity.body.BodyShape;
import industries.angelic.behavioral.entity.body.PosableBones;
import industries.angelic.behavioral.entity.body.Tail;
import industries.angelic.behavioral.entity.nav.NavProfile;
import industries.angelic.behavioral.entity.tune.Selectors;
import industries.angelic.behavioral.host.Hosts;
import industries.angelic.mobrewindseamonsters.MobRewindSeaMonsters;
import industries.angelic.mobrewindseamonsters.common.OceanEffects;
import industries.angelic.mobrewindseamonsters.common.entity.ai.ColossoteusCombatRules;
import industries.angelic.mobrewindseamonsters.common.entity.ai.ColossoteusGoals;
import industries.angelic.mobrewindseamonsters.common.entity.ai.ColossoteusMotor;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;
import industries.angelic.mobrewindseamonsters.config.SeaMonstersConfig;
import industries.angelic.mobrewindseamonsters.thirdparty.ThirdPartyAssets;
import io.netty.buffer.ByteBuf;

/** Original 1.7.10 implementation. Geometry, animations and sounds come only from the user's original jar. */
public final class EntityColossoteus extends EntityMob
    implements GeoEntity, IEntityMultiPart, IEntityAdditionalSpawnData, PosableBones, Chain.Room {

    public static final int ROAR = 1, BITE = 2, SONAR = 3;
    /**
     * Its box covers its head and body, its jaw and folded fins at the bottom of it: 6 across and 9 tall. Its tail and
     * its fins spread reach beyond, and its back rides a little over it at its full stroke; its parts' clearance keeps
     * those out of blocks.
     */
    public static final float WIDTH = 6, HEIGHT = 9;

    /**
     * It swims through water deep enough to keep its whole body under, holding its depth unless the bed or the way
     * makes it change, on turns no tighter than it makes them at a cruise, 1.5 degrees a tick, and where it has no room
     * for those it turns on the spot about its middle, backing up only with its nose in a corner, never backing and
     * filling; it keeps to the middle of channels. Its head and body, with its fins folded along its flanks as it folds
     * them by banks, are checked against banks as it plans; its tail follows its path. Cruising deep, it is planned
     * 14 blocks down, as its motor holds it; risen to engage prey in the water, 10.5.
     */
    private static NavProfile nav(int under) {
        return NavProfile.of(
            Level.of(Free.swimmer())
                .under(under))
            .withBudget(1500, 150)
            .turning(8, true)
            .spinning()
            .rigid(Footprint.of(3.4, 11.9, 3.6))
            .roomy(6, 0, 1);
    }

    // Its box is planned 10 cells tall, as a body 9 tall may stand across 10: its root 14 under the surface leaves 4
    // cells of water over it, 10.5 under leaves 1.
    private static final NavProfile NAV = nav(4)
        .<EntityColossoteus>whenever(mob -> mob.swimDepth() != ColossoteusMotor.Depth.DEEP, nav(1));

    /** Its tuning: {@code config/behavioral/mobrewindseamonsters/colossoteus.json}. */
    public static final Tuning TUNING = Tuning.of(MobRewindSeaMonsters.MODID, "colossoteus");
    /** What it hunts; a pack can change it in its tuning file. */
    public static final Relation HUNTS = TUNING.relation("hunts", "player", "Villager");

    public static final Behavior<EntityColossoteus> BEHAVIOR = Behavior.builder(
        Nodes.parallel(
            "ai",
            ModernGoals.<EntityColossoteus>targetSelector()
                .add(1, "hurtBy", p -> new TargetGoals.HurtBy<>(p, NAV, false))
                // What it hunts, as its tuning file has it: by default players and villagers, not in the original.
                .add(2, "prey", p -> new Prey(p) {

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
                .build(),
            ModernGoals.<EntityColossoteus>goalSelector()
                .add(0, "escapeShallows", p -> new ColossoteusGoals.EscapeShallows(p, NAV))
                .add(1, "retreat", p -> new ColossoteusGoals.Retreat(p, NAV))
                .add(2, "leap", p -> new ColossoteusGoals.Leap(p, NAV))
                .add(3, "sonar", p -> new ColossoteusGoals.Sonar(p, NAV))
                .add(4, "hunt", p -> new ColossoteusGoals.Hunt(p, NAV))
                .add(5, "comeBack", p -> new ColossoteusGoals.ComeBack(p, NAV))
                .add(6, "wander", p -> new ColossoteusGoals.Wander(p, NAV))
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
    private static class Prey extends EntityAINearestTarget3D<EntityColossoteus, EntityLivingBase> {

        Prey(String path) {
            super(path, NAV, EntityLivingBase.class, 10, false, false, target -> Selectors.in(HUNTS, target));
        }

        @Override
        protected boolean canAttack(EntityLivingBase target) {
            return target != mob && !mob.gaveUpOn(target) && super.canAttack(target);
        }

        private EntityLivingBase rower;
        private int looksAt;

        /**
         * A boat on the water it notices from {@link #BOAT_NOTICE} blocks, at its next look twice a second: a hull
         * cutting the surface carries further than a swimmer, and at a boat's speed its one in ten chance to notice
         * prey let a boat by more often than not.
         */
        @Override
        public boolean canUse() {
            rower = null;
            // Its own count: its target goals aren't asked every tick.
            if (mob.ticksExisted >= looksAt) {
                looksAt = mob.ticksExisted + 10;
                double best = BOAT_NOTICE * BOAT_NOTICE;
                for (Object o : mob.worldObj.playerEntities) {
                    EntityPlayer player = (EntityPlayer) o;
                    double distance = mob.getDistanceSqToEntity(player);
                    if (distance > best || ColossoteusBoatCombat.boat(player) == null
                        || !Selectors.in(HUNTS, player)
                        || !canAttack(player)) continue;
                    best = distance;
                    rower = player;
                }
                if (rower != null) return true;
            }
            return super.canUse();
        }

        @Override
        public void start() {
            EntityLivingBase noticed = rower;
            super.start();
            if (noticed != null) mob.setAttackTarget(noticed);
        }

        /**
         * Prey in the water it has taken up it keeps after well past where it notices prey: turning its long body round
         * takes it seconds, and a boat rowed off is past its notice by then, though it swims twice as fast.
         */
        @Override
        public boolean canContinueToUse() {
            EntityLivingBase target = mob.getAttackTarget();
            if (target == null || !target.isEntityAlive()
                || target instanceof EntityPlayer && ((EntityPlayer) target).capabilities.disableDamage) return false;
            if (!ColossoteusBoatCombat.aquatic(target)) return super.canContinueToUse();
            return mob.getDistanceSqToEntity(target) <= CHASE_RANGE * CHASE_RANGE;
        }
    }

    /** Its growls, three of them, which it also gives when hurt, at their own pitch then. */
    public static final String BITE_SOUND = "thalassophobia:entity.colossoteus.hurt";

    /** How far off it notices a boat with prey in it, blocks. */
    public static final double BOAT_NOTICE = 64;

    /** How far it keeps after prey in the water it has taken up, blocks; it notices prey within 40. */
    public static final double CHASE_RANGE = 96;

    private final java.util.Map<Entity, Integer> givenUp = new java.util.WeakHashMap<>();
    /** Where it gave up prey, and until when it passes over prey there. */
    private final java.util.List<double[]> givenUpAt = new java.util.ArrayList<>();
    /** How near where it gave up prey other prey is passed over too, blocks. */
    private static final double GIVE_UP_REACH = 16;
    private final AnimatableInstanceCache animationCache = GeckoLibUtil.createInstanceCache(this);
    /** What its goals ask of its motor, and what the motor asks of its travel. */
    private ColossoteusMotor.Depth swimDepth = ColossoteusMotor.Depth.DEEP;
    private Float aimPitch;
    public float swimVertical, swimThrust;
    public double waterCeiling = Double.POSITIVE_INFINITY, waterFloor = Double.NEGATIVE_INFINITY;
    /** The height its hunt wants its root at to close its jaws on prey in the water this tick, or NaN. */
    public double strikeY = Double.NaN;
    private int biteCooldown, sonarCooldown, leapCooldown;
    /** Its answer to being shot from where it can't reach: see {@link ColossoteusGoals.Retreat}. */
    private EntityLivingBase shooter;
    private Vec3 threat;
    private boolean retreating, hitWhileRetreating;
    /** Where it was when shot from out of its reach, and the ticks left to come back there after its retreat. */
    private Vec3 shotAt;
    private int comeBackTicks;
    private final EntityColossoteusPart[] bodyParts = new EntityColossoteusPart[ColossoteusRig.PARTS.length];
    /** Its stroke never damps below this: it still swims, its tail beating a fifth as far. */
    private static final float MIN_STROKE = .2F;
    /** Blocks behind its head it turns about: the middle of its head and body; its tail follows its path. */
    private static final double PIVOT = 2.7;
    /**
     * Its tail's three bones trail its body through the water, steering round blocks, rather than swing round with it:
     * from where its model's tail starts, as long and thick as its bones, the last as wide as its flukes, each bending
     * at
     * most 35 degrees, and easing
     * back toward its model's own shape and beat. Its renderer fits the bones to these joints.
     */
    private final Tail tail = new Tail(8.8, 7.2, new double[] { 5.58, 5.56, 6.59 }, new double[] { 2.4, 1.9, 1.6 }, 35)
        .straightens(.15);
    private float stroke = 1, prevStroke = 1;
    /** Blend from the idle pose to the moving stroke independently of clearance. */
    private float beat, prevBeat;
    /** How far its fins are folded flat along its flanks, 0 spread and 1 flat, and how far it wants them. */
    private float fold, prevFold, foldWanted;
    /**
     * Blocks from its spread fins at which a bank makes it fold them, and that it wants clear of them before it spreads
     * them again, so they never spread into a bank they just folded for.
     */
    private static final double FIN_NEAR = 2, FIN_CLEAR = 3.5;
    /** How long its fins take to fold or spread, ticks. */
    private static final int FOLD_TICKS = 20;
    /** How far it gets in that time setting off from rest, blocks. */
    private static final double FOLD_WAY = 10;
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
        setSize(WIDTH, HEIGHT);
        for (int i = 0; i < bodyParts.length; i++)
            bodyParts[i] = new EntityColossoteusPart(this, ColossoteusRig.PARTS[i]);
        stepHeight = 1;
        experienceValue = 60;
        ignoreFrustumCheck = true; // Its tail extends well outside its box.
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
        dataWatcher.addObject(28, 0F); // How far its fins are folded.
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
        if (worldObj.isRemote || isNoDespawnRequired() || hasCustomNameTag()) return;
        int range = SeaMonstersConfig.colossoteusDespawnRange;
        if (range <= 0) return;
        net.minecraft.entity.player.EntityPlayer closest = worldObj.getClosestPlayerToEntity(this, -1D);
        if (closest != null && closest.getDistanceSqToEntity(this) > (double) range * range) setDead();
    }

    @Override
    public float getEyeHeight() {
        // Its head is at the top of its box. A ray from its belly's height hit the bank itself.
        return 8.5F;
    }

    @Override
    protected void fall(float distance) {} // No legacy beach/fall damage loops for this large swimmer.

    /**
     * Its sounds come from the part of it that shares the listener's side of the water. Vanilla plays a mob's sounds
     * at its feet, which are under water while its head is out, and a surface takes nearly all of a sound that
     * crosses it. So each listener gets the sound where {@link ColossoteusCombatRules#soundY} puts it for them.
     */
    @Override
    public void playSound(String name, float volume, float pitch) {
        if (worldObj.isRemote) {
            super.playSound(name, volume, pitch);
            return;
        }
        net.minecraftforge.event.entity.PlaySoundAtEntityEvent event = new net.minecraftforge.event.entity.PlaySoundAtEntityEvent(
            this,
            name,
            volume,
            pitch);
        if (net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(event)) return;
        double surface = ColossoteusMotor.surface(this, posX, posZ), range = volume > 1 ? 16 * volume : 16;
        for (Object each : worldObj.playerEntities) {
            if (!(each instanceof net.minecraft.entity.player.EntityPlayerMP)) continue;
            net.minecraft.entity.player.EntityPlayerMP player = (net.minecraft.entity.player.EntityPlayerMP) each;
            double y = ColossoteusCombatRules
                .soundY(boundingBox.minY, boundingBox.maxY, surface, player.isInsideOfMaterial(Material.water));
            if (player.playerNetServerHandler == null || player.getDistanceSq(posX, y, posZ) >= range * range) continue;
            player.playerNetServerHandler.sendPacket(
                new net.minecraft.network.play.server.S29PacketSoundEffect(event.name, posX, y, posZ, volume, pitch));
        }
    }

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

    /**
     * Whether a block on ahead only its fins would be in blocks, and they aren't folded flat yet: it then folds them
     * and keeps them folded two seconds, by when it is in the channel that keeps them so.
     */
    public boolean foldsToPass() {
        if (fold >= 1) return false;
        long ahead = partsBlockedAhead();
        if (ahead == 0 || (ahead & ~FINS) != 0) return false;
        foldHeld = 40;
        return true;
    }

    /** Its fins among its parts. */
    private static final long FINS = 1 << 9 | 1 << 10;
    /** Ticks its fins stay folded whatever is near, after folding to pass. */
    private int foldHeld;

    /** For its trace: which parts a block on ahead would put in blocks, at its shortest beat, one bit each. */
    public long partsBlockedAhead() {
        BodyClearance<EntityColossoteus> clearance = BEHAVIOR.clearance();
        BodyPose now = clearance.pose(this)
            .withLift(MIN_STROKE);
        double yaw = Math.toRadians(rotationYaw);
        return clearance.blocked(this, now.moved(-Math.sin(yaw), 0, Math.cos(yaw)));
    }

    /**
     * Its gape were it pitched so with its swim as it is now, as {@link ColossoteusRig#mouthAt}; null without its rig.
     * Worked out once a tick for each pitch, as its lunge asks from many spots.
     */
    public double[] gapeAt(float pitch) {
        ColossoteusRig rig = ColossoteusRig.get();
        if (rig == null) return null;
        if (gapesTick != ticksExisted) {
            gapes.clear();
            gapesTick = ticksExisted;
        }
        return gapes.computeIfAbsent(pitch, p -> rig.mouthAt(this, p));
    }

    private final java.util.Map<Float, double[]> gapes = new java.util.HashMap<>();
    private int gapesTick = -1;

    /** How far its fins are folded flat along its flanks, 0 spread and 1 flat, interpolated between ticks. */
    public float finFold(float partial) {
        return prevFold + (fold - prevFold) * partial;
    }

    /** Whether anything solid is within {@code margin} blocks across of its fins, were they spread as it swims now. */
    private boolean finsCrowded(double margin) {
        ColossoteusRig rig = ColossoteusRig.get();
        if (rig == null) return false;
        float oldFold = fold, oldPrevFold = prevFold;
        fold = prevFold = 0;
        double[][] bounds;
        try {
            bounds = rig.bounds(rig.pose(this, 1, false), rotationYaw);
        } finally {
            fold = oldFold;
            prevFold = oldPrevFold;
        }
        for (int part = 6; part < 8; part++) {
            double[] b = bounds[part];
            if (!Double.isFinite(b[0])) continue;
            // And along its way, as far as it swims in the second its fins take to fold, or setting off, as far as
            // it gets in that second from rest: at speed it would be at a river's mouth with them still spread.
            double wayX = motionX * FOLD_TICKS, wayZ = motionZ * FOLD_TICKS;
            if (moveForward > 0 && wayX * wayX + wayZ * wayZ < FOLD_WAY * FOLD_WAY) {
                wayX = -Math.sin(Math.toRadians(rotationYaw)) * FOLD_WAY;
                wayZ = Math.cos(Math.toRadians(rotationYaw)) * FOLD_WAY;
            }
            int x0 = MathHelper.floor_double(posX + b[0] - margin + Math.min(0, wayX)),
                x1 = MathHelper.floor_double(posX + b[3] + margin + Math.max(0, wayX));
            int y0 = MathHelper.floor_double(posY + b[1]), y1 = MathHelper.floor_double(posY + b[4]);
            int z0 = MathHelper.floor_double(posZ + b[2] - margin + Math.min(0, wayZ)),
                z1 = MathHelper.floor_double(posZ + b[5] + margin + Math.max(0, wayZ));
            for (int x = x0; x <= x1; x++)
                for (int z = z0; z <= z1; z++) for (int y = y0; y <= y1; y++) if (worldObj.getBlock(x, y, z)
                    .getMaterial()
                    .blocksMovement()) return true;
        }
        return false;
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

    private double tailSurface = Double.POSITIVE_INFINITY;

    /** Keep the joints underwater even on the reversing stroke. If a breach lifted the root, bend back down. */
    @Override
    public boolean clear(int segment, double ax, double ay, double az, double bx, double by, double bz) {
        return by < Math.max(tailSurface, ay - 1);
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
        tailSurface = isInWater() ? ColossoteusMotor.surface(this, posX, posZ) : Double.POSITIVE_INFINITY;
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
     * {@link #partsInBlocksAt} as it would be there doing an action, as its hunt plans where to wait (0, swimming) and
     * its lunge plans for the bite it will make: its clearance holds the action's sweep then, its fins folded, as
     * it holds them by a bank, and its stroke at its shortest, as it shortens it wherever its full beat has no room.
     */
    public int partsInBlocksAt(double x, double y, double z, float yaw, float pitch, int action) {
        planning = action;
        try {
            return (int) BEHAVIOR.clearance()
                .blocked(this, new BodyPose(x, y, z, yaw, pitch, 0, MIN_STROKE));
        } finally {
            planning = -1;
        }
    }

    /** The action its parts are checked for while a lunge plans, or -1 for the one it is doing. */
    private int planning = -1;

    /** Its parts' slabs for a pitch, stroke and clips, which its clearance asks for many times a tick. */
    private static final class SlabCache {

        List<TreeMap<Integer, double[]>> beat, posed;
    }

    /** A pitch, stroke and the clips its parts sweep through, which its action and whether it is in water decide. */
    private static final class SlabKey {

        final float pitch, lift;
        final List<String> clips;

        final boolean planning;

        SlabKey(float pitch, float lift, List<String> clips, boolean planning) {
            this.pitch = pitch;
            this.lift = lift;
            this.clips = clips;
            this.planning = planning;
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof SlabKey)) return false;
            SlabKey k = (SlabKey) o;
            return k.pitch == pitch && k.lift == lift && k.planning == planning && k.clips.equals(clips);
        }

        @Override
        public int hashCode() {
            return ((Float.floatToIntBits(pitch) * 31 + Float.floatToIntBits(lift)) * 31 + clips.hashCode()) * 2
                + (planning ? 1 : 0);
        }
    }

    /** This tick's slabs: they hold for a tick, as its pose does. */
    private final Map<SlabKey, SlabCache> slabs = new HashMap<>();
    private int slabsTick = -1;

    /**
     * Where its parts can be for a heading, pitch and stroke, the shape's lift: all its swim or idle loop sweeps them
     * through at that stroke, and its action's, and while it changes action the last one's, so its tail beat and its
     * bite keep clear of blocks too. One part a box, head and jaw first.
     */
    private static final class RigShape implements BodyShape<EntityColossoteus> {

        @Override
        public void parts(EntityColossoteus body, BodyPose pose, Parts out) {
            ColossoteusRig rig = ColossoteusRig.get();
            if (rig == null) return;
            // Lunging or not, the same: no part of it goes into a bank, so prey only its head in the bank could reach
            // is out of reach. Its chin and belly may ride up a bed, as an orca's do a beach, touching it.
            boolean water = body.isInWater();
            int action = body.planning >= 0 ? body.planning : body.getActionAnimation(),
                previous = body.planning >= 0 ? 0 : body.getPreviousAction();
            List<String> clips = new ArrayList<>();
            clips.add(ColossoteusRig.clip(0, water));
            // Lunging, its jaw is kept out of blocks as it is drawn each tick, open or shut, not over its whole bite at
            // once: that would keep its jaws a gape's swing off any bank, where its bite never reaches.
            if (action != 0 && !(body.isLunging() && body.planning < 0)) clips.add(ColossoteusRig.clip(action, water));
            if (previous != 0 && previous != action && body.animationTime(0) - body.getActionStart() < 4)
                clips.add(ColossoteusRig.clip(previous, water));
            // Its tail's segments take their height from its bones' whole sweeps; its head, jaw, body and fins a slab
            // along them at a time, so a pitched jaw isn't one box over all the space under and over it.
            double[][] bounds = null;
            for (String clip : clips) {
                double[][] more = rig.sweptBounds(clip, pose.pitch, pose.yaw, pose.lift);
                if (bounds == null) bounds = more;
                else union(bounds, more);
            }
            // Its slabs are the same all tick for a pitch and stroke, whatever its place and heading: worked out once.
            if (body.slabsTick != body.ticksExisted) {
                body.slabs.clear();
                body.slabsTick = body.ticksExisted;
            }
            SlabKey key = new SlabKey(pose.pitch, pose.lift, clips, body.planning >= 0);
            SlabCache cache = body.slabs.get(key);
            if (cache == null) {
                cache = new SlabCache();
                for (String clip : clips)
                    cache.beat = unionSlabs(cache.beat, rig.sweptSlabs(clip, pose.pitch, pose.lift));
                cache.posed = posedSlabs(body, rig, pose);
                body.slabs.put(key, cache);
            }
            List<TreeMap<Integer, double[]>> beat = cache.beat, posed = ColossoteusRig.turn(cache.posed, pose.yaw);
            // Head, jaw and body as posed; its tail where its path put it, up and down all its beat sweeps; its fins.
            for (int i = 0; i < 3; i++) front(out, beat.get(i), posed.get(i));
            body.tail.parts(pose, new double[][] { height(bounds[3]), height(bounds[4]), height(bounds[5]) }, out);
            for (int i = 6; i < 8; i++) front(out, beat.get(i), posed.get(i));
        }

        /** Its slabs as it holds itself at the pose's pitch and stroke, in its model's frame. */
        private static List<TreeMap<Integer, double[]>> posedSlabs(EntityColossoteus body, ColossoteusRig rig,
            BodyPose pose) {
            // Across, the pose it holds now, so it fits by banks as slim as it is; up and down, all its beat sweeps.
            float oldPitch = body.rotationPitch, oldPrevPitch = body.prevRotationPitch, oldStroke = body.stroke,
                oldPrevStroke = body.prevStroke;
            body.rotationPitch = body.prevRotationPitch = pose.pitch;
            body.stroke = body.prevStroke = pose.lift;
            // Its space is all its full beat sweeps, whether or not it shows it now.
            float oldBeat = body.beat, oldPrevBeat = body.prevBeat;
            body.beat = body.prevBeat = 1;
            try {
                // Planning where it would be, as it swims there, fins folded as by a bank, not as it is now.
                if (body.planning >= 0) return rig.modelSlabs(
                    rig.planPose(
                        body.planning,
                        body.animationTime(1) + body.getEntityId() * 17D,
                        pose.pitch,
                        pose.lift));
                return rig.modelSlabs(rig.pose(body, 1, false));
            } finally {
                body.rotationPitch = oldPitch;
                body.prevRotationPitch = oldPrevPitch;
                body.stroke = oldStroke;
                body.prevStroke = oldPrevStroke;
                body.beat = oldBeat;
                body.prevBeat = oldPrevBeat;
            }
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

        /**
         * A part of its head or body, a box a slab along it: across as posed, up and down as low and high as all its
         * beat sweeps that slab.
         */
        private static void front(Parts out, TreeMap<Integer, double[]> beat, TreeMap<Integer, double[]> now) {
            boolean first = true;
            for (Map.Entry<Integer, double[]> slab : now.entrySet()) {
                double[] box = slab.getValue(), sweep = beat.get(slab.getKey());
                double low = sweep == null ? box[1] : Math.min(box[1], sweep[0]),
                    high = sweep == null ? box[4] : Math.max(box[4], sweep[1]);
                if (!Double.isFinite(box[0]) || !Double.isFinite(box[5])) continue;
                if (first) out.add(box[0], low, box[2], box[3], high, box[5]);
                else out.also(box[0], low, box[2], box[3], high, box[5]);
                first = false;
            }
            if (first) out.none();
        }

        private static List<TreeMap<Integer, double[]>> unionSlabs(List<TreeMap<Integer, double[]>> into,
            List<TreeMap<Integer, double[]>> more) {
            if (into == null) {
                into = new ArrayList<>();
                for (TreeMap<Integer, double[]> part : more) into.add(new TreeMap<>(part));
                return into;
            }
            for (int i = 0; i < into.size(); i++) for (Map.Entry<Integer, double[]> slab : more.get(i)
                .entrySet()) {
                    double[] was = into.get(i)
                        .get(slab.getKey()), now = slab.getValue();
                    into.get(i)
                        .put(
                            slab.getKey(),
                            was == null ? now : new double[] { Math.min(was[0], now[0]), Math.max(was[1], now[1]) });
                }
            return into;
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

    /**
     * Gives up its prey as out of reach: its target goals pass over it, and other prey within {@link #GIVE_UP_REACH}
     * blocks of where it was, for {@link #GIVE_UP_TIME} ticks, as what kept it from them keeps it from those too.
     */
    public void giveUp(EntityLivingBase target) {
        if (target != null) {
            givenUp.put(target, ticksExisted + GIVE_UP_TIME);
            givenUpAt.add(new double[] { target.posX, target.posZ, ticksExisted + GIVE_UP_TIME });
        }
        traceCombat("GIVE_UP", "target=" + (target == null ? "none" : target.getEntityId()));
        setAttackTarget(null);
    }

    public boolean gaveUpOn(Entity target) {
        Integer until = givenUp.get(target);
        if (until != null && ticksExisted < until) return true;
        givenUpAt.removeIf(at -> ticksExisted >= at[2]);
        for (double[] at : givenUpAt) {
            double dx = target.posX - at[0], dz = target.posZ - at[1];
            if (dx * dx + dz * dz < GIVE_UP_REACH * GIVE_UP_REACH) return true;
        }
        return false;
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
        prevFold = fold;
        float targetBeat = (float) Math.min(1, SwimAnimation.speed(this) / .15);
        beat += MathHelper.clamp_float(targetBeat - beat, -.1F, .05F);
        if (worldObj.isRemote) {
            stroke = dataWatcher.getWatchableObjectFloat(27);
            fold = dataWatcher.getWatchableObjectFloat(28);
        } else {
            // A baby marks its attacker for ten seconds. Only the nearest vulnerable
            // player can draw the adult away from its current prey.
            if (ticksExisted % 10 == 0 && !noAI && isEntityAlive()) {
                EntityPlayer closest = worldObj.getClosestVulnerablePlayerToEntity(this, 5000);
                if (closest != null && closest.isPotionActive(OceanEffects.mothersCall) && closest != getAttackTarget())
                    setAttackTarget(closest);
            }
            // Its fins fold flat as a bank comes within a few blocks of them spread, and spread again once well clear,
            // taking a second either way.
            if (foldHeld > 0) {
                foldHeld--;
                foldWanted = 1;
            } else if (ticksExisted % 4 == 0) foldWanted = finsCrowded(fold > 0 ? FIN_CLEAR : FIN_NEAR) ? 1 : 0;
            fold += MathHelper.clamp_float(foldWanted - fold, -1F / FOLD_TICKS, 1F / FOLD_TICKS);
            dataWatcher.updateObject(28, fold);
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
        if (comeBackTicks > 0) comeBackTicks--;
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
        if (accepted) {
            playAction(BITE, 16);
            // A short snarl as its jaws close: one of its three growls, picked at random by the sound itself, lower
            // than when it is hurt and a little different each time.
            playSound(BITE_SOUND, 3, .65F + rand.nextFloat() * .15F);
        }
        trace(
            "BITE",
            "target=" + target
                .getEntityId() + " accepted=" + accepted + " gapeOff=" + Math.sqrt(mouthDistanceSq(target)));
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

    /** Turns added to its model's bones by hand in Behavioral's pose editor, radians, by bone. */
    private final Map<String, float[]> boneTurns = new HashMap<>();
    /** Its bones' middles as last drawn, kept for the frame they were worked out for. */
    private Map<String, double[]> boneCenters = Collections.emptyMap();
    private float boneCentersPartial = Float.NaN;
    private int boneCentersTick = -1;

    @Override
    public List<String> boneNames() {
        ColossoteusRig rig = ColossoteusRig.get();
        return rig == null ? Collections.emptyList()
            : new ArrayList<>(
                rig.model()
                    .boneLookup()
                    .keySet());
    }

    @Override
    public Map<String, double[]> boneCenters(float partial) {
        ColossoteusRig rig = ColossoteusRig.get();
        if (rig == null) return Collections.emptyMap();
        if (partial != boneCentersPartial || ticksExisted != boneCentersTick) {
            float yaw = prevRotationYaw + (rotationYaw - prevRotationYaw) * partial;
            double x = lastTickPosX + (posX - lastTickPosX) * partial,
                y = lastTickPosY + (posY - lastTickPosY) * partial, z = lastTickPosZ + (posZ - lastTickPosZ) * partial;
            Map<String, double[]> centers = new HashMap<>();
            for (Map.Entry<String, double[]> each : rig.boneCenters(rig.pose(this, partial), yaw)
                .entrySet()) {
                double[] c = each.getValue();
                centers.put(each.getKey(), new double[] { x + c[0], y + c[1], z + c[2] });
            }
            boneCenters = centers;
            boneCentersPartial = partial;
            boneCentersTick = ticksExisted;
        }
        return boneCenters;
    }

    @Override
    public float[] boneTurn(String bone) {
        return boneTurns.get(bone);
    }

    @Override
    public void setBoneTurn(String bone, float[] turn) {
        if (turn == null) boneTurns.remove(bone);
        else boneTurns.put(bone, turn.clone());
        boneCentersTick = -1;
    }

    @Override
    public Map<String, float[]> boneTurns() {
        return Collections.unmodifiableMap(boneTurns);
    }

    /** Where its gape is from its root, and which of its parts its pose as drawn puts in blocks. */
    @Override
    public List<String> poseReport() {
        List<String> lines = new ArrayList<>();
        double yaw = Math.toRadians(rotationYaw), fx = -Math.sin(yaw), fz = Math.cos(yaw), rx = -Math.cos(yaw),
            rz = -Math.sin(yaw), dx = mouthX() - posX, dz = mouthZ() - posZ;
        lines.add(
            String.format(
                java.util.Locale.ROOT,
                "its gape at %.3f %.3f %.3f: %.2f ahead of its root, %.2f to its right, %.2f up",
                mouthX(),
                mouthY(),
                mouthZ(),
                fx * dx + fz * dz,
                rx * dx + rz * dz,
                mouthY() - posY));
        ColossoteusRig rig = ColossoteusRig.get();
        if (rig != null) {
            double[][] bounds = rig.bounds(rig.pose(this, 1), rotationYaw);
            List<String> in = new ArrayList<>();
            for (int i = 0; i < bounds.length; i++) {
                double[] b = bounds[i];
                if (!Double.isFinite(b[0])) continue;
                AxisAlignedBB box = AxisAlignedBB
                    .getBoundingBox(posX + b[0], posY + b[1], posZ + b[2], posX + b[3], posY + b[4], posZ + b[5])
                    .contract(.05, .05, .05);
                if (!worldObj.func_147461_a(box)
                    .isEmpty()) in.add(ColossoteusRig.PARTS[i]);
            }
            lines.add("its parts in blocks as posed: " + (in.isEmpty() ? "none" : String.join(", ", in)));
        }
        return lines;
    }

    /**
     * The front of its gape, where it bites, as its model has it after its last move; three blocks ahead without one.
     */
    public double mouthX() {
        return mouth != null ? mouth[0] : posX - Math.sin(Math.toRadians(rotationYaw)) * 3;
    }

    public double mouthY() {
        return mouth != null ? mouth[1] : posY + 4 + ColossoteusRig.LIFT;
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
        // It noses over a block swimming, and lunging slides up a shelving bed a block at a time, as an orca up a
        // beach.
        stepHeight = 1;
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
            return; // Vanilla land travel already advanced the gait.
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
            for (int y = cy - 1; y <= cy + 11; y++) for (int z = cz - 5; z <= cz + 5; z++) {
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
    public boolean isCreatureType(EnumCreatureType type, boolean forSpawnCount) {
        return forSpawnCount ? type == EnumCreatureType.waterCreature : super.isCreatureType(type, false);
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

    /** Until when it opens on its prey with its sonar before charging in, ticks it has lived; see the hunt. */
    private int openingUntil;

    /** Opens on its prey with its sonar for so many ticks at most before charging in. */
    public void openWithSonar(int ticks) {
        openingUntil = ticksExisted + ticks;
    }

    /** Whether it holds off its prey to open with its sonar. */
    public boolean opensWithSonar() {
        return ticksExisted < openingUntil;
    }

    /** A sonar charge broken off: it waits at least two seconds for the next. */
    public void cancelSonar() {
        sonarCooldown = Math.max(40, sonarCooldown);
    }

    /** True when the root sits too near the surface to submerge the body, in shallows or beached on a shelf. */
    public boolean isBeachedShallow() {
        double surface = ColossoteusMotor.surface(this, posX, posZ);
        if (Double.isFinite(surface) && posY > surface - 5 - ColossoteusRig.LIFT) return true;
        // Resting on a shelf well above the depth it wants: it can't sink through rock and would lie with its head
        // out.
        return isCollidedVertically && posY > waterCeiling + 2;
    }

    /**
     * Every damaging arrow or other projectile that lands. Shot from where it can't get at the shooter, on a ledge or
     * inland, it leaves, at once; shot again as it goes, it goes further. A shooter in the water, or on the shore
     * within its lunge, gets a fight.
     */
    private void rangedHit(EntityLivingBase attacker) {
        if (noAI || attacker == this || !eligible(attacker)) return;
        if (!retreating && ColossoteusGoals.canReach(this, attacker)) return;
        shooter = attacker;
        threat = Vec3.createVectorHelper(attacker.posX, attacker.posY, attacker.posZ);
        if (retreating) {
            hitWhileRetreating = true;
            return;
        }
        retreating = true;
        shotAt = Vec3.createVectorHelper(posX, posY, posZ);
        comeBackTicks = 0;
        traceCombat("SHOT_OUT_OF_REACH", "shooter=" + attacker.getEntityId());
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

    /**
     * Its retreat is over: it lets the shooter go, and comes back to where it was shot, on its own, unless it finds
     * something to hunt first.
     */
    public void finishRetreat() {
        retreating = hitWhileRetreating = false;
        if (getAttackTarget() == shooter) setAttackTarget(null);
        comeBackTicks = shotAt == null ? 0 : ColossoteusCombatRules.COME_BACK;
        traceCombat("RETREAT_END", "shooter=" + (shooter == null ? -1 : shooter.getEntityId()));
        shooter = null;
    }

    /** Where it was shot from out of its reach, while it is coming back there after its retreat, or null. */
    public Vec3 comeBackTo() {
        return comeBackTicks > 0 ? shotAt : null;
    }

    /** It is back where it was shot, or gives coming back up. */
    public void cameBack() {
        comeBackTicks = 0;
    }

    public EntityLivingBase shooter() {
        return eligible(shooter) ? shooter : null;
    }

    public Vec3 threat() {
        if (eligible(shooter)) threat = Vec3.createVectorHelper(shooter.posX, shooter.posY, shooter.posZ);
        return threat;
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
            + " comeBack="
            + comeBackTicks
            + " shooter="
            + diagnostics.subject(shooter);
    }

    private void trace(String event, String detail) {
        diagnostics.event(event, detail);
    }
}
