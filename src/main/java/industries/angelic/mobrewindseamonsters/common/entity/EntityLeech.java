package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import industries.angelic.behavioral.compat.modern.ModernGoals;
import industries.angelic.behavioral.compat.modern.goal.RandomStrollGoal;
import industries.angelic.behavioral.compat.modern.goal.RandomSwimmingGoal;
import industries.angelic.behavioral.compat.modern.goal.TargetGoals;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewindseamonsters.common.OceanEffects;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;

public final class EntityLeech extends EntityShoreHunter implements IMob {

    public static final Behavior<EntityLeech> BEHAVIOR = amphibious(
        ModernGoals.<EntityLeech>targetSelector()
            .add(2, "hurtBy", p -> new TargetGoals.HurtBy<>(p, SHORE, true))
            .add(5, "player", p -> new TargetGoals.NearestAttackable<>(p, SHORE, EntityPlayer.class, false)),
        EntityShoreHunter.<EntityLeech>strikes(3)
            .add(3, "swim", p -> new RandomSwimmingGoal<>(p, SHORE, 1.0, 40))
            .add(4, "stroll", p -> new RandomStrollGoal<>(p, SHORE, .8)));

    public EntityLeech(World world) {
        super(
            world,
            "leech",
            "thalassophobia:entity.leech.hurt",
            "thalassophobia:entity.leech.death",
            0.6F,
            0.3F,
            0,
            3,
            false,
            "leech1",
            "leech2");
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        predatorAttributes(12.0, 0.7, 40.0, 0.2, 1.0);
    }

    @Override
    protected int rollSkin() {
        int result = 0;
        for (int i = 1; i < 2; i++) if (rand.nextFloat() < 0.45F) result = i;
        return result;
    }

    @Override
    protected void dropCatch() {
        if (rand.nextFloat() < .6F) dropItem(Items.slime_ball, 1);
    }

    @Override
    public boolean attackEntityAsMob(Entity target) {
        if (!super.attackEntityAsMob(target)) return false;
        if (target instanceof EntityLivingBase) attach((EntityLivingBase) target);
        return true;
    }

    @Override
    protected void contact(EntityPlayer player) {
        player.attackEntityFrom(DamageSource.generic, 1);
        playSound(getHurtSound(), .8F, 1);
        attach(player);
    }

    private void attach(EntityLivingBase victim) {
        if (worldObj.isRemote || !isEntityAlive()
            || !victim.isEntityAlive()
            || victim.isPotionActive(OceanEffects.infection)
            || victim instanceof EntityPlayer && ((EntityPlayer) victim).capabilities.disableDamage
            || !rand.nextBoolean()) return;
        victim.addPotionEffect(new PotionEffect(OceanEffects.infection.id, 10000000, 0));
        if (victim.isPotionActive(OceanEffects.infection)) {
            victim.playSound(FishSounds.DOMAIN + ":" + FishSounds.THORNS, 1, 1);
            setDead();
        }
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (worldObj.isRemote || !isEntityAlive()) return;
        if (!isInWater()) addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 20, 3, true));
        if (rand.nextFloat() < .008F) playSound(
            isInWater() ? FishSounds.DOMAIN + ":entity.tropical_fish.ambient" : "thalassophobia:entity.leech.ambient",
            .8F,
            1);
    }

    @Override
    protected boolean interact(EntityPlayer player) {
        return SeaMonstersItems.LEECH_BUCKET.capture(this, player) || super.interact(player);
    }
}
