package industries.angelic.mobrewindseamonsters.common.entity;

import java.util.UUID;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;

public final class EntityLeedsichthys extends EntityFilterFeeder {

    public static final Behavior<EntityLeedsichthys> BEHAVIOR = longBody(
        EntityFilterFeeder.<EntityLeedsichthys>defender(),
        11.82,
        25,
        1.7);

    public EntityLeedsichthys(World world) {
        super(world, "leedsichthys", 3.3f * 1.2f, 3.8f * 1.2f, "leedsichthys", "leedsichthys2");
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
        predatorAttributes(300, 2, 50, 1, 12);
    }

    @Override
    protected String getLivingSound() {
        return "thalassophobia:entity.leedsichthys.ambient";
    }

    @Override
    protected boolean blocksContact(EntityPlayer player) {
        return getAttackTarget() != player;
    }

    private int cooldown;
    private UUID harvester;

    @Override
    protected int rollSkin() {
        return rand.nextFloat() < .6F ? 0 : 1;
    }

    @Override
    protected boolean interact(EntityPlayer player) {
        ItemStack held = player.getHeldItem();
        if (cooldown > 0 || !isEntityAlive() || held != null && held.getItem() == Items.name_tag)
            return super.interact(player);
        if (!worldObj.isRemote) {
            // Reserve the harvest immediately, even if two players click in the same tick.
            cooldown = 1201;
            harvester = player.getUniqueID();
            ItemStack meat = new ItemStack(SeaMonstersItems.THALASSOPHOBIA_RAW_FISH, 20);
            player.inventory.addItemStackToInventory(meat);
            if (meat.stackSize > 0) player.dropPlayerItemWithRandomChoice(meat, false);
            playSound(FishSounds.DOMAIN + ":entity.item.pickup", 1.2F, .8F);
            player.swingItem();
        }
        return true;
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (worldObj.isRemote || !isEntityAlive() || cooldown == 0) return;
        if (--cooldown == 1200) attackEntityFrom(DamageSource.generic, 50);
        if (cooldown == 1180 && harvester != null) {
            EntityPlayer player = worldObj.func_152378_a(harvester);
            harvester = null;
            if (player != null && player.isEntityAlive()
                && !player.capabilities.disableDamage
                && getDistanceSqToEntity(player) <= 2500) setRevengeTarget(player);
        }
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setInteger("HarvestCooldown", cooldown);
        if (harvester != null) {
            tag.setLong("HarvesterMost", harvester.getMostSignificantBits());
            tag.setLong("HarvesterLeast", harvester.getLeastSignificantBits());
        }
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        cooldown = MathHelper.clamp_int(tag.getInteger("HarvestCooldown"), 0, 1201);
        harvester = cooldown > 1180 && tag.hasKey("HarvesterMost")
            ? new UUID(tag.getLong("HarvesterMost"), tag.getLong("HarvesterLeast"))
            : null;
    }
}
