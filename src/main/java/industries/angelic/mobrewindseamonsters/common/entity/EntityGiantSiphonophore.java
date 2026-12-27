package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import com.geckolib.animation.RawAnimation;

import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.behavioral.entity.body.FoldingParts;
import industries.angelic.mobrewindseamonsters.common.PotionElectricShock;
import industries.angelic.mobrewindseamonsters.common.entity.ai.OceanFishMotor;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;

public final class EntityGiantSiphonophore extends EntityOceanGiant {

    // The idle coil hangs 1.1 model blocks below the root at scale 1.3.
    public static final double LIFT = 1.43;
    private static final int FOLDED = 21;
    private static final RawAnimation COILED = RawAnimation.begin()
        .thenLoop("animation.giant_siphonophore.idle");
    public static final Behavior<EntityGiantSiphonophore> BEHAVIOR = EntityOceanFish
        .<EntityGiantSiphonophore>swimmer(1, 30)
        .motor((fish, behavior) -> new OceanFishMotor(fish, true))
        .body((fish, pose, out) -> out.add(-3.2, 0, -3.2, 3.2, 2.86, 3.2))
        .build();

    private final FoldingParts<EntityGiantSiphonophore> loops = new FoldingParts<>(EntityOceanGiant::sections, 6);

    public EntityGiantSiphonophore(World world) {
        super(
            world,
            "giant_siphonophore",
            EntityFishHunter.TROPICAL + "hurt",
            EntityFishHunter.TROPICAL + "death",
            6.5F,
            2.2F * 1.3F,
            0,
            15,
            false);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataWatcher.addObject(FOLDED, (byte) 1);
    }

    public boolean folded() {
        return dataWatcher.getWatchableObjectByte(FOLDED) != 0;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (worldObj.isRemote) return;
        boolean tuck = !isInWater() || loops.applyAsLong(
            this,
            BEHAVIOR.clearance()
                .pose(this))
            != 0;
        if (tuck != folded()) dataWatcher.updateObject(FOLDED, (byte) (tuck ? 1 : 0));
    }

    @Override
    protected RawAnimation movementClip() {
        return folded() ? COILED : super.movementClip();
    }

    @Override
    protected boolean blockedVertically(double dy) {
        // The parent box covers the tucked coil. The extended loops can fold.
        return false;
    }

    @Override
    public int getMaxSpawnedInChunk() {
        return 1;
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        predatorAttributes(60, .3, 40, 2, 0);
    }

    @Override
    public boolean getCanSpawnHere() {
        if (worldObj.provider.dimensionId != 0 || !worldObj.getGameRules()
            .getGameRuleBooleanValue("doMobSpawning") || !super.getCanSpawnHere()) return false;
        int x = MathHelper.floor_double(posX), y = MathHelper.floor_double(posY), z = MathHelper.floor_double(posZ);
        if (worldObj.getBlockLightValue(x, y, z) > 7) return false;
        for (int i = 2; i < 33; i++) if (worldObj.getBlock(x, y + i, z)
            .getMaterial() != Material.water) return false;
        return true;
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (!worldObj.isRemote && isEntityAlive() && source.getEntity() instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) source.getEntity();
            if (player.getHeldItem() == null && !player.capabilities.isCreativeMode
                && !player.isBlocking()
                && !worldObj.isAirBlock(
                    MathHelper.floor_double(posX),
                    MathHelper.floor_double(posY),
                    MathHelper.floor_double(posZ)))
                contact(player);
        }
        return super.attackEntityFrom(source, amount);
    }

    @Override
    protected void contact(EntityPlayer player) {
        if (player.isPotionActive(PotionElectricShock.instance)) return;
        playSound(FishSounds.DOMAIN + ":" + FishSounds.STING, .8F, 1);
        player.addPotionEffect(new PotionEffect(PotionElectricShock.instance.id, 100, 0));
    }

    @Override
    protected void dropCatch() {
        for (int i = 0; i < 4; i++) if (rand.nextFloat() < .6F) dropItem(Items.glowstone_dust, 1);
        for (int i = 0; i < 6; i++) if (rand.nextFloat() < .6F) dropItem(SeaMonstersItems.NATURAL_TOXIN, 1);
    }
}
