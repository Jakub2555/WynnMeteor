package vip.jakub.meteor_wynn.utils.profession.resources;

public enum GrainType implements ResourceType {
    WHEAT("Wheat Grain"),
    BARLEY("Barley Grain"),
    OAT("Oat Grain"),
    MALT("Malt Grain"),
    HOPS("Hops Grain"),
    RYE("Rye Grain"),
    DECAY("Decay Roots Grain"),
    RICE("Rice Grain"),
    SORGHUM("Sorghum Grain"),
    HEMP("Hemp Grain"),
    DERNIC("Dernic Seed Grain");

    private final String displayName;

    GrainType(String displayName)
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
