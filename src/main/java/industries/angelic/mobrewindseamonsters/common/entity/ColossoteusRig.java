package industries.angelic.mobrewindseamonsters.common.entity;

import java.io.Reader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.util.ResourceLocation;

import org.joml.Matrix3f;
import org.joml.Vector3f;

import com.geckolib.animation.AnimationProcessor;
import com.geckolib.animation.state.BoneSnapshot;
import com.geckolib.animation.state.ModelPose;
import com.geckolib.cache.animation.Animation;
import com.geckolib.cache.animation.BakedAnimations;
import com.geckolib.cache.model.BakedGeoModel;
import com.geckolib.loading.loader.GeckoLibGsonLoader;
import com.geckolib.loading.math.MolangContext;
import com.geckolib.renderer.base.GeoModelRenderer;
import com.geckolib.renderer.base.GeoRenderTransforms;

import industries.angelic.behavioral.entity.body.PartSlabs;
import industries.angelic.behavioral.entity.body.Tail;
import industries.angelic.mobrewindseamonsters.MobRewindSeaMonsters;
import industries.angelic.mobrewindseamonsters.thirdparty.ThirdPartyAssets;

/** CPU-only original-asset pose, shared by rendering and damage volumes. No client/GL or bundled original data. */
public final class ColossoteusRig {

    public static final String[] PARTS = { "head", "jaw", "body", "bone", "bone2", "bone3", "f1", "f2" };
    public static final double MAX_REACH = 40;
    /**
     * How far its model is raised to stand on its box, blocks: as authored its jaw and fins hang this far under its
     * root at its shortest stroke, so drawn as authored it lay sunk into any bed its box rested on. Raised, the bottom
     * of its box is the bottom of its body, and its box, its paths and its collisions all mean the same body.
     */
    public static final double LIFT = 2.5;
    private static boolean attempted;
    private static ColossoteusRig cached;
    private final BakedGeoModel model;
    private final BakedAnimations animations;
    /** Per clip, each bone's mean over it: what a shallower stroke keeps, its beat damped about it. */
    private final Map<String, Map<String, float[]>> rests = new ConcurrentHashMap<>();

    public ColossoteusRig(Reader geometry, Reader animation) {
        GeckoLibGsonLoader loader = new GeckoLibGsonLoader();
        model = loader.loadModel(new ResourceLocation("thalassophobia", "geo/colossoteus.geo.json"), geometry);
        animations = loader.loadAnimations(animation);
    }

    /** The rig from the Thalassophobia jar, read once; null when the jar is missing. */
    public static synchronized ColossoteusRig get() {
        if (attempted) return cached;
        attempted = true;
        try (Reader geometry = ThirdPartyAssets.open("thalassophobia", "geo/colossoteus.geo.json");
            Reader animation = ThirdPartyAssets.open("thalassophobia", "animations/colossoteus.animation.json")) {
            if (geometry != null && animation != null) {
                cached = new ColossoteusRig(geometry, animation);
                cached.warm();
            }
        } catch (Exception failure) {
            MobRewindSeaMonsters.LOG.error("Cannot load the Colossoteus rig from the Thalassophobia jar", failure);
        }
        return cached;
    }

    public BakedGeoModel model() {
        return model;
    }

    public BakedAnimations animations() {
        return animations;
    }

    public ModelPose pose(EntityColossoteus mob, float partial) {
        return pose(mob, partial, true);
    }

    /** Its pose, its tail bent along its path or, for the space its body keeps clear, straight behind it. */
    public ModelPose pose(EntityColossoteus mob, float partial, boolean bent) {
        double now = mob.animationTime(partial);
        double age = Math.max(0, now - mob.getActionStart());
        double loop = now + mob.getEntityId() * 17D;
        float stroke = mob.stroke(partial), beat = mob.beat(partial);
        ModelPose pose = clipPose(mob.getActionAnimation(), age, loop, mob.isInWater(), stroke, beat);
        if (age < 4) blend(
            pose,
            clipPose(
                mob.getPreviousAction(),
                Math.max(0, now - mob.getPreviousActionStart()),
                loop,
                mob.isInWater(),
                stroke,
                beat),
            (float) age / 4);
        applyFold(pose, mob.finFold(partial));
        float pitch = mob.prevRotationPitch + (mob.rotationPitch - mob.prevRotationPitch) * partial;
        applyPitch(pose, pitch);
        if (bent) fitTail(pose, mob, partial);
        // Bones turned by hand in the pose editor, on top of all that.
        for (Map.Entry<String, float[]> turn : mob.boneTurns()
            .entrySet()) {
            float[] t = turn.getValue();
            pose.get(turn.getKey())
                .ifPresent(b -> b.setRotation(b.getRotX() + t[0], b.getRotY() + t[1], b.getRotZ() + t[2]));
        }
        return pose;
    }

