package vip.jakub.meteor_wynn.modules;

import meteordevelopment.meteorclient.events.render.Render3DEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.render.color.Color;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;
import meteordevelopment.orbit.EventHandler;
import vip.jakub.meteor_wynn.MeteorWynn;

public class AutoProfession2 extends Module {
    private final SettingGroup sgGeneral = this.settings.getDefaultGroup();
    private final SettingGroup sgRotation = this.settings.createGroup("Rotation");

    private final Setting<Boolean> rightClick = sgGeneral.add(new BoolSetting.Builder()
        .name("Right click")
        .description("Harvest with right click.")
        .defaultValue(true)
        .build()
    );

    private Setting<String> selectedRecording = sgGeneral.add(new ProvidedStringSetting.Builder()
        .name("Record")
        .description("Select a record to be played.")
        .defaultValue(MeteorWynn.RECORDING_MANAGER.getRecordings().isEmpty() ? "EMPTY" : MeteorWynn.RECORDING_MANAGER.getRecordings().get(0))
        .supplier(() -> MeteorWynn.RECORDING_MANAGER.getRecordings().toArray(new String[0]))
        .build()
    );

    private final Setting<Double> rotationDuration = sgRotation.add(new DoubleSetting.Builder()
        .name("Rotation duration")
        .description("Rotation duration in milliseconds.")
        .defaultValue(500)
        .range(50, 3000)
        .sliderRange(50, 3000)
        .build()
    );

    private final Setting<Double> curveX1 = sgRotation.add(new DoubleSetting.Builder()
        .name("Curve x1")
        .defaultValue(0.42)
        .range(0, 1)
        .build()
    );

    private final Setting<Double> curveY1 = sgRotation.add(new DoubleSetting.Builder()
        .name("Curve y1")
        .defaultValue(0.0)
        .range(0, 1)
        .build()
    );

    private final Setting<Double> curveX2 = sgRotation.add(new DoubleSetting.Builder()
        .name("Curve x2")
        .defaultValue(0.58)
        .range(0, 1)
        .build()
    );

    private final Setting<Double> curveY2 = sgRotation.add(new DoubleSetting.Builder()
        .name("Curve y2")
        .defaultValue(1.0)
        .range(0, 1)
        .build()
    );

    private final Setting<Double> jitterMultiplier = sgRotation.add(new DoubleSetting.Builder()
        .name("Jitter")
        .description("Adds a jitter to the rotations.")
        .defaultValue(1.d)
        .min(1.d)
        .max(3.d)
        .build()
    );

    private final Setting<Integer> overshootChance = sgRotation.add(new IntSetting.Builder()
        .name("Overshoot chance")
        .description("Chance to overshoot target")
        .defaultValue(30)
        .min(0)
        .max(100)
        .build()
    );

    private final Setting<Double> overshootDistance = sgRotation.add(new DoubleSetting.Builder()
        .name("Overshoot distance")
        .description("Distance to overshoot")
        .defaultValue(2.d)
        .min(0.d)
        .max(10.d)
        .build()
    );

    private final Setting<SettingColor> color = sgRotation.add(new ColorSetting.Builder()
        .name("marker color")
        .description("The color of the marker.")
        .defaultValue(Color.RED)
        .build()
    );

    public AutoProfession2() {
        super(MeteorWynn.CATEGORY, "AutoProfession2", "Automatically does profing for you.");
    }

    @EventHandler
    private void onRender3D(Render3DEvent e) {

    }

    @EventHandler
    private void onTick(TickEvent.Post e) {

    }

    @Override
    public void onActivate() {
        //currentNodes = MeteorWynn.RECORDING_MANAGER.load(selectedRecording.get());
    }

    @Override
    public void onDeactivate() {
        super.onDeactivate();
    }
}
