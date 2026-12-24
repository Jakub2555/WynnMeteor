package vip.jakub.meteor_wynn.utils.recording.node;

public class NodeDestination extends Node{

    private final double x;
    private final double y;
    private final double z;
    public NodeDestination(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    @Override
    public NodeType getNodeType() {
        return NodeType.DESTINATION;
    }

    @Override
    public double getX() {
        return this.x;
    }

    @Override
    public double getY() {
        return this.y;
    }

    @Override
    public double getZ() {
        return this.z;
    }
}