    /**
     * A clip's pose, as far as its stroke; its swim blended in from its still idle pose as far as it shows its beat, so
     * holding still it lies as its model does rather than curled as its swim's beat averages out.
     */
    private ModelPose clipPose(int action, double age, double loop, boolean water, float stroke, float beat) {
        ModelPose pose = sample(action, age, loop, water, stroke);
        if (action == 0 && water && beat < 1) blend(pose, sample(0, age, loop, false, 1), beat);
        return pose;
    }

    /** Each bone of {@code to} as far from {@code from} toward itself as {@code f}: 0 is {@code from}, 1 itself. */
    private static void blend(ModelPose to, ModelPose from, float f) {
        for (String name : to.bones()
            .keySet()) {
            BoneSnapshot a = from.get(name)
                .orElse(null),
                b = to.get(name)
                    .get();
            if (a == null) continue;
            b.setRotation(
                mix(a.getRotX(), b.getRotX(), f),
                mix(a.getRotY(), b.getRotY(), f),
                mix(a.getRotZ(), b.getRotZ(), f));
            b.setTranslation(
                mix(a.getTranslateX(), b.getTranslateX(), f),
                mix(a.getTranslateY(), b.getTranslateY(), f),
                mix(a.getTranslateZ(), b.getTranslateZ(), f));
            b.setScale(
                mix(a.getScaleX(), b.getScaleX(), f),
                mix(a.getScaleY(), b.getScaleY(), f),
                mix(a.getScaleZ(), b.getScaleZ(), f));
        }
    }

    /** The front of its gape, between its upper teeth on its head and its lower teeth on its jaw, in their geometry. */
    private static final Vector3f UPPER_TEETH = new Vector3f(0, 23.5F / 16, 13F / 16),
        LOWER_TEETH = new Vector3f(0, 26.5F / 16, 13F / 16);

    /**
     * The front of its gape in the world, and the way its head faces, posed so: where it bites, its jaw open or shut.
     */
    public double[] mouth(EntityColossoteus mob, ModelPose pose) {
        GeoRenderTransforms transforms = GeoModelRenderer.captureTransforms(model, pose);
        org.joml.Matrix4f head = transforms.getBone("head")
            .get()
            .geometryMatrix();
        Vector3f upper = head.transformPosition(new Vector3f(UPPER_TEETH)), lower = transforms.getBone("jaw")
            .get()
            .geometryMatrix()
            .transformPosition(new Vector3f(LOWER_TEETH));
        Vector3f facing = head.transformDirection(new Vector3f(0, 0, -1))
            .normalize();
        double yaw = Math.toRadians(mob.rotationYaw), sin = Math.sin(yaw), cos = Math.cos(yaw);
        double x = (upper.x + lower.x) / 2, y = (upper.y + lower.y) / 2, z = (upper.z + lower.z) / 2;
        return new double[] { mob.posX - cos * x + sin * z, mob.posY + y + .01, mob.posZ - sin * x - cos * z,
            -cos * facing.x + sin * facing.z, facing.y, -sin * facing.x - cos * facing.z };
    }

    /** Its gape and the way its head faces, as {@link #mouth}, were it pitched so with its swim as it is now. */
    public double[] mouthAt(EntityColossoteus mob, float pitch) {
        float old = mob.rotationPitch, oldPrev = mob.prevRotationPitch;
        mob.rotationPitch = mob.prevRotationPitch = pitch;
        try {
            return mouth(mob, pose(mob, 1, false));
        } finally {
            mob.rotationPitch = old;
            mob.prevRotationPitch = oldPrev;
        }
    }

