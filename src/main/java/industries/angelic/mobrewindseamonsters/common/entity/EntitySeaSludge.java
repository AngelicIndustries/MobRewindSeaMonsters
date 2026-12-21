package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import com.google.common.collect.ImmutableSet;

import industries.angelic.behavioral.compat.modern.ModernGoals;
import industries.angelic.behavioral.compat.modern.goal.AvoidEntityGoal;
import industries.angelic.behavioral.compat.modern.goal.LookGoals;
import industries.angelic.behavioral.compat.modern.goal.PanicGoal;
import industries.angelic.behavioral.compat.modern.goal.RandomStrollGoal;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;

public final class EntitySeaSludge extends EntitySeafloor {

    // All metadata variants of these aquatic grasses and lily pads are edible.
    private static final ImmutableSet<String> FOOD = ImmutableSet.of(
        "minecraft:waterlily",
        "etfuturum:seagrass",
        "biomic:seagrass",
        "biomic:port_seagrass",
        "biomic:port_matted_seagrass",
        "biomic:flowering_lily_pad",
        "biomic:giant_lily_pad",
        "plantmegapack:oceanCommonEelgrass",
        "plantmegapack:riverEelgrass",
        "plantmegapack:waterDwarfHairGrass",
        "plantmegapack:waterMondoGrass",
        "plantmegapack:floatingWaterLily");

    public static final Behavior<EntitySeaSludge> BEHAVIOR = bottom(
        ModernGoals.<EntitySeaSludge>targetSelector(),
        ModernGoals.<EntitySeaSludge>goalSelector()
            .add(1, "avoidMegastar", p -> new AvoidEntityGoal<>(p, FLOOR, EntityMegastar.class, 6, 1, 1.2))
            .add(2, "panic", p -> new PanicGoal<>(p, FLOOR, 1.2))
            .add(3, "stroll", p -> new RandomStrollGoal<>(p, FLOOR, 1))
            .add(4, "lookAround", p -> new LookGoals.RandomLookAround<>(p, FLOOR)));

    public EntitySeaSludge(World world) {
        super(
            world,
            "sea_sludge",
            "thalassophobia:entity.leech.hurt",
            "thalassophobia:entity.leech.death",
            1.2f,
            0.5f,
            2,
            3,
            true,
            false,
            "sea_sludge1",
            "sea_sludge2",
            "sea_sludge3",
            "sea_sludge4",
            "sea_sludge5");
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        predatorAttributes(10, 0.2, 16, 0.7, 0);
    }

    @Override
    protected int rollSkin() {
        int skin = 0;
        if (rand.nextFloat() < 0.3F) skin = 1;
        if (rand.nextFloat() < 0.3F) skin = 2;
        if (rand.nextFloat() < 0.2F) skin = 3;
        if (rand.nextFloat() < 0.2F) skin = 4;
        return skin;
    }

    @Override
    protected boolean takesStrandingDamage() {
        return true;
    }

    @Override
    protected boolean interact(EntityPlayer player) {
        if (SeaMonstersItems.SEA_SLUDGE_BUCKET.capture(this, player)) return true;
        ItemStack held = player.getHeldItem();
        if (held == null || !FOOD.contains(Item.itemRegistry.getNameForObject(held.getItem())))
            return super.interact(player);
        if (!worldObj.isRemote) {
            if (!player.capabilities.isCreativeMode && --held.stackSize == 0) player.destroyCurrentEquippedItem();
            player.swingItem();
            playSound(FishSounds.DOMAIN + ":entity.dolphin.eat", 1, 1);
            if (worldObj instanceof WorldServer)
                ((WorldServer) worldObj).func_147487_a("happyVillager", posX, posY + .25, posZ, 5, .4, .2, .4, .1);
            dropItem(Items.slime_ball, 1);
        }
        return true;
    }

    @Override
    protected void dropCatch() {
        for (int i = 0; i < 2; i++) if (rand.nextFloat() < .6F) dropItem(Items.slime_ball, 1);
    }
}
