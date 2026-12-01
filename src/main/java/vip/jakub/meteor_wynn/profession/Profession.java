package vip.jakub.meteor_wynn.profession;

import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import vip.jakub.meteor_wynn.profession.types.ProfType;
import vip.jakub.meteor_wynn.profession.types.ResourceType;

import java.util.UUID;

public class Profession {
    private final ProfType type;
    private final ResourceType resource;
    private final Vec3d position;
    private final UUID uuid;
    private final int positionHash;

    public Profession(ProfType type, ResourceType resource, Vec3d position, UUID uuid, int positionHash)
    {
        if (!type.getResourceClass().isInstance(resource))
            throw new IllegalArgumentException("Invalid resource for profession " + type);

        this.type = type;
        this.resource = resource;
        this.position = position;
        this.uuid = uuid;
        this.positionHash = positionHash;
    }

    public ProfType getType()
    {
        return type;
    }

    public ResourceType getResource()
    {
        return resource;
    }

    public Vec3d getPosition()
    {
        return position;
    }

    public UUID getUuid()
    {
        return uuid;
    }

    public int getPositionHash() {
        return positionHash;
    }
}