    /** The tail bones, front to back, and the bone each hangs from. */
    private static final String[] TAIL = { "bone", "bone2", "bone3" }, TAIL_PARENT = { "body", "bone", "bone2" };
    /** The far end of bone3, the tip of its tail, in its own geometry, blocks. */
    private static final Vector3f TIP = new Vector3f(0, 26.89F / 16, 181.35F / 16);

    /**
     * Turns its tail bones so each joint lands on its tail's joint, front to back: the model drawn where its tail
     * steers. Each bone turns by the yaw and pitch between where its next joint is and where it should be, seen from
     * the bone it hangs from and its own roll; three times over, as the turns compound.
     */
    public void fitTail(ModelPose pose, EntityColossoteus mob, float partial) {
        Tail tail = mob.tail();
        double yaw = Math.toRadians(mob.prevRotationYaw + (mob.rotationYaw - mob.prevRotationYaw) * partial);
        double sin = Math.sin(yaw), cos = Math.cos(yaw);
        double ex = mob.prevPosX + (mob.posX - mob.prevPosX) * partial,
            ey = mob.prevPosY + (mob.posY - mob.prevPosY) * partial,
            ez = mob.prevPosZ + (mob.posZ - mob.prevPosZ) * partial;
        for (int pass = 0; pass < 3; pass++) for (int i = 0; i < TAIL.length; i++) {
            GeoRenderTransforms transforms = GeoModelRenderer.captureTransforms(model, pose);
            Vector3f joint = pivot(transforms, TAIL[i]);
            Vector3f next = i + 1 < TAIL.length ? pivot(transforms, TAIL[i + 1])
                : transforms.getBone(TAIL[i])
                    .get()
                    .geometryMatrix()
                    .transformPosition(new Vector3f(TIP));
            // Its tail's next joint, from the world into the model's frame: the inverse of bounds' turn by yaw.
            double wx = tail.x(i + 1, partial) - ex, wy = tail.y(i + 1, partial) - ey - .01,
                wz = tail.z(i + 1, partial) - ez;
            Vector3f wanted = new Vector3f((float) (-cos * wx - sin * wz), (float) wy, (float) (sin * wx - cos * wz))
                .sub(joint);
            Vector3f now = next.sub(joint);
            // The frame its yaw and pitch turn in: the bone it hangs from, then its own roll, which turns first.
            BoneSnapshot self = pose.get(TAIL[i])
                .get();
            Matrix3f toParent = new Matrix3f(
                transforms.getBone(TAIL_PARENT[i])
                    .get()
                    .geometryMatrix()).normal()
                        .rotateZ(self.getRotZ() + baseRotZ(TAIL[i]))
                        .transpose();
            toParent.transform(wanted);
            toParent.transform(now);
            double turnY = Math.atan2(wanted.x, wanted.z) - Math.atan2(now.x, now.z);
            float turnX = (float) (Math.atan2(-wanted.y, Math.hypot(wanted.x, wanted.z))
                - Math.atan2(-now.y, Math.hypot(now.x, now.z)));
            float wrappedY = (float) Math.atan2(Math.sin(turnY), Math.cos(turnY));
            pose.get(TAIL[i])
                .ifPresent(bone -> bone.setRotation(bone.getRotX() + turnX, bone.getRotY() + wrappedY, bone.getRotZ()));
        }
    }

    private float baseRotZ(String bone) {
        return model.getBone(bone)
            .map(b -> b.baseRotZ())
            .orElse(0F);
    }

    private static Vector3f pivot(GeoRenderTransforms transforms, String bone) {
        return transforms.getBone(bone)
            .get()
            .modelSpaceMatrix()
            .transformPosition(new Vector3f());
    }

