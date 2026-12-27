package industries.angelic.mobrewindseamonsters.common.entity;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.boss.EntityDragonPart;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;

import industries.angelic.behavioral.entity.body.BodyShape;

/** Native attack targets. Only the parent handles movement, persistence and damage. */
final class GiantPart extends EntityDragonPart {

    static final int MAX_REACH = 40;

    private final EntityLiving parent;
    private final double side;
    private final double pivotY, pivotZ, up, back, halfWidth, halfHeight, halfLength;

    // Bounds in blocks from the scaled idle and swim clips. +Z runs from nose to tail.
    // Keep anchors near the point of impact for the server's use-entity distance check.
    static GiantPart[] create(EntityOceanGiant fish, String id) {
        switch (id) {
            case "reaverfish_alpha":
                return new Body(fish, 2.8125, 1.9375).section("head", -2.55, 2.3, 3, 0, 6.8)
                    .section("trunk", 2.3, 9.6, 2.7, 0, 6.2)
                    .section("body", 9.6, 16, 2.4, 0, 6)
                    .section("rear", 16, 20.5, 1.65, 0, 5.6)
                    .section("tail", 20.5, 25, 1.6, 0, 5)
                    .section("fin", 25, 32.5, 3.9, -.5, 6.9)
                    .build();
            case "basilosaurus":
                return new Body(fish, .9, .15).section("head", -2.1, .2, .5, .45, 1.65)
                    .section("body", .2, 3.2, .75, 0, 2)
                    .section("rear", 3.2, 6.1, .6, 0, 2.1)
                    .section("tail", 6.1, 8.2, .36, -.25, 1.7)
                    .section("flukes", 8.2, 9.5, 1.67, -.5, 1.72)
                    .build();
            case "liopleurodon":
                return new Body(fish, 1.125, .9375).section("head", -2.4, .9, .58, 0, 1.3)
                    .section("body", .9, 5.4, .91, 0, 2.1)
                    .section("tail", 5.4, 7.5, .53, 0, 1.7)
                    .section("tip", 7.5, 9, .3, 0, 1)
                    .build();
            case "mosasaur":
                return new Body(fish, 2.25, 1.2375).section("head", -2.5, 1.2, 1.1, 1.2, 3.3)
                    .section("body", 1.2, 7.6, 1.6, .55, 4.25)
                    .section("rear", 7.6, 11.7, .92, 1.1, 4.1)
                    .section("tail", 11.7, 18, .55, .1, 3.5)
                    .build();
            case "plesiosaur":
                return new Body(fish, .75, 0).section("neck", -4, .8, .28, .5, 1.1)
                    .section("body", .8, 3.8, .93, 0, 1.4)
                    .section("tail", 3.8, 6.5, .35, .23, 1.1)
                    .build();
            case "leedsichthys":
                return new Body(fish, 2.55, .075).section("head", -3.4, 2, 2.1, -.5, 5.4)
                    .section("trunk", 2, 11.5, 2.3, -.2, 5.4)
                    .section("body", 11.5, 17.6, 2, .8, 5.3)
                    .section("tail", 17.6, 23.5, 1.25, 1.8, 4.7)
                    .section("fin", 23.5, 26.8, .85, -.6, 6.6)
                    .build();
            case "narwhal":
                return new Body(fish, 0, 0).section("tusk", -2.77, -1.2, .08, .35, .55)
                    .section("head", -1.2, -.65, .28, .13, .78)
                    .section("body", -.65, 1, .38, 0, 1)
                    .section("tail", 1, 2.3, .34, 0, .9)
                    .section("flukes", 2.3, 2.95, .69, .03, .7)
                    .build();
            case "whale_shark":
                return new Body(fish, 1.0625, .75).section("head", -2.42, -.55, 1.38, .1, 1.56)
                    .section("body", -.55, 3, 1.2, 0, 2.92)
                    .section("rear", 3, 5.25, .95, 0, 2.2)
                    .section("tail", 5.25, 7, .65, .1, 1.9)
                    .section("fin", 7, 8.7, .55, 0, 3.72)
                    .build();
            case "giant_siphonophore":
                // Two loops, the second hanging below the first. The compact pose fits the parent box.
                return new Body(fish, 1.05625 + EntityGiantSiphonophore.LIFT, 0).coil(0, .9, 1.4, 1.5, 1.5, 1.8)
                    .coil(1, 3.7, 1.95, 1.9, 1.9, 1.3)
                    .coil(2, 5.9, 2, 3.2, 1.15, 1.65)
                    .coil(3, 4.9, 1.95, 5.3, 1.35, 1.3)
                    .coil(4, 2, 1.85, 6.1, 1.75, 1.15)
                    .coil(5, -1, 2, 5, 1.5, 1.45)
                    .coil(6, -2.7, 1, 3.5, 1.3, 1.45)
                    .coil(7, -3.2, -.25, 1.25, 1.15, 1.6)
                    .coil(8, -2, -.2, -1.4, 1.5, 1.5)
                    .coil(9, .7, -.5, -1.95, 1.65, 1.15)
                    .coil(10, 3.5, -1.2, -.7, 1.35, 1.4)
                    .coil(11, 4.8, -1.1, 1.75, 1.2, 1.7)
                    .coil(12, 3.6, -1.65, 4, 1.55, 1.3)
                    .coil(13, .5, -2.1, 4, 1.8, 1.3)
                    .build();
            case "whale":
                return new Body(fish, 1.5, .125).section("head", -4.6, 0, 1.7, 0, 3.2)
                    .section("trunk", 0, 5, 1.7, 0, 3.2)
                    .section("body", 5, 8.5, 1.4, 0, 3.2)
                    .section("tail", 8.5, 10.5, .8, 0, 3.25)
                    .section("flukes", 10.5, 13, 3.2, -.6, 3.85)
                    .build();
            case "dunkleosteus":
                return new Body(fish, 1.8125, -1.125).section("head", -2.4, -.7, .8, 1, 3)
                    .section("body", -.7, 3.8, 1, .9, 4)
                    .section("tail", 3.8, 8.3, .7, .7, 2.6)
                    .build();
            case "tusoteuthis":
                // The arms spread and curl independently of the mantle.
                return new Body(fish, .9375, 2.5).section("mantle", -4.6, 6.5, 1.8, -.3, 2.4)
                    .build();
            default:
                throw new IllegalArgumentException(id);
        }
    }

