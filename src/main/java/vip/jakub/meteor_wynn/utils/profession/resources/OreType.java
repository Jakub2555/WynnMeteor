package vip.jakub.meteor_wynn.utils.profession.resources;

public enum OreType implements ResourceType {
    COPPER("Copper Ore"),
    GRANITE("Granite Ore"),
    GOLD("Gold Ore"),
    SANDSTONE("Sandstone Ore"),
    IRON("Iron Ore"),
    SILVER("Silver Ore"),
    COBALT("Cobalt Ore"),
    KANDERSTONE("Kanderstone Ore"),
    DIAMNOND("Diamond Ore"),
    MOLTEN("Molten Ore"),
    VOIDSTONE("Voidstone Ore"),
    DERNIC("Dernic Ore");

    private final String displayName;

    OreType(String displayName)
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
