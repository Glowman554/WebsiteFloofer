package de.toxicfox.website.floofer;

import de.glowman554.bot.Main;
import de.glowman554.bot.registry.Registries;

public class Entrypoint {

    public static void main(String[] args) throws Exception {
        Main.registerTestPlugin(new Entrypoint());
        Main.main(args);
    }

    @de.glowman554.bot.plugin.Entrypoint
    public void entrypoint() {
        Registries.PLATFORMS.register(WebsitePlatform.class, new WebsitePlatform());
    }
}