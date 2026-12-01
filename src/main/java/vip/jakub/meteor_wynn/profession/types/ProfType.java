package vip.jakub.meteor_wynn.profession.types;

public enum ProfType {
    MINING(OreType.class),
    WOODCUTTING(LogType.class),
    FARMING(GrainType.class),
    FISHING(FishType.class);

    private final Class<? extends Enum<?>> resourceClass;

    ProfType(Class<? extends Enum<?>> resourceClass)
    {
        this.resourceClass = resourceClass;
    }

    public Class<? extends Enum<?>> getResourceClass()
    {
        return resourceClass;
    }
}
