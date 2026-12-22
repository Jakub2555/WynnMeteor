package vip.jakub.meteor_wynn.utils.rotation;

import net.minecraft.util.math.MathHelper;

import static meteordevelopment.meteorclient.MeteorClient.mc;

public class RotationUtils {
    private static void applySensitivity(Rotation rotationDelta) {
        double d = mc.options.getMouseSensitivity().getValue() * 0.6D + 0.2D;
        double e = d * d * d;
        double f = e * 8.0D;

        rotationDelta.setPitch((float) (rotationDelta.getPitch() * f));
        rotationDelta.setYaw((float) (rotationDelta.getYaw() * f));
    }

    public static void rotatePlayer(Rotation rotationDelta) {
        applySensitivity(rotationDelta);

        float deltaPitch = rotationDelta.getPitch() * 0.15F;
        float deltaYaw = rotationDelta.getYaw() * 0.15F;

        mc.player.setPitch(MathHelper.clamp(mc.player.getPitch() + deltaPitch, -90.0F, 90.0F));
        mc.player.setYaw(mc.player.getYaw() + deltaYaw);

        mc.player.lastPitch += deltaPitch;
        mc.player.lastYaw += deltaYaw;

        mc.player.lastPitch = MathHelper.clamp(mc.player.lastPitch, -90.0F, 90.0F);
    }
}
