package industries.angelic.mobrewindseamonsters.common;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.util.DamageSource;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingDeathEvent;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import industries.angelic.mobrewindseamonsters.common.entity.EntityLeech;
import industries.angelic.mobrewindseamonsters.config.SeaMonstersConfig;

public final class OceanEffects extends Potion {

    public static Potion infection, mothersCall;

    private OceanEffects(int id, int color, String name) {
        super(id, true, color);
        setPotionName("effect.thalassophobia." + name);
    }

    public static void register() {
        mothersCall = create(SeaMonstersConfig.mothersCallPotionId, 0xCC0000, "mothers_call");
        infection = create(SeaMonstersConfig.leechInfectionPotionId, 0x631F1C, "leech_infection");
        MinecraftForge.EVENT_BUS.register(infection);
    }

    private static Potion create(int id, int color, String name) {
        if (id < 0 || id >= potionTypes.length || potionTypes[id] != null)
            throw new IllegalStateException(name + " needs a free potion ID. Change slot " + id + " on both sides.");
        return new OceanEffects(id, color, name);
    }

    @Override
    public boolean isReady(int duration, int amplifier) {
        return this == infection;
    }

    @Override
    public void performEffect(EntityLivingBase host, int amplifier) {
        if (host.worldObj.isRemote || !host.isEntityAlive()
            || host.isBurning()
            || host instanceof EntityPlayer && ((EntityPlayer) host).capabilities.disableDamage) return;
        if (host.getRNG()
            .nextFloat() < .005F) host.attackEntityFrom(DamageSource.generic, 1);
        if (host instanceof EntityPlayer && host.isEntityAlive()
            && host.getRNG()
                .nextFloat() < .002F) {
            net.minecraft.util.FoodStats food = ((EntityPlayer) host).getFoodStats();
            food.setFoodLevel(Math.max(0, food.getFoodLevel() - 1));
        }
        if (host.isEntityAlive() && host.getActivePotionEffect(this) != null
            && host.getActivePotionEffect(this)
                .getDuration() == 1)
            release(host);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onDeath(LivingDeathEvent event) {
        if (!event.entityLiving.worldObj.isRemote && event.entityLiving.isPotionActive(infection))
            release(event.entityLiving);
    }

    private static void release(EntityLivingBase host) {
        EntityLeech leech = new EntityLeech(host.worldObj);
        leech.setLocationAndAngles(host.posX, host.posY, host.posZ, host.rotationYaw, 0);
        leech.onSpawnWithEgg(null);
        host.worldObj.spawnEntityInWorld(leech);
    }
}
