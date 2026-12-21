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
        config.addSoundEvent(FishSounds.VERSION, FishSounds.FANGS, "hostile");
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
        if (FishSounds.FANGS.equals(event.name)) {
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
