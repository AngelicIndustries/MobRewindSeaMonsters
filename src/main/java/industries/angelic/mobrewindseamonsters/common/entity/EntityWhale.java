package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

import industries.angelic.behavioral.entity.Behavior;

public final class EntityWhale extends EntityFilterFeeder {

    public static final Behavior<EntityWhale> BEHAVIOR = longBody(
        EntityFilterFeeder.<EntityWhale>defender(),
        4.16,
        11,
        1.3);

    public EntityWhale(World world) {
        super(world, "whale", 3.3f, 3.0f);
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
        predatorAttributes(200, 2, 40, 1, 10);
    }

    @Override
    protected String getLivingSound() {
        return "thalassophobia:entity.basilosaurus.ambient";
    }

    @Override
    protected boolean blocksContact(EntityPlayer player) {
        return getAttackTarget() != player || player.isBlocking();
    }
}
