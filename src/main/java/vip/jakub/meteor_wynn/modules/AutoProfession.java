package vip.jakub.meteor_wynn.modules;

import baritone.api.pathing.goals.GoalXZ;
import meteordevelopment.meteorclient.events.render.Render3DEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.renderer.ShapeMode;
import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.Utils;
import meteordevelopment.meteorclient.utils.player.ChatUtils;
import meteordevelopment.meteorclient.utils.player.Rotations;
import meteordevelopment.meteorclient.utils.render.color.Color;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.text.Text;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import vip.jakub.meteor_wynn.MeteorWynn;
import baritone.api.BaritoneAPI;
import vip.jakub.meteor_wynn.profession.Profession;
import vip.jakub.meteor_wynn.profession.ProfessionUtils;
import vip.jakub.meteor_wynn.profession.types.*;
import vip.jakub.meteor_wynn.rotation.Rotation;
import vip.jakub.meteor_wynn.rotation.RotationType;
import vip.jakub.meteor_wynn.rotation.RotationUtils;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class AutoProfession extends Module {
    private final SettingGroup sgGeneral = this.settings.getDefaultGroup();
    private final SettingGroup sgRotation = this.settings.createGroup("Rotation");

    private final Setting<ProfType> profession = sgGeneral.add(new EnumSetting.Builder<ProfType>()
            .name("Profession")
            .description("Which profession to work on.")
            .defaultValue(ProfType.MINING)
        .build()
    );

    private final Setting<OreType> miningResource = sgGeneral.add(new EnumSetting.Builder<OreType>()
            .name("resource")
            .description("Resource to mine.")
            .defaultValue(OreType.COPPER)
            .visible(() -> profession.get() == ProfType.MINING)
        .build()
    );

    private final Setting<FishType> fishingResource = sgGeneral.add(new EnumSetting.Builder<FishType>()
            .name("resource")
            .description("Fish to catch.")
            .defaultValue(FishType.GUDGEON)
            .visible(() -> profession.get() == ProfType.FISHING)
        .build()
    );

    private final Setting<GrainType> farmingResource = sgGeneral.add(new EnumSetting.Builder<GrainType>()
            .name("resource")
            .description("Grain to farm.")
            .defaultValue(GrainType.WHEAT)
            .visible(() -> profession.get() == ProfType.FARMING)
        .build()
    );

    private final Setting<LogType> woodCuttingResource = sgGeneral.add(new EnumSetting.Builder<LogType>()
            .name("resource")
            .description("Wood to cut.")
            .defaultValue(LogType.OAK)
            .visible(() -> profession.get() == ProfType.WOODCUTTING)
        .build()
    );

    private final Setting<Boolean> rightClick = sgGeneral.add(new BoolSetting.Builder()
            .name("right click")
            .description("Harvest with right click.")
            .defaultValue(true)
        .build()
    );

    private final Setting<RotationType> rotationType = sgRotation.add(new EnumSetting.Builder<RotationType>()
            .name("rotation easing")
            .defaultValue(RotationType.LINEAR)
        .build()
    );

    private final Setting<Double> rotationSpeed = sgRotation.add(new DoubleSetting.Builder()
            .name("rotation speed")
            .description("Changes the rotation speed.")
            .defaultValue(8.d)
            .max(50.d)
            .min(1.d)
        .build()
    );

    private final Setting<Double> rotationJitter = sgRotation.add(new DoubleSetting.Builder()
            .name("Jitter")
            .description("Adds a jitter to the rotations.")
            .defaultValue(2.d)
            .min(0.d)
            .max(10.d)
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

    private Profession professionTarget;
    private final double harvestRange = 3.5d;
    private boolean rotating = false;
    private boolean harvesting = false;

    /*
    *   Change baritone settings for AutoProfession
     */
    private void pushBaritoneSettings() {
        BaritoneAPI.getSettings().allowBreak.value = false;
        BaritoneAPI.getSettings().allowPlace.value = false;
        BaritoneAPI.getSettings().freeLook.value = false;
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

    private void reset() {
        BaritoneAPI.getProvider().getPrimaryBaritone().getPathingBehavior().cancelEverything();

        rotating = false;
        harvesting = false;
        professionTarget = null;
    }

    @EventHandler
    private void onRender3D(Render3DEvent e) {
        if (this.professionTarget == null || mc.player == null || mc.world == null)
            return;

        Box profBox = new Box(
            professionTarget.getPosition().getX() - 0.4, professionTarget.getPosition().getY() - 0.5, professionTarget.getPosition().getZ() - 0.4,
            professionTarget.getPosition().getX() + 0.4, professionTarget.getPosition().getY() + 0.4, professionTarget.getPosition().getZ() + 0.4
        );

        e.renderer.box(profBox, color.get(), color.get(), ShapeMode.Both, 0);

        Rotation targetRotation = new Rotation((float) Rotations.getYaw(professionTarget.getPosition()), (float) Rotations.getPitch(professionTarget.getPosition()));
        Rotation currentRotation = new Rotation(mc.player.getYaw(), mc.player.getPitch());

        Rotation deltaRotation = targetRotation.subtract(currentRotation);

        float t = 0.f;
        switch (rotationType.get()) {
            case LINEAR -> t = (float) (rotationSpeed.get() * e.frameTime);
            case EXPONENTIAL -> t = 1f - (float) Math.exp((float) -rotationSpeed.get() * (float) e.frameTime);
        }

        RotationUtils.rotatePlayer(deltaRotation.multiply(t));
    }

    @EventHandler
    private void onTick(TickEvent.Post e) {
        if (mc.player == null || mc.world == null)
            return;

        if (rotating) {
            Box profBox = new Box(
                professionTarget.getPosition().getX() - 0.3, professionTarget.getPosition().getY() - 0.5, professionTarget.getPosition().getZ() - 0.3,
                professionTarget.getPosition().getX() + 0.3, professionTarget.getPosition().getY() + 0.3, professionTarget.getPosition().getZ() + 0.3
            );

            if (isOverBox(profBox)) {
                if (rightClick.get())
                    Utils.rightClick();
                else
                    Utils.leftClick();

                rotating = false;
                harvesting = true;
            }

            return;
        }

        ResourceType targetResource = getSelectedResource();

        List<Profession> professionSpots = ProfessionUtils.getProfessions().stream().filter(p -> p.getResource().equals(targetResource)).toList();

        if (professionTarget != null && professionTarget.getState() != ProfState.AVAILABLE)
            reset();

        if (professionTarget == null)
        {
            professionSpots.stream().filter((p) -> p.getState() == ProfState.AVAILABLE).min(Comparator.comparingDouble((p) -> p.getPosition().squaredDistanceTo(mc.player.getEntityPos()))).ifPresent((p) -> {
                professionTarget = p;
                BaritoneAPI.getProvider().getPrimaryBaritone().getCustomGoalProcess().setGoalAndPath(new GoalXZ((int) p.getPosition().getX(), (int) p.getPosition().getZ()));
            });
            return;
        }

        if (mc.player.getBlockPos().getSquaredDistance(professionTarget.getPosition()) <= (Math.pow(harvestRange - (1.d + (Math.random() * 2 - 1)), 2)) && !harvesting)
        {
            BaritoneAPI.getProvider().getPrimaryBaritone().getPathingBehavior().cancelEverything();
            rotating = true;
        } else if (!BaritoneAPI.getProvider().getPrimaryBaritone().getPathingBehavior().isPathing() && !harvesting)
        {
            rotating = false;
            BaritoneAPI.getProvider().getPrimaryBaritone().getCustomGoalProcess().setGoalAndPath(new GoalXZ((int) professionTarget.getPosition().getX(), (int) professionTarget.getPosition().getZ()));
        }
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
}
