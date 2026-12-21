package industries.angelic.mobrewindseamonsters.client.model;

import java.io.Reader;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.google.gson.Gson;

import industries.angelic.mobrewindseamonsters.MobRewindSeaMonsters;
import industries.angelic.mobrewindseamonsters.thirdparty.ThirdPartyAssets;

/** The trophy uses a static block model. Bake its rotated cubes once, before chunk tessellation. */
public final class TrophyGeometry {

    private static final String[] SIDES = { "north", "east", "south", "west", "up", "down" };
    // Corner bits select the high X, Z and Y bounds. Start at the top left of each face.
    private static final int[][] CORNERS = { { 5, 1, 0, 4 }, { 7, 3, 1, 5 }, { 6, 2, 3, 7 }, { 4, 0, 2, 6 },
        { 4, 6, 7, 5 }, { 2, 0, 1, 3 } };

    private Element[] elements;

    private static final class Element {

        float[] from, to;
        Rotation rotation;
        Map<String, Face> faces;
    }

    private static final class Rotation {

        String axis;
        float angle;
        float[] origin;
    }

    private static final class Face {

        float[] uv;
    }

    public static final class Vertex {

        public final float x, y, z, u, v, shade;

        private Vertex(Vector3f point, float u, float v, float shade) {
            x = point.x / 16;
            y = point.y / 16;
            z = point.z / 16;
            this.u = u;
            this.v = v;
            this.shade = shade;
        }
    }

    public static Vertex[][] load(String name, int facings) {
        try (Reader reader = ThirdPartyAssets.open("thalassophobia", "models/custom/" + name + ".json")) {
            if (reader != null) {
                TrophyGeometry model = new Gson().fromJson(reader, TrophyGeometry.class);
                Vertex[][] mesh = new Vertex[facings][];
                for (int i = 0; i < facings; i++) mesh[i] = model.bake(i);
                return mesh;
            }
        } catch (Exception failure) {
            MobRewindSeaMonsters.LOG.error("Cannot load " + name, failure);
        }
        return new Vertex[facings][0];
    }

    private Vertex[] bake(int facing) {
        List<Vertex> vertices = new ArrayList<>();
        for (Element box : elements) {
            Matrix4f transform = new Matrix4f().translate(8, 8, 8);
            if (facing < 4) transform.rotateY((float) (-Math.PI * .5 * facing));
            else transform.rotateX((float) (facing == 4 ? Math.PI * .5 : -Math.PI * .5));
            transform.translate(-8, -8, -8);
            Rotation r = box.rotation;
            if (r != null && r.angle != 0) {
                float[] p = r.origin;
                transform.translate(p[0], p[1], p[2])
                    .rotate(
                        (float) Math.toRadians(r.angle),
                        "x".equals(r.axis) ? 1 : 0,
                        "y".equals(r.axis) ? 1 : 0,
                        "z".equals(r.axis) ? 1 : 0)
                    .translate(-p[0], -p[1], -p[2]);
            }
            for (int side = 0; side < SIDES.length; side++) {
                float[] uv = box.faces.get(SIDES[side]).uv;
                float shade = side == 4 ? 1 : side == 5 ? .5F : ((side + facing) & 1) == 0 ? .8F : .6F;
                for (int i = 0; i < 4; i++) {
                    int corner = CORNERS[side][i];
                    Vector3f point = new Vector3f(
                        (corner & 1) == 0 ? box.from[0] : box.to[0],
                        (corner & 4) == 0 ? box.from[1] : box.to[1],
                        (corner & 2) == 0 ? box.from[2] : box.to[2]);
                    vertices.add(
                        new Vertex(
                            transform.transformPosition(point),
                            uv[i < 2 ? 0 : 2],
                            uv[i == 0 || i == 3 ? 1 : 3],
                            shade));
                }
            }
        }
        return vertices.toArray(new Vertex[vertices.size()]);
    }
}
