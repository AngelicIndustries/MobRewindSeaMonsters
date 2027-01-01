package industries.angelic.mobrewindseamonsters;

import java.util.function.BiConsumer;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.function.Predicate;

import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.world.ChunkPosition;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

import cpw.mods.fml.common.registry.EntityRegistry;
import industries.angelic.mobrewindseamonsters.common.entity.EntityAlligatorGar;
import industries.angelic.mobrewindseamonsters.common.entity.EntityAlphaReaverfish;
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
import industries.angelic.mobrewindseamonsters.common.entity.EntityCookieCutterShark;
import industries.angelic.mobrewindseamonsters.common.entity.EntityCrab;
import industries.angelic.mobrewindseamonsters.common.entity.EntityDeadArchelon;
import industries.angelic.mobrewindseamonsters.common.entity.EntityDunkleosteus;
import industries.angelic.mobrewindseamonsters.common.entity.EntityElectrophorus;
import industries.angelic.mobrewindseamonsters.common.entity.EntityEurypterid;
import industries.angelic.mobrewindseamonsters.common.entity.EntityGiantClam;
import industries.angelic.mobrewindseamonsters.common.entity.EntityGlowFish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityGoldfish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityGulperEel;
import industries.angelic.mobrewindseamonsters.common.entity.EntityHelicoprion;
import industries.angelic.mobrewindseamonsters.common.entity.EntityHesperornis;
import industries.angelic.mobrewindseamonsters.common.entity.EntityIchthyosaurus;
import industries.angelic.mobrewindseamonsters.common.entity.EntityJapaneseSpiderCrab;
import industries.angelic.mobrewindseamonsters.common.entity.EntityJellyfish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityLeech;
import industries.angelic.mobrewindseamonsters.common.entity.EntityLeedsichthys;
import industries.angelic.mobrewindseamonsters.common.entity.EntityLionfish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityLiopleurodon;
import industries.angelic.mobrewindseamonsters.common.entity.EntityMakaMakaInGround;
import industries.angelic.mobrewindseamonsters.common.entity.EntityMakaMakaSwim;
import industries.angelic.mobrewindseamonsters.common.entity.EntityManta;
import industries.angelic.mobrewindseamonsters.common.entity.EntityMegalodon;
import industries.angelic.mobrewindseamonsters.common.entity.EntityMegapiranha;
import industries.angelic.mobrewindseamonsters.common.entity.EntityMegastar;
import industries.angelic.mobrewindseamonsters.common.entity.EntityMorayEel;
import industries.angelic.mobrewindseamonsters.common.entity.EntityMosasaur;
import industries.angelic.mobrewindseamonsters.common.entity.EntityNarwhal;
import industries.angelic.mobrewindseamonsters.common.entity.EntityOarfish;
import industries.angelic.mobrewindseamonsters.common.entity.EntityOctus;
import industries.angelic.mobrewindseamonsters.common.entity.EntityOrthoceras;
import industries.angelic.mobrewindseamonsters.common.entity.EntityPanderodus;
import industries.angelic.mobrewindseamonsters.common.entity.EntityPlesiosaur;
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
import industries.angelic.mobrewindseamonsters.config.SeaMonstersConfig;

/** Bind Behavioral's optional spawn API once. Older snapshots keep the original spawn rules. */
public final class SpawnRules {

    private static Function<Class<?>, Predicate<EntityLiving>> overrides = type -> null;

    private SpawnRules() {}