    /** Its drawn tail joints and tip in the world, posed so: for checking the fit. */
    public double[][] drawnTail(EntityColossoteus mob, ModelPose pose) {
        GeoRenderTransforms transforms = GeoModelRenderer.captureTransforms(model, pose);
        double yaw = Math.toRadians(mob.rotationYaw), sin = Math.sin(yaw), cos = Math.cos(yaw);
        double[][] out = new double[TAIL.length + 1][];
        for (int i = 0; i <= TAIL.length; i++) {
            Vector3f p = i < TAIL.length ? pivot(transforms, TAIL[i])
                : transforms.getBone(TAIL[TAIL.length - 1])
                    .get()
                    .geometryMatrix()
                    .transformPosition(new Vector3f(TIP));
            out[i] = new double[] { mob.posX - cos * p.x + sin * p.z, mob.posY + p.y + .01,
                mob.posZ - sin * p.x - cos * p.z };
        }
        return out;
    }

    /**
     * Folds its fins back flat along its flanks as far as {@code fold}, 0 spread and 1 flat, as a fish draws its fins
     * in
     * to slip through a gap: the right fin turns about its own up axis, the left, whose bone the model rolls on its
     * side, about its own across axis, and both tuck in a little.
     */
    public static void applyFold(ModelPose pose, float fold) {
        if (fold <= 0) return;
        float sweep = FOLD_SWEEP * fold, tuck = FOLD_TUCK * fold;
        pose.get("f1")
            .ifPresent(fin -> fin.setRotation(fin.getRotX(), fin.getRotY() + sweep, fin.getRotZ() + tuck));
        pose.get("f2")
            .ifPresent(fin -> fin.setRotation(fin.getRotX() - sweep, fin.getRotY(), fin.getRotZ() - tuck));
    }

    /** How far its fins turn back to lie flat along its flanks, and tuck in, radians. */
    private static final float FOLD_SWEEP = (float) Math.toRadians(80), FOLD_TUCK = (float) Math.toRadians(30);

    public static void applyPitch(ModelPose pose, float pitch) {
        // Minecraft's negative pitch is nose-up. Gecko's model-space X rotation has the opposite sign.
        pose.get("all")
            .ifPresent(root -> root.setRotation((float) -Math.toRadians(pitch), 0, root.getRotZ()));
    }

    private static float mix(float a, float b, float f) {
        return a + (b - a) * f;
    }

    /** The clip an action plays: its roar, bite or sonar, or with none its swim or, out of water, idle loop. */
    public static String clip(int action, boolean water) {
        return action == EntityColossoteus.ROAR ? "roar"
            : action == EntityColossoteus.BITE ? "attack"
                : action == EntityColossoteus.SONAR ? "attack2" : water ? "swim" : "idle";
    }

    /** A clip's pose at its own full beat. */
    public ModelPose sample(int action, double age, double loop, boolean water) {
        return sample(action, age, loop, water, 1);
    }

    /**
     * A clip's pose, its stroke scaled: 1 is the clip's own beat, less a shallower one, as it swims where its tail beat
     * would hit the bed or the roof. Its jaw keeps its whole gape.
     */
    public ModelPose sample(int action, double age, double loop, boolean water, float stroke) {
        String clip = clip(action, water);
        Animation animation = animations.getAnimation("animation.colossoteus." + clip);
        ModelPose pose = ModelPose.create(model);
        if (animation != null) {
            double length = Math.max(.001, animation.length());
            // Baked clips use seconds; entity clocks use ticks. Passing ticks aliases the tail at 20x speed.
            double time = action == 0 ? (loop / 20) % length : Math.min(age / 20, length);
            pose.apply(AnimationProcessor.evaluate(animation, time, MolangContext.EMPTY), false);
            damp(pose, stroke, rest(clip, animation));
        }
        lift(pose);
        return pose;
    }

    /** Raises its model onto its box; see {@link #LIFT}. */
    private static void lift(ModelPose pose) {
        pose.get("all")
            .ifPresent(
                root -> root.setTranslation(
                    root.getTranslateX(),
                    root.getTranslateY() + (float) (LIFT * 16),
                    root.getTranslateZ()));
    }

