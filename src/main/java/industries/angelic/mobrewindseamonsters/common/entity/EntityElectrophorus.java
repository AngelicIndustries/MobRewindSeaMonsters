package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import industries.angelic.behavioral.compat.modern.goal.RandomSwimmingGoal;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewindseamonsters.MobRewindSeaMonsters;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;

public final class EntityElectrophorus extends EntityElectricFish implements IMob {

    public static final Behavior<EntityElectrophorus> BEHAVIOR = hunter(
        EntityOceanPredator.<EntityElectrophorus>targets(true, 3),
        EntityOceanPredator.<EntityElectrophorus>attacks(5.0)
            .add(5, "swim", p -> new RandomSwimmingGoal<>(p, WATER, 1, 40))).build();

    public EntityElectrophorus(World world) {
        super(
            world,
            "electrophorus",
            "thalassophobia:entity.electrophorus.hurt",
            "thalassophobia:entity.electrophorus.death",
            1.4f,
            0.5f,
            2,
            8,
            "electrophorus",
            "electrophorus2",
            "electrophorus3",
            "electrophorus4",
            "electrophorus5",
            "electrophorus6");
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        predatorAttributes(30, 2.5, 30, 0.2, 5);
    }

    @Override
    protected int rollSkin() {
        int skin = 0;
        if (rand.nextFloat() < 0.3F) skin = 1;
        if (rand.nextFloat() < 0.3F) skin = 2;
        if (rand.nextFloat() < 0.1F) skin = 3;
        if (rand.nextFloat() < 0.3F) skin = 4;
        if (rand.nextFloat() < 0.1F) skin = 5;
        return skin;
    }

    @Override
    protected String getLivingSound() {
        return "thalassophobia:entity.electrophorus.ambient";
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (worldObj.isRemote && isEntityAlive() && rand.nextFloat() < .1F) {
            Vec3 look = getLookVec();
            for (int i = 0; i < 12; i++) {
                double distance = .5 - .5 * (i / 2);
                MobRewindSeaMonsters.proxy
                    .spark(this, distance * look.xCoord, .2 + distance * look.yCoord, distance * look.zCoord, .2, .2);
            }
        }
    }

    @Override
    protected void contact(EntityPlayer player) {
        shock(player, 1);
        playSound("thalassophobia:entity.electrophorus.attack", .8F, 1);
    }

    @Override
    protected void dropCatch() {
        for (int i = 0; i < 2; i++) if (rand.nextFloat() < .6F) dropItem(SeaMonstersItems.TOOTH, 1);
        for (int i = 0; i < 2; i++) if (rand.nextFloat() < .6F) dropItem(SeaMonstersItems.THALASSOPHOBIA_RAW_FISH, 1);
        dropItem(SeaMonstersItems.THALASSOPHOBIA_RAW_FISH, 1);
        if (rand.nextFloat() < .5F) entityDropItem(new ItemStack(Items.dye, 1, 15), 0);
        if (rand.nextFloat() < .5F) dropItem(Items.bone, 1);
        for (int i = 0; i < 2; i++) if (rand.nextFloat() < .5F) dropItem(SeaMonstersItems.NATURAL_TOXIN, 1);
        for (int i = 0; i < 2; i++) if (rand.nextFloat() < .4F) dropItem(SeaMonstersItems.IONIC_SCALE, 1);
        for (int i = 0; i < 2; i++) if (rand.nextFloat() < .7F) dropItem(SeaMonstersItems.FISH_SCALE, 1);
    }
}
