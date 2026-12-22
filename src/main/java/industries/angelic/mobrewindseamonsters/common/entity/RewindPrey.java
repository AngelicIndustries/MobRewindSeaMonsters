package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.entity.EntityCreature;

import cpw.mods.fml.common.Loader;
import industries.angelic.behavioral.compat.modern.ModernGoal;
import industries.angelic.behavioral.compat.modern.goal.TargetGoals;
import industries.angelic.behavioral.entity.nav.NavProfile;
import industries.angelic.mobrewind.common.entity.EntityBlobfish;
import industries.angelic.mobrewind.common.entity.EntityCatfish;
import industries.angelic.mobrewind.common.entity.EntityFrilledShark;
import industries.angelic.mobrewind.common.entity.EntityHammerheadShark;

/** Keep the same goal paths in both installations without searching for missing prey. */
enum RewindPrey {

    BLOBFISH,
    CATFISH,
    LARGE_CATFISH,
    SMALL_CATFISH,
    FRILLED_SHARK,
    HAMMERHEAD_SHARK;

    <E extends EntityCreature> ModernGoal<E> goal(String path, NavProfile nav) {
        if (Loader.isModLoaded("mobrewind")) return Installed.goal(this, path, nav);
        return new ModernGoal<E>(path, nav) {

            @Override
            public boolean canUse() {
                return false;
            }
        };
    }

    private static final class Installed {

        static <E extends EntityCreature> ModernGoal<E> goal(RewindPrey prey, String path, NavProfile nav) {
            switch (prey) {
                case BLOBFISH:
                    return new TargetGoals.NearestAttackable<>(path, nav, EntityBlobfish.class, false);
                case CATFISH:
                    return new TargetGoals.NearestAttackable<>(path, nav, EntityCatfish.class, false);
                case LARGE_CATFISH:
                case SMALL_CATFISH:
                    return new TargetGoals.NearestAttackable<>(
                        path,
                        nav,
                        EntityCatfish.class,
                        10,
                        false,
                        fish -> (fish.getCatfishSize() == 2) == (prey == LARGE_CATFISH));
                case FRILLED_SHARK:
                    return new TargetGoals.NearestAttackable<>(path, nav, EntityFrilledShark.class, false);
                case HAMMERHEAD_SHARK:
                    return new TargetGoals.NearestAttackable<>(path, nav, EntityHammerheadShark.class, false);
                default:
                    throw new AssertionError(prey);
            }
        }
    }
}