    /**
     * Scales the clip's movement of every bone but the jaw about the bone's rest, its mean over the clip, so what the
     * clip holds still stays: the whole model's threefold size and its height.
     */
    private static void damp(ModelPose pose, float stroke, Map<String, float[]> rest) {
        if (stroke >= 1) return;
        for (String name : pose.bones()
            .keySet()) {
            float[] r = rest.get(name);
            if (name.equals("jaw") || r == null) continue;
            BoneSnapshot bone = pose.get(name)
                .get();
            bone.setRotation(
                r[0] + (bone.getRotX() - r[0]) * stroke,
                r[1] + (bone.getRotY() - r[1]) * stroke,
                r[2] + (bone.getRotZ() - r[2]) * stroke);
            bone.setTranslation(
                r[3] + (bone.getTranslateX() - r[3]) * stroke,
                r[4] + (bone.getTranslateY() - r[4]) * stroke,
                r[5] + (bone.getTranslateZ() - r[5]) * stroke);
            bone.setScale(
                r[6] + (bone.getScaleX() - r[6]) * stroke,
                r[7] + (bone.getScaleY() - r[7]) * stroke,
                r[8] + (bone.getScaleZ() - r[8]) * stroke);
        }
    }

    /** Each bone's rotation, translation and scale averaged over the clip, sampled 32 times along it. */
    private Map<String, float[]> rest(String clip, Animation animation) {
        return rests.computeIfAbsent(clip, c -> {
            Map<String, float[]> mean = new HashMap<>();
            int samples = 32;
            for (int i = 0; i < samples; i++) {
                ModelPose pose = ModelPose.create(model);
                pose.apply(
                    AnimationProcessor
                        .evaluate(animation, Math.max(.001, animation.length()) * i / samples, MolangContext.EMPTY),
                    false);
                for (String name : pose.bones()
                    .keySet()) {
                    BoneSnapshot b = pose.get(name)
                        .get();
                    float[] m = mean.computeIfAbsent(name, n -> new float[9]);
                    float[] v = { b.getRotX(), b.getRotY(), b.getRotZ(), b.getTranslateX(), b.getTranslateY(),
                        b.getTranslateZ(), b.getScaleX(), b.getScaleY(), b.getScaleZ() };
                    for (int k = 0; k < 9; k++) m[k] += v[k] / samples;
                }
            }
            return mean;
        });
    }

    /**
     * Each bone's middle as posed, from its root, world-oriented: the mean of its own points and those of every bone
     * under it, so a bone that only groups others has one too.
     */
    public Map<String, double[]> boneCenters(ModelPose pose, float yaw) {
        Map<String, double[]> sums = new HashMap<>();
        double sin = Math.sin(Math.toRadians(yaw)), cos = Math.cos(Math.toRadians(yaw));
        com.geckolib.cache.model.GeoBone[] current = { null };
        GeoModelRenderer.render(model, pose, bone -> {
            current[0] = bone;
            return true;
        }, (x, y, z, u, v, nx, ny, nz, r, g, b, a) -> {
            double wx = -cos * x + sin * z, wz = -sin * x - cos * z;
            for (com.geckolib.cache.model.GeoBone at = current[0]; at != null; at = at.parent()) {
                double[] sum = sums.computeIfAbsent(at.name(), k -> new double[4]);
                sum[0] += wx;
                sum[1] += y;
                sum[2] += wz;
                sum[3]++;
            }
        }, 1, 1, 1, 1);
        Map<String, double[]> centers = new HashMap<>();
        for (Map.Entry<String, double[]> each : sums.entrySet()) {
            double[] sum = each.getValue();
            centers.put(each.getKey(), new double[] { sum[0] / sum[3], sum[1] / sum[3], sum[2] / sum[3] });
        }
        return centers;
    }

