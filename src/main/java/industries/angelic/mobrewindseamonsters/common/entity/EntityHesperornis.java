package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.init.Items;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import com.geckolib.animation.RawAnimation;

import industries.angelic.behavioral.compat.modern.ModernGoals;
import industries.angelic.behavioral.compat.modern.goal.RandomStrollGoal;
import industries.angelic.behavioral.compat.modern.goal.TargetGoals;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewindseamonsters.SpawnRules;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;

public final class EntityHesperornis extends EntityShoreHunter {

    public static final Behavior<EntityHesperornis> BEHAVIOR = amphibious(
        ModernGoals.<EntityHesperornis>targetSelector()
            .add(3, "hurtBy", p -> new TargetGoals.HurtBy<>(p, SHORE, true))
            .add(6, "glowFish", p -> new TargetGoals.NearestAttackable<>(p, SHORE, EntityGlowFish.class, false))
            .add(7, "goldfish", p -> new TargetGoals.NearestAttackable<>(p, SHORE, EntityGoldfish.class, false))
            .add(11, "leech", p -> new TargetGoals.NearestAttackable<>(p, SHORE, EntityLeech.class, false)),
        EntityShoreHunter.<EntityHesperornis>strikes(1)
            .add(4, "stroll", p -> new RandomStrollGoal<>(p, SHORE, 1)));

    public EntityHesperornis(World world) {
        super(
            world,
            "hesperornis",
            "thalassophobia:entity.hesperornis.hurt",
            "thalassophobia:entity.hesperornis.death",
            0.5F,
            1.2F,
            3,
            0,
            true,
            "hesperornis2",
            "hesperornis");
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        predatorAttributes(15.0, 0.25, 10.0, 0.2, 6.0);
    }

    @Override
    protected String getLivingSound() {
        return "thalassophobia:entity.hesperornis.ambient";
    }

    @Override
    protected int rollSkin() {
        int result = 0;
        for (int i = 1; i < 2; i++) if (rand.nextFloat() < 0.4F) result = i;
        return result;
    }

    @Override
    protected void dropCatch() {
        dropItem(SeaMonstersItems.RAW_HESPERORNIS, 1);
        dropItem(Items.feather, 1 + bonus(1));
    }

    private static final RawAnimation CHASE = RawAnimation.begin()
        .thenLoop("animation.hesperornis.aggressive");

    @Override
    public boolean getCanSpawnHere() {
        if (!SpawnRules.builtin(getClass())) return SpawnRules.accepts(this);
        if (worldObj
            .getBlock(MathHelper.floor_double(posX), MathHelper.floor_double(posY), MathHelper.floor_double(posZ))
            .getMaterial() == net.minecraft.block.material.Material.water) return super.getCanSpawnHere();
        return industries.angelic.mobrewindseamonsters.thirdparty.ThirdPartyAssets.has("thalassophobia") && worldObj
            .getBlock(MathHelper.floor_double(posX), MathHelper.floor_double(posY) - 1, MathHelper.floor_double(posZ))
            .getMaterial()
            .blocksMovement()
            && worldObj.checkNoEntityCollision(boundingBox)
            && worldObj.getCollidingBoundingBoxes(this, boundingBox)
                .isEmpty();
    }

    @Override
    public boolean isCreatureType(net.minecraft.entity.EnumCreatureType type, boolean count) {
        if (count && !isInWater()) return type == net.minecraft.entity.EnumCreatureType.creature;
        return super.isCreatureType(type, count);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataWatcher.addObject(21, (byte) 0);
    }

    @Override
    protected RawAnimation movementClip() {
        return !isInWater() && dataWatcher.getWatchableObjectByte(21) != 0 ? CHASE : super.movementClip();
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (worldObj.isRemote || !isEntityAlive()) return;
        dataWatcher.updateObject(21, (byte) (getAttackTarget() == null ? 0 : 1));
        if (rand.nextFloat() < .00005F && worldObj.getGameRules()
            .getGameRuleBooleanValue("doMobLoot")) {
            dropItem(SeaMonstersItems.HESPERORNIS_EGG, 1);
            playSound("mob.chicken.plop", 1, 1);
        }
    }

    @Override
    protected void travelUnderwater(float strafe, float forward) {
        if (getAttackTarget() instanceof EntityGlowFish && getDistanceSqToEntity(getAttackTarget()) < 16
            && getAttackTarget().posY < posY) motionY = Math.min(motionY, -.2);
        super.travelUnderwater(strafe, forward);
    }
}
