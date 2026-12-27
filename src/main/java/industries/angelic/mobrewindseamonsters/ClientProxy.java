package industries.angelic.mobrewindseamonsters;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;
import net.minecraftforge.common.MinecraftForge;

import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import industries.angelic.mobrewindseamonsters.client.ColossoteusCameraShake;
import industries.angelic.mobrewindseamonsters.client.ElectricSpark;
import industries.angelic.mobrewindseamonsters.client.render.RenderColossoteus;
import industries.angelic.mobrewindseamonsters.client.render.RenderColossoteusSonar;
import industries.angelic.mobrewindseamonsters.client.render.RenderDisplayFossil;
import industries.angelic.mobrewindseamonsters.client.render.RenderOceanFish;
import industries.angelic.mobrewindseamonsters.client.render.TrophyRenderer;
import industries.angelic.mobrewindseamonsters.common.entity.EntityAlligatorGar;
import industries.angelic.mobrewindseamonsters.common.entity.EntityAlphaReaverfish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityAlphaReaverfishSkull;
import industries.angelic.mobrewindseamonsters.common.entity.EntityAmmonita;
import industries.angelic.mobrewindseamonsters.common.entity.EntityAnglerfish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityAnomalocaris;
import industries.angelic.mobrewindseamonsters.common.entity.EntityArapaima;
import industries.angelic.mobrewindseamonsters.common.entity.EntityArchelon;
import industries.angelic.mobrewindseamonsters.common.entity.EntityBabyColossoteus;
import industries.angelic.mobrewindseamonsters.common.entity.EntityBarracuda;
import industries.angelic.mobrewindseamonsters.common.entity.EntityBasilosaurus;
import industries.angelic.mobrewindseamonsters.common.entity.EntityBaskingShark;
import industries.angelic.mobrewindseamonsters.common.entity.EntityBathotrap;
import industries.angelic.mobrewindseamonsters.common.entity.EntityBlackClownfish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityBlueTang;
import industries.angelic.mobrewindseamonsters.common.entity.EntityBullShark;
import industries.angelic.mobrewindseamonsters.common.entity.EntityClownfish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityCnidaria;
import industries.angelic.mobrewindseamonsters.common.entity.EntityCoelacanth;
import industries.angelic.mobrewindseamonsters.common.entity.EntityColossoteus;
import industries.angelic.mobrewindseamonsters.common.entity.EntityColossoteusFossil;
import industries.angelic.mobrewindseamonsters.common.entity.EntityColossoteusSonar;
import industries.angelic.mobrewindseamonsters.common.entity.EntityCookieCutterShark;
import industries.angelic.mobrewindseamonsters.common.entity.EntityCrab;
import industries.angelic.mobrewindseamonsters.common.entity.EntityDeadArchelon;
import industries.angelic.mobrewindseamonsters.common.entity.EntityDunkleosteus;
import industries.angelic.mobrewindseamonsters.common.entity.EntityElectrophorus;
import industries.angelic.mobrewindseamonsters.common.entity.EntityEurypterid;
import industries.angelic.mobrewindseamonsters.common.entity.EntityGiantClam;
import industries.angelic.mobrewindseamonsters.common.entity.EntityGiantSiphonophore;
import industries.angelic.mobrewindseamonsters.common.entity.EntityGlowFish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityGoldfish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityGulperEel;
import industries.angelic.mobrewindseamonsters.common.entity.EntityHelicoprion;
import industries.angelic.mobrewindseamonsters.common.entity.EntityHesperornis;
import industries.angelic.mobrewindseamonsters.common.entity.EntityIchthyosaurus;
import industries.angelic.mobrewindseamonsters.common.entity.EntityIchthyosaurusTamed;
import industries.angelic.mobrewindseamonsters.common.entity.EntityJapaneseSpiderCrab;
import industries.angelic.mobrewindseamonsters.common.entity.EntityJellyfish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityLeech;
import industries.angelic.mobrewindseamonsters.common.entity.EntityLeedsichthys;
import industries.angelic.mobrewindseamonsters.common.entity.EntityLionfish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityLiopleurodon;
import industries.angelic.mobrewindseamonsters.common.entity.EntityLiopleurodonFossil;
import industries.angelic.mobrewindseamonsters.common.entity.EntityMakaMaka;
import industries.angelic.mobrewindseamonsters.common.entity.EntityMakaMakaInGround;
import industries.angelic.mobrewindseamonsters.common.entity.EntityMakaMakaSwim;
import industries.angelic.mobrewindseamonsters.common.entity.EntityManta;
import industries.angelic.mobrewindseamonsters.common.entity.EntityMegalodon;
import industries.angelic.mobrewindseamonsters.common.entity.EntityMegapiranha;
import industries.angelic.mobrewindseamonsters.common.entity.EntityMegastar;
import industries.angelic.mobrewindseamonsters.common.entity.EntityMorayEel;
import industries.angelic.mobrewindseamonsters.common.entity.EntityMosasaur;
import industries.angelic.mobrewindseamonsters.common.entity.EntityMosasaurusFossil;
import industries.angelic.mobrewindseamonsters.common.entity.EntityNarwhal;
import industries.angelic.mobrewindseamonsters.common.entity.EntityOarfish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityOctus;
import industries.angelic.mobrewindseamonsters.common.entity.EntityOrthoceras;
import industries.angelic.mobrewindseamonsters.common.entity.EntityOrthocerasCone;
import industries.angelic.mobrewindseamonsters.common.entity.EntityPanderodus;
import industries.angelic.mobrewindseamonsters.common.entity.EntityPlesiosaur;
import industries.angelic.mobrewindseamonsters.common.entity.EntityPlesiosaurFossil;
import industries.angelic.mobrewindseamonsters.common.entity.EntityPuffer;
import industries.angelic.mobrewindseamonsters.common.entity.EntityReaverfish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityRiffhead;
import industries.angelic.mobrewindseamonsters.common.entity.EntitySeaHorse;
import industries.angelic.mobrewindseamonsters.common.entity.EntitySeaPhantom;
import industries.angelic.mobrewindseamonsters.common.entity.EntitySeaPickle;
import industries.angelic.mobrewindseamonsters.common.entity.EntitySeaSludge;
import industries.angelic.mobrewindseamonsters.common.entity.EntitySeaSnake;
import industries.angelic.mobrewindseamonsters.common.entity.EntitySeaUrchin;
import industries.angelic.mobrewindseamonsters.common.entity.EntityShark;
import industries.angelic.mobrewindseamonsters.common.entity.EntitySunfish;
import industries.angelic.mobrewindseamonsters.common.entity.EntitySwordfish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityTuna;
import industries.angelic.mobrewindseamonsters.common.entity.EntityTusoteuthis;
import industries.angelic.mobrewindseamonsters.common.entity.EntityVertebrat;
import industries.angelic.mobrewindseamonsters.common.entity.EntityViperfish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityWhale;
import industries.angelic.mobrewindseamonsters.common.entity.EntityWhaleShark;
import industries.angelic.mobrewindseamonsters.common.entity.EntityXiphactinus;
import industries.angelic.mobrewindseamonsters.common.entity.EntityYetiCrab;
import industries.angelic.mobrewindseamonsters.common.entity.EntityZapfin;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;

