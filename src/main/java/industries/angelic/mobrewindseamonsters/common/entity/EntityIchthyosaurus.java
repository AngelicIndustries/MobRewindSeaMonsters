package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.world.World;

import industries.angelic.behavioral.compat.modern.ModernGoals;
import industries.angelic.behavioral.compat.modern.goal.PanicGoal;
import industries.angelic.behavioral.compat.modern.goal.RandomSwimmingGoal;
import industries.angelic.behavioral.compat.modern.goal.TemptGoal;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;

public final class EntityIchthyosaurus extends EntityIchthyosaur {

    public static final Behavior<EntityIchthyosaurus> BEHAVIOR = hunter(
        ModernGoals.<EntityIchthyosaurus>targetSelector(),
        ModernGoals.<EntityIchthyosaurus>goalSelector()
            .add(
                1,
                "tempt",
                p -> new TemptGoal<>(
                    p,
                    WATER,
                    1,
                    stack -> stack != null && stack.getItem() == SeaMonstersItems.RAW_GLOW_FISH,
                    false))
            .add(2, "panic", p -> new PanicGoal<>(p, WATER, 20))
            .add(3, "swim", p -> new RandomSwimmingGoal<>(p, WATER, 3.0, 40))
            .add(4, "boat", EntityOceanPredator::followBoat)).build();

    public EntityIchthyosaurus(World world) {
        super(world, "ichthyosaurus");
    }

    @Override
    protected boolean interact(EntityPlayer player) {
        ItemStack held = player.getHeldItem();
        if (!isEntityAlive() || !isPotionActive(Potion.regeneration) || held == null || held.getItem() != Items.saddle)
            return super.interact(player);
        if (!worldObj.isRemote) {
            EntityIchthyosaurusTamed mount = new EntityIchthyosaurusTamed(worldObj);
            mount.setLocationAndAngles(posX, posY, posZ, rotationYaw, rotationPitch);
            if (hasCustomNameTag()) mount.setCustomNameTag(getCustomNameTag());
            if (!worldObj.spawnEntityInWorld(mount)) return false;
            consume(player);
            playSound("mob.horse.leather", 1, 1);
            setDead();
        }
        return true;
    }
}
