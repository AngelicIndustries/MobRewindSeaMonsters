package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import com.geckolib.animation.RawAnimation;

public final class EntityDeadArchelon extends EntityVariantFish {

    public EntityDeadArchelon(World world) {
        super(
            world,
            "archelon_dead",
            FishSounds.DOMAIN + ":entity.player.attack.crit",
            FishSounds.DOMAIN + ":entity.armor_stand.break",
            3.0F,
            1.05F,
            12,
            0,
            "dead_archelon",
            "dead_archelon2",
            "dead_archelon3",
            "dead_archelon4");
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        attributes(20.0, 0.0, 10.0, 1.0);
    }

    @Override
    protected int rollSkin() {
        int result = 0;
        for (int i = 1; i < 4; i++) if (rand.nextFloat() < 0.25F) result = i;
        return result;
    }

    @Override
    protected void dropCatch() {
        EntityArchelon.shellDrops(this, Items.rotten_flesh);
    }

    private static final RawAnimation FLOAT = RawAnimation.begin()
        .thenLoop("animation.archelon_dead.idle");

    @Override
    public AxisAlignedBB getBoundingBox() {
        return isEntityAlive() ? boundingBox : null;
    }

    @Override
    protected boolean takesStrandingDamage() {
        return false;
    }

    @Override
    protected RawAnimation movementClip() {
        return FLOAT;
    }

    @Override
    protected void travelUnderwater(float strafe, float forward) {
        boolean submerged = worldObj
            .getBlock(
                MathHelper.floor_double(posX),
                MathHelper.floor_double(boundingBox.maxY + .1),
                MathHelper.floor_double(posZ))
            .getMaterial() == net.minecraft.block.material.Material.water;
        moveEntity(0, submerged ? .1 : 0, 0);
        motionX = motionY = motionZ = 0;
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (worldObj.isRemote || !isEntityAlive() || ticksExisted % 10 != 0) return;
        for (Object obj : worldObj.getEntitiesWithinAABB(EntityPlayer.class, boundingBox.expand(10, 10, 10))) {
            EntityPlayer player = (EntityPlayer) obj;
            if (!player.capabilities.disableDamage)
                player.addPotionEffect(new PotionEffect(Potion.confusion.id, 160, 9));
        }
    }
}
