package vip.jakub.meteor_wynn;

import meteordevelopment.meteorclient.MeteorClient;
import meteordevelopment.meteorclient.commands.Commands;
import meteordevelopment.meteorclient.gui.tabs.Tabs;
import vip.jakub.meteor_wynn.commands.DumpEntitiesCommand;
import vip.jakub.meteor_wynn.commands.DumpItemCommand;
import vip.jakub.meteor_wynn.commands.ProfClearCacheCommand;
import vip.jakub.meteor_wynn.commands.RecordCommand;
import vip.jakub.meteor_wynn.gui.tabs.MeteorWynnTab;
import vip.jakub.meteor_wynn.modules.AutoProfession;
import com.mojang.logging.LogUtils;
import meteordevelopment.meteorclient.addons.GithubRepo;
import meteordevelopment.meteorclient.addons.MeteorAddon;
import meteordevelopment.meteorclient.systems.modules.Category;
import meteordevelopment.meteorclient.systems.modules.Modules;
import org.slf4j.Logger;
import vip.jakub.meteor_wynn.modules.ProfessionESP;
import vip.jakub.meteor_wynn.modules.ProfessionLogger;
import vip.jakub.meteor_wynn.modules.ProfessionNameTags;
import vip.jakub.meteor_wynn.utils.profession.ProfessionCache;
import vip.jakub.meteor_wynn.utils.recording.Recorder;
import vip.jakub.meteor_wynn.utils.recording.RecordingManager;

import java.io.File;

public class MeteorWynn extends MeteorAddon {
    public static final Logger LOG = LogUtils.getLogger();

    public static final Category CATEGORY = new Category("Wynncraft");

    public static final File FOLDER = new File(MeteorClient.FOLDER, "meteor-wynn");
    public static final File FOLDER_RECORDINGS = new File(FOLDER, "recordings");

    public static final RecordingManager RECORDING_MANAGER = new RecordingManager();
    public static final Recorder RECORDER = new Recorder();

    @Override
    public void onInitialize() {
        LOG.info("Initializing Meteor for Wynncraft!");

        if (!FOLDER.exists())
            FOLDER.mkdirs();

        if (!FOLDER_RECORDINGS.exists())
            FOLDER_RECORDINGS.mkdirs();

        LOG.info("Loading profession cache");
        ProfessionCache.createCache();
        ProfessionCache.loadCache();

        LOG.info("Loading recordings");
        RECORDING_MANAGER.loadRecordings();

        LOG.info("Registering modules");
        Modules.get().add(new AutoProfession());
        Modules.get().add(new ProfessionESP());
        Modules.get().add(new ProfessionNameTags());
        Modules.get().add(new ProfessionLogger());

        LOG.info("Registering commands");
        Commands.add(new DumpEntitiesCommand());
        Commands.add(new ProfClearCacheCommand());
        Commands.add(new DumpItemCommand());
        Commands.add(new RecordCommand());

        LOG.info("Registering tabs");
        Tabs.add(new MeteorWynnTab());

        LOG.info("Meteor for Wynncraft successfully initialized!");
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
