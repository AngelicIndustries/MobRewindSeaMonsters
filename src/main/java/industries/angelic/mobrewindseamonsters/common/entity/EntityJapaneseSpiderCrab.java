package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import industries.angelic.behavioral.compat.modern.ModernGoals;
import industries.angelic.behavioral.compat.modern.goal.LookGoals;
import industries.angelic.behavioral.compat.modern.goal.RandomStrollGoal;
import industries.angelic.behavioral.compat.modern.goal.TargetGoals;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewindseamonsters.SpawnRules;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;

public final class EntityJapaneseSpiderCrab extends EntitySeafloor {

    public static final Behavior<EntityJapaneseSpiderCrab> BEHAVIOR = bottom(
        ModernGoals.<EntityJapaneseSpiderCrab>targetSelector()
            .add(2, "hurtBy", p -> new TargetGoals.HurtBy<>(p, FLOOR, false))
            .add(3, "seaSludge", p -> new TargetGoals.NearestAttackable<>(p, FLOOR, EntitySeaSludge.class, false))
            .add(4, "glowFish", p -> new TargetGoals.NearestAttackable<>(p, FLOOR, EntityGlowFish.class, false))
            .add(5, "goldfish", p -> new TargetGoals.NearestAttackable<>(p, FLOOR, EntityGoldfish.class, false))
            .add(6, "blueTang", p -> new TargetGoals.NearestAttackable<>(p, FLOOR, EntityBlueTang.class, false))
            .add(7, "clownfish", p -> new TargetGoals.NearestAttackable<>(p, FLOOR, EntityClownfish.class, false))
            .add(
                8,
                "blackClownfish",
                p -> new TargetGoals.NearestAttackable<>(p, FLOOR, EntityBlackClownfish.class, false))
            .add(9, "octus", p -> new TargetGoals.NearestAttackable<>(p, FLOOR, EntityOctus.class, false))
            .add(10, "seaPickle", p -> new TargetGoals.NearestAttackable<>(p, FLOOR, EntitySeaPickle.class, false)),
        EntitySeafloor.<EntityJapaneseSpiderCrab>strikes(1.2)
            .add(11, "stroll", p -> new RandomStrollGoal<>(p, FLOOR, 1))
            .add(12, "lookAround", p -> new LookGoals.RandomLookAround<>(p, FLOOR)));

    public EntityJapaneseSpiderCrab(World world) {
        super(
            world,
            "japanese_spider_crab",
            "thalassophobia:entity.crab.hurt",
            "thalassophobia:entity.crab.hurt",
            .8F * 1.2F,
            .8F * 1.2F,
            8,
            3,
            true,
            true);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        predatorAttributes(15, 0.2, 12, 0.7, 3);
    }

    @Override
    protected boolean blocksContact(EntityPlayer player) {
        return player.isBlocking() || getAttackTarget() != player;
    }

    @Override
    protected float applyArmorCalculations(DamageSource source, float damage) {
        return modernArmor(source, damage);
    }

    @Override
    protected void contact(EntityPlayer player) {
        player.attackEntityFrom(DamageSource.generic, 2.0f);
        playSound("thalassophobia:entity.crab.hurt", 1, 1);
    }

    @Override
    protected void dropCatch() {
        dropItem(SeaMonstersItems.RAW_CRAB, 1);
    }

    @Override
    public int getMaxSpawnedInChunk() {
        return 5;
    }

    @Override
    public boolean getCanSpawnHere() {
        if (!SpawnRules.builtin(getClass())) return SpawnRules.accepts(this);
        if (!super.getCanSpawnHere()) return false;
        // Water spawners require water underneath. Resolve the original sinking marker here.
        int x = MathHelper.floor_double(posX), y = MathHelper.floor_double(posY), z = MathHelper.floor_double(posZ);
        while (worldObj.getBlock(x, y - 1, z)
            .getMaterial() == Material.water) y--;
        if (!World.doesBlockHaveSolidTopSurface(worldObj, x, y - 1, z)) return false;
        setPosition(posX, y, posZ);
        return super.getCanSpawnHere();
    }
}
