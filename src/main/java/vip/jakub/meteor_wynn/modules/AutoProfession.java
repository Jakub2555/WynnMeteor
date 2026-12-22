package vip.jakub.meteor_wynn.modules;

import baritone.api.pathing.goals.GoalXZ;
import meteordevelopment.meteorclient.events.render.Render3DEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.gui.GuiTheme;
import meteordevelopment.meteorclient.gui.widgets.WWidget;
import meteordevelopment.meteorclient.gui.widgets.containers.WTable;
import meteordevelopment.meteorclient.renderer.ShapeMode;
import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.Utils;
import meteordevelopment.meteorclient.utils.player.Rotations;
import meteordevelopment.meteorclient.utils.render.color.Color;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import vip.jakub.meteor_wynn.MeteorWynn;
import baritone.api.BaritoneAPI;
import vip.jakub.meteor_wynn.gui.widgets.CurveEditorWidget;
import vip.jakub.meteor_wynn.utils.profession.ProfessionCache;
import vip.jakub.meteor_wynn.utils.profession.ProfessionState;
import vip.jakub.meteor_wynn.utils.profession.ProfessionType;
import vip.jakub.meteor_wynn.utils.profession.Profession;
import vip.jakub.meteor_wynn.utils.profession.ProfessionUtils;
import vip.jakub.meteor_wynn.utils.profession.resources.*;
import vip.jakub.meteor_wynn.utils.rotation.CurveUtils;
import vip.jakub.meteor_wynn.utils.rotation.Rotation;
import vip.jakub.meteor_wynn.utils.rotation.RotationUtils;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Random;

public class AutoProfession extends Module {
    private final SettingGroup sgGeneral = this.settings.getDefaultGroup();
    private final SettingGroup sgRotation = this.settings.createGroup("Rotation");

    private final Setting<AutomationType> automationType = sgGeneral.add(new EnumSetting.Builder<AutomationType>()
            .name("Automation type")
            .description("Which way to perform profession farming.")
            .defaultValue(AutomationType.RECORDING)
        .build()
    );

    private final Setting<Boolean> rightClick = sgGeneral.add(new BoolSetting.Builder()
        .name("Right click")
        .description("Harvest with right click.")
        .defaultValue(true)
        .build()
    );

    private Setting<Boolean> repeatRecording = sgGeneral.add(new BoolSetting.Builder()
            .name("Repeat")
            .description("Repeat the recording until module stop.")
            .defaultValue(true)
            .visible(() -> automationType.get() == AutomationType.RECORDING)
        .build()
    );

    // -- AUTOMATION TYPE DETECTION -----------------------------
    private final Setting<ProfessionType> profession = sgGeneral.add(new EnumSetting.Builder<ProfessionType>()
            .name("Profession")
            .description("Which profession to work on.")
            .defaultValue(ProfessionType.MINING)
            .visible(() -> automationType.get() == AutomationType.DETECTION)
        .build()
    );

    private final Setting<OreType> miningResource = sgGeneral.add(new EnumSetting.Builder<OreType>()
            .name("Resource")
            .description("Resource to mine.")
            .defaultValue(OreType.COPPER)
            .visible(() -> profession.get() == ProfessionType.MINING && automationType.get() == AutomationType.DETECTION)
        .build()
    );

    private final Setting<FishType> fishingResource = sgGeneral.add(new EnumSetting.Builder<FishType>()
            .name("Resource")
            .description("Fish to catch.")
            .defaultValue(FishType.GUDGEON)
            .visible(() -> profession.get() == ProfessionType.FISHING && automationType.get() == AutomationType.DETECTION)
        .build()
    );

    private final Setting<GrainType> farmingResource = sgGeneral.add(new EnumSetting.Builder<GrainType>()
            .name("Resource")
            .description("Grain to farm.")
            .defaultValue(GrainType.WHEAT)
            .visible(() -> profession.get() == ProfessionType.FARMING && automationType.get() == AutomationType.DETECTION)
        .build()
    );

