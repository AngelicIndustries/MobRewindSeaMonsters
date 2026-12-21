package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import industries.angelic.mobrewindseamonsters.common.PotionElectricShock;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;

public abstract class EntityElectricFish extends EntityOceanPredator {

    protected EntityElectricFish(World world, String id, String hurt, String death, float width, float height,
        int armor, int xp, String... skins) {
        super(world, id, hurt, death, width, height, armor, xp, skins);
    }

    @Override
    public boolean isPotionApplicable(PotionEffect effect) {
        return effect.getPotionID() != PotionElectricShock.instance.id && super.isPotionApplicable(effect);
    }

    protected final void shock(EntityPlayer player, int amplifier) {
        player.attackEntityFrom(DamageSource.generic, 2 + amplifier);
        player.addPotionEffect(new PotionEffect(PotionElectricShock.instance.id, amplifier == 0 ? 60 : 100, amplifier));
    }

    // The original Cnidaria uses the Sea Phantom's death procedure.
    @Override
    protected void dropCatch() {
        dropItem(Items.slime_ball, rand.nextFloat() < .7F ? 3 : 2);
        for (int i = 0; i < 2; i++) if (rand.nextFloat() < .7F) dropItem(SeaMonstersItems.NATURAL_TOXIN, 1);
    }
}