    /** Tight per-bone world-oriented AABBs, including the original cube and hierarchy transforms. */
    public double[][] bounds(ModelPose pose, float yaw) {
        double[][] bounds = new double[PARTS.length][6];
        for (double[] b : bounds) {
            Arrays.fill(b, 0, 3, Double.POSITIVE_INFINITY);
            Arrays.fill(b, 3, 6, Double.NEGATIVE_INFINITY);
        }
        double sin = Math.sin(Math.toRadians(yaw)), cos = Math.cos(Math.toRadians(yaw));
        int[] current = { -1 };
        // This is Salamander's CPU vertex emitter, not its OpenGL renderer. One traversal, no tessellator.
        GeoModelRenderer.render(model, pose, bone -> {
            current[0] = Arrays.asList(PARTS)
                .indexOf(bone.name());
            return current[0] >= 0;
        }, (x, y, z, u, v, nx, ny, nz, r, g, b, a) -> {
            double[] box = bounds[current[0]];
            double wx = -cos * x + sin * z, wz = -sin * x - cos * z;
            box[0] = Math.min(box[0], wx);
            box[3] = Math.max(box[3], wx);
            box[1] = Math.min(box[1], y + .01);
            box[4] = Math.max(box[4], y + .01);
            box[2] = Math.min(box[2], wz);
            box[5] = Math.max(box[5], wz);
        }, 1, 1, 1, 1);
        return bounds;
    }

    /** How long along its body the slabs its parts are cut into are, blocks. */
    public static final double SLAB = 1;

    /**
     * It as it swims, whatever it is doing now, its fins folded, as they are by a bank: for planning where it would
     * be, at a moment {@code loop} ticks into its swim.
     */
    public ModelPose planPose(int action, double loop, float pitch, float stroke) {
        ModelPose pose = clipPose(action, 0, loop, true, stroke, 1);
        applyFold(pose, 1);
        applyPitch(pose, pitch);
        return pose;
    }

    /**
     * Per part, its slabs as posed, each a box at a heading, by their place along its body: a long part pitched, as
     * its jaw lunging, fills only the slabs along it, not the whole space over and under it. Empty for a part with no
     * cube.
     */
    public List<TreeMap<Integer, double[]>> slabs(ModelPose pose, float yaw) {
        return turn(modelSlabs(pose), yaw);
    }

    /** Per part, its slabs as posed in its model's own frame, before any heading; see {@link #turn}. */
    public List<TreeMap<Integer, double[]>> modelSlabs(ModelPose pose) {
        PartSlabs slabs = new PartSlabs(PARTS.length, SLAB);
        GeoModelRenderer.render(model, pose, bone -> {
            int part = Arrays.asList(PARTS)
                .indexOf(bone.name());
            slabs.part(part);
            return part >= 0;
        }, (x, y, z, u, v, nx, ny, nz, r, g, b, a) -> slabs.vertex(x, y + .01, z), 1, 1, 1, 1);
        List<TreeMap<Integer, double[]>> out = new ArrayList<>();
        for (int i = 0; i < PARTS.length; i++) out.add(slabs.slabs(i));
        return out;
    }

    /** Slabs in its model's frame as boxes at a heading. */
    public static List<TreeMap<Integer, double[]>> turn(List<TreeMap<Integer, double[]>> model, float yaw) {
        double sin = Math.sin(Math.toRadians(yaw)), cos = Math.cos(Math.toRadians(yaw));
        List<TreeMap<Integer, double[]>> out = new ArrayList<>();
        for (TreeMap<Integer, double[]> part : model) {
            TreeMap<Integer, double[]> turned = new TreeMap<>();
            for (Map.Entry<Integer, double[]> slab : part.entrySet()) {
                double[] m = slab.getValue(), box = { Double.POSITIVE_INFINITY, m[1], Double.POSITIVE_INFINITY,
                    Double.NEGATIVE_INFINITY, m[4], Double.NEGATIVE_INFINITY };
                for (double x : new double[] { m[0], m[3] }) for (double z : new double[] { m[2], m[5] }) {
                    double wx = -cos * x + sin * z, wz = -sin * x - cos * z;
                    box[0] = Math.min(box[0], wx);
                    box[3] = Math.max(box[3], wx);
                    box[2] = Math.min(box[2], wz);
                    box[5] = Math.max(box[5], wz);
                }
                turned.put(slab.getKey(), box);
            }
            out.add(turned);
        }
        return out;
    }