    private final Setting<LogType> woodCuttingResource = sgGeneral.add(new EnumSetting.Builder<LogType>()
            .name("Resource")
            .description("Wood to cut.")
            .defaultValue(LogType.OAK)
            .visible(() -> profession.get() == ProfessionType.WOODCUTTING && automationType.get() == AutomationType.DETECTION)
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

    public AutoProfession() {
        super(MeteorWynn.CATEGORY, "AutoProfession", "Automatically does profing for you.");
    }


    // -- Variables -----------------------

    private final Random random = new Random();

    private Profession professionTarget = null;
    private final double harvestRange = 3.5d;
    private boolean harvesting = false;

    // Rotation variables
    private RotationState rotationState = RotationState.NONE;
    private RotationState lastRotationState = RotationState.NONE;
    private Rotation startRotation = null;
    private Rotation targetRotation = null;
    private long rotationStartTime = 0L;

    // Rotation jitter variables
    private Rotation jitter = new Rotation(0.f, 0.f);
    private Rotation targetJitter = null;
    private long lastJitterUpdateTime = 0L;


    // -- Utility functions ----------------------

    private void pushBaritoneSettings() {
        BaritoneAPI.getSettings().allowBreak.value = false;
        BaritoneAPI.getSettings().allowPlace.value = false;
        BaritoneAPI.getSettings().freeLook.value = true;
    }

    private ResourceType getSelectedResource() {
        return switch (profession.get()) {
            case MINING -> miningResource.get();
            case FISHING -> fishingResource.get();
            case FARMING -> farmingResource.get();
            case WOODCUTTING -> woodCuttingResource.get();
        };
    }

    private boolean isOverBox(Box box) {
        Vec3d eye = mc.player.getEyePos();
        Vec3d look = mc.player.getRotationVec(1f);
        Vec3d end = eye.add(look.multiply(harvestRange));
        return box.raycast(eye, end).isPresent();
    }

    private void updateRotationJitter(float frameTime) {
        long now = System.currentTimeMillis();

        if (now - lastJitterUpdateTime > 100) {
            targetJitter = new Rotation((random.nextFloat() * 2f - 1f) * 0.9f, (random.nextFloat() * 2f - 1f) * 0.75f);
            lastJitterUpdateTime = now;
        }

        float t = 1f - (float) Math.exp(-12.f * frameTime);
        jitter = jitter.add(targetJitter.subtract(jitter).multiply(t));
    }

    private void resetRotationAnimation() {
        startRotation = null;
        targetRotation = null;
        rotationStartTime = 0L;
        lastRotationState = RotationState.NONE;
    }

    private void reset() {
        BaritoneAPI.getProvider().getPrimaryBaritone().getPathingBehavior().cancelEverything();

        rotationState = RotationState.NONE;

        resetRotationAnimation();

        harvesting = false;
        professionTarget = null;
    }


    // -- Event handlers -------------------------

    @EventHandler
    private void onRender3D(Render3DEvent e) {
        if (rotationState == RotationState.NONE || professionTarget == null || mc.player == null || mc.world == null) {
            resetRotationAnimation();
            return;
        }

        // -- Drawing target marker --------------------

        Box profBox = new Box(
            professionTarget.getPosition().getX() - 0.4, professionTarget.getPosition().getY() - 0.5, professionTarget.getPosition().getZ() - 0.4,
            professionTarget.getPosition().getX() + 0.4, professionTarget.getPosition().getY() + 0.4, professionTarget.getPosition().getZ() + 0.4
        );

        e.renderer.box(profBox, color.get(), color.get(), ShapeMode.Both, 0);

        // -- Rotation handling ----------------------

        Rotation targetRotation = new Rotation((float) Rotations.getYaw(professionTarget.getPosition()), (float) Rotations.getPitch(professionTarget.getPosition()));
        Rotation currentRotation = new Rotation(mc.player.getYaw(), mc.player.getPitch());

        if (lastRotationState != rotationState || startRotation == null) {
            startRotation = currentRotation;
            this.targetRotation = targetRotation;
            lastRotationState = rotationState;
            rotationStartTime = System.nanoTime();
        }

        double elapsedTime = (System.nanoTime() - rotationStartTime) / 1000000.d;
        float progress = (float) MathHelper.clamp(elapsedTime / Math.max(1.0, rotationDuration.get()), 0.0, 1.0);

        float t = CurveUtils.evaluateCurve(progress, curveX1.get(), curveY1.get(), curveX2.get(), curveY2.get());

        updateRotationJitter((float) e.frameTime);

        float jitterStrength = (float) (jitterMultiplier.get() - progress);

        Rotation desiredRotation = this.targetRotation
            .subtract(startRotation)
            .multiply(t)
            .add(startRotation);

        switch (rotationState) {
            case YAW_PITCH -> {
                // Rotate Yaw and Pitch to the target profession while walking
                desiredRotation = desiredRotation.add(jitter.multiply(3f - progress));
            }
            case YAW -> {
                // Rotate only yaw to the target while walking
                desiredRotation = desiredRotation.add(jitter.multiply(3f - progress));
                desiredRotation.setPitch(currentRotation.getPitch());
            }
            case TARGET -> {
                // Rotate to target while stopped
                desiredRotation = desiredRotation.add(jitter.multiply(jitterStrength));
            }
            case JITTER -> {
                desiredRotation = desiredRotation.add(jitter.multiply(6.f));
            }
        }

        Rotation deltaRotation = desiredRotation.subtract(currentRotation);
        RotationUtils.rotatePlayer(deltaRotation);
    }

    @EventHandler
    private void onTick(TickEvent.Post e) {
        if (mc.player == null || mc.world == null)
            return;

        ResourceType targetResource = getSelectedResource();

        List<Profession> professionSpots = ProfessionCache.getAsList().stream().filter(p -> p.getResource().equals(targetResource)).toList();

        if (professionTarget != null && professionTarget.getState() != ProfessionState.AVAILABLE)
            reset();

        if (professionTarget == null)
        {
            professionSpots.stream().filter((p) -> p.getState() == ProfessionState.AVAILABLE).min(Comparator.comparingDouble((p) -> p.getPosition().squaredDistanceTo(mc.player.getEntityPos()))).ifPresent((p) -> {
                professionTarget = p;
                BaritoneAPI.getProvider().getPrimaryBaritone().getCustomGoalProcess().setGoalAndPath(new GoalXZ((int) p.getPosition().getX(), (int) p.getPosition().getZ()));
            });
            return;
        }
        //                                                                                                         add delay instead of once click
        if (mc.player.getBlockPos().getSquaredDistance(professionTarget.getPosition()) <= (harvestRange * harvestRange) && !harvesting)
        {
            BaritoneAPI.getProvider().getPrimaryBaritone().getPathingBehavior().cancelEverything();
            rotationState = RotationState.TARGET;

            Box profBox = new Box(
                professionTarget.getPosition().getX() - 0.3, professionTarget.getPosition().getY() - 0.5, professionTarget.getPosition().getZ() - 0.3,
                professionTarget.getPosition().getX() + 0.3, professionTarget.getPosition().getY() + 0.3, professionTarget.getPosition().getZ() + 0.3
            );

            if (isOverBox(profBox)) {
                //rotationState = RotationState.JITTER;

                if (rightClick.get())
                    Utils.rightClick();
                else
                    Utils.leftClick();

                harvesting = true;
            }
        } else if (!BaritoneAPI.getProvider().getPrimaryBaritone().getPathingBehavior().isPathing() && !harvesting)
        {
            rotationState = RotationState.YAW_PITCH;
            BaritoneAPI.getProvider().getPrimaryBaritone().getCustomGoalProcess().setGoalAndPath(new GoalXZ((int) professionTarget.getPosition().getX(), (int) professionTarget.getPosition().getZ()));
        }
    }

    @Override
    public WWidget getWidget(GuiTheme theme) {
        WTable table = theme.table();

        CurveEditorWidget editor = new CurveEditorWidget(curveX1, curveY1, curveX2, curveY2);

        editor.theme = theme;
        table.add(editor).expandX();
        return table;
    }

    @Override
    public void onDeactivate() {
        reset();
    }

    @Override
    public void onActivate() {
        pushBaritoneSettings();
        reset();

        Optional<ProfessionUtils.GatheringToolInfo> tool = ProfessionUtils.getGatheringToolType(mc.player.getMainHandStack());
        if (tool.isEmpty())
        {
            reset();
            this.disable();
        }
    }

    private enum RotationState {
        YAW_PITCH,
        YAW,
        TARGET,
        JITTER,
        NONE
    }

    private enum AutomationType {
        RECORDING,
        DETECTION
    }
}
