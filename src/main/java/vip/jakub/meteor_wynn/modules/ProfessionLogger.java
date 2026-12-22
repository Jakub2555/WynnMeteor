package vip.jakub.meteor_wynn.modules;

import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.orbit.EventHandler;
import meteordevelopment.orbit.EventPriority;
import vip.jakub.meteor_wynn.MeteorWynn;
import vip.jakub.meteor_wynn.utils.profession.ProfessionUtils;

public class ProfessionLogger extends Module {
    private final SettingGroup sgGeneral = this.settings.getDefaultGroup();

    private final Setting<Integer> tickSkip = sgGeneral.add(new IntSetting.Builder()
            .name("Ticks to skip")
            .description("How many ticks to skip until next update.")
            .defaultValue(15)
            .min(0)
            .max(30)
            .sliderMax(30)
        .build()
    );

    public ProfessionLogger() {
        super(MeteorWynn.CATEGORY, "ProfessionLogger", "Updates the profession list used by other modules.");
    }

    private int ticksPassed = 0;

    @EventHandler(priority = EventPriority.HIGHEST)
    private void onTick(TickEvent.Post e) {
        if (ticksPassed >= tickSkip.get())
            ProfessionUtils.updateProfessionList();

        ticksPassed += 1;
    }
}
