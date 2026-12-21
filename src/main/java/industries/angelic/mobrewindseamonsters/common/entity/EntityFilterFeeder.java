package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import industries.angelic.behavioral.compat.modern.ModernGoals;
import industries.angelic.behavioral.compat.modern.goal.RandomSwimmingGoal;
import industries.angelic.behavioral.compat.modern.goal.TargetGoals;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;

/** Whale and Leedsichthys defend themselves, but do not seek out players. */
abstract class EntityFilterFeeder extends EntityOceanGiant {

    protected EntityFilterFeeder(World world, String id, float width, float height, String... skins) {
        super(world, id, "leedsichthys", width, height, 10, 20, skins);
    }

    protected static <E extends EntityFilterFeeder> Behavior.Builder<E> defender() {
        return hunter(
            ModernGoals.<E>targetSelector()
                .add(2, "hurtBy", p -> new TargetGoals.HurtBy<>(p, WATER, false)),
            EntityOceanPredator.<E>attacks(30)
                .add(3, "swim", p -> new RandomSwimmingGoal<>(p, WATER, 30, 40)));
    }

    @Override
    protected int surfaceOffset() {
        return 4;
    }

    @Override
    protected void contact(EntityPlayer player) {
        player.attackEntityFrom(DamageSource.generic, 8);
        playSound("thalassophobia:entity.leedsichthys.attack", .8F, .8F);
    }

    @Override
    protected void dropCatch() {
        int meat = 9, scales = 5;
        for (int i = 0; i < 2; i++) if (rand.nextFloat() < .7F) meat += 6;
        for (int i = 0; i < 2; i++) if (rand.nextFloat() < .7F) scales += 5;
        dropItem(SeaMonstersItems.THALASSOPHOBIA_RAW_FISH, meat);
        dropItem(SeaMonstersItems.FISH_SCALE, scales);
    }
}
