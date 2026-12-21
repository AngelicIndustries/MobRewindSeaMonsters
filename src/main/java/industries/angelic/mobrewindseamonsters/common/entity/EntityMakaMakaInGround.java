package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import industries.angelic.behavioral.compat.modern.ModernGoals;
import industries.angelic.behavioral.compat.modern.goal.TargetGoals;
import industries.angelic.behavioral.entity.Behavior;

public final class EntityMakaMakaInGround extends EntitySeafloor implements IMob {

    public static final Behavior<EntityMakaMakaInGround> BEHAVIOR = bottom(
        ModernGoals.<EntityMakaMakaInGround>targetSelector()
            .add(2, "hurtBy", p -> new TargetGoals.HurtBy<>(p, FLOOR, false))
            .add(3, "player", p -> new TargetGoals.NearestAttackable<>(p, FLOOR, EntityPlayer.class, false)),
        EntitySeafloor.<EntityMakaMakaInGround>strikes(0.0));

    public EntityMakaMakaInGround(World world) {
        super(world, "maka_maka_digin", null, null, 0.8f, 0.3f, 5, 5, false, false, "maka_maka");
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        predatorAttributes(20, 0, 12, 1, 8);
    }

    private int buryTicks;

    void bury() {
        buryTicks = 30;
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (buryTicks > 0 && --buryTicks % 5 == 0) EntityMakaMaka.debris(this);
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (worldObj.isRemote || !isEntityAlive()
            || isEntityInvulnerable()
            || amount <= 0
            || source == DamageSource.drown) return false;
        EntityMakaMaka raised = new EntityMakaMaka(worldObj);
        if (!EntityMakaMaka.replace(this, raised, 0)) return false;
        raised.emerge();
        return true;
    }
}
