package vip.jakub.meteor_wynn.gui.tabs;

import meteordevelopment.meteorclient.gui.GuiTheme;
import meteordevelopment.meteorclient.gui.tabs.Tab;
import meteordevelopment.meteorclient.gui.tabs.TabScreen;
import meteordevelopment.meteorclient.gui.tabs.WindowTabScreen;
import net.minecraft.client.gui.screen.Screen;

public class MeteorWynnTab extends Tab {
    public MeteorWynnTab() {
        super("Wynncraft");
    }

    @Override
    public TabScreen createScreen(GuiTheme theme) {
        return new MeteorWynnScreen(theme, this);
    }

    @Override
    public boolean isScreen(Screen screen) {
        return screen instanceof MeteorWynnScreen;
    }

    public static class MeteorWynnScreen extends WindowTabScreen {
        public MeteorWynnScreen(GuiTheme theme, Tab tab) {
            super(theme, tab);
        }

        @Override
        public void initWidgets() {
            // List of recordings
            // Manage recordings
        }
    }
}
