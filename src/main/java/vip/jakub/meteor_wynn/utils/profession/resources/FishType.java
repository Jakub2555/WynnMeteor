package vip.jakub.meteor_wynn.utils.profession.resources;

public enum FishType implements ResourceType {
    GUDGEON("Gudgeon Fish"),
    TROUT("Trout Fish"),
    SALMON("Salmon Fish"),
    CARP("Carp Fish"),
    ICEFISH("Icefish Fish"),
    PIRANHA("Piranha Fish"),
    KOI("Koi Fish"),
    GYLIA("Gylia Fish"),
    MOLTEN("Molten Eel Fish"),
    STARFISH("Starfish Fish"),
    DARNIC("Dernic Fish");

    private final String displayName;

    FishType(String displayName)
    {
        this.displayName = displayName;
    }

    @Override
    public String getDisplayName()
    {
        return displayName;
    }

    @Override
    public String getName() {
        return this.name();
    }
}
