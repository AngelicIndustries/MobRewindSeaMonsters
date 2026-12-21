package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

import cpw.mods.fml.common.registry.GameRegistry;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.mobrewindseamonsters.common.item.SeaMonstersItems;

public final class EntityRiffhead extends EntityVariantFish {

    public static final Behavior<EntityRiffhead> BEHAVIOR = swimming(1, 0);
    private static final String SOUND = "thalassophobia:entity.riffhead.";

    public EntityRiffhead(World world) {
        super(world, "riffhead", SOUND + "hurt", SOUND + "death", 4.5F, 2.55F, 10, 20);
    }

    @Override
    protected int surfaceOffset() {
        return 3;
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        attributes(300, 1, 60, 1);
    }

    @Override
    public AxisAlignedBB getBoundingBox() {
        return isEntityAlive() ? boundingBox : null;
    }

    @Override
    public AxisAlignedBB getCollisionBox(net.minecraft.entity.Entity other) {
        return other.canBeCollidedWith() ? other.boundingBox : null;
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (!worldObj.isRemote && isEntityAlive() && rand.nextFloat() < .001F) playSound(SOUND + "ambient", 2.5F, 1);
    }

    @Override
    protected void dropCatch() {
        Item coral = GameRegistry.findItem("biomic", "coral_plant");
        if (coral != null) {
            for (int color = 0; color < 5; color++) reefDrop(coral, color);
        } else {
            for (String type : new String[] { "BlueStaghorn", "Elegance", "Pillar", "SunPolyps", "YellowBamboo" })
                reefDrop(GameRegistry.findItem("plantmegapack", "coralFragment" + type), 0);
        }
        Item grass = GameRegistry.findItem("biomic", "seagrass");
        if (grass == null) grass = GameRegistry.findItem("plantmegapack", "oceanCommonEelgrass");
        if (grass == null) grass = GameRegistry.findItem("etfuturum", "seagrass");
        for (int i = 0; i < 3; i++) reefDrop(grass, 0);
        Item tuff = GameRegistry.findItem("etfuturum", "tuff");
        if (tuff != null) dropItem(tuff, rand.nextFloat() < .7F ? 4 : 2);
        int meat = 13;
        for (int i = 0; i < 3; i++) if (rand.nextFloat() < .7F) meat += 8;
        dropItem(SeaMonstersItems.THALASSOPHOBIA_RAW_FISH, meat);
        dropItem(SeaMonstersItems.FISH_SCALE, 7);
    }

    private void reefDrop(Item item, int meta) {
        if (item != null && rand.nextFloat() < .4F)
            entityDropItem(new ItemStack(item, rand.nextFloat() < .7F ? 2 : 1, meta), 0);
    }
}