    private static final class Body {

        private final EntityOceanGiant fish;
        private final double pivotY, pivotZ;
        private final List<GiantPart> parts = new ArrayList<>();

        Body(EntityOceanGiant fish, double pivotY, double pivotZ) {
            this.fish = fish;
            this.pivotY = pivotY;
            this.pivotZ = pivotZ;
        }

        Body section(String name, double front, double rear, double radius, double bottom, double top) {
            int count = (int) Math.ceil((rear - front) / 3);
            double length = (rear - front) / count;
            for (int i = 0; i < count; i++) {
                parts.add(
                    new GiantPart(
                        this,
                        name + i,
                        0,
                        (bottom + top) / 2,
                        front + (i + .5) * length,
                        radius,
                        (top - bottom) / 2,
                        length / 2));
            }
            return this;
        }

        Body coil(int index, double x, double y, double z, double rx, double rz) {
            parts.add(new GiantPart(this, "coil" + index, x, y + EntityGiantSiphonophore.LIFT, z, rx, 1, rz));
            return this;
        }

        GiantPart[] build() {
            return parts.toArray(new GiantPart[0]);
        }
    }

    private GiantPart(Body body, String name, double x, double y, double z, double radius, double halfHeight,
        double halfLength) {
        super(body.fish, name, 1, 1);
        parent = body.fish;
        side = x;
        pivotY = body.pivotY;
        pivotZ = body.pivotZ;
        up = y - pivotY;
        back = z - pivotZ;
        halfWidth = radius;
        this.halfHeight = halfHeight;
        this.halfLength = halfLength;
    }

    GiantPart(EntityDisplayFossil fossil, String name, double x, double y, double z, double width, double height,
        double length) {
        super(fossil, name, 1, 1);
        parent = fossil;
        pivotY = pivotZ = 0;
        side = x;
        up = y;
        back = z;
        halfWidth = width / 2;
        halfHeight = height / 2;
        halfLength = length / 2;
    }

    void place(double sinYaw, double cosYaw, double sinPitch, double cosPitch) {
        project(sinYaw, cosYaw, sinPitch, cosPitch, null);
    }

    void project(double sinYaw, double cosYaw, double sinPitch, double cosPitch, BodyShape.Parts out) {
        double reach = pivotZ + cosPitch * back - sinPitch * up;
        // The renderer rotates model space by 180 degrees minus the placement yaw.
        double x = sinYaw * reach - cosYaw * side;
        double y = pivotY + cosPitch * up + sinPitch * back;
        double z = -cosYaw * reach - sinYaw * side;
        double along = Math.abs(cosPitch) * halfLength + Math.abs(sinPitch) * halfHeight;
        double dx = Math.abs(cosYaw) * halfWidth + Math.abs(sinYaw) * along;
        double dy = Math.abs(cosPitch) * halfHeight + Math.abs(sinPitch) * halfLength;
        double dz = Math.abs(sinYaw) * halfWidth + Math.abs(cosYaw) * along;
        if (out != null) {
            out.add(x - dx, y - dy, z - dz, x + dx, y + dy, z + dz);
            return;
        }
        x += parent.posX;
        y += parent.posY;
        z += parent.posZ;
        width = (float) (2 * Math.max(dx, dz));
        height = (float) (2 * dy);
        setPosition(x, y, z);
        boundingBox.setBounds(x - dx, y - dy, z - dz, x + dx, y + dy, z + dz);
    }

    @Override
    public boolean canBeCollidedWith() {
        return parent.isEntityAlive()
            && (!(parent instanceof EntityGiantSiphonophore) || !((EntityGiantSiphonophore) parent).folded());
    }

    @Override
    public boolean interactFirst(EntityPlayer player) {
        // Include item interactions such as name tags, which require an EntityLiving.
        return canBeCollidedWith() && player.interactWith(parent);
    }

    @Override
    public boolean isEntityEqual(Entity other) {
        return super.isEntityEqual(other) || other instanceof GiantPart && ((GiantPart) other).parent == parent;
    }

    @Override
    public ItemStack getPickedResult(MovingObjectPosition hit) {
        return parent.getPickedResult(hit);
    }
}