    @SuppressWarnings("unchecked")
    public static void load() {
        try {
            Class<?> api = Class.forName("industries.angelic.behavioral.entity.NaturalSpawns");
            overrides = (Function<Class<?>, Predicate<EntityLiving>>) api
                .getMethod("configure", String.class, Class[].class, Class[].class, Class[].class)
                .invoke(
                    null,
                    "mobrewindseamonsters",
                    new Class<?>[] {},
                    new Class<?>[] { EntityCrab.class, EntityBaskingShark.class, EntitySunfish.class, EntityTuna.class,
                        EntityOarfish.class, EntityManta.class, EntityBullShark.class, EntityMegalodon.class,
                        EntityShark.class, EntityHelicoprion.class, EntityXiphactinus.class, EntityGlowFish.class,
                        EntityAnglerfish.class, EntityGulperEel.class, EntityGoldfish.class, EntityOctus.class,
                        EntityAnomalocaris.class, EntityPanderodus.class, EntityVertebrat.class,
                        EntityCookieCutterShark.class, EntityMegapiranha.class, EntityPuffer.class,
                        EntitySeaHorse.class, EntityAlligatorGar.class, EntityJellyfish.class, EntitySeaSnake.class,
                        EntityEurypterid.class, EntityAmmonita.class, EntityOrthoceras.class, EntityReaverfish.class,
                        EntityZapfin.class, EntityCnidaria.class, EntitySeaPhantom.class, EntityElectrophorus.class,
                        EntityYetiCrab.class, EntitySeaPickle.class, EntitySeaSludge.class, EntitySeaUrchin.class,
                        EntityGiantClam.class, EntityMegastar.class, EntityBathotrap.class,
                        EntityMakaMakaInGround.class, EntityMakaMakaSwim.class, EntityWhale.class,
                        EntityLeedsichthys.class, EntityRiffhead.class, EntityTusoteuthis.class,
                        EntityDunkleosteus.class, EntityAlphaReaverfish.class, EntityArchelon.class,
                        EntityBabyColossoteus.class, EntityBasilosaurus.class, EntityDeadArchelon.class,
                        EntityHesperornis.class, EntityIchthyosaurus.class, EntityLeech.class, EntityLiopleurodon.class,
                        EntityMosasaur.class, EntityPlesiosaur.class, EntityColossoteus.class, EntityClownfish.class,
                        EntityBlackClownfish.class, EntityBlueTang.class, EntityLionfish.class, EntityMorayEel.class,
                        EntityBarracuda.class, EntityCoelacanth.class, EntityViperfish.class, EntitySwordfish.class,
                        EntityNarwhal.class, EntityWhaleShark.class, EntityJapaneseSpiderCrab.class,
                        EntityArapaima.class },
                    new Class<?>[] {});
            try {
                java.lang.reflect.Method shore = api.getMethod("allowShore", Class.class);
                shore.invoke(null, EntityCrab.class);
                shore.invoke(null, EntityHesperornis.class);
            } catch (NoSuchMethodException older) {
                // Older profiles support only the water placement for these two species.
            }
            try {
                BiConsumer<Class<?>, BiPredicate<World, ChunkPosition>> register = (BiConsumer<Class<?>, BiPredicate<World, ChunkPosition>>) api
                    .getMethod("candidateRules")
                    .invoke(null);
                candidates(register);
            } catch (NoSuchMethodException older) {
                // Earlier Behavioral builds still enforce these checks on the entity.
            }
        } catch (ClassNotFoundException older) {
            // Behavioral releases predating spawn profiles.
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot configure mobrewindseamonsters natural spawning", e);
        }
    }

    private static void candidates(BiConsumer<Class<?>, BiPredicate<World, ChunkPosition>> register) {
        BiPredicate<World, ChunkPosition> night = (w, p) -> w.provider.dimensionId == 0 && !w.isDaytime();
        register.accept(EntityGlowFish.class, night);
        register.accept(EntityOctus.class, night);
        register.accept(EntitySeaPhantom.class, night);
        register.accept(EntityAlphaReaverfish.class, (w, p) -> w.provider.dimensionId == 0);
        register.accept(
            EntityJellyfish.class,
            (w, p) -> EntityJellyfish.candidate(w, p.chunkPosX, p.chunkPosY, p.chunkPosZ));
        // Keep the solid-roof and water scans for the selected fish.
        register.accept(EntityCoelacanth.class, (w, p) -> darkWater(w, p, SeaMonstersConfig.coelacanthMinimumDepth));
        register.accept(EntityViperfish.class, (w, p) -> darkWater(w, p, SeaMonstersConfig.viperfishMinimumDepth));
    }

    private static boolean darkWater(World world, ChunkPosition pos, int depth) {
        int x = pos.chunkPosX, y = pos.chunkPosY, z = pos.chunkPosZ;
        // Transparent water can extend above the height map.
        return world.getBlockLightValue(x, y, z) <= 7
            && (world.getHeightValue(x, z) - y >= depth || world.getBlock(x, y + depth - 1, z)
                .getMaterial() == Material.water);
    }

    public static boolean builtin(Class<?> type) {
        return overrides.apply(type) == null;
    }

    public static boolean accepts(EntityLiving mob) {
        return industries.angelic.mobrewindseamonsters.thirdparty.ThirdPartyAssets.has("thalassophobia")
            && overrides.apply(mob.getClass())
                .test(mob);
    }

    public static void addSpawn(Class<? extends EntityLiving> type, int weight, int min, int max, EnumCreatureType kind,
        BiomeGenBase... biomes) {
        if (builtin(type)) EntityRegistry.addSpawn(type, weight, min, max, kind, biomes);
    }
}
