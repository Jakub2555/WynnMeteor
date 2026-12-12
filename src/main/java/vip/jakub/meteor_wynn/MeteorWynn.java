package vip.jakub.meteor_wynn;

import meteordevelopment.meteorclient.commands.Commands;
import net.minecraft.client.Mouse;
import vip.jakub.meteor_wynn.commands.DumpEntitiesCommand;
import vip.jakub.meteor_wynn.commands.DumpItemCommand;
import vip.jakub.meteor_wynn.commands.ProfClearCacheCommand;
import vip.jakub.meteor_wynn.modules.AutoProfession;
import com.mojang.logging.LogUtils;
import meteordevelopment.meteorclient.addons.GithubRepo;
import meteordevelopment.meteorclient.addons.MeteorAddon;
import meteordevelopment.meteorclient.systems.hud.HudGroup;
import meteordevelopment.meteorclient.systems.modules.Category;
import meteordevelopment.meteorclient.systems.modules.Modules;
import org.slf4j.Logger;
import vip.jakub.meteor_wynn.modules.ProfessionESP;
import vip.jakub.meteor_wynn.modules.ProfessionNameTags;

public class MeteorWynn extends MeteorAddon {
    public static final Logger LOG = LogUtils.getLogger();

    public static final Category CATEGORY = new Category("Wynncraft");
    public static final HudGroup HUD_GROUP = new HudGroup("Wynncraft");

    @Override
    public void onInitialize() {
        LOG.info("Initializing Meteor for Wynncraft!");

        Modules.get().add(new AutoProfession());
        Modules.get().add(new ProfessionESP());
        Modules.get().add(new ProfessionNameTags());

        Commands.add(new DumpEntitiesCommand());
        Commands.add(new ProfClearCacheCommand());
        Commands.add(new DumpItemCommand());
    }

    @Override
    public void onRegisterCategories() {
        Modules.registerCategory(CATEGORY);
    }

    @Override
    public String getPackage() {
        return "vip.jakub.meteor_wynn";
    }

    @Override
    public GithubRepo getRepo() {
        return new GithubRepo("Jakub2555", "meteor-wynn");
    }
}
