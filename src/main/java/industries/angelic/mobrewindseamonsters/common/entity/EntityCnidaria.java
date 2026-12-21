package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

import industries.angelic.behavioral.compat.modern.goal.RandomSwimmingGoal;
import industries.angelic.behavioral.entity.Behavior;

public final class EntityCnidaria extends EntityElectricFish implements IMob {

    public static final Behavior<EntityCnidaria> BEHAVIOR = hunter(
        EntityOceanPredator.<EntityCnidaria>targets(true, 3),
        EntityOceanPredator.<EntityCnidaria>attacks(30.0)
            .add(4, "swim", p -> new RandomSwimmingGoal<>(p, WATER, 2, 40))).build();

    public EntityCnidaria(World world) {
        super(
            world,
            "cnidaria",
            "thalassophobia:entity.jellyfish.hurt",
            "thalassophobia:entity.jellyfish.death",
            0.9f,
            2.1f,
            0,
            3,
            "cnidaria2",
            "cnidaria",
            "cnidaria1");
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        predatorAttributes(18, 0.6, 16, 0.2, 4);
    }

    @Override
    protected int rollSkin() {
        int skin = 0;
        if (rand.nextFloat() < 0.35F) skin = 1;
        if (rand.nextFloat() < 0.3F) skin = 2;
        return skin;
    }

    @Override
    protected void contact(EntityPlayer player) {
        shock(player, 0);

    }

}
