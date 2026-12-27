package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import industries.angelic.behavioral.compat.modern.ModernGoals;
import industries.angelic.behavioral.compat.modern.goal.RandomSwimmingGoal;
import industries.angelic.behavioral.compat.modern.goal.TargetGoals;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;

public final class EntityNarwhal extends EntityOceanGiant {

    public static final Behavior<EntityNarwhal> BEHAVIOR = hunter(
        ModernGoals.<EntityNarwhal>targetSelector()
            .add(2, "hurtBy", p -> new TargetGoals.HurtBy<>(p, WATER, true)),
        EntityOceanPredator.<EntityNarwhal>attacks(30)
            .add(3, "swim", p -> new RandomSwimmingGoal<>(p, WATER, .6, 40))).body(EntityOceanGiant::sections)
                .build();

    public EntityNarwhal(World world) {
        super(world, "narwhal", "narwhal", 1, 1.1F, 3, 8);
    }

    @Override
    protected boolean blockedVertically(double dy) {
        return BEHAVIOR.clearance()
            .wayBlocked(this, 0, dy, 0);
    }

    @Override
    protected int surfaceOffset() {
        return 0;
    }

    @Override
    public int getMaxSpawnedInChunk() {
        return 7;
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        predatorAttributes(30, 3, 40, 1, 6);
    }

    @Override
    protected String getLivingSound() {
        return "thalassophobia:entity.narwhal.ambient";
    }

    @Override
    protected double biteReachSquared(EntityLivingBase target) {
        return 9;
    }

    @Override
    protected boolean blocksContact(EntityPlayer player) {
        return player.isBlocking() || getAttackTarget() != player;
    }

    @Override
    protected void contact(EntityPlayer player) {
        player.attackEntityFrom(DamageSource.generic, 4);
        playSound(FishSounds.DOMAIN + ":" + FishSounds.TROPICAL_FISH.death, .8F, .5F);
    }

    @Override
    protected void dropCatch() {
        int meat = 1;
        for (int i = 0; i < 6; i++) if (rand.nextFloat() < .6F) meat++;
        dropItem(SeaMonstersItems.THALASSOPHOBIA_RAW_FISH, meat);
        for (int i = 0; i < 3; i++) if (rand.nextBoolean()) dropItem(SeaMonstersItems.FISH_SCALE, 1);
        for (int i = 0; i < 2; i++) if (rand.nextBoolean()) entityDropItem(new ItemStack(Items.dye, 1, 15), 0);
    }
}
