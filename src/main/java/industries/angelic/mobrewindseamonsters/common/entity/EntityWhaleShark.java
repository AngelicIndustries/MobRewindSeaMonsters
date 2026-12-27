package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.world.World;

import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.behavioral.entity.body.BodyPose;
import industries.angelic.behavioral.entity.body.BodyShape;
import industries.angelic.mobrewindseamonsters.common.entity.ai.LongBodyMotor;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;

public final class EntityWhaleShark extends EntityOceanGiant {

    private static final double PIVOT = 3.14;
    public static final Behavior<EntityWhaleShark> BEHAVIOR = EntityOceanFish.<EntityWhaleShark>swimmer(.3, 30)
        .motor((fish, behavior) -> new LongBodyMotor(fish, PIVOT))
        .body(new BodyShape<EntityWhaleShark>() {

            @Override
            public double pivot(EntityWhaleShark fish) {
                return PIVOT;
            }

            @Override
            public void parts(EntityWhaleShark fish, BodyPose pose, Parts out) {
                fish.sections(pose, out);
            }
        })
        .build();

    public EntityWhaleShark(World world) {
        super(
            world,
            "whale_shark",
            EntityFishHunter.TROPICAL + "hurt",
            EntityFishHunter.TROPICAL + "death",
            2.2F,
            1.6F,
            5,
            10,
            false,
            "whale_shark",
            "whale_shark2");
    }

    @Override
    protected boolean blockedVertically(double dy) {
        return BEHAVIOR.clearance()
            .wayBlocked(this, 0, dy, 0);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        predatorAttributes(70, 2, 40, 2, 0);
    }

    @Override
    protected int rollSkin() {
        return rand.nextFloat() < .3F ? 1 : 0;
    }

    @Override
    protected void dropCatch() {
        if (rand.nextFloat() < .2F) dropItem(SeaMonstersItems.FIN, 1);
        dropItem(SeaMonstersItems.THALASSOPHOBIA_RAW_FISH, 3 + bonus(3));
        dropItem(SeaMonstersItems.FISH_SCALE, 2 + bonus(3));
    }
}
