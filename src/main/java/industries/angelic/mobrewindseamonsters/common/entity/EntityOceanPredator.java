package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.AchievementList;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animation.object.PlayState;

import cpw.mods.fml.common.registry.GameRegistry;
import industries.angelic.behavioral.compat.modern.ModernGoals;
import industries.angelic.behavioral.compat.modern.goal.FollowBoatGoal;
import industries.angelic.behavioral.compat.modern.goal.MeleeAttackGoal;
import industries.angelic.behavioral.compat.modern.goal.TargetGoals;
import industries.angelic.behavioral.core.node.Nodes;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewind.api.boat.BoatRegistry;
import industries.angelic.mobrewind.common.entity.EntityCatfish;
import industries.angelic.mobrewindseamonsters.common.entity.ai.OceanFishMotor;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;

/** Water-category hunters share a melee goal and a separate contact roll. */
public abstract class EntityOceanPredator extends EntityVariantFish {

    private final RawAnimation attack;

    protected EntityOceanPredator(World world, String id, String hurt, String death, float width, float height,
        int armor, int xp, String... skins) {
        this(
            world,
            id,
            hurt,
            death,
            width,
            height,
            armor,
            xp,
            !("leech".equals(id) || "panderodus".equals(id)
                || "nautilus".equals(id)
                || "cnidaria".equals(id)
                || "sea_phantom".equals(id)),
            skins);
    }

    protected EntityOceanPredator(World world, String id, String hurt, String death, float width, float height,
        int armor, int xp, boolean hasAttackClip, String... skins) {
        super(world, id, hurt, death, width, height, armor, xp, skins);
        attack = !hasAttackClip ? null
            : RawAnimation.begin()
                .thenPlay("animation." + id + ".attack");
    }

