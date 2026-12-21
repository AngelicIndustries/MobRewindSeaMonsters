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
    public static final String FANGS = "entity.evoker_fangs.attack";
    public static final String VERSION = "1.20.1";
    public static final String DOMAIN = "minecraft_" + VERSION;
    public final String hurt, death;

    FishSounds(String species) {
        hurt = "entity." + species + ".hurt";
        death = "entity." + species + ".death";
    }
}
