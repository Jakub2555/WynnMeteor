package vip.jakub.meteor_wynn.utils.profession;

import net.minecraft.util.math.Vec3d;
import vip.jakub.meteor_wynn.utils.profession.resources.ResourceType;

public class Profession {
    private final ProfessionType type;
    private final ResourceType resource;
    private final Vec3d position;
    private final int positionHash;

    private ProfessionState state = ProfessionState.UNKNOWN;

    private int remainingSeconds = -1;
    private long timerUpdatedAt = 0;

    public Profession(ProfessionType type, ResourceType resource, Vec3d position, int positionHash)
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
        this.state = ProfessionState.HARVESTED;
    }

    public void setAvailable() {
        this.state = ProfessionState.AVAILABLE;
        this.remainingSeconds = 0;
    }

    public int getRemainingSeconds() {
        if (state != ProfessionState.HARVESTED)
            return 0;

        long elapsed = (System.currentTimeMillis() - timerUpdatedAt) / 1000;

        return (int) Math.max(0, remainingSeconds - elapsed);
    }

    public ProfessionState getState() {
        return state;
    }

    public ProfessionType getType()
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