    protected static <E extends EntityOceanPredator> ModernGoals.Builder<E> targets(boolean alert, int playerPriority) {
        return ModernGoals.<E>targetSelector()
            .add(2, "hurtBy", p -> new TargetGoals.HurtBy<>(p, WATER, alert))
            .add(
                playerPriority,
                "player",
                p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityPlayer.class, false));
    }

    protected static <E extends EntityOceanPredator> ModernGoals.Builder<E> attacks(double speed) {
        return attacks(speed, 1);
    }

    protected static <E extends EntityOceanPredator> ModernGoals.Builder<E> attacks(double speed, int priority) {
        return ModernGoals.<E>goalSelector()
            .add(priority, "melee", p -> new MeleeAttackGoal<E>(p, WATER, speed, false) {

                @Override
                protected double getAttackReachSqr(EntityLivingBase target) {
                    return mob.biteReachSquared(target);
                }
            });
    }

    protected static <E extends EntityOceanPredator> Behavior.Builder<E> hunter(ModernGoals.Builder<E> targets,
        ModernGoals.Builder<E> goals) {
        return Behavior.builder(Nodes.parallel("ai", targets.build(), goals.build(), ModernGoals.controls()))
            .motor((body, behavior) -> new OceanFishMotor(body))
            .headAlongBody();
    }

    protected static <E extends EntityOceanPredator> FollowBoatGoal<E> followBoat(String path) {
        return new FollowBoatGoal<E>(path, WATER) {

            @Override
            protected EntityPlayer rowerNearby() {
                return BoatRegistry
                    .getPlayerDriver(BoatRegistry.findMovingBoat(mob.worldObj, mob.boundingBox.expand(5, 5, 5)));
            }

            @Override
            protected Entity boatOf(EntityPlayer player) {
                return BoatRegistry.getPassengerBoat(player);
            }
        };
    }

    protected static <E extends EntityOceanPredator> TargetGoals.NearestAttackable<E, EntityCatfish> largeCatfish(
        String path) {
        return new TargetGoals.NearestAttackable<>(
            path,
            WATER,
            EntityCatfish.class,
            10,
            false,
            fish -> fish.getCatfishSize() == 2);
    }

    protected static <E extends EntityOceanPredator> TargetGoals.NearestAttackable<E, EntityCatfish> smallCatfish(
        String path) {
        return new TargetGoals.NearestAttackable<>(
            path,
            WATER,
            EntityCatfish.class,
            10,
            false,
            fish -> fish.getCatfishSize() != 2);
    }

    protected double biteReachSquared(EntityLivingBase target) {
        return width * width + target.width;
    }

    protected void predatorAttributes(double health, double speed, double range, double resistance, double damage) {
        attributes(health, speed, range, resistance);
        getAttributeMap().registerAttribute(SharedMonsterAttributes.attackDamage)
            .setBaseValue(damage);
    }

    // 1.7 expands both horizontal axes by .2 before pushing. On a diagonal that can repel
    // a small predator outside its bite radius. Only push its prey on actual overlap.
    private boolean canPush(Entity other) {
        return other != getAttackTarget() || boundingBox.intersectsWith(other.boundingBox);
    }

    @Override
    protected void collideWithEntity(Entity other) {
        if (canPush(other)) super.collideWithEntity(other);
    }

    @Override
    public void applyEntityCollision(Entity other) {
        if (canPush(other)) super.applyEntityCollision(other);
    }

    @Override
    public boolean attackEntityAsMob(Entity target) {
        if (attack != null) triggerAnim("attacking", "attack");
        return target.attackEntityFrom(
            DamageSource.causeMobDamage(this),
            (float) getEntityAttribute(SharedMonsterAttributes.attackDamage).getAttributeValue());
    }

    protected boolean blocksContact(EntityPlayer player) {
        return player.isBlocking();
    }

    protected boolean requiresWetContact() {
        return true;
    }

    protected void contact(EntityPlayer player) {}

    protected final void dropShellAndPearls() {
        if (rand.nextFloat() < .2F) dropItem(SeaMonstersItems.SHELL, 1);
        if (rand.nextFloat() < .2F) dropItem(SeaMonstersItems.PEARL, 1);
        if (rand.nextFloat() < .1F) dropItem(SeaMonstersItems.BLACK_PEARL, 1);
    }

    protected final void dropPrismarine() {
        if (rand.nextFloat() < .7F) {
            Item crystals = GameRegistry.findItem("etfuturum", "prismarine_crystals");
            if (crystals != null) dropItem(crystals, 1);
        }
    }

    protected final void dropVertebratCatch() {
        for (int i = 0; i < 2; i++) if (rand.nextFloat() < .6F) dropItem(SeaMonstersItems.TOOTH, 1);
        dropItem(SeaMonstersItems.THALASSOPHOBIA_RAW_FISH, 1);
        if (rand.nextFloat() < .5F) entityDropItem(new ItemStack(Items.dye, 1, 15), 0);
        if (rand.nextFloat() < .5F) dropItem(Items.bone, 1);
        for (int i = 0; i < 2; i++) if (rand.nextFloat() < .5F) dropItem(SeaMonstersItems.FISH_SCALE, 1);
    }

    @Override
    public final void onCollideWithPlayer(EntityPlayer player) {
        if (worldObj.isRemote || !isEntityAlive()
            || player.capabilities.isCreativeMode
            || blocksContact(player)
            || requiresWetContact() && worldObj
                .isAirBlock(MathHelper.floor_double(posX), MathHelper.floor_double(posY), MathHelper.floor_double(posZ))
            || rand.nextFloat() >= .05F) return;
        contact(player);
        if (attack != null) triggerAnim("attacking", "attack");
    }

    // Vanilla already grants this for IMob kills. The original also grants it for the neutral sharks.
    @Override
    public void onDeath(DamageSource source) {
        super.onDeath(source);
        if (!(this instanceof IMob) && !(this instanceof EntityGulperEel)
            && (!(this instanceof EntitySeafloor) || this instanceof EntityMegastar)
            && !worldObj.isRemote
            && source.getEntity() instanceof EntityPlayer)
            ((EntityPlayer) source.getEntity()).triggerAchievement(AchievementList.killEnemy);
    }

    @Override
    protected void dropCatch() {
        if (rand.nextFloat() < .2F) dropItem(SeaMonstersItems.FIN, 1);
        int teeth = 1;
        for (int i = 0; i < 2; i++) if (rand.nextFloat() < .7F) teeth += 2;
        dropItem(SeaMonstersItems.TOOTH, teeth);
        dropItem(SeaMonstersItems.THALASSOPHOBIA_RAW_FISH, rand.nextFloat() < .7F ? 6 : 3);
        dropItem(SeaMonstersItems.FISH_SCALE, rand.nextFloat() < .7F ? 5 : 2);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        super.registerControllers(controllers);
        if (attack == null) return;
        controllers.add(
            new AnimationController<EntityOceanPredator>("attacking", 4, test -> PlayState.STOP)
                .triggerableAnim("attack", attack));
    }
}
