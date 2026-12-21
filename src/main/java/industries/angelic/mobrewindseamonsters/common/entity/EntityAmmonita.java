package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import industries.angelic.behavioral.compat.modern.ModernGoals;
import industries.angelic.behavioral.compat.modern.goal.PanicGoal;
import industries.angelic.behavioral.compat.modern.goal.RandomSwimmingGoal;
import industries.angelic.behavioral.compat.modern.goal.TargetGoals;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewind.common.entity.EntityBlobfish;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;

public final class EntityAmmonita extends EntityOceanPredator implements IMob {

    public static final Behavior<EntityAmmonita> BEHAVIOR = hunter(
        ModernGoals.<EntityAmmonita>targetSelector()
            .add(3, "hurtBy", p -> new TargetGoals.HurtBy<>(p, WATER, true))
            .add(4, "player", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityPlayer.class, false))
            .add(5, "glowFish", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityGlowFish.class, false))
            .add(6, "goldfish", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityGoldfish.class, false))
            .add(7, "crab", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityCrab.class, false))
            .add(8, "yetiCrab", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityYetiCrab.class, false))
            .add(9, "eurypterid", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityEurypterid.class, false))
            .add(10, "bathotrap", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityBathotrap.class, false))
            .add(11, "megastar", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityMegastar.class, false))
            .add(12, "blobfish", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntityBlobfish.class, false))
            .add(13, "seaPickle", p -> new TargetGoals.NearestAttackable<>(p, WATER, EntitySeaPickle.class, false)),
        EntityOceanPredator.<EntityAmmonita>attacks(30.0, 2)
            .add(1, "panic", p -> new PanicGoal<>(p, WATER, 50))
            .add(15, "swim", p -> new RandomSwimmingGoal<>(p, WATER, 1, 40))).build();

    public EntityAmmonita(World world) {
        super(
            world,
            "nautilus",
            "thalassophobia:entity.ammonite.hurt",
            "thalassophobia:entity.ammonite.death",
            0.9f,
            0.7f,
            10,
            8,
            "ammonita1",
            "ammonita4",
            "ammonita6",
            "ammonita2",
            "ammonita3",
            "ammonita5");
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        predatorAttributes(20, 1, 16, 0.3, 5);
    }

    @Override
    protected int rollSkin() {
        int skin = 0;
        if (rand.nextFloat() < 0.4F) skin = 1;
        if (rand.nextFloat() < 0.4F) skin = 2;
        if (rand.nextFloat() < 0.3F) skin = 3;
        if (rand.nextFloat() < 0.15F) skin = 4;
        if (rand.nextFloat() < 0.15F) skin = 5;
        return skin;
    }

    private void ink(EntityPlayer player) {
        // The original blinds the Ammonite itself and puts three clouds in front of the player.
        addPotionEffect(new PotionEffect(Potion.blindness.id, 100, 0));
        Vec3 look = player.getLookVec();
        if (worldObj instanceof WorldServer) {
            for (double distance : new double[] { 1.8, 2.5, 3 }) {
                ((WorldServer) worldObj).func_147487_a(
                    "largesmoke",
                    player.posX + distance * look.xCoord,
                    player.posY + .7 + distance * look.yCoord,
                    player.posZ + distance * look.zCoord,
                    32,
                    .1,
                    .1,
                    .1,
                    .1);
            }
        }
        playSound(FishSounds.DOMAIN + ":" + FishSounds.SQUIRT, .8F, 1);
    }

    @Override
    protected void contact(EntityPlayer player) {
        player.attackEntityFrom(DamageSource.generic, 3);
        if (rand.nextFloat() < .4F) ink(player);
    }

    @Override
    protected void dropCatch() {
        for (int i = 0; i < 2; i++) if (rand.nextFloat() < .7F) dropItem(SeaMonstersItems.NAUTILUS_SHELL_FRAGMENT, 1);
        dropShellAndPearls();
    }
}
