package vip.jakub.meteor_wynn.utils.recording.node;

public class NodeProfession extends Node{
    private final int hash;
    private final float yaw;
    private final float pitch;

    public NodeProfession(int hash, float yaw, float pitch) {
        this.hash = hash;
        this.yaw = yaw;
        this.pitch = pitch;
    }

    @Override
    public NodeType getNodeType() {
        return NodeType.PROFESSION;
    }

    @Override
    public int getProfessionHash() {
        return this.hash;
    }

    @Override
    public float getYaw() {
        return this.yaw;
    }

    @Override
    public float getPitch() {
        return this.pitch;
    }
}
