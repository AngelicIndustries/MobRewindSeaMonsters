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
     * How far under the surface its root, the bottom of its box and its body, swims: cruising and stalking, which
     * hides all of it, and risen to engage prey in the water.
     */
    public static final double DEEP_DEPTH = 14, ENGAGE_DEPTH = 10.5;
    /** How high over its root its sonar leaves it, and it aims from, blocks. */
    public static final double SONAR_HEIGHT = 5;
    /**
     * How far the ROOT stays BELOW the surface during a shore lunge at most. Its root, the bottom of its body, never
     * comes within this of the surface; its low body surges up the bank, its jaws at the prey's height, so the whole
     * body doesn't clear the surface and scythe the shore.
     */
    public static final double BREACH_DEPTH = 3.5;

    /**
     * The height a listener hears its sounds from, given its box's bottom and top, the first block over the water
     * there and whether the listener's head is under water. All under water, or with no water over it, they come
     * from its head at the top of its box. With any of it out of the water, a listener in the air hears them from
     * above the surface and one under water from the top block of water, so neither hears them through the surface.
     */
    public static double soundY(double bottom, double top, double surface, boolean listenerUnderWater) {
        if (Double.isInfinite(surface) || top <= surface) return top - .5;
        return listenerUnderWater ? Math.max(bottom, surface - .5) : Math.max(top - .5, surface + .5);
    }

    /**
     * Shore lunges. LUNGE_REACH is how far off prey on the shore its gape may be to lunge at them; MAX_SURGE how far
     * the
     * lunge carries its root toward them at most, up a shelving bank its head kept it off; JAW_REACH how near its gape
     * has to come to them, blocks, for its jaws to close on them: 2, as its lower jaw keeps its gape 1.3 blocks off a
     * sheer bank, and prey on the bank's edge block has to be well inside its bite however it comes at them.
     */
    public static final double LUNGE_REACH = 18, MAX_SURGE = 16, JAW_REACH = 2;
    /**
     * How far it pitches nose up to lunge, degrees, steepest first: its head and jaws come out of the water while its
     * body stays under the surface and its tail hangs below. At prey low at the water's edge it lunges flatter, so its
     * front slides higher up the shelving bed, as an orca up a beach, its jaws still level with them; never level,
     * which would lay its whole body along the surface.
     */
    public static final float[] LUNGE_PITCHES = { -30, -15 };
    public static final int WINDUP = 8, LUNGE = 20, SHORE_COOLDOWN = 100;

    /** Sonar. A forward-only pulse; only fires while the target sits inside a tight facing cone. */
    public static final int SONAR_CHARGE = 20, SONAR_COOLDOWN = 80, SONAR_AIM_TIMEOUT = 240;
    public static final double SONAR_MIN = 5, SONAR_RANGE = 40;

    /**
     * Its answer to being shot from where it can't reach. It goes SAFE_RANGE blocks from the shooter at least, or 24
     * beyond where they are, FURTHER more each time it is shot again on its way, up to MAX_RANGE; it lies low there
     * STAY_AWAY ticks, counted from when it got there, or from LEAVING ticks after it was shot if it can't get that
     * far;
     * then for COME_BACK ticks at most it swims back to where it was shot.
     */
    public static final int STAY_AWAY = 3600, LEAVING = 600, COME_BACK = 1200;
    public static final double SAFE_RANGE = 48, FURTHER = 32, MAX_RANGE = 128;
    /** How near a shooter in the water has to be for it to turn back and fight them rather than stay away. */
    public static final double SWIMMER_FIGHT = 64;

    private ColossoteusCombatRules() {}

    /** How far from the shooter it goes, now {@code distance} from them, having gone {@code range} so far, or 0. */
    public static double retreatRange(double distance, double range) {
        return range <= 0 ? Math.min(MAX_RANGE, Math.max(SAFE_RANGE, distance + 24))
            : Math.min(MAX_RANGE, Math.max(range + FURTHER, distance + 24));
    }

    static final float SWIM_PITCH_LIMIT = 25;

    public static float bodyPitch(double vertical, double horizontal, boolean shore) {
        float limit = shore ? 8 : SWIM_PITCH_LIMIT;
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
}
