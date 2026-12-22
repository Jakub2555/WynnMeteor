package vip.jakub.meteor_wynn.utils.rotation;

import net.minecraft.util.math.MathHelper;

public class CurveUtils {
    public static double bezier(double t, double p1, double p2) {
        double u = 1.0 - t;
        return 3 * u * u * t * p1 + 3 * u * t * t * p2 + t * t * t;
    }

    public static float evaluateCurve(float progress, double x1, double y1, double x2, double y2) {
        progress = MathHelper.clamp(progress, 0f, 1f);
        if (progress == 0f || progress == 1f)
            return progress;

        double low = 0;
        double high = 1;

        for (int i = 0; i < 24; i++) {
            double mid = (low + high) / 2;

            double bx = bezier(mid, x1, x2);

            if (bx < progress)
                low = mid;
            else
                high = mid;
        }

        double t = (low + high) / 2;
        return (float) bezier(t, y1, y2);
    }
}
