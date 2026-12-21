package industries.angelic.mobrewindseamonsters.common.item;

import java.util.function.Function;

import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.BlockSnapshot;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.entity.player.FillBucketEvent;

import cpw.mods.fml.common.eventhandler.Event;
import industries.angelic.mobrewindseamonsters.common.entity.EntityOceanFish;
import industries.angelic.mobrewindseamonsters.common.entity.FishSounds;
import industries.angelic.mobrewindseamonsters.thirdparty.ThirdPartyAssets;

/** Thalassophobia buckets store the species only. Release creates a fresh, persistent fish. */
public final class ItemOceanBucket extends ItemThirdPartyAsset {

    private final Function<World, ? extends EntityOceanFish> factory;

    public ItemOceanBucket(String texture, Function<World, ? extends EntityOceanFish> factory) {
        super(texture);
        this.factory = factory;
        setMaxStackSize(1);
        setCreativeTab(CreativeTabs.tabMisc);
    }

    public boolean capture(EntityOceanFish fish, EntityPlayer player) {
        ItemStack held = player.getHeldItem();
        if (held == null || held.getItem() != Items.water_bucket || !fish.isEntityAlive()) return false;
        if (!fish.worldObj.isRemote) {
            ItemStack filled = new ItemStack(this);
            if (held.stackSize == 1) player.inventory.setInventorySlotContents(player.inventory.currentItem, filled);
            else {
                if (!player.inventory.addItemStackToInventory(filled)) return false;
                held.stackSize--;
            }
            fish.playSound(FishSounds.DOMAIN + ":" + FishSounds.FILL, 1, 1);
            fish.setDead();
        }
        return true;
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (world.isRemote || !ThirdPartyAssets.has("thalassophobia")) return stack;
        MovingObjectPosition hit = getMovingObjectPositionFromPlayer(world, player, false);
        if (hit == null || hit.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK
            || !world.canMineBlock(player, hit.blockX, hit.blockY, hit.blockZ)) return stack;
        FillBucketEvent event = new FillBucketEvent(player, stack, world, hit);
        if (MinecraftForge.EVENT_BUS.post(event)) return stack;
        if (event.getResult() == Event.Result.ALLOW)
            return player.capabilities.isCreativeMode || event.result == null ? stack : event.result;
        ForgeDirection dir = ForgeDirection.getOrientation(hit.sideHit);
        boolean placed = empty(
            world,
            player,
            stack,
            hit.blockX + dir.offsetX,
            hit.blockY + dir.offsetY,
            hit.blockZ + dir.offsetZ,
            dir);
        return placed && !player.capabilities.isCreativeMode ? new ItemStack(Items.bucket) : stack;
    }

    private boolean empty(World world, EntityPlayer player, ItemStack stack, int x, int y, int z, ForgeDirection face) {
        if (world.isRemote || !world.blockExists(x, y, z)
            || !world.canMineBlock(player, x, y, z)
            || !player.canPlayerEdit(x, y, z, face.ordinal(), stack)
            || world.getTileEntity(x, y, z) != null) return false;
        if (!world.isAirBlock(x, y, z) && world.getBlock(x, y, z)
            .getMaterial() != Material.water) return false;
        EntityOceanFish fish = factory.apply(world);
        // A Gulper Eel is wider than one block. Clear the face the player clicked.
        double offset = Math.max(0, (fish.width - 1) / 2);
        fish.setLocationAndAngles(x + .5 + offset * face.offsetX, y, z + .5 + offset * face.offsetZ, 0, 0);
        if (!world.getCollidingBoundingBoxes(fish, fish.boundingBox)
            .isEmpty()) return false;
        fish.func_110163_bv();
        BlockSnapshot snapshot = BlockSnapshot.getBlockSnapshot(world, x, y, z);
        // Metadata zero on flowing_water is a source with a scheduled fluid update.
        boolean changed = world.getBlock(x, y, z)
            .getMaterial() != Material.water || world.getBlockMetadata(x, y, z) != 0;
        if (changed && !world.setBlock(x, y, z, Blocks.flowing_water, 0, 2)) return false;
        if (ForgeEventFactory.onPlayerBlockPlace(player, snapshot, face)
            .isCanceled() || !world.spawnEntityInWorld(fish)) {
            if (changed) snapshot.restore(true, false);
            return false;
        }
        if (changed) world.notifyBlockChange(x, y, z, Blocks.flowing_water);
        world.playSoundEffect(x + .5, y, z + .5, FishSounds.DOMAIN + ":" + FishSounds.EMPTY, 1, 1);
        return true;
    }
}
