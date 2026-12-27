package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import industries.angelic.behavioral.compat.modern.goal.TargetGoals;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;

public final class EntityBarracuda extends EntityFishHunter implements IMob {

    public static final Behavior<EntityBarracuda> BEHAVIOR = hunter(
        prey(
            EntityFishHunter.<EntityBarracuda>revenge(true)
                .add(1, "shinyArmor", ShinyArmor::new),
            4,
            EntityOctus.class,
            EntityLeech.class,
            EntityGlowFish.class,
            EntityGoldfish.class,
            EntityClownfish.class,
            EntityBlackClownfish.class,
            EntityBlueTang.class,
            EntityLionfish.class,
            EntityPanderodus.class,
            EntityCookieCutterShark.class).add(14, "catfish", p -> RewindPrey.CATFISH.goal(p, WATER))
                .add(
                    15,
                    "coelacanth",
                    p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityCoelacanth.class, false))
                .add(16, "seaHorse", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntitySeaHorse.class, false)),
        hunt(30, 3)).build();

    public EntityBarracuda(World world) {
        super(
            world,
            "barracuda",
            TROPICAL + "hurt",
            TROPICAL + "death",
            1.2F * 1.3F,
            .4F * 1.3F,
            0,
            5,
            "barracuda",
            "barracuda2");
    }

    @Override
    public int getMaxSpawnedInChunk() {
        return 8;
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        predatorAttributes(20, 2.7, 40, .5, 6);
    }

    @Override
    protected float applyArmorCalculations(DamageSource source, float damage) {
        // Half a point of armor cannot be expressed by getTotalArmorValue.
        return source.isUnblockable() ? damage
            : damage * (1 - MathHelper.clamp_float(.5F - damage * .5F, .1F, 20) / 25);
    }

    @Override
    protected int rollSkin() {
        return rand.nextFloat() < .4F ? 1 : 0;
    }

    @Override
    protected void dropCatch() {
        int teeth = rolls(3, .6F), scales = rolls(2, .6F);
        if (teeth > 0) dropItem(SeaMonstersItems.TOOTH, teeth);
        if (scales > 0) dropItem(SeaMonstersItems.FISH_SCALE, scales);
        dropItem(SeaMonstersItems.THALASSOPHOBIA_RAW_FISH, 1 + rolls(2, .6F));
        boneMeal(.5F);
    }

    private static boolean shiny(EntityPlayer player) {
        if (!player.isInWater()) return false;
        for (ItemStack stack : player.inventory.armorInventory) {
            if (stack == null || !(stack.getItem() instanceof ItemArmor)) continue;
            ItemArmor.ArmorMaterial material = ((ItemArmor) stack.getItem()).getArmorMaterial();
            if (material == ItemArmor.ArmorMaterial.IRON || material == ItemArmor.ArmorMaterial.GOLD
                || material == ItemArmor.ArmorMaterial.DIAMOND) return true;
        }
        return false;
    }

    private static final class ShinyArmor extends TargetGoals.NearestAttackable<EntityBarracuda, EntityPlayer> {

        ShinyArmor(String path) {
            super(path, WATER, EntityPlayer.class, 1, false, EntityBarracuda::shiny);
        }

        @Override
        public boolean canUse() {
            return !mob.isPotionActive(Potion.field_76443_y) && super.canUse();
        }

        @Override
        protected AxisAlignedBB getTargetSearchArea(double range) {
            return mob.boundingBox.expand(20, 20, 20);
        }
    }
}
