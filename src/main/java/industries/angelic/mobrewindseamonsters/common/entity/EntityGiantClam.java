package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import industries.angelic.behavioral.compat.modern.ModernGoals;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;

public final class EntityGiantClam extends EntitySeafloor {

    public static final Behavior<EntityGiantClam> BEHAVIOR = bottom(
        ModernGoals.<EntityGiantClam>targetSelector(),
        ModernGoals.<EntityGiantClam>goalSelector());

    public EntityGiantClam(World world) {
        super(
            world,
            "giant_clam",
            FishSounds.DOMAIN + ":block.stone.place",
            FishSounds.DOMAIN + ":block.stone.break",
            1.2f,
            1.0f,
            10,
            5,
            false,
            false,
            "giant_clam",
            "giant_clam8",
            "giant_clam10",
            "giant_clam6",
            "giant_clam5",
            "giant_clam4",
            "giant_clam7",
            "giant_clam2",
            "giant_clam3",
            "giant_clam9");
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        predatorAttributes(40, 0, 16, 1, 0);
    }

    @Override
    protected int rollSkin() {
        if (rand.nextFloat() < 0.1F) return 1;
        if (rand.nextFloat() < 0.1F) return 2;
        if (rand.nextFloat() < 0.25F) return 3;
        if (rand.nextFloat() < 0.25F) return 4;
        if (rand.nextFloat() < 0.4F) return 5;
        if (rand.nextFloat() < 0.4F) return 6;
        if (rand.nextFloat() < 0.55F) return 7;
        if (rand.nextFloat() < 0.55F) return 0;
        if (rand.nextFloat() < 0.7F) return 8;
        return 9;
    }

    private static final int COOLDOWN = 12000;
    private int pearlTicks;

    @Override
    public AxisAlignedBB getBoundingBox() {
        return isEntityAlive() ? boundingBox : null;
    }

    @Override
    protected boolean interact(EntityPlayer player) {
        if (player.getHeldItem() != null && player.getHeldItem()
            .getItem() == Items.name_tag) return super.interact(player);
        if (!worldObj.isRemote && pearlTicks == 0 && isEntityAlive()) {
            pearlTicks = COOLDOWN;
            player.swingItem();
            bubbles(1, 0);
            bubbles(.5, .7);
            entityDropItem(
                new ItemStack(rand.nextFloat() < .9F ? SeaMonstersItems.PEARL : SeaMonstersItems.BLACK_PEARL),
                1);
        }
        return true;
    }

    private void bubbles(double height, double speed) {
        if (worldObj instanceof WorldServer)
            ((WorldServer) worldObj).func_147487_a("bubble", posX, posY, posZ, 30, .3, height, .3, speed);
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (!worldObj.isRemote && pearlTicks > 0) {
            pearlTicks--;
            if (pearlTicks == COOLDOWN - 20 || pearlTicks == COOLDOWN - 40) bubbles(1, 0);
        }
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setInteger("PearlTicks", pearlTicks);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        pearlTicks = MathHelper.clamp_int(tag.getInteger("PearlTicks"), 0, COOLDOWN);
    }

    @Override
    public void onDeath(DamageSource source) {
        super.onDeath(source);
        if (worldObj instanceof WorldServer) {
            ((WorldServer) worldObj).func_147487_a("blockcrack_35_10", posX, posY + .5, posZ, 400, .5, .5, .5, 0);
            setDead();
        }
    }
}
