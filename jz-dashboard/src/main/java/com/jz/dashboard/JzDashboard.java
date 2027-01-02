package com.jz.dashboard;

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
import java.time.OffsetDateTime;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import co.casterlabs.caffeinated.pluginsdk.Caffeinated;
import co.casterlabs.caffeinated.pluginsdk.CaffeinatedPlugin;
import co.casterlabs.caffeinated.pluginsdk.CaffeinatedPluginImplementation;
import co.casterlabs.caffeinated.pluginsdk.widgets.Widget;
import co.casterlabs.caffeinated.pluginsdk.widgets.WidgetDetails;
import co.casterlabs.caffeinated.pluginsdk.widgets.WidgetInstance;
import co.casterlabs.caffeinated.pluginsdk.widgets.WidgetInstanceMode;
import co.casterlabs.caffeinated.pluginsdk.widgets.WidgetType;
import co.casterlabs.commons.async.AsyncTask;
import co.casterlabs.commons.functional.tuples.Pair;
import co.casterlabs.rakurai.json.Rson;
import co.casterlabs.rakurai.json.element.JsonElement;
import co.casterlabs.rakurai.json.element.JsonObject;

/** Three docks that show the app's own dock pages, with a theme added to them. */
@CaffeinatedPluginImplementation
public class JzDashboard extends CaffeinatedPlugin {
    private static final String APP_DOCKS = "co.casterlabs.uidocks";
    private static final Pattern SERVICE_ICON = Pattern.compile("/images/services/([a-z_]+)/icon\\.svg");

    @Override
    public void onInit() {
        this.addDock("chat", "Jz Chat", "chat-bubble-left", "/popout/chat");
        this.addDock("viewers", "Jz Viewers List", "users", "/popout/viewers");
        this.addDock("activity", "Jz Activity Feed", "list-bullet", "/popout/activity-feed");

        AsyncTask.create(this::refreshDashboard);
    }

    /** The app may have opened the Dashboard before this plugin was loaded, see ready.js. */
    private void refreshDashboard() {
        try {
            // The app only answers the docks of a plugin after its onInit.
            for (int i = 0; !Caffeinated.getInstance().getPlugins().isPluginPresent(this.getId()); i++) {
                if (i == 500) return; // 10 seconds, so the app failed to load it.
                Thread.sleep(20);
            }

            // By reflection, because the class of the bridge is not in Caffeinated.jar.
            Object app = Caffeinated.getInstance();
            Object bridge = app.getClass().getMethod("getAppBridge").invoke(app);
            bridge.getClass().getMethod("eval", String.class).invoke(bridge, read("ready.js"));
        } catch (Exception e) {
            this.getLogger().exception(e); // The docks still work, after opening the Dashboard again.
        }
    }

    private void addDock(String id, String name, String icon, String page) {
        WidgetDetails details = new WidgetDetails()
            .withNamespace("com.jz.dashboard." + id)
            .withIcon(icon)
            .withType(WidgetType.DOCK)
            .withFriendlyName(name);

        // The app creates the dock by itself.
        Caffeinated.getInstance().getPlugins().registerWidgetFactory(this, details, (d) -> new ThemedDock(page));
    }

    @Override
    public void onClose() {}

    @Override
    public String getName() {
        return "Jz Dashboard";
    }

    @Override
    public String getId() {
        return "com.jz.dashboard";
    }

