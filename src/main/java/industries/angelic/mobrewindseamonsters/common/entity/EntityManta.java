package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.block.material.Material;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import industries.angelic.behavioral.compat.modern.goal.RandomSwimmingGoal;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;

public final class EntityManta extends EntityOceanPredator implements IMob {

    private static final String SOUND = "thalassophobia:entity.manta.";

    public static final Behavior<EntityManta> BEHAVIOR = hunter(
        EntityOceanPredator.<EntityManta>targets(true, 3),
        EntityOceanPredator.<EntityManta>attacks(12)
            .add(4, "swim", p -> new RandomSwimmingGoal<>(p, WATER, 1, 40))).build();

    @Override
    protected int rollSkin() {
        return rand.nextFloat() < .4F ? 1 : 0;
    }

    public EntityManta(World world) {
        super(world, "manta", SOUND + "hurt", SOUND + "death", 1.69F, .39F, 3, 5, "manta", "manta1");
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        predatorAttributes(25, 2.5, 16, .2, 6);
    }

    @Override
    public boolean handleWaterMovement() {
        // Vanilla trims .4 off each end of a box that is only .39 blocks tall.
        inWater = worldObj.handleMaterialAcceleration(boundingBox.contract(.001, .001, .001), Material.water, this);
        if (inWater) {
            fallDistance = 0;
            extinguish();
        }
        return inWater;
    }

    @Override
    protected void contact(EntityPlayer player) {
        player.attackEntityFrom(DamageSource.generic, 3);
        player.addPotionEffect(new PotionEffect(Potion.poison.id, 100, 0));
        playSound(SOUND + "attack", .8F, 1);
    }

    @Override
    protected void dropCatch() {
        if (rand.nextFloat() < .7F) dropItem(SeaMonstersItems.THALASSOPHOBIA_RAW_FISH, rand.nextFloat() < .7F ? 2 : 1);
        if (rand.nextFloat() < .7F) dropItem(SeaMonstersItems.FISH_SCALE, rand.nextFloat() < .7F ? 2 : 1);
        if (rand.nextFloat() < .2F) dropItem(SeaMonstersItems.FIN, 1);
    }
}
