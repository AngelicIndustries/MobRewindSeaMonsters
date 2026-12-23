package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import industries.angelic.behavioral.compat.modern.goal.RandomSwimmingGoal;
import industries.angelic.behavioral.compat.modern.goal.TargetGoals;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;

public final class EntityDunkleosteus extends EntityOceanGiant implements IMob {

    public static final Behavior<EntityDunkleosteus> BEHAVIOR = longBody(
        hunter(
            EntityOceanPredator.<EntityDunkleosteus>targets(true, 3)
                .add(4, "ammonita", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityAmmonita.class, false))
                .add(5, "orthoceras", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityOrthoceras.class, false))
                .add(6, "eurypterid", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityEurypterid.class, false))
                .add(7, "sunfish", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntitySunfish.class, false))
                .add(8, "oarfish", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityOarfish.class, false)),
            EntityOceanPredator.<EntityDunkleosteus>attacks(10)
                .add(9, "swim", p -> new RandomSwimmingGoal<>(p, WATER, 1, 40))),
        3,
        7,
        1.25);

    public EntityDunkleosteus(World world) {
        super(world, "dunkleosteus", "dunkleosteus", 1.6f * 2.0f, 1.8f * 2.0f, 25, 25);
    }

    @Override
    protected long blockedParts() {
        return BEHAVIOR.clearance()
            .blocked(
                this,
                BEHAVIOR.clearance()
                    .pose(this));
    }

    @Override
    protected boolean blockedVertically(double dy) {
        return BEHAVIOR.clearance()
            .wayBlocked(this, 0, dy, 0);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        predatorAttributes(120, 2, 30, 1, 18);
    }

    @Override
    protected String getLivingSound() {
        return "thalassophobia:entity.megalodon.ambient";
    }

    @Override
    protected void contact(EntityPlayer player) {
        player.attackEntityFrom(DamageSource.generic, 12);
        playSound("thalassophobia:entity.dunkleosteus.attack", .8F, 1);
    }

    @Override
    protected double biteReachSquared(EntityLivingBase target) {
        return 6.25;
    }

    @Override
    protected void dropCatch() {
        dropItem(SeaMonstersItems.THALASSOPHOBIA_RAW_FISH, rand.nextFloat() < .7F ? 8 : 6);
        dropItem(SeaMonstersItems.FISH_SCALE, 4);
        dropItem(SeaMonstersItems.TOOTH, 2 + (rand.nextFloat() < .7F ? 3 : 0) + (rand.nextFloat() < .7F ? 2 : 0));
        if (rand.nextFloat() < .8F) dropItem(Item.getItemFromBlock(SeaMonstersItems.DUNKLEOSTEUS_SKULL), 1);
        if (rand.nextFloat() < .4F) dropItem(SeaMonstersItems.SHELL, 1);
        if (rand.nextFloat() < .4F) dropItem(SeaMonstersItems.PEARL, 1);
        if (rand.nextFloat() < .1F) dropItem(SeaMonstersItems.BLACK_PEARL, 1);
        for (int i = 0; i < 4; i++) if (rand.nextFloat() < .4F) dropItem(Items.iron_ingot, 1);
    }
}