    /**
     * Per part, how low and high each of its slabs goes over everything a clip sweeps through at a pitch and stroke,
     * {low, high} by its place along its body, as {@link #slabs} places them: so its swim's beat and its bite's gape
     * are kept clear of blocks a stretch of it at a time.
     */
    public List<TreeMap<Integer, double[]>> sweptSlabs(String clip, float pitch, float stroke) {
        int below = (int) Math.floor(pitch / PITCH_STEP) * PITCH_STEP, above = below + PITCH_STEP;
        int steps = Math.max(1, Math.min(STROKE_STEPS, (int) Math.ceil(stroke * STROKE_STEPS - 1e-4)));
        Sweep[] sweeps = below == pitch ? new Sweep[] { sweep(clip, below, steps) }
            : new Sweep[] { sweep(clip, below, steps), sweep(clip, above, steps) };
        List<TreeMap<Integer, double[]>> out = new ArrayList<>();
        for (int i = 0; i < PARTS.length; i++) {
            TreeMap<Integer, double[]> heights = new TreeMap<>();
            for (Sweep sweep : sweeps) for (Map.Entry<Integer, double[]> slab : sweep.slabs.get(i)
                .entrySet()) {
                    double[] was = heights.get(slab.getKey()), now = slab.getValue();
                    heights.put(
                        slab.getKey(),
                        was == null ? new double[] { now[1], now[4] }
                            : new double[] { Math.min(was[0], now[1]), Math.max(was[1], now[4]) });
                }
            out.add(heights);
        }
        return out;
    }

    /**
     * Per part, the box everything a clip sweeps through fills at a pitch, heading and stroke: its swim's whole tail
     * beat, its bite's whole gape. Null for a part with no cube. The sweep is measured once per clip, two degrees of
     * pitch and tenth of stroke, as the outline of the part's points seen from above and their height, so any heading
     * costs only turning the outline; the pitches it mostly swims at are measured in the background as the rig loads.
     */
    public double[][] sweptBounds(String clip, float pitch, float yaw, float stroke) {
        // Its pitch between two measured ones, both taken; its stroke rounded up to a measured one, never smaller.
        int below = (int) Math.floor(pitch / PITCH_STEP) * PITCH_STEP, above = below + PITCH_STEP;
        int steps = Math.max(1, Math.min(STROKE_STEPS, (int) Math.ceil(stroke * STROKE_STEPS - 1e-4)));
        Sweep[] sweeps = below == pitch ? new Sweep[] { sweep(clip, below, steps) }
            : new Sweep[] { sweep(clip, below, steps), sweep(clip, above, steps) };
        double sin = Math.sin(Math.toRadians(yaw)), cos = Math.cos(Math.toRadians(yaw));
        double[][] bounds = new double[PARTS.length][];
        for (Sweep sweep : sweeps) for (int i = 0; i < PARTS.length; i++) {
            double[] outline = sweep.outline[i];
            if (outline.length == 0) continue;
            double[] b = bounds[i];
            if (b == null) {
                b = bounds[i] = new double[] { Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY,
                    Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY, Double.NEGATIVE_INFINITY,
                    Double.NEGATIVE_INFINITY };
            }
            for (int k = 0; k < outline.length; k += 2) {
                double x = outline[k], z = outline[k + 1], wx = -cos * x + sin * z, wz = -sin * x - cos * z;
                b[0] = Math.min(b[0], wx);
                b[3] = Math.max(b[3], wx);
                b[2] = Math.min(b[2], wz);
                b[5] = Math.max(b[5], wz);
            }
            b[1] = Math.min(b[1], sweep.low[i]);
            b[4] = Math.max(b[4], sweep.high[i]);
        }
        return bounds;
    }

    /** Seconds between the poses a sweep is measured at. */
    private static final double SWEEP_STEP = .1;
    private final Map<String, Sweep> sweeps = new ConcurrentHashMap<>();

    private static final class Sweep {

        /** Per part: the x, z corners of the outline of its points seen from above, in turn. */
        final double[][] outline = new double[PARTS.length][];
        final double[] low = new double[PARTS.length], high = new double[PARTS.length];
        /** Per part: its slabs over the whole sweep, in its own frame; see {@link #sweptSlabs}. */
        final List<TreeMap<Integer, double[]>> slabs = new ArrayList<>();
    }

    private Sweep sweep(String clip, int pitch, int steps) {
        return sweeps.computeIfAbsent(
            clip + '@' + pitch + '@' + steps,
            key -> measureSweep(clip, pitch, (float) steps / STROKE_STEPS));
    }

