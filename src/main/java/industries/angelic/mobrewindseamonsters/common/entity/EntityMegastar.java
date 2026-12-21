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

public final class EntityMegastar extends EntitySeafloor {

    public static final Behavior<EntityMegastar> BEHAVIOR = bottom(
        ModernGoals.<EntityMegastar>targetSelector()
            .add(2, "hurtBy", p -> new TargetGoals.HurtBy<>(p, FLOOR, false))
            .add(3, "player", p -> new TargetGoals.NearestAttackable<>(p, FLOOR, EntityPlayer.class, false))
            .add(4, "crab", p -> new TargetGoals.NearestAttackable<>(p, FLOOR, EntityCrab.class, false))
            .add(5, "yetiCrab", p -> new TargetGoals.NearestAttackable<>(p, FLOOR, EntityYetiCrab.class, false))
            .add(6, "seaSludge", p -> new TargetGoals.NearestAttackable<>(p, FLOOR, EntitySeaSludge.class, false))
            .add(7, "seaPickle", p -> new TargetGoals.NearestAttackable<>(p, FLOOR, EntitySeaPickle.class, false)),
        EntitySeafloor.<EntityMegastar>strikes(5.0)
            .add(8, "stroll", p -> new RandomStrollGoal<>(p, FLOOR, 1))
            .add(9, "lookAround", p -> new LookGoals.RandomLookAround<>(p, FLOOR)));

    public EntityMegastar(World world) {
        super(
            world,
            "megastar",
            FishSounds.DOMAIN + ":entity.guardian.hurt",
            FishSounds.DOMAIN + ":entity.guardian.death",
            1.5f,
            0.6f,
            10,
            5,
            true,
            true,
            "megastar1",
            "megastar2",
            "megastar3",
            "megastar4",
            "megastar5",
            "megastar6");
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        predatorAttributes(30, 0.3, 16, 1, 8);
    }

    @Override
    protected int rollSkin() {
        int skin = 0;
        if (rand.nextFloat() < 0.35F) skin = 1;
        if (rand.nextFloat() < 0.35F) skin = 2;
        if (rand.nextFloat() < 0.15F) skin = 3;
        if (rand.nextFloat() < 0.15F) skin = 4;
        if (rand.nextFloat() < 0.08F) skin = 5;
        return skin;
    }

    @Override
    protected boolean blocksContact(EntityPlayer player) {
        return player.isBlocking();
    }

    @Override
    protected void contact(EntityPlayer player) {
        player.attackEntityFrom(DamageSource.generic, 5.0f);
        playSound(FishSounds.DOMAIN + ":entity.elder_guardian.hurt", .8F, 1);
    }

    @Override
    protected void dropCatch() {
        for (int i = 0; i < 3; i++)
            if (rand.nextFloat() < .75F) dropItem(SeaMonstersItems.FISH_SCALE, rand.nextFloat() < .6F ? 2 : 1);
        for (int i = 0; i < 2; i++) if (rand.nextFloat() < .6F) dropItem(SeaMonstersItems.THALASSOPHOBIA_RAW_FISH, 1);
        if (rand.nextFloat() < .08F) dropItem(SeaMonstersItems.SHELL, 1);
        if (rand.nextFloat() < .08F) dropItem(SeaMonstersItems.PEARL, 1);
        if (rand.nextFloat() < .01F) dropItem(SeaMonstersItems.BLACK_PEARL, 1);
    }
}
