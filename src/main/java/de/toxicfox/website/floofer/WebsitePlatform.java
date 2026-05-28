package de.toxicfox.website.floofer;

import de.glowman554.bot.Platform;
import de.glowman554.bot.logging.Logger;
import de.glowman554.config.ConfigManager;
import de.glowman554.config.Savable;
import de.glowman554.config.auto.AutoSavable;
import de.glowman554.config.auto.Saved;

public class WebsitePlatform extends Platform {
    private WebsiteSubscription subscription;


    @Override
    public void init(ConfigManager configManager) {
        Config config = new Config();
        try {
            config = (Config) configManager.loadValue("website", config);
        } catch (IllegalArgumentException ignored) {
        }
        configManager.setValue("website", config);

        subscription = new WebsiteSubscription(config);

        Logger.log("Website ready!");
    }


    public static class Config extends AutoSavable {
        @Saved
        public String username = "FoxBot";

        @Saved
        public String subscriptionUrl = "wss://toxicfox.de/api/v1/chat/subscribe";
        @Saved
        public String publishUrl = "https://toxicfox.de/api/v1/chat/publish";

        @Saved(remap = Savable.class)
        public FileThingConfig fileThing = new FileThingConfig();
    }

    public static class FileThingConfig extends AutoSavable {
        @Saved
        public String uploadServer = "https://filething.toxicfox.de";
        @Saved
        public String authToken = "";
    }
}