    private static final int PITCH_STEP = 2, STROKE_STEPS = 10, WARM_PITCH = 30;

    /** Measures the sweeps of every clip and stroke at the pitches it mostly swims at, off the game's threads. */
    private void warm() {
        Thread thread = new Thread(() -> {
            for (int pitch = -WARM_PITCH; pitch <= WARM_PITCH; pitch += PITCH_STEP)
                for (String clip : new String[] { "swim", "idle", "roar", "attack", "attack2" })
                    for (int steps = STROKE_STEPS; steps >= 1; steps--) sweep(clip, pitch, steps);
        }, "Colossoteus sweeps");
        thread.setDaemon(true);
        thread.setPriority(Thread.MIN_PRIORITY);
        thread.start();
    }

    private Sweep measureSweep(String clip, int pitch, float stroke) {
        Animation animation = animations.getAnimation("animation.colossoteus." + clip);
        double length = animation == null ? 0 : Math.max(.001, animation.length());
        int poses = animation == null ? 1 : (int) Math.ceil(length / SWEEP_STEP) + 1;
        List<List<double[]>> points = new ArrayList<>();
        Sweep sweep = new Sweep();
        for (int i = 0; i < PARTS.length; i++) {
            points.add(new ArrayList<>());
            sweep.low[i] = Double.POSITIVE_INFINITY;
            sweep.high[i] = Double.NEGATIVE_INFINITY;
        }
        int[] current = { -1 };
        PartSlabs slabs = new PartSlabs(PARTS.length, SLAB);
        for (int n = 0; n < poses; n++) {
            ModelPose pose = ModelPose.create(model);
            if (animation != null) {
                pose.apply(
                    AnimationProcessor
                        .evaluate(animation, poses == 1 ? 0 : length * n / (poses - 1), MolangContext.EMPTY),
                    false);
                damp(pose, stroke, rest(clip, animation));
            }
            lift(pose);
            applyPitch(pose, pitch);
            GeoModelRenderer.render(model, pose, bone -> {
                current[0] = Arrays.asList(PARTS)
                    .indexOf(bone.name());
                slabs.part(current[0]);
                return current[0] >= 0;
            }, (x, y, z, u, v, nx, ny, nz, r, g, b, a) -> {
                int i = current[0];
                points.get(i)
                    .add(new double[] { x, z });
                sweep.low[i] = Math.min(sweep.low[i], y + .01);
                sweep.high[i] = Math.max(sweep.high[i], y + .01);
                slabs.vertex(x, y + .01, z);
            }, 1, 1, 1, 1);
        }
        for (int i = 0; i < PARTS.length; i++) {
            sweep.outline[i] = hull(points.get(i));
            sweep.slabs.add(slabs.slabs(i));
        }
        return sweep;
    }

    /** The corners of the convex outline of points in a plane, by Andrew's monotone chain, as x, z in turn. */
    private static double[] hull(List<double[]> points) {
        if (points.isEmpty()) return new double[0];
        points.sort((p, q) -> p[0] != q[0] ? Double.compare(p[0], q[0]) : Double.compare(p[1], q[1]));
        double[][] chain = new double[points.size() * 2][];
        int k = 0;
        for (double[] p : points) {
            while (k >= 2 && cross(chain[k - 2], chain[k - 1], p) <= 0) k--;
            chain[k++] = p;
        }
        for (int i = points.size() - 2, lower = k + 1; i >= 0; i--) {
            double[] p = points.get(i);
            while (k >= lower && cross(chain[k - 2], chain[k - 1], p) <= 0) k--;
            chain[k++] = p;
        }
        int corners = Math.max(1, k - 1);
        double[] outline = new double[corners * 2];
        for (int i = 0; i < corners; i++) {
            outline[2 * i] = chain[i][0];
            outline[2 * i + 1] = chain[i][1];
        }
        return outline;
    }

    private static double cross(double[] o, double[] a, double[] b) {
        return (a[0] - o[0]) * (b[1] - o[1]) - (a[1] - o[1]) * (b[0] - o[0]);
    }
}
