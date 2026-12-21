package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import industries.angelic.behavioral.compat.modern.ModernGoals;
import industries.angelic.behavioral.compat.modern.goal.LookGoals;
import industries.angelic.behavioral.compat.modern.goal.RandomStrollGoal;
import industries.angelic.behavioral.compat.modern.goal.TargetGoals;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;

public final class EntityYetiCrab extends EntitySeafloor {

    public static final Behavior<EntityYetiCrab> BEHAVIOR = bottom(
        ModernGoals.<EntityYetiCrab>targetSelector()
            .add(2, "hurtBy", p -> new TargetGoals.HurtBy<>(p, FLOOR, false))
            .add(3, "seaSludge", p -> new TargetGoals.NearestAttackable<>(p, FLOOR, EntitySeaSludge.class, false))
            .add(4, "glowFish", p -> new TargetGoals.NearestAttackable<>(p, FLOOR, EntityGlowFish.class, false))
            .add(5, "goldfish", p -> new TargetGoals.NearestAttackable<>(p, FLOOR, EntityGoldfish.class, false))
            .add(
                6,
                "makaMakaInGround",
                p -> new TargetGoals.NearestAttackable<>(p, FLOOR, EntityMakaMakaInGround.class, false))
            .add(7, "makaMaka", p -> new TargetGoals.NearestAttackable<>(p, FLOOR, EntityMakaMaka.class, false))
            .add(8, "seaPickle", p -> new TargetGoals.NearestAttackable<>(p, FLOOR, EntitySeaPickle.class, false)),
        EntitySeafloor.<EntityYetiCrab>strikes(1.2)
            .add(9, "stroll", p -> new RandomStrollGoal<>(p, FLOOR, 1))
            .add(10, "lookAround", p -> new LookGoals.RandomLookAround<>(p, FLOOR)));

    public EntityYetiCrab(World world) {
        super(
            world,
            "yeti_crab",
            "thalassophobia:entity.crab.hurt",
            "thalassophobia:entity.crab.hurt",
            1.0f,
            0.6f,
            8,
            8,
            true,
            true);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        predatorAttributes(20, 0.2, 12, 0.7, 5);
    }

    @Override
    protected boolean interact(EntityPlayer player) {
        return SeaMonstersItems.YETI_CRAB_BUCKET.capture(this, player) || super.interact(player);
    }

    @Override
    protected boolean blocksContact(EntityPlayer player) {
        return player.isBlocking() || getAttackTarget() != player;
    }

    @Override
    protected void contact(EntityPlayer player) {
        player.attackEntityFrom(DamageSource.generic, 3.0f);
        playSound("thalassophobia:entity.crab.hurt", 1, 1);
    }

    @Override
    protected void dropCatch() {
        dropItem(SeaMonstersItems.RAW_CRAB, 1);
    }
}
