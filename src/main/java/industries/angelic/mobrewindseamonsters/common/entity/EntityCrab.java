package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

import industries.angelic.behavioral.compat.modern.ModernGoals;
import industries.angelic.behavioral.compat.modern.goal.LookGoals;
import industries.angelic.behavioral.compat.modern.goal.RandomStrollGoal;
import industries.angelic.behavioral.compat.modern.goal.TargetGoals;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewindseamonsters.SpawnRules;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;
import industries.angelic.mobrewindseamonsters.thirdparty.ThirdPartyAssets;

public final class EntityCrab extends EntitySeafloor {

    public static final Behavior<EntityCrab> BEHAVIOR = bottom(
        ModernGoals.<EntityCrab>targetSelector()
            .add(2, "hurtBy", p -> new TargetGoals.HurtBy<>(p, FLOOR, false))
            .add(3, "seaSludge", p -> new TargetGoals.NearestAttackable<>(p, FLOOR, EntitySeaSludge.class, false))
            .add(4, "glowFish", p -> new TargetGoals.NearestAttackable<>(p, FLOOR, EntityGlowFish.class, false))
            .add(5, "goldfish", p -> new TargetGoals.NearestAttackable<>(p, FLOOR, EntityGoldfish.class, false))
            .add(6, "octus", p -> new TargetGoals.NearestAttackable<>(p, FLOOR, EntityOctus.class, false))
            .add(7, "seaPickle", p -> new TargetGoals.NearestAttackable<>(p, FLOOR, EntitySeaPickle.class, false)),
        EntitySeafloor.<EntityCrab>strikes(1.2)
            .add(8, "stroll", p -> new RandomStrollGoal<>(p, FLOOR, 1))
            .add(9, "lookAround", p -> new LookGoals.RandomLookAround<>(p, FLOOR)));

    public EntityCrab(World world) {
        super(
            world,
            "crab",
            "thalassophobia:entity.crab.hurt",
            "thalassophobia:entity.crab.hurt",
            0.6f,
            0.6f,
            7,
            3,
            true,
            true);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        predatorAttributes(10, 0.2, 12, 0.7, 3);
    }

    @Override
    protected boolean interact(EntityPlayer player) {
        return SeaMonstersItems.CRAB_BUCKET.capture(this, player) || super.interact(player);
    }

    @Override
    protected boolean blocksContact(EntityPlayer player) {
        return player.isBlocking() || getAttackTarget() != player;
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

    // In addition to the sinking ocean spawn, the original registers a nocturnal shore spawn.
    @Override
    public boolean getCanSpawnHere() {
        if (!SpawnRules.builtin(getClass())) return SpawnRules.accepts(this);
        if (super.getCanSpawnHere()) return true;
        int x = MathHelper.floor_double(posX), y = MathHelper.floor_double(posY), z = MathHelper.floor_double(posZ);
        BiomeGenBase biome = worldObj.getBiomeGenForCoords(x, z);
        return ThirdPartyAssets.has("thalassophobia")
            && (biome == BiomeGenBase.beach || biome == BiomeGenBase.stoneBeach)
            && worldObj.difficultySetting != EnumDifficulty.PEACEFUL
            && worldObj.getBlockLightValue(x, y, z) <= rand.nextInt(8)
            && worldObj.isAirBlock(x, y, z)
            && World.doesBlockHaveSolidTopSurface(worldObj, x, y - 1, z)
            && worldObj.checkNoEntityCollision(boundingBox)
            && worldObj.getCollidingBoundingBoxes(this, boundingBox)
                .isEmpty();
    }

    @Override
    public boolean isCreatureType(EnumCreatureType type, boolean forSpawnCount) {
        if (forSpawnCount && !isInWater()) return type == EnumCreatureType.monster;
        return super.isCreatureType(type, forSpawnCount);
    }
}
