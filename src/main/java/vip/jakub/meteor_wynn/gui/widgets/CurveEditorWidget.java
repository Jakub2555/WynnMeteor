package vip.jakub.meteor_wynn.gui.widgets;

import meteordevelopment.meteorclient.gui.renderer.GuiRenderer;
import meteordevelopment.meteorclient.gui.widgets.WWidget;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.utils.render.color.Color;
import net.minecraft.client.gui.Click;
import vip.jakub.meteor_wynn.utils.rotation.CurveUtils;

public class CurveEditorWidget extends WWidget {
    private final Setting<Double> x1, y1, x2, y2;

    private static final Color BACKGROUND = new Color(25, 25, 30);
    private static final Color GRID = new Color(55, 55, 65);
    private static final Color CURVE = new Color(160, 100, 255);
    private static final Color HANDLE = new Color(220, 180, 255);
    private static final Color GUIDE = new Color(100, 100, 120);

    private int dragging = -1;

    private double graphX, graphY;
    private double graphW, graphH;

    public CurveEditorWidget(Setting<Double> x1, Setting<Double> y1, Setting<Double> x2, Setting<Double> y2) {
        this.x1 = x1;
        this.y1 = y1;
        this.x2 = x2;
        this.y2 = y2;
    }

    @Override
    protected void onCalculateSize() {
        width = theme.scale(240);
        height = theme.scale(180);
    }

    private void updateGraphBounds() {
        double padding = theme.scale(12);

        graphX = x + padding;
        graphY = y + padding;

        graphW = Math.max(1, width - padding * 2);
        graphH = Math.max(1, height - padding * 2);
    }

    private double px(double value) {
        return graphX + value * graphW;
    }

    private double py(double value) {
        return graphY + (1 - value) * graphH;
    }

    private double clamp(double value) {
        return Math.max(0, Math.min(1, value));
    }

    private void line(GuiRenderer renderer, double x1, double y1, double x2, double y2, Color color) {
        double dx = x2 - x1;
        double dy = y2 - y1;

        double length = Math.hypot(dx, dy);

        if (length < 0.001)
            return;

        double thickness = theme.scale(1.5);
        double nx = -dy / length * thickness / 2;
        double ny = dx / length * thickness / 2;

        renderer.triangle(
            x1 + nx, y1 + ny,
            x2 + nx, y2 + ny,
            x2 - nx, y2 - ny,
            color
        );

        renderer.triangle(
            x1 + nx, y1 + ny,
            x2 - nx, y2 - ny,
            x1 - nx, y1 - ny,
            color
        );
    }

    private void point(GuiRenderer renderer, double x, double y, Color color) {
        double size = theme.scale(7);
        renderer.quad(x - size / 2, y - size / 2, size, size, color);
    }

    @Override
    protected void onRender(GuiRenderer renderer, double mouseX, double mouseY, double delta) {
        updateGraphBounds();
        renderer.quad(x, y, width, height, BACKGROUND);

        for (int i = 0; i <= 4; i++) {
            double t = i / 4.0;

            line(renderer, px(t), graphY, px(t), graphY + graphH, GRID);
            line(renderer, graphX, py(t), graphX + graphW, py(t), GRID);
        }

        double p1x = px(x1.get());
        double p1y = py(y1.get());

        double p2x = px(x2.get());
        double p2y = py(y2.get());

        line(renderer, px(0), py(0), p1x, p1y, GUIDE);
        line(renderer, px(1), py(1), p2x, p2y, GUIDE);

        double lastX = px(0);
        double lastY = py(0);

        for (int i = 1; i <= 100; i++) {
            double t = i / 100.0;

            double bx = CurveUtils.bezier(t, x1.get(), x2.get());
            double by = CurveUtils.bezier(t, y1.get(), y2.get());

            double currentX = px(bx);
            double currentY = py(by);

            line(renderer, lastX, lastY, currentX, currentY, CURVE);

            lastX = currentX;
            lastY = currentY;
        }

        point(renderer, p1x, p1y, HANDLE);
        point(renderer, p2x, p2y, HANDLE);
    }

    @Override
    public boolean onMouseClicked(Click click, boolean doubled) {
        if (click.button() != 0)
            return false;
        if (!mouseOver)
            return false;

        double distance1 = Math.hypot(lastMouseX - px(x1.get()), lastMouseY - py(y1.get()));
        double distance2 = Math.hypot(lastMouseX - px(x2.get()), lastMouseY - py(y2.get()));
        double radius = theme.scale(14);

        if (distance1 <= radius || distance2 <= radius) {
            dragging = distance1 <= distance2 ? 0 : 1;
            updatePoint(lastMouseX, lastMouseY);
            return true;
        }

        return false;
    }

    private double lastMouseX;
    private double lastMouseY;

    @Override
    public void onMouseMoved(double mouseX, double mouseY, double previousX, double previousY) {
        lastMouseX = mouseX;
        lastMouseY = mouseY;

        if (dragging != -1)
            updatePoint(mouseX, mouseY);
    }

    private void updatePoint(double mouseX, double mouseY) {
        double nx = clamp((mouseX - graphX) / graphW);
        double ny = clamp(1 - (mouseY - graphY) / graphH);

        if (dragging == 0) {
            x1.set(nx);
            y1.set(ny);
        } else if (dragging == 1) {
            x2.set(nx);
            y2.set(ny);
        }
    }

    @Override
    public boolean onMouseReleased(Click click) {
        if (dragging == -1)
            return false;

        dragging = -1;
        return true;
    }
}
