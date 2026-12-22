package industries.angelic.mobrewindseamonsters.client;

import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.sound.PlaySoundEvent17;
import net.minecraftforge.common.MinecraftForge;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import industries.angelic.mobrewindseamonsters.common.entity.FishSounds;
import makamys.mclib.core.MCLib;
import makamys.mclib.ext.assetdirector.ADConfig;
import makamys.mclib.ext.assetdirector.AssetDirectorAPI;

public final class OceanSounds {

    private OceanSounds() {}

    /** Asset Director processes the requests during pre-init, so submit them during construction. */
    public static void request() {
        MCLib.init();
        ADConfig config = new ADConfig();
        for (FishSounds sounds : FishSounds.values()) {
            config.addSoundEvent(FishSounds.VERSION, sounds.hurt, "neutral");
            config.addSoundEvent(FishSounds.VERSION, sounds.death, "neutral");
        }
        for (String event : new String[] { FishSounds.FANGS, FishSounds.STING, FishSounds.INFLATE, FishSounds.DEFLATE })
            config.addSoundEvent(FishSounds.VERSION, event, "hostile");
        for (String event : new String[] { FishSounds.SQUIRT, FishSounds.SQUID_DEATH, FishSounds.SQUID_AMBIENT,
            FishSounds.GLOW_SQUID, FishSounds.THORNS, FishSounds.GUARDIAN_AMBIENT, FishSounds.BONE_PLACE })
            config.addSoundEvent(FishSounds.VERSION, event, "neutral");
        for (String event : new String[] { "block.coral_block.place", "block.coral_block.break", "block.stone.place",
            "block.stone.break", "entity.dolphin.eat", "entity.item.pickup", "block.gravel.hit" })
            config.addSoundEvent(FishSounds.VERSION, event, "neutral");
        for (String event : new String[] { "entity.slime.attack", "entity.guardian.ambient_land",
            "entity.guardian.hurt_land", "entity.guardian.death_land", "entity.elder_guardian.ambient_land",
            "entity.elder_guardian.ambient", "entity.tropical_fish.ambient", "entity.player.attack.crit",
            "entity.armor_stand.break" }) config.addSoundEvent(FishSounds.VERSION, event, "hostile");
        config.addSoundEvent(FishSounds.VERSION, FishSounds.FILL, "neutral");
        config.addSoundEvent(FishSounds.VERSION, FishSounds.EMPTY, "neutral");
        AssetDirectorAPI.register(config);
        MinecraftForge.EVENT_BUS.register(new OceanSounds());
    }

    /** Forge supplies a null category for an unknown event, e.g. on a first launch without a connection. */
    @SubscribeEvent
    public void missingSound(PlaySoundEvent17 event) {
        if (event.category != null || event.result != event.sound) return;
        ISound sound = event.sound;
        if (!FishSounds.DOMAIN.equals(
            sound.getPositionedSoundLocation()
                .getResourceDomain()))
            return;
        if (FishSounds.FANGS.equals(event.name) || FishSounds.STING.equals(event.name)) {
            event.result = new PositionedSoundRecord(
                new ResourceLocation("game.hostile.hurt"),
                sound.getVolume(),
                sound.getPitch(),
                sound.getXPosF(),
                sound.getYPosF(),
                sound.getZPosF());
            return;
        }
        for (FishSounds sounds : FishSounds.values()) {
            if (!sounds.hurt.equals(event.name) && !sounds.death.equals(event.name)) continue;
            event.result = new PositionedSoundRecord(
                new ResourceLocation(sounds.hurt.equals(event.name) ? "game.neutral.hurt" : "game.neutral.die"),
                sound.getVolume(),
                sound.getPitch(),
                sound.getXPosF(),
                sound.getYPosF(),
                sound.getZPosF());
            return;
        }
    }
}