public class ClientProxy extends CommonProxy {

    @Override
    public void spark(EntityLivingBase target, double x, double y, double z, double horizontal, double vertical) {
        ElectricSpark.spawn(target, x, y, z, horizontal, vertical);
    }

    @Override
    public void twitch(EntityLivingBase target, float yaw, float pitch) {
        if (target != Minecraft.getMinecraft().thePlayer) return;
        target.prevRotationYaw = target.rotationYaw += yaw;
        target.prevRotationPitch = target.rotationPitch = MathHelper.clamp_float(target.rotationPitch + pitch, -90, 90);
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        MinecraftForge.EVENT_BUS.register(new ElectricSpark.Frames());
        RenderingRegistry.registerBlockHandler(new TrophyRenderer(SeaMonstersItems.MEGALODON_JAW, "megalodon_jaw", 4));
        RenderingRegistry
            .registerBlockHandler(new TrophyRenderer(SeaMonstersItems.DUNKLEOSTEUS_SKULL, "dunkleosteus_skull", 6));
        RenderingRegistry
            .registerEntityRenderingHandler(EntityBaskingShark.class, new RenderOceanFish("basking_shark", 2));
        RenderingRegistry.registerEntityRenderingHandler(EntitySunfish.class, new RenderOceanFish("sunfish", 1.5F));
        RenderingRegistry.registerEntityRenderingHandler(EntityTuna.class, new RenderOceanFish("tuna", 2));
        RenderingRegistry.registerEntityRenderingHandler(EntityOarfish.class, new RenderOceanFish("oarfish", 2));
        RenderingRegistry.registerEntityRenderingHandler(EntityBullShark.class, new RenderOceanFish("bullshark", 1));
        RenderingRegistry
            .registerEntityRenderingHandler(EntityMegalodon.class, new RenderOceanFish("megalodon", 1, 2.5F));
        RenderingRegistry.registerEntityRenderingHandler(EntityManta.class, new RenderOceanFish("manta", 1.3F, 1.1F));
        RenderingRegistry.registerEntityRenderingHandler(EntityShark.class, new RenderOceanFish("shark", 1.2F, 0.9F));
        RenderingRegistry
            .registerEntityRenderingHandler(EntityHelicoprion.class, new RenderOceanFish("helicoprion", 1.3F, 0.9F));
        RenderingRegistry
            .registerEntityRenderingHandler(EntityXiphactinus.class, new RenderOceanFish("xiphactinus", 1F, 0.8F));
        RenderingRegistry
            .registerEntityRenderingHandler(EntityGlowFish.class, new RenderOceanFish("glow_fish", 1, 0.2F));
        RenderingRegistry
            .registerEntityRenderingHandler(EntityAnglerfish.class, new RenderOceanFish("anglerfish", 1, 0.7F));
        RenderingRegistry
            .registerEntityRenderingHandler(EntityGulperEel.class, new RenderOceanFish("gulper_eel", 1, 0.6F));
        RenderingRegistry
            .registerEntityRenderingHandler(EntityGoldfish.class, new RenderOceanFish("goldfish", 1, 0.2f));
        RenderingRegistry.registerEntityRenderingHandler(EntityOctus.class, new RenderOceanFish("octus", 1, 0.2f));
        RenderingRegistry
            .registerEntityRenderingHandler(EntityAnomalocaris.class, new RenderOceanFish("anomalocaris", 1, 1.0f));
        RenderingRegistry
            .registerEntityRenderingHandler(EntityPanderodus.class, new RenderOceanFish("panderodus", 1, 0.6f));
        RenderingRegistry
            .registerEntityRenderingHandler(EntityVertebrat.class, new RenderOceanFish("vertebrat", 1, 0.5f));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityCookieCutterShark.class,
            new RenderOceanFish("cookie_cutter_shark", 1, 0.6f));
        RenderingRegistry
            .registerEntityRenderingHandler(EntityMegapiranha.class, new RenderOceanFish("megapiranha", 1, 0.5f));
        RenderingRegistry.registerEntityRenderingHandler(EntityPuffer.class, new RenderOceanFish("puffer", 1, 0.6f));
        RenderingRegistry
            .registerEntityRenderingHandler(EntitySeaHorse.class, new RenderOceanFish("sea_horse", 1.0f, 0.2f));
        RenderingRegistry
            .registerEntityRenderingHandler(EntityAlligatorGar.class, new RenderOceanFish("gar", 1.2f, 0.6f));
        RenderingRegistry
            .registerEntityRenderingHandler(EntityJellyfish.class, new RenderOceanFish("jellyfish", 1.0f, 0.5f));
        RenderingRegistry
            .registerEntityRenderingHandler(EntitySeaSnake.class, new RenderOceanFish("sea_snake", 1.0f, 0.6f));
        RenderingRegistry
            .registerEntityRenderingHandler(EntityEurypterid.class, new RenderOceanFish("eurypterid", 1.0f, 0.6f));
        RenderingRegistry
            .registerEntityRenderingHandler(EntityAmmonita.class, new RenderOceanFish("ammonita", 3.0f, 1.2f));
        RenderingRegistry
            .registerEntityRenderingHandler(EntityOrthoceras.class, new RenderOceanFish("orthoceras", 1.5f, 0.8f));
        RenderingRegistry
            .registerEntityRenderingHandler(EntityReaverfish.class, new RenderOceanFish("reaverfish", 1.0f, 0.8f));
        RenderingRegistry
            .registerEntityRenderingHandler(EntityOrthocerasCone.class, new RenderDisplayFossil("orthoceras_cone", 0));
        RenderingRegistry.registerEntityRenderingHandler(EntityZapfin.class, new RenderOceanFish("zapfin", 1.0f, 0.6f));
        RenderingRegistry
            .registerEntityRenderingHandler(EntityCnidaria.class, new RenderOceanFish("cnidaria", 1.0f, 0.6f));
        RenderingRegistry
            .registerEntityRenderingHandler(EntitySeaPhantom.class, new RenderOceanFish("sea_phantom", 1.0f, 1.35f));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityElectrophorus.class,
            new RenderOceanFish("electrophorus", 1.3f, 0.9f));
        RenderingRegistry.registerEntityRenderingHandler(EntityCrab.class, new RenderOceanFish("crab", 1.0f, 0.4f));
        RenderingRegistry
            .registerEntityRenderingHandler(EntityYetiCrab.class, new RenderOceanFish("yeti_crab", 1.3f, 0.6f));
        RenderingRegistry
            .registerEntityRenderingHandler(EntitySeaPickle.class, new RenderOceanFish("sea_pickle", 1.0f, 0.4f));
        RenderingRegistry
            .registerEntityRenderingHandler(EntitySeaSludge.class, new RenderOceanFish("sea_sludge", 1.0f, 0.7f));
        RenderingRegistry
            .registerEntityRenderingHandler(EntitySeaUrchin.class, new RenderOceanFish("sea_urchin", 1.0f, 0.4f));
        RenderingRegistry
            .registerEntityRenderingHandler(EntityGiantClam.class, new RenderOceanFish("giant_clam", 1.2f, 0.4f));
        RenderingRegistry
            .registerEntityRenderingHandler(EntityMegastar.class, new RenderOceanFish("megastar", 1.0f, 1.0f));
        RenderingRegistry
            .registerEntityRenderingHandler(EntityBathotrap.class, new RenderOceanFish("bathotrap", 1.0f, 0.7f));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityMakaMakaInGround.class,
            new RenderOceanFish("maka_maka_digin", 1.0f, 0.0f));
        RenderingRegistry
            .registerEntityRenderingHandler(EntityMakaMaka.class, new RenderOceanFish("maka_maka", 1.0f, 0.6f));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityMakaMakaSwim.class,
            new RenderOceanFish("maka_maka_swim", 1.0f, 0.6f));
        RenderingRegistry.registerEntityRenderingHandler(EntityWhale.class, new RenderOceanFish("whale", 1.0f, 2.9f));
        RenderingRegistry
            .registerEntityRenderingHandler(EntityLeedsichthys.class, new RenderOceanFish("leedsichthys", 1.2f, 2.9f));
        RenderingRegistry
            .registerEntityRenderingHandler(EntityRiffhead.class, new RenderOceanFish("riffhead", 1.5f, 3.3f));
        RenderingRegistry
            .registerEntityRenderingHandler(EntityTusoteuthis.class, new RenderOceanFish("tusoteuthis", 2.5f, 2.5f));
        RenderingRegistry
            .registerEntityRenderingHandler(EntityDunkleosteus.class, new RenderOceanFish("dunkleosteus", 2.0f, 2.0f));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityAlphaReaverfish.class,
            new RenderOceanFish("reaverfish_alpha", 1.0f, 4.5f));
        RenderingRegistry
            .registerEntityRenderingHandler(EntityArchelon.class, new RenderOceanFish("archelon", 1.5f, 1.9f));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityBabyColossoteus.class,
            new RenderOceanFish("colossoteus_baby", 1.0f, 1.0f));
        RenderingRegistry
            .registerEntityRenderingHandler(EntityBasilosaurus.class, new RenderOceanFish("basilosaurus", 1.2f, 2.0f));
        RenderingRegistry
            .registerEntityRenderingHandler(EntityDeadArchelon.class, new RenderOceanFish("archelon_dead", 1.5f, 1.9f));
        RenderingRegistry
            .registerEntityRenderingHandler(EntityHesperornis.class, new RenderOceanFish("hesperornis", 1.0f, 0.3f));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityIchthyosaurus.class,
            new RenderOceanFish("ichthyosaurus", 1.0f, 0.9f));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityIchthyosaurusTamed.class,
            new RenderOceanFish("ichthyosaurus", 1.0f, 0.9f));
        RenderingRegistry.registerEntityRenderingHandler(EntityLeech.class, new RenderOceanFish("leech", 1.0f, 0.4f));
        RenderingRegistry
            .registerEntityRenderingHandler(EntityLiopleurodon.class, new RenderOceanFish("liopleurodon", 1.5f, 2.5f));
        RenderingRegistry
            .registerEntityRenderingHandler(EntityMosasaur.class, new RenderOceanFish("mosasaur", 1.8f, 2.5f));
        RenderingRegistry
            .registerEntityRenderingHandler(EntityPlesiosaur.class, new RenderOceanFish("plesiosaur", 1.0f, 1.5f));
        RenderingRegistry
            .registerEntityRenderingHandler(EntityClownfish.class, new RenderOceanFish("clownfish", 1, .2F));
        RenderingRegistry
            .registerEntityRenderingHandler(EntityBlackClownfish.class, new RenderOceanFish("black_clownfish", 1, .2F));
        RenderingRegistry
            .registerEntityRenderingHandler(EntityBlueTang.class, new RenderOceanFish("blue_tang", 1, .2F));
        RenderingRegistry.registerEntityRenderingHandler(EntityLionfish.class, new RenderOceanFish("lionfish", 1, .6F));
        RenderingRegistry
            .registerEntityRenderingHandler(EntityMorayEel.class, new RenderOceanFish("moray_eel", 1, .9F));
        RenderingRegistry
            .registerEntityRenderingHandler(EntityBarracuda.class, new RenderOceanFish("barracuda", 1.3F, .8F));
        RenderingRegistry
            .registerEntityRenderingHandler(EntityCoelacanth.class, new RenderOceanFish("coelacanth", 1, .6F));
        RenderingRegistry
            .registerEntityRenderingHandler(EntityViperfish.class, new RenderOceanFish("viperfish", 1, .6F));
        RenderingRegistry
            .registerEntityRenderingHandler(EntityArapaima.class, new RenderOceanFish("arapaima", 1.6F, .6F));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityJapaneseSpiderCrab.class,
            new RenderOceanFish("japanese_spider_crab", 1.2F, 0.7F));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityGiantSiphonophore.class,
            new RenderOceanFish("giant_siphonophore", 1.3F, 2F));
        RenderingRegistry
            .registerEntityRenderingHandler(EntityWhaleShark.class, new RenderOceanFish("whale_shark", 2F, 1F));
        RenderingRegistry.registerEntityRenderingHandler(EntityNarwhal.class, new RenderOceanFish("narwhal", 1F, 0.9F));
        RenderingRegistry
            .registerEntityRenderingHandler(EntitySwordfish.class, new RenderOceanFish("swordfish", 2F, 0.9F));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityLiopleurodonFossil.class,
            new RenderDisplayFossil("liopleurodon_fossil", "liopleurodon_skeleton", 1.5F, 1.5F));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityPlesiosaurFossil.class,
            new RenderDisplayFossil("plesiosaur_fossil", "plesiosaur_fossil", 1F, 1.5F));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityMosasaurusFossil.class,
            new RenderDisplayFossil("mosasaur_fossil", "mosasaur_fossil", 1.8F, 1.5F));
        RenderingRegistry.registerEntityRenderingHandler(
            EntityAlphaReaverfishSkull.class,
            new RenderDisplayFossil("reaverfish_alpha_skull", "alpha_reaverfish_skull", 1F, 2.5F));
        RenderingRegistry.registerEntityRenderingHandler(EntityColossoteus.class, new RenderColossoteus());
        RenderingRegistry.registerEntityRenderingHandler(EntityColossoteusSonar.class, new RenderColossoteusSonar());
        RenderingRegistry.registerEntityRenderingHandler(
            EntityColossoteusFossil.class,
            new RenderDisplayFossil("colossoteus_fossil", 3));
        ColossoteusCameraShake.register();
    }
}
