package industries.angelic.mobrewindseamonsters.common.entity;

/** Shared by the server's sound packets and the client's Asset Director requests. */
public enum FishSounds {

    TROPICAL_FISH("tropical_fish"),
    ELDER_GUARDIAN("elder_guardian"),
    GUARDIAN("guardian"),
    PUFFER_FISH("puffer_fish"),
    SALMON("salmon");

    public static final String FILL = "item.bucket.fill_fish";
    public static final String EMPTY = "item.bucket.empty";
    public static final String SQUIRT = "entity.squid.squirt";
    public static final String SQUID_DEATH = "entity.squid.death";
    public static final String SQUID_AMBIENT = "entity.squid.ambient";
    public static final String GLOW_SQUID = "entity.glow_squid.ambient";
    public static final String THORNS = "enchant.thorns.hit";
    public static final String GUARDIAN_AMBIENT = "entity.guardian.ambient";
    public static final String BONE_PLACE = "block.bone_block.place";
    public static final String STING = "entity.puffer_fish.sting";
    public static final String INFLATE = "entity.puffer_fish.blow_up";
    public static final String DEFLATE = "entity.puffer_fish.blow_out";
    public static final String FANGS = "entity.evoker_fangs.attack";
    public static final String VERSION = "1.20.1";
    public static final String DOMAIN = "minecraft_" + VERSION;
    public final String hurt, death;

    FishSounds(String species) {
        hurt = "entity." + species + ".hurt";
        death = "entity." + species + ".death";
    }
}
