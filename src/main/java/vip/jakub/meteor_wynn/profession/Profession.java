package vip.jakub.meteor_wynn.profession;

import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import vip.jakub.meteor_wynn.profession.types.ProfState;
import vip.jakub.meteor_wynn.profession.types.ProfType;
import vip.jakub.meteor_wynn.profession.types.ResourceType;

import java.util.UUID;

public class Profession {
    private final ProfType type;
    private final ResourceType resource;
    private final Vec3d position;
    private final int positionHash;

    private ProfState state = ProfState.UNKNOWN;

    private int remainingSeconds = -1;
    private long timerUpdatedAt = 0;

    public Profession(ProfType type, ResourceType resource, Vec3d position, int positionHash)
    {
        if (!type.getResourceClass().isInstance(resource))
            throw new IllegalArgumentException("Invalid resource for profession " + type);

        this.type = type;
        this.resource = resource;
        this.position = position;
        this.positionHash = positionHash;
    }

    public void updateTimer(int seconds) {
        this.remainingSeconds = seconds;
        this.timerUpdatedAt = System.currentTimeMillis();
        this.state = ProfState.HARVESTED;
    }

    public void setAvailable() {
        this.state = ProfState.AVAILABLE;
        this.remainingSeconds = 0;
    }

    public int getRemainingSeconds() {
        if (state != ProfState.HARVESTED)
            return 0;

        long elapsed = (System.currentTimeMillis() - timerUpdatedAt) / 1000;

        return (int) Math.max(0, remainingSeconds - elapsed);
    }

    public ProfState getState() {
        return state;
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

    public int getPositionHash() {
        return positionHash;
    }
}
