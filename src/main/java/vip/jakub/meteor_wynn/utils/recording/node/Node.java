package vip.jakub.meteor_wynn.utils.recording.node;

public abstract class Node {
    public abstract NodeType getNodeType();

    public double getX() {
        return 0;
    }

    public double getY() {
        return 0;
    }

    public double getZ() {
        return 0;
    }

    public float getYaw() {
        return 0.f;
    }

    public float getPitch() {
        return 0.f;
    }

    public int getProfessionHash() {
        return 0;
    }
}
