package industries.angelic.mobrewindseamonsters.common.entity;

import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.monster.IMob;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

import industries.angelic.mobrewindseamonsters.SpawnRules;

/** Swimmers with named, persistent skins. The watcher sends the selected texture to tracking clients. */
public abstract class EntityVariantFish extends EntityOceanFish {

    private static final int VARIANT = 20;
    private final String[] skins;

    protected EntityVariantFish(World world, String id, String hurt, String death, float width, float height, int armor,
        int xp, String... skins) {
        super(world, id, hurt, death, width, height, armor, xp);
        this.skins = skins.length == 0 ? new String[] { id } : skins;
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataWatcher.addObject(VARIANT, (byte) 0);
    }

    protected int rollSkin() {
        return 0;
    }

    protected final void selectSkin(int index) {
        dataWatcher.updateObject(VARIANT, (byte) index);
    }

    public boolean alternateTexture() {
        return dataWatcher.getWatchableObjectByte(VARIANT) != 0;
    }

    public String textureName() {
        return skins[dataWatcher.getWatchableObjectByte(VARIANT)];
    }

    @Override
    public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
        selectSkin(rollSkin());
        return super.onSpawnWithEgg(data);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setString("Texture", textureName());
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        String saved = tag.getString("Texture");
        int variant = 0;
        for (int i = 1; i < skins.length; i++) if (skins[i].equals(saved)) variant = i;
        selectSkin(variant);
    }

    @Override
    public boolean isCreatureType(EnumCreatureType type, boolean forSpawnCount) {
        return forSpawnCount ? type == EnumCreatureType.waterCreature : super.isCreatureType(type, false);
    }

    private boolean peacefulMonster() {
        return this instanceof IMob && worldObj.difficultySetting == EnumDifficulty.PEACEFUL;
    }

    @Override
    public boolean getCanSpawnHere() {
        if (!SpawnRules.builtin(getClass())) return SpawnRules.accepts(this);
        return !peacefulMonster() && super.getCanSpawnHere();
    }

    @Override
    public void onUpdate() {
        if (!worldObj.isRemote && peacefulMonster()) {
            setDead();
            return;
        }
        super.onUpdate();
    }
}
