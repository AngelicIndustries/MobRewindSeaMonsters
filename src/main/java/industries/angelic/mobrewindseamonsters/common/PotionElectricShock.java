package industries.angelic.mobrewindseamonsters.common;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.Potion;
import net.minecraft.util.DamageSource;

import industries.angelic.mobrewindseamonsters.MobRewindSeaMonsters;

public final class PotionElectricShock extends Potion {

    public static PotionElectricShock instance;
    private static final DamageSource SHOCK = new DamageSource("thalassophobia.shock").setDamageBypassesArmor();
    private static final float[][] YAW = { { -.6F, .3F, .3F, 0 }, { -.7F, .4F, .4F, 0 } };
    private static final float[][] PITCH = { { -.6F, .3F, -.4F, .3F }, { -.7F, .4F, -.5F, .4F } };

    public static void register(int id) {
        if (id < 0 || id >= potionTypes.length || potionTypes[id] != null) throw new IllegalStateException(
            "Electric Shock needs a free potion slot. Change electricShockPotionId (currently " + id
                + ") on both sides.");
        instance = new PotionElectricShock(id);
    }

    private PotionElectricShock(int id) {
        super(id, true, 0x99FFFF);
        setPotionName("effect.thalassophobia.electric_shock");
    }

    @Override
    public boolean isReady(int duration, int amplifier) {
        return amplifier == 0 || amplifier == 1;
    }

    @Override
    public void performEffect(EntityLivingBase target, int amplifier) {
        if (target.worldObj.isRemote) {
            // Use the synced duration so refreshing the effect never accumulates a second timer.
            int phase = -target.getActivePotionEffect(this)
                .getDuration() & 3;
            MobRewindSeaMonsters.proxy.twitch(target, YAW[amplifier][phase], PITCH[amplifier][phase]);
            MobRewindSeaMonsters.proxy.spark(target, 0, 1, 0, .3, .8);
            return;
        }
        if (target.getRNG()
            .nextFloat() < .1F) target.attackEntityFrom(SHOCK, amplifier + 1);
        if (target.getRNG()
            .nextFloat() < .07F) target.playSound("thalassophobia:entity.shock", .6F, 1);
    }
}
