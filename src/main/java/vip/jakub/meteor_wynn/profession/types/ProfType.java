package vip.jakub.meteor_wynn.profession.types;

public enum ProfType {
    MINING(OreType.class, PickaxeType.class),
    WOODCUTTING(LogType.class, AxeType.class),
    FARMING(GrainType.class, ScytheType.class),
    FISHING(FishType.class, RodType.class);

    private final Class<? extends Enum<?>> resourceClass;
    private final Class<? extends Enum<?>> toolClass;

    ProfType(Class<? extends Enum<?>> resourceClass, Class<? extends Enum<?>> toolClass)
    {
        this.resourceClass = resourceClass;
        this.toolClass = toolClass;
    }

    public Class<? extends Enum<?>> getResourceClass()
    {
        return resourceClass;
    }
}
