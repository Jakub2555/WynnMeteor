package vip.jakub.meteor_wynn.modules;

import baritone.api.pathing.goals.GoalXZ;
import meteordevelopment.meteorclient.events.render.Render3DEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.renderer.ShapeMode;
import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.systems.modules.misc.InventoryTweaks;
import meteordevelopment.meteorclient.utils.Utils;
import meteordevelopment.meteorclient.utils.player.InvUtils;
import meteordevelopment.meteorclient.utils.player.Rotations;
import meteordevelopment.meteorclient.utils.render.color.Color;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import vip.jakub.meteor_wynn.MeteorWynn;
import baritone.api.BaritoneAPI;
import vip.jakub.meteor_wynn.profession.Profession;
import vip.jakub.meteor_wynn.profession.ProfessionUtils;
import vip.jakub.meteor_wynn.profession.types.*;

import java.util.Comparator;
import java.util.List;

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

    private final Setting<Double> rotationRandom = sgRotation.add(new DoubleSetting.Builder()
            .name("rotation randomness")
            .description("Adds randomness to the rotations.")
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

    private Profession target;
    private final double range = 3.5d;
    private boolean rotating = false;
    private boolean harvesting = false;

    private ResourceType getSelectedResource() {
        return switch (profession.get()) {
            case MINING -> miningResource.get();
            case FISHING -> fishingResource.get();
            case FARMING -> farmingResource.get();
            case WOODCUTTING -> woodCuttingResource.get();
        };
    }

    private boolean isOverBox(Box box)
    {
        Vec3d eye = mc.player.getEyePos();
        Vec3d look = mc.player.getRotationVec(1f);
        Vec3d end = eye.add(look.multiply(range));
        return box.raycast(eye, end).isPresent();
    }

    @EventHandler
    private void onRender3DEvent(Render3DEvent e)
    {
        if (!rotating || this.target == null || mc.player == null || mc.world == null)
            return;

        float targetYaw = (float) Rotations.getYaw(target.getPosition());
        float targetPitch = (float) Rotations.getPitch(target.getPosition());

        float yaw = mc.player.getYaw();
        float pitch = mc.player.getPitch();

        float dYaw = MathHelper.wrapDegrees(targetYaw - yaw);
        float dPitch = targetPitch - pitch;

        float t = 0.f;

        switch (rotationType.get()) {
            case LINEAR -> t = (float) (rotationSpeed.get() * e.frameTime);
            case EXPONENTIAL -> t = 1f - (float) Math.exp((float) -rotationSpeed.get() * (float) e.frameTime);
        }

        Box profBox = new Box(
            target.getPosition().getX() - 0.4, target.getPosition().getY() - 0.5, target.getPosition().getZ() - 0.4,
            target.getPosition().getX() + 0.4, target.getPosition().getY() + 0.4, target.getPosition().getZ() + 0.4
        );

        e.renderer.box(profBox, color.get(), color.get(), ShapeMode.Both, 0);

        mc.player.setYaw(yaw + dYaw * t);
        mc.player.setPitch(MathHelper.clamp(pitch + dPitch * t, -90f, 90f));
    }

    @EventHandler
    private void onTickEvent(TickEvent.Post e)
    {
        if (mc.player == null || mc.world == null)
            return;

        if (rotating)
        {
            Box profBox = new Box(
                target.getPosition().getX() - 0.3, target.getPosition().getY() - 0.5, target.getPosition().getZ() - 0.3,
                target.getPosition().getX() + 0.3, target.getPosition().getY() + 0.3, target.getPosition().getZ() + 0.3
            );

            if (isOverBox(profBox))
            {
                Utils.rightClick();

                rotating = false;
                harvesting = true;
            }

            return;
        }

        ResourceType targetResource = getSelectedResource();

        List<Profession> profSpots = ProfessionUtils.getProfessionsInRange(100f).stream().filter(p -> p.getResource().equals(targetResource)).toList();

        if (target != null)
        {
            boolean targetValid = profSpots.stream().anyMatch((p) -> {
                return target.getUuid().compareTo(p.getUuid()) == 0;
            });

            if (!targetValid)
            {
                target = null;
                harvesting = false;
                BaritoneAPI.getProvider().getPrimaryBaritone().getPathingBehavior().cancelEverything();
            }
        }

        if (target == null)
        {
            profSpots.stream().min(Comparator.comparingDouble((p) -> p.getPosition().squaredDistanceTo(mc.player.getEntityPos()))).ifPresent((p) -> {
                target = p;
                BaritoneAPI.getProvider().getPrimaryBaritone().getCustomGoalProcess().setGoalAndPath(new GoalXZ((int) p.getPosition().getX(), (int) p.getPosition().getZ()));
            });
            return;
        }

        if (mc.player.getBlockPos().getSquaredDistance(target.getPosition()) <= (Math.pow(range - (1.d + (Math.random() * 2 - 1)), 2)) && !harvesting)
        {
            BaritoneAPI.getProvider().getPrimaryBaritone().getPathingBehavior().cancelEverything();
            rotating = true;
        } else if (!BaritoneAPI.getProvider().getPrimaryBaritone().getPathingBehavior().isPathing() && !harvesting)
        {
            rotating = false;
            BaritoneAPI.getProvider().getPrimaryBaritone().getCustomGoalProcess().setGoalAndPath(new GoalXZ((int) target.getPosition().getX(), (int) target.getPosition().getZ()));
        }
    }

    @Override
    public void onDeactivate() {
        super.onDeactivate();
        BaritoneAPI.getProvider().getPrimaryBaritone().getPathingBehavior().cancelEverything();
        rotating = false;
        target = null;
        harvesting = false;
    }

    @Override
    public void onActivate() {
        super.onActivate();
        BaritoneAPI.getProvider().getPrimaryBaritone().getPathingBehavior().cancelEverything();


        //if (InvUtils.testInHotbar())
    }

    private enum RotationType {
        LINEAR,
        EXPONENTIAL,
        HUMANIZED
    }
}
