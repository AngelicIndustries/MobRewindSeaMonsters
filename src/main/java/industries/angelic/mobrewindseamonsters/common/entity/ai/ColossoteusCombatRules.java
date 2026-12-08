package industries.angelic.mobrewindseamonsters.common.entity.ai;

/** Small, deterministic combat rules shared by the state machine and regression tests. */
public final class ColossoteusCombatRules {

    /** Movement feel. A thirty-block animal turns slowly and cruises a little faster than a boat. */
    public static final float YAW_SPEED = 1.5F;
    /**
     * Per-tick swim acceleration. With the .8 water drag the steady top speed is roughly SWIM_ACCEL / .2 blocks
     * per tick (.19 -> ~.95). A vanilla/EFR boat does ~.4, and the chase loses some to braking and turning, so
     * this needs comfortable headroom to actually run a boat down.
     */
    public static final double SWIM_ACCEL = .19;
    /** Its thrust backing up, a third of its full: it backs off a bank or out of a corner slowly. */
    public static final float REVERSE_THRUST = .35F;

    /** Depth control. The whole visible body stays under water except a deliberate shore breach. */
    public static final double SUBMERGE_MARGIN = .5;
    /**
     * How far the ROOT stays BELOW the surface during a shore lunge at most. The root never leaves the water; its low
     * body surges up the bank, its jaws at the prey's height. Keep this positive so the whole body doesn't clear the
     * surface and scythe the shore.
     */
    public static final double BREACH_DEPTH = 1;

    /**
     * Shore lunges. LUNGE_REACH is how far off prey on the shore its gape may be to lunge at them; MAX_SURGE how far
     * the
     * lunge carries its root toward them at most, up a shelving bank its head kept it off; JAW_REACH how near its gape
     * has to come to them, blocks, for its jaws to close on them.
     */
    public static final double LUNGE_REACH = 14, MAX_SURGE = 12, JAW_REACH = 1.5;
    /**
     * How far it pitches nose up to lunge, degrees: its head and jaws come out of the water while its body stays under
     * the surface and its tail hangs below.
     */
    public static final float LUNGE_PITCH = -30;
    public static final int WINDUP = 8, LUNGE = 20, SHORE_COOLDOWN = 100;

    /** Sonar. A forward-only pulse; only fires while the target sits inside a tight facing cone. */
    public static final int SONAR_CHARGE = 20, SONAR_COOLDOWN = 80, SONAR_AIM_TIMEOUT = 240;
    public static final double SONAR_MIN = 5, SONAR_RANGE = 40;

    /** Ranged-pressure retreat and its return. */
    public static final int RETREAT_TIME = 240, REENGAGE_TIME = 600, REENGAGE_PURSUIT = 40;
    public static final double SAFE_RANGE = 48, REENGAGE_REACH = 256;

    private ColossoteusCombatRules() {}

    public static boolean swimmerEndsRetreat(boolean eligible, boolean water, double distanceSquared) {
        return eligible && water && distanceSquared <= REENGAGE_REACH * REENGAGE_REACH;
    }

    public static float bodyPitch(double vertical, double horizontal, boolean shore) {
        float limit = shore ? 8 : 25;
        float desired = (float) -Math.toDegrees(Math.atan2(vertical, Math.max(.001, horizontal)));
        return Math.max(-limit, Math.min(limit, desired));
    }

    /** A narrow forward cone, including vertical aim: never launch sideways/backwards while still turning. */
    public static boolean sonarAligned(double dx, double dy, double dz, float yaw, float pitch) {
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        float wantedYaw = horizontal < .001 ? yaw : (float) Math.toDegrees(Math.atan2(-dx, dz));
        double yawError = (wantedYaw - yaw) % 360;
        if (yawError > 180) yawError -= 360;
        if (yawError < -180) yawError += 360;
        double wantedPitch = -Math.toDegrees(Math.atan2(dy, horizontal));
        return Math.abs(yawError) <= 12 && Math.abs(wantedPitch - pitch) <= 15;
    }

    /** Do not park aiming straight up/down when the body's pitch limit cannot reach the firing cone. */
    public static boolean sonarPitchReachable(double vertical, double horizontal) {
        return Math.abs(Math.toDegrees(Math.atan2(vertical, horizontal))) <= 40;
    }

    public static final class RangedPressure {

        private long firstHit;
        private int hits;

        public void reset() {
            hits = 0;
        }

        /** Three accepted, damaging projectile hits in eight seconds; zero/canceled hits never call this. */
        public boolean record(long tick) {
            if (hits == 0 || tick < firstHit || tick - firstHit > 160) {
                firstHit = tick;
                hits = 0;
            }
            if (++hits < 3) return false;
            hits = 0;
            return true;
        }
    }
}
