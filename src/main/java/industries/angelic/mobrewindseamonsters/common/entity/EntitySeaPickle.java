package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.world.World;

import cpw.mods.fml.common.registry.GameRegistry;
import industries.angelic.behavioral.compat.modern.ModernGoals;
import industries.angelic.behavioral.compat.modern.goal.LookGoals;
import industries.angelic.behavioral.compat.modern.goal.RandomStrollGoal;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;

public final class EntitySeaPickle extends EntitySeafloor {

    public static final Behavior<EntitySeaPickle> BEHAVIOR = bottom(
        ModernGoals.<EntitySeaPickle>targetSelector(),
        ModernGoals.<EntitySeaPickle>goalSelector()
            .add(1, "stroll", p -> new RandomStrollGoal<>(p, FLOOR, 1))
            .add(2, "lookAround", p -> new LookGoals.RandomLookAround<>(p, FLOOR)));

    public EntitySeaPickle(World world) {
        super(
            world,
            "sea_pickle",
            "thalassophobia:entity.leech.hurt",
            "thalassophobia:entity.leech.death",
            0.6f,
            0.6f,
            7,
            3,
            true,
            false,
            "sea_pickle2",
            "sea_pickle4",
            "sea_pickle6",
            "sea_pickle7",
            "sea_pickle3",
            "sea_pickle1",
            "sea_pickle5");
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        predatorAttributes(10, 0.2, 12, 0.7, 0);
    }

    @Override
    protected int rollSkin() {
        if (rand.nextFloat() < 0.13F) return 1;
        if (rand.nextFloat() < 0.26F) return 2;
        if (rand.nextFloat() < 0.39F) return 3;
        if (rand.nextFloat() < 0.52F) return 4;
        if (rand.nextFloat() < 0.65F) return 5;
        if (rand.nextFloat() < 0.78F) return 0;
        return 6;
    }

    @Override
    protected boolean interact(EntityPlayer player) {
        return SeaMonstersItems.SEA_PICKLE_BUCKET.capture(this, player) || super.interact(player);
    }

    @Override
    protected void dropCatch() {
        if (rand.nextFloat() < .6F) dropItem(Items.slime_ball, 1);
        Item pickle = GameRegistry.findItem("etfuturum", "sea_pickle");
        if (pickle != null && rand.nextFloat() < .6F) dropItem(pickle, 1);
        if (rand.nextFloat() < .7F) dropItem(Items.string, 1);
        if (rand.nextFloat() < .7F) dropItem(Items.string, rand.nextFloat() < .6F ? 2 : 1);
    }
}
