package de.toxicfox.website.floofer;

import de.glowman554.bot.Platform;
import de.glowman554.bot.command.LegacyCommandContext;
import de.glowman554.bot.logging.Logger;
import de.glowman554.config.auto.AutoSavable;
import de.glowman554.config.auto.Saved;
import net.shadew.json.Json;
import net.shadew.json.JsonSyntaxException;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class WebsiteSubscription implements WebSocket.Listener, AutoCloseable {

    private final HttpClient client;
    private WebSocket webSocket;
    private final Json json = Json.json();

    private final WebsitePlatform.Config config;

    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

    private boolean closedByUser = false;
    private boolean isReconnecting = false;

    private long reconnectDelayMillis = 1000;
    private final long maxReconnectDelayMillis = 30000;


    public WebsiteSubscription(WebsitePlatform.Config config) {
        this.config = config;

        client = HttpClient.newHttpClient();
        connect();
    }

    private void connect() {
        Logger.log("Connecting to WebSocket...");

        try {
            this.webSocket = client.newWebSocketBuilder()
                    .buildAsync(URI.create(config.subscriptionUrl), this)
                    .join();

            isReconnecting = false;
            reconnectDelayMillis = 1000;

        } catch (Exception e) {
            Logger.log("Connection failed: %s", e.getMessage());
            scheduleReconnect();
        }
    }

    private void scheduleReconnect() {
        if (closedByUser || isReconnecting) {
            return;
        }
        isReconnecting = true;

        long delay = reconnectDelayMillis;
        reconnectDelayMillis = Math.min(reconnectDelayMillis * 2, maxReconnectDelayMillis);

        Logger.log("Reconnecting in %d ms...", delay);

        scheduler.schedule(this::connect, delay, TimeUnit.MILLISECONDS);
    }

    @Override
    public void onOpen(WebSocket webSocket) {
        Logger.log("WebSocket opened");
        webSocket.request(1);
    }

    @Override
    public CompletionStage<?> onText(WebSocket webSocket, CharSequence data, boolean last) {
        webSocket.request(1);

        Message message = new Message();
        try {
            message.fromJSON(json.parse(data.toString()));
            if (message.displayname.equals(config.username)) {
                return null;
            }

            Platform.call(message);

            new WebsiteLegacyCommandContext(message.message, message.displayname, config)
                    .call(LegacyCommandContext.class);

        } catch (JsonSyntaxException e) {
            Logger.log("JSON parse error: %s", e.getMessage());
            Logger.exception(e);
        }

        return null;
    }

    @Override
    public CompletionStage<?> onClose(WebSocket webSocket, int statusCode, String reason) {
        Logger.log("WebSocket closed: %d / %s", statusCode, reason);

        if (!closedByUser) {
            scheduleReconnect();
        }
        return null;
    }

    @Override
    public void onError(WebSocket webSocket, Throwable error) {
        Logger.log("WebSocket error: %s", error.getMessage());
        error.printStackTrace();

        if (!closedByUser) {
            scheduleReconnect();
        }
    }

    @Override
    public void close() {
        closedByUser = true;
        Logger.log("Closing WebSocket connection...");

        try {
            if (webSocket != null) {
                webSocket.sendClose(WebSocket.NORMAL_CLOSURE, "Bye")
                        .thenRun(() -> Logger.log("WebSocket closed gracefully."));
            }
        } finally {
            scheduler.shutdownNow();
        }
    }

    public static class Message extends AutoSavable {
        @Saved
        public String displayname;
        @Saved
        public int id;
        @Saved
        public String message;
    }
}
