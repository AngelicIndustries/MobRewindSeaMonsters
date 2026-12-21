package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import cpw.mods.fml.common.Optional;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import industries.angelic.behavioral.compat.modern.goal.RandomSwimmingGoal;
import industries.angelic.behavioral.compat.modern.goal.TargetGoals;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;
import industries.angelic.mobrewindseamonsters.compat.GlowFishLight;

public final class EntityAnglerfish extends EntityOceanPredator implements IMob {

    public static final Behavior<EntityAnglerfish> BEHAVIOR = hunter(
        EntityOceanPredator.<EntityAnglerfish>targets(false, 3)
            .add(4, "glowFish", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityGlowFish.class, false))
            .add(5, "goldfish", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityGoldfish.class, false)),
        EntityOceanPredator.<EntityAnglerfish>attacks(10)
            .add(6, "swim", p -> new RandomSwimmingGoal<>(p, WATER, 1, 40))).build();

    // Angelica adds these virtual methods to Entity. Leave its defaults alone without Supernova.
    @Optional.Method(modid = "supernova")
    @SideOnly(Side.CLIENT)
    public int angelica$getLuminance() {
        return GlowFishLight.level(this);
    }

    @Optional.Method(modid = "supernova")
    @SideOnly(Side.CLIENT)
    public int angelica$getLuminanceRGB() {
        return GlowFishLight.color(this);
    }

    public EntityAnglerfish(World world) {
        super(
            world,
            "anglerfish",
            FishSounds.DOMAIN + ":" + FishSounds.ELDER_GUARDIAN.hurt,
            FishSounds.DOMAIN + ":" + FishSounds.ELDER_GUARDIAN.death,
            1F,
            .8F,
            2,
            5);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        predatorAttributes(25, .8, 30, .2, 6);
    }

    @Override
    protected void contact(EntityPlayer player) {
        player.attackEntityFrom(DamageSource.generic, 4);
        playSound(FishSounds.DOMAIN + ":" + FishSounds.FANGS, .8F, 1);
    }

    @Override
    protected boolean interact(EntityPlayer player) {
        return SeaMonstersItems.ANGLERFISH_BUCKET.capture(this, player) || super.interact(player);
    }

    @Override
    protected void dropCatch() {
        dropItem(SeaMonstersItems.THALASSOPHOBIA_RAW_FISH, rand.nextFloat() < .7F ? 2 : 1);
        dropPrismarine();
        if (rand.nextFloat() < .1F) dropItem(SeaMonstersItems.SHELL, 1);
        if (rand.nextFloat() < .05F) dropItem(SeaMonstersItems.BLACK_PEARL, 1);
    }
}
