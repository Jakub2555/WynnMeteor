package vip.jakub.meteor_wynn.utils.profession;

import vip.jakub.meteor_wynn.utils.profession.resources.FishType;
import vip.jakub.meteor_wynn.utils.profession.resources.GrainType;
import vip.jakub.meteor_wynn.utils.profession.resources.LogType;
import vip.jakub.meteor_wynn.utils.profession.resources.OreType;

public enum ProfessionType {
    MINING(OreType.class),
    WOODCUTTING(LogType.class),
    FARMING(GrainType.class),
    FISHING(FishType.class);

    private final Class<? extends Enum<?>> resourceClass;

    ProfessionType(Class<? extends Enum<?>> resourceClass)
    {
        this.resourceClass = resourceClass;
    }

    public Class<? extends Enum<?>> getResourceClass()
    {
        return resourceClass;
    }
}
