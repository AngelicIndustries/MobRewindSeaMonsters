package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import industries.angelic.behavioral.compat.modern.ModernGoals;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;

public final class EntitySeaUrchin extends EntitySeafloor {

    public static final Behavior<EntitySeaUrchin> BEHAVIOR = bottom(
        ModernGoals.<EntitySeaUrchin>targetSelector(),
        ModernGoals.<EntitySeaUrchin>goalSelector());

    public EntitySeaUrchin(World world) {
        super(
            world,
            "sea_urchin",
            FishSounds.DOMAIN + ":block.coral_block.place",
            FishSounds.DOMAIN + ":block.coral_block.break",
            0.7f,
            0.5f,
            10,
            5,
            false,
            false);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        predatorAttributes(10, 0, 16, 1, 0);
    }

    @Override
    protected boolean interact(EntityPlayer player) {
        return SeaMonstersItems.SEA_URCHIN_BUCKET.capture(this, player) || super.interact(player);
    }

    @Override
    protected boolean blocksContact(EntityPlayer player) {
        return player.isBlocking();
    }

    @Override
    protected boolean requiresWetContact() {
        return false;
    }

    @Override
    protected void contact(EntityPlayer player) {
        player.attackEntityFrom(new DamageSource("mobrewindseamonsters.sting"), 4.0f);
        playSound(FishSounds.DOMAIN + ":entity.puffer_fish.sting", .8F, 1);
    }
}
