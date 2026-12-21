package industries.angelic.mobrewindseamonsters.common.entity;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.entity.boss.EntityDragonPart;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;

/** Native attack targets. Only the parent handles movement, persistence and damage. */
final class GiantPart extends EntityDragonPart {

    static final int MAX_REACH = 30;

    private final EntityOceanGiant parent;
    private final double pivotY, pivotZ, up, back, halfWidth, halfHeight, halfLength;

    // Bounds in blocks from the scaled idle and swim clips. +Z runs from nose to tail.
    // Keep anchors near the point of impact for the server's use-entity distance check.
    static GiantPart[] create(EntityOceanGiant fish, String id) {
        switch (id) {
            case "leedsichthys":
                return new Body(fish, 2.55, .075).section("head", -3.4, 2, 2.1, -.5, 5.4)
                    .section("trunk", 2, 11.5, 2.3, -.2, 5.4)
                    .section("body", 11.5, 17.6, 2, .8, 5.3)
                    .section("tail", 17.6, 23.5, 1.25, 1.8, 4.7)
                    .section("fin", 23.5, 26.8, .85, -.6, 6.6)
                    .build();
            case "whale":
                return new Body(fish, 1.5, .125).section("head", -4.6, 0, 1.7, 0, 3.2)
                    .section("trunk", 0, 5, 1.7, 0, 3.2)
                    .section("body", 5, 8.5, 1.4, 0, 3.2)
                    .section("tail", 8.5, 11, .8, .2, 2.5)
                    .section("flukes", 11, 12.7, 2.9, .1, 1.6)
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
                        (bottom + top) / 2,
                        front + (i + .5) * length,
                        radius,
                        (top - bottom) / 2,
                        length / 2));
            }
            return this;
        }

        GiantPart[] build() {
            return parts.toArray(new GiantPart[0]);
        }
    }

    private GiantPart(Body body, String name, double y, double z, double radius, double halfHeight, double halfLength) {
        super(body.fish, name, 1, 1);
        parent = body.fish;
        pivotY = body.pivotY;
        pivotZ = body.pivotZ;
        up = y - pivotY;
        back = z - pivotZ;
        halfWidth = radius;
        this.halfHeight = halfHeight;
        this.halfLength = halfLength;
    }

    void place(double sinYaw, double cosYaw, double sinPitch, double cosPitch) {
        double reach = pivotZ + cosPitch * back - sinPitch * up;
        double x = parent.posX + sinYaw * reach;
        double y = parent.posY + pivotY + cosPitch * up + sinPitch * back;
        double z = parent.posZ - cosYaw * reach;
        double along = Math.abs(cosPitch) * halfLength + Math.abs(sinPitch) * halfHeight;
        double dx = Math.abs(cosYaw) * halfWidth + Math.abs(sinYaw) * along;
        double dy = Math.abs(cosPitch) * halfHeight + Math.abs(sinPitch) * halfLength;
        double dz = Math.abs(sinYaw) * halfWidth + Math.abs(cosYaw) * along;
        width = (float) (2 * Math.max(dx, dz));
        height = (float) (2 * dy);
        setPosition(x, y, z);
        boundingBox.setBounds(x - dx, y - dy, z - dz, x + dx, y + dy, z + dz);
    }

    @Override
    public boolean canBeCollidedWith() {
        return parent.isEntityAlive();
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
