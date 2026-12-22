package vip.jakub.meteor_wynn.modules;

import meteordevelopment.meteorclient.events.render.Render3DEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.renderer.ShapeMode;
import meteordevelopment.meteorclient.settings.ColorSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.render.color.Color;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.util.math.Box;
import vip.jakub.meteor_wynn.MeteorWynn;
import vip.jakub.meteor_wynn.utils.profession.ProfessionCache;
import vip.jakub.meteor_wynn.utils.profession.Profession;

import java.util.ArrayList;
import java.util.Comparator;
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

    private List<Profession> professions = new ArrayList<>();

    @EventHandler
    private void onTick(TickEvent.Post e) {
        if (mc.world == null && mc.player == null)
            return;

        professions.clear();
        professions = ProfessionCache.getAsList();

        professions.removeIf(p -> p.getPosition().distanceTo(mc.player.getEntityPos()) > 100);
        professions.sort(Comparator.comparing(p -> p.getPosition().distanceTo(mc.player.getEntityPos())));
    }

    @EventHandler
    private void onRender3d(Render3DEvent event) {
        professions.forEach((p) -> {
            Box profBox = new Box(
                p.getPosition().getX() - 0.5, p.getPosition().getY() - 0.5, p.getPosition().getZ() - 0.5,
                p.getPosition().getX() + 0.5, p.getPosition().getY() + 0.5, p.getPosition().getZ() + 0.5
            );

            event.renderer.box(profBox, color.get(), color.get(), ShapeMode.Both, 0);
        });
    }
}
