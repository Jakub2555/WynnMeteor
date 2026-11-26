package vip.jakub.meteor_wynn.modules;

import meteordevelopment.meteorclient.events.render.Render3DEvent;
import meteordevelopment.meteorclient.pathing.BaritoneSettings;
import meteordevelopment.meteorclient.pathing.PathManagers;
import meteordevelopment.meteorclient.renderer.ShapeMode;
import meteordevelopment.meteorclient.settings.ColorSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.entity.TargetUtils;
import meteordevelopment.meteorclient.utils.render.color.Color;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import vip.jakub.meteor_wynn.MeteorWynn;
import vip.jakub.meteor_wynn.profession.Profession;
import vip.jakub.meteor_wynn.profession.ProfessionUtils;

import java.util.List;

public class ProfessionESP extends Module {
    private final SettingGroup sgGeneral = this.settings.getDefaultGroup();

    private final Setting<SettingColor> color = sgGeneral.add(new ColorSetting.Builder()
        .name("color")
        .description("The color of the marker.")
        .defaultValue(Color.MAGENTA)
        .build()
    );

    public ProfessionESP() {
        super(MeteorWynn.CATEGORY, "ProfessionESP", "Highlights profession spots around the map.");
    }

    @EventHandler
    private void onRender3d(Render3DEvent event) {
        ProfessionUtils.getProfessionsInRange(100.f).forEach((p) -> {
            Box profBox = new Box(
                p.getPosition().getX() - 0.5, p.getPosition().getY() - 0.5, p.getPosition().getZ() - 0.5,
                p.getPosition().getX() + 0.5, p.getPosition().getY() + 0.5, p.getPosition().getZ() + 0.5
            );

            event.renderer.box(profBox, color.get(), color.get(), ShapeMode.Both, 0);
        });
    }
}