    @Override
    public Pair<String, String> getResource(String resource) throws IOException {
        resource = resource.split("\\?")[0];

        CaffeinatedPlugin appDocks = Caffeinated.getInstance().getPlugins().getPluginById(APP_DOCKS);
        Pair<String, String> response = appDocks.getResource(resource);

        switch (resource) {
            case "/popout/chat":
            case "/popout/activity-feed":
                return addTheme(response, "cards.html");

            case "/popout/viewers":
                return addTheme(response, "viewers.html");
        }

        Matcher icon = SERVICE_ICON.matcher(resource);
        if (response.a().isEmpty() && icon.matches()) {
            // The app has no icon for some platforms (e.g. Rumble), use the first letter.
            return new Pair<>(
                "<svg xmlns=\"http://www.w3.org/2000/svg\" viewBox=\"0 0 24 24\" fill=\"currentColor\">"
                    + "<text x=\"12\" y=\"19\" text-anchor=\"middle\" font-family=\"sans-serif\" font-size=\"20\" font-weight=\"800\">"
                    + icon.group(1).substring(0, 1).toUpperCase()
                    + "</text></svg>",
                "image/svg+xml"
            );
        }

        return response;
    }

    private static Pair<String, String> addTheme(Pair<String, String> page, String theme) throws IOException {
        String html = page.a().replace("</head>", read("colours.html") + read(theme) + "</head>");
        return new Pair<>(html, page.b());
    }

    private static String read(String file) throws IOException {
        try (InputStream in = JzDashboard.class.getResourceAsStream("/jz/dashboard/" + file)) {
            if (in == null) throw new FileNotFoundException(file);

            int utcOffset = OffsetDateTime.now().getOffset().getTotalSeconds() / 60;
            return new String(in.readAllBytes(), StandardCharsets.UTF_8).replace("__UTC_OFFSET__", String.valueOf(utcOffset));
        }
    }

    /** Answers the same requests of the page as the app's own docks do. */
    public static class ThemedDock extends Widget {
        private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();

        private final String page;

        public ThemedDock(String page) {
            this.page = page;
        }

        /**
         * The Activity Feed saves its time switch as "showTimestamps" but reads
         * "showChatTimestamps", so the times disappear. Give it both.
         */
        private void save(JsonElement preferences) {
            if (preferences.isJsonObject()) {
                JsonObject object = preferences.getAsObject();
                if (this.page.equals("/popout/activity-feed") && object.containsKey("showTimestamps")) {
                    object.put("showChatTimestamps", object.get("showTimestamps"));
                }
            }
            this.settings().set("preferences", preferences);
        }

        @Override
        public void onInit() {
            if (this.settings().has("preferences")) {
                // Only written again when the Activity Feed is missing the switch it reads.
                JsonElement saved = this.settings().get("preferences");
                if (this.page.equals("/popout/activity-feed") && saved.isJsonObject()) {
                    JsonObject object = saved.getAsObject();
                    if (object.containsKey("showTimestamps") && !object.get("showTimestamps").equals(object.get("showChatTimestamps"))) {
                        this.save(saved);
                    }
                }
                return;
            }

            // What a new dock starts with. Everything can be changed in the gear of the dock.
            this.settings().set(
                "preferences",
                new JsonObject()
                    .put("colorBy", "PLATFORM")
                    .put("showChatTimestamps", true)
                    .put("showPlatform", true)
                    .put("showBadges", true)
                    .put("showActivities", true)
                    .put("textSize", 1)
                    .put("ttsOrDingVolume", 0.5)
                    .put("ttsVoice", "Google Translate English")
                    .put("inputBoxPreferences", new JsonObject())
            );
        }

        @Override
        public String getWidgetBasePath(WidgetInstanceMode mode) {
            return this.page;
        }

        @Override
        public void onNewInstance(WidgetInstance instance) {
            instance.on("openLink", (JsonElement url) -> Caffeinated.getInstance().openLink(url.getAsString()));
            instance.on("copyText", (JsonElement text) -> Caffeinated.getInstance().copyText(text.getAsString(), "Copied the viewer list to your clipboard"));
            instance.on("savePreferences", this::save);
            instance.on("kick", (JsonElement channel) -> askKick(instance, channel.getAsString()));
        }

        /**
         * Casterlabs does not announce viewer counts for Kick, and browsers may not read Kick's answer from
         * another site. The same as in Jz Viewers. No count is sent back when offline or on failure.
         */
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
