package vip.jakub.meteor_wynn.utils.rotation;

import net.minecraft.util.math.MathHelper;

public class Rotation {
    private float yaw;
    private float pitch;

    public Rotation(float yaw, float pitch) {
        this.yaw = yaw;
        this.pitch = pitch;
    }

    public Rotation subtract(Rotation r) {
        return new Rotation(MathHelper.wrapDegrees(MathHelper.wrapDegrees(this.yaw - r.getYaw())), this.pitch - r.getPitch());
    }

    public Rotation add(Rotation r) {
        return new Rotation(MathHelper.wrapDegrees(MathHelper.wrapDegrees(this.yaw + r.getYaw())), this.pitch + r.getPitch());
    }

    public Rotation multiply(float t) {
        return new Rotation(this.yaw * t, this.pitch * t);
    }

    public float getYaw() {
        return yaw;
    }

    public void setYaw(float yaw) {
        this.yaw = yaw;
    }

    public float getPitch() {
        return pitch;
    }

    public void setPitch(float pitch) {
        this.pitch = pitch;
    }
}
