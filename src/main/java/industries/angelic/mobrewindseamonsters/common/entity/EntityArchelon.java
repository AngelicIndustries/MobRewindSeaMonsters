package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import industries.angelic.behavioral.compat.modern.ModernGoals;
import industries.angelic.behavioral.compat.modern.goal.RandomSwimmingGoal;
import industries.angelic.behavioral.compat.modern.goal.TargetGoals;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;

public final class EntityArchelon extends EntityOceanPredator {

    public static final Behavior<EntityArchelon> BEHAVIOR = hunter(
        ModernGoals.<EntityArchelon>targetSelector()
            .add(2, "hurtBy", p -> new TargetGoals.HurtBy<>(p, WATER, false))
            .add(3, "cnidaria", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityCnidaria.class, false))
            .add(4, "seaPhantom", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntitySeaPhantom.class, false))
            .add(5, "jellyfish", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityJellyfish.class, false))
            .add(6, "octus", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityOctus.class, false)),
        EntityOceanPredator.<EntityArchelon>attacks(2, 1)
            .add(7, "swim", p -> new RandomSwimmingGoal<>(p, WATER, 1.0, 40))).build();

    public EntityArchelon(World world) {
        super(
            world,
            "archelon",
            "thalassophobia:entity.archelon.hurt",
            "thalassophobia:entity.archelon.hurt",
            3.0F,
            1.2F,
            12,
            5,
            "archelon2",
            "archelon",
            "archelon3",
            "archelon4");
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        predatorAttributes(40.0, 1.0, 20.0, 1.0, 10.0);
    }

    @Override
    protected String getLivingSound() {
        return "thalassophobia:entity.archelon.ambient";
    }

    @Override
    protected int rollSkin() {
        int result = 0;
        for (int i = 1; i < 4; i++) if (rand.nextFloat() < 0.25F) result = i;
        return result;
    }

    @Override
    protected boolean blocksContact(EntityPlayer player) {
        return getAttackTarget() != player || super.blocksContact(player);
    }

    @Override
    protected void contact(EntityPlayer player) {
        player.attackEntityFrom(DamageSource.generic, 7);
        playSound("thalassophobia:entity.archelon.attack", .8F, .8F);
    }

    @Override
    protected void dropCatch() {
        shellDrops(this, SeaMonstersItems.THALASSOPHOBIA_RAW_FISH);
    }

    @Override
    public AxisAlignedBB getBoundingBox() {
        return isEntityAlive() ? boundingBox : null;
    }

    @Override
    protected boolean takesStrandingDamage() {
        return false;
    }

    @Override
    public void onDeath(DamageSource source) {
        super.onDeath(source);
        Entity killer = source.getEntity();
        if (worldObj.isRemote || !(killer instanceof EntityMosasaur || killer instanceof EntityLiopleurodon
            || killer instanceof EntityAlphaReaverfish
            || killer instanceof EntityPlesiosaur
            || killer instanceof EntityBabyColossoteus)) return;
        EntityDeadArchelon remains = new EntityDeadArchelon(worldObj);
        remains.setLocationAndAngles(posX, posY, posZ, rotationYaw, 0);
        remains.onSpawnWithEgg(null);
        worldObj.spawnEntityInWorld(remains);
    }

    static void shellDrops(EntityOceanFish animal, net.minecraft.item.Item meat) {
        java.util.Random random = animal.getRNG();
        net.minecraft.item.Item scute = cpw.mods.fml.common.registry.GameRegistry.findItem("etfuturum", "scute");
        for (int i = 0; i < 2; i++)
            if (random.nextFloat() < .3F) animal.dropItem(scute == null ? SeaMonstersItems.FISH_SCALE : scute, 1);
        if (random.nextFloat() < .5F) animal.entityDropItem(new ItemStack(Items.dye, 1, 15), 0);
        if (random.nextFloat() < .5F) animal.dropItem(Items.bone, 1);
        animal.dropItem(meat, 2 + (random.nextFloat() < .6F ? 1 : 0) + (random.nextFloat() < .6F ? 1 : 0));
    }
}
