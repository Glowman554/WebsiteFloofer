package de.toxicfox.website.floofer;

import de.glowman554.bot.command.LegacyCommandContext;
import de.glowman554.bot.command.MediaType;
import de.glowman554.bot.logging.Logger;
import de.glowman554.bot.utils.HttpClient;
import de.glowman554.bot.utils.StreamedFile;
import de.toxicfox.website.floofer.filething.FileThingApi;
import de.toxicfox.website.floofer.filething.UploadResult;
import net.shadew.json.Json;
import net.shadew.json.JsonNode;
import okhttp3.RequestBody;

import java.io.IOException;
import java.util.ArrayList;

public class WebsiteLegacyCommandContext extends LegacyCommandContext {
    private final WebsitePlatform.Config config;
    private final Json json = Json.json();
    private final FileThingApi fileThingApi;

    public WebsiteLegacyCommandContext(String message, String userId, WebsitePlatform.Config config) {
        super(message, null, new ArrayList<>(), userId + "@website", userId);
        this.config = config;
        fileThingApi = new FileThingApi(config.fileThing.uploadServer, config.fileThing.authToken);
    }

    private void publish(String message) {
        try {
            JsonNode root = JsonNode.object();
            root.set("message", message);
            root.set("displayname", config.username);

            HttpClient.post(config.publishUrl, RequestBody.create(json.serialize(root), okhttp3.MediaType.parse("application/json")));
        } catch (IOException e) {
            Logger.exception(e);
        }
    }

    @Override
    public void reply(String s) {
        for (String line : s.split("\\n")) {
            publish(line);
        }
    }

    @Override
    public void replyFile(StreamedFile streamedFile, MediaType mediaType, boolean nsfw) {
        UploadResult prepared = fileThingApi.prepareUpload(streamedFile.getName());
        fileThingApi.upload(streamedFile, prepared);

        if (nsfw) {
            publish("[NSFW] " + prepared.getUrl());
        } else {
            publish(prepared.getUrl());
        }
    }

    @Override
    public void replyFile(StreamedFile streamedFile, MediaType mediaType, boolean b, String s) {

    }

    @Override
    public String formatBold(String s) {
        return s;
    }

    @Override
    public String formatItalic(String s) {
        return s;
    }

    @Override
    public String formatCode(String s) {
        return s;
    }

    @Override
    public String formatCodeBlock(String s) {
        return s;
    }
}
