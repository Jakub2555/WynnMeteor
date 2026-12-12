package vip.jakub.meteor_wynn.modules;

import meteordevelopment.meteorclient.events.render.Render2DEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.renderer.text.TextRenderer;
import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.render.NametagUtils;
import meteordevelopment.meteorclient.utils.render.color.Color;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector3d;
import vip.jakub.meteor_wynn.MeteorWynn;
import vip.jakub.meteor_wynn.profession.Profession;
import vip.jakub.meteor_wynn.profession.ProfessionUtils;
import vip.jakub.meteor_wynn.profession.types.ProfType;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ProfessionNameTags extends Module {
    private final SettingGroup sgGeneral = this.settings.getDefaultGroup();

    private final Setting<Double> scale = sgGeneral.add(new DoubleSetting.Builder()
        .name("scale")
        .description("")
        .defaultValue(1)
        .build()
    );

    private final Setting<Boolean> timer = sgGeneral.add(new BoolSetting.Builder()
        .name("display timer")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> state = sgGeneral.add(new BoolSetting.Builder()
        .name("display state")
        .defaultValue(true)
        .build()
    );

    public ProfessionNameTags() {
        super(MeteorWynn.CATEGORY, "ProfessionNameTags", "Nametags for professions");
    }

    private List<Profession> professions = new ArrayList<>();

    @EventHandler
    private void onTick(TickEvent.Post e) {
        if (mc.world == null && mc.player == null)
            return;

        professions.clear();
        professions = ProfessionUtils.getProfessionsInRange(100.f);
        professions.sort(Comparator.comparing((p) -> p.getPosition().distanceTo(mc.gameRenderer.getCamera().getCameraPos())));
    }

    @EventHandler
    private void onRender2D(Render2DEvent e)
    {
        if (mc.world == null && mc.player == null)
            return;

        professions.forEach((p) -> {
            Vector3d pos = new Vector3d(p.getPosition().getX(), p.getPosition().getY() + 0.5f, p.getPosition().getZ());

            if (NametagUtils.to2D(pos, scale.get())) {
                TextRenderer text = TextRenderer.get();
                NametagUtils.begin(pos, e.drawContext);

                String displayText = p.getResource().getDisplayName();
                if (timer.get())
                    displayText += " | " + p.getRemainingSeconds() + "s";
                if (state.get())
                    displayText += " | " + p.getState().name();

                text.beginBig();
                text.render(displayText, -((text.getWidth(displayText)) / 2), -text.getHeight(true), Color.RED, true);
                text.end();

                NametagUtils.end(e.drawContext);
            }
        });
    }
}
