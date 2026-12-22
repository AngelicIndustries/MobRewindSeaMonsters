package industries.angelic.mobrewindseamonsters.common.entity;

import java.util.ArrayList;
import java.util.List;

/** Scaled idle bounds in model space. Keep part IDs identical even without the optional asset jar. */
final class FossilParts {

    static final int MAX_REACH = 18;

    private final EntityDisplayFossil fossil;
    private final List<GiantPart> parts = new ArrayList<>();

    private FossilParts(EntityDisplayFossil fossil) {
        this.fossil = fossil;
    }

    static GiantPart[] create(EntityDisplayFossil fossil, String id) {
        FossilParts body = new FossilParts(fossil);
        switch (id) {
            case "colossoteus_fossil":
                body.box("head", -3.5, 3.2, 4.2, 7.5, -13.5, -6.5);
                body.box("jaw", -3.2, 3.8, -1.2, 6, -12.4, -4.7);
                body.box("neck", -1.2, 1.6, 4.5, 7.3, -7.4, -4.9);
                body.box("ribs", -2.9, 3.1, 1.6, 10.3, -5.5, 3.1);
                body.box("left", 2.4, 7.7, 2.1, 4, -2.7, 1.1);
                body.box("right", -7.3, -1.9, 1.1, 3.4, -3, .3);
                body.box("back", -2.8, .9, 7.2, 11.7, 1.7, 7.7);
                body.box("tail", -2.7, 0, 7.2, 10.8, 7.1, 12.9);
                body.box("tip", -1.6, 2, 4.6, 8.8, 12.1, 16.2);
                break;
            case "mosasaur_fossil":
                body.box("head", -.2, 2, -.4, 2.3, -7.9, -4.2);
                body.box("ribs", -.8, 1.8, 0, 2.7, -4.5, 2);
                body.box("tail", .1, 1.4, 1.3, 2.6, 1.8, 4.7);
                body.box("bend", -1, 1.1, 1, 2.2, 4.3, 7.5);
                body.box("end", -2.7, -.2, 1.1, 3.1, 7, 9.4);
                body.box("tip", -4.5, -2, 1, 3, 8.8, 10.3);
                body.box("frontLeft", 1.5, 2.9, .1, 1.2, -3.8, -2);
                body.box("frontRight", -1.6, -.5, -.2, .9, -3.6, -1.6);
                body.box("rearLeft", 1.3, 3, .8, 1.9, .6, 2.2);
                body.box("rearRight", -1, .4, .5, 1.7, .7, 2.5);
                break;
            case "liopleurodon_fossil":
                body.box("head", -1.7, .6, -.1, 1.7, -5.6, -2.5);
                body.box("neck", -.3, .6, 1, 2, -3.1, -1.7);
                body.box("ribs", -1, 1.2, .1, 2.1, -2.3, 2.5);
                body.box("tail", -1, .3, .6, 1.8, 2.3, 4.7);
                body.box("tip", -2, -.5, .3, 1.2, 4.4, 6.6);
                body.box("frontLeft", .9, 2.7, -.4, 1.1, -3.1, -1.7);
                body.box("frontRight", -2.7, -.5, -.3, 1, -2.6, -1.7);
                body.box("rearLeft", .7, 1.9, -.2, 1.2, 1.6, 3.6);
                body.box("rearRight", -2.6, -.6, -.2, 1.1, 1.5, 2.8);
                break;
            case "plesiosaur_fossil":
                body.box("head", -1.1, 0, .1, 1, -4.2, -2.9);
                body.box("neck", -.6, .4, .1, 1.5, -3.3, -.3);
                body.box("ribs", -.9, 1, .1, 2.1, -.7, 1.8);
                body.box("tail", -1, .3, 1.5, 2.1, 1.5, 3.7);
                body.box("frontLeft", .7, 2.1, -.1, .7, -1.2, -.2);
                body.box("frontRight", -2.1, -.6, .1, .9, -1, -.3);
                body.box("rearLeft", .5, 2, .6, 1.3, 1.4, 2.3);
                body.box("rearRight", -2.1, -.6, 1, 1.4, 1.3, 2.2);
                break;
            case "reaverfish_alpha_skull":
                body.box("head", -1.5, 1.5, 1.2, 6.4, -2.6, 2.3);
                body.box("jaw", -1.5, 1.5, -.2, 2.7, -2.7, 1.6);
                body.box("crest", -1.5, 1.5, 5, 8, -1.9, 1);
                body.box("left", 1.4, 4.2, 1.2, 6.4, -2.6, 1.3);
                body.box("right", -4.2, -1.4, 1.2, 6.4, -2.6, 1.3);
                break;
            case "orthoceras_cone":
                body.box("shell", -2.1, 2.1, 0, .6, -.3, .3);
                break;
            default:
                throw new IllegalArgumentException(id);
        }
        return body.parts.toArray(new GiantPart[0]);
    }

    // Vanilla checks distance to the center of each targeted entity on the server.
    private void box(String name, double left, double right, double bottom, double top, double front, double rear) {
        int nx = (int) Math.ceil((right - left) / 3);
        int ny = (int) Math.ceil((top - bottom) / 3);
        int nz = (int) Math.ceil((rear - front) / 3);
        double w = (right - left) / nx, h = (top - bottom) / ny, d = (rear - front) / nz;
        for (int x = 0; x < nx; x++) for (int y = 0; y < ny; y++) for (int z = 0; z < nz; z++) {
            parts.add(
                new GiantPart(
                    fossil,
                    name + parts.size(),
                    left + (x + .5) * w,
                    bottom + (y + .5) * h,
                    front + (z + .5) * d,
                    w,
                    h,
                    d));
        }
    }
}
