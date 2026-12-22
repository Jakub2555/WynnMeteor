package vip.jakub.meteor_wynn.utils.profession.resources;

public enum LogType implements ResourceType {
    OAK("Oak Log"),
    BIRCH("Birch Log"),
    WILLOW("Willow Log"),
    ACACIA("Acacia Log"),
    SPRUCE("Spruce Log"),
    DARK("Dark Log"),
    JUNGLE("Jungle Log"),
    LIGHT("Light Log"),
    PINE("Pine Log"),
    AVO("Avo Log"),
    SKY("Sky Log"),
    DERNIC("Dernic Log");

    private final String displayName;

    LogType(String displayName)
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
