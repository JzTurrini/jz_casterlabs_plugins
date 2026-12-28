package com.jz.viewers;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

import co.casterlabs.caffeinated.pluginsdk.Caffeinated;
import co.casterlabs.caffeinated.pluginsdk.CaffeinatedPlugin;
import co.casterlabs.caffeinated.pluginsdk.CaffeinatedPluginImplementation;
import co.casterlabs.caffeinated.pluginsdk.widgets.Widget;
import co.casterlabs.caffeinated.pluginsdk.widgets.WidgetDetails;
import co.casterlabs.caffeinated.pluginsdk.widgets.WidgetInstance;
import co.casterlabs.caffeinated.pluginsdk.widgets.WidgetInstanceMode;
import co.casterlabs.caffeinated.pluginsdk.widgets.WidgetType;
import co.casterlabs.commons.functional.tuples.Pair;
import co.casterlabs.rakurai.json.Rson;
import co.casterlabs.rakurai.json.element.JsonElement;
import co.casterlabs.rakurai.json.element.JsonObject;

@CaffeinatedPluginImplementation
public class JzViewers extends CaffeinatedPlugin {
    private static final WidgetDetails DETAILS = new WidgetDetails()
        .withNamespace("com.jz.viewers")
        .withIcon("eye")
        .withType(WidgetType.DOCK)
        .withFriendlyName("Jz Viewers");

    @Override
    public void onInit() {
        // The app creates the dock by itself.
        Caffeinated.getInstance().getPlugins().registerWidgetFactory(this, DETAILS, (d) -> new ViewersDock());
    }

    @Override
    public void onClose() {}

    @Override
    public String getName() {
        return "Jz Viewers";
    }

    @Override
    public String getId() {
        return "com.jz.viewers";
    }

    @Override
    public Pair<String, String> getResource(String resource) throws IOException {
        if (!resource.split("\\?")[0].equals("/viewers.html")) throw new FileNotFoundException(resource);

        try (InputStream in = JzViewers.class.getResourceAsStream("/jz/viewers.html")) {
            return new Pair<>(new String(in.readAllBytes(), StandardCharsets.UTF_8), "text/html");
        }
    }

    /** The page does everything, except asking Kick: browsers may not read Kick's answer from another site. */
    public static class ViewersDock extends Widget {
        private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();

        @Override
        public String getWidgetBasePath(WidgetInstanceMode mode) {
            return "/viewers.html";
        }

        @Override
        public void onNewInstance(WidgetInstance instance) {
            instance.on("kick", (JsonElement channel) -> askKick(instance, channel.getAsString()));
        }

        /** Casterlabs does not announce viewer counts for Kick. No count is sent back when offline or on failure. */
        private static void askKick(WidgetInstance instance, String channel) {
            // shortcut: undocumented Kick address, move to api.kick.com if Kick closes it (that one needs a registered app).
            URI uri = URI.create("https://kick.com/api/v2/channels/" + URLEncoder.encode(channel, StandardCharsets.UTF_8) + "/livestream");
            HttpRequest request = HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(15)).header("Accept", "application/json").build();

            HTTP.sendAsync(request, BodyHandlers.ofString()).handle((response, error) -> {
                JsonObject answer = new JsonObject();
                try {
                    answer.put("count", (Number) Rson.DEFAULT.fromJson(response.body(), JsonObject.class).getObject("data").getNumber("viewers"));
                } catch (Exception offlineOrFailed) {}

                try {
                    instance.emit("kick", answer);
                } catch (IOException pageClosed) {}
                return null;
            });
        }

    }

}
