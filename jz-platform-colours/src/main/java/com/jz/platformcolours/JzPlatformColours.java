package com.jz.platformcolours;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import co.casterlabs.caffeinated.builtin.widgets.ChatWidget;
import co.casterlabs.caffeinated.pluginsdk.Caffeinated;
import co.casterlabs.caffeinated.pluginsdk.CaffeinatedPlugin;
import co.casterlabs.caffeinated.pluginsdk.CaffeinatedPluginImplementation;
import co.casterlabs.caffeinated.pluginsdk.widgets.Widget;
import co.casterlabs.caffeinated.pluginsdk.widgets.WidgetDetails;
import co.casterlabs.caffeinated.pluginsdk.widgets.WidgetInstanceMode;
import co.casterlabs.caffeinated.pluginsdk.widgets.settings.WidgetSettingsItem;
import co.casterlabs.caffeinated.pluginsdk.widgets.settings.WidgetSettingsLayout;
import co.casterlabs.caffeinated.pluginsdk.widgets.settings.WidgetSettingsSection;
import co.casterlabs.caffeinated.pluginsdk.widgets.settings.items.WidgetSettingsDropdownBuilder;
import co.casterlabs.commons.functional.tuples.Pair;
import co.casterlabs.commons.functional.tuples.Triple;
import xyz.e3ndr.reflectionlib.ReflectionLib;

@CaffeinatedPluginImplementation
public class JzPlatformColours extends CaffeinatedPlugin {
    static final String ID = "com.jz.platformcolours";
    static final String THEME_NAME = "Jz Platform Colours";

    private static final Pattern SERVICE_ICON = Pattern.compile("/images/services/([a-z_]+)/icon\\.svg");

    private Map<String, Triple<CaffeinatedPlugin, Function<WidgetDetails, Widget>, WidgetDetails>> factories;
    private Triple<CaffeinatedPlugin, Function<WidgetDetails, Widget>, WidgetDetails> original;

    @Override
    public void onInit() {
        try {
            this.factories = findWidgetFactories();
            this.original = this.factories.get(ChatWidget.DETAILS.getNamespace());

            // Keep the original owner and details, so existing widgets, settings and OBS links stay valid.
            this.factories.put(
                ChatWidget.DETAILS.getNamespace(),
                new Triple<>(this.original.a(), (d) -> new ThemedChatWidget(), this.original.c())
            );
        } catch (Exception | LinkageError e) {
            this.getLogger().severe("This version of Caffeinated is not supported, the Chat widget was left as it is.");
            this.getLogger().exception(e);
        }
    }

    @Override
    public void onClose() {
        if (this.original != null) {
            this.factories.put(ChatWidget.DETAILS.getNamespace(), this.original);
        }
    }

    // The SDK cannot extend a built-in widget, so reach into the registry of the app.
    private static Map<String, Triple<CaffeinatedPlugin, Function<WidgetDetails, Widget>, WidgetDetails>> findWidgetFactories() throws Exception {
        try {
            return ReflectionLib.getValue(Caffeinated.getInstance().getPlugins(), "widgetFactories");
        } catch (IllegalArgumentException e) {
            // Newer builds keep it in a static class.
            return ReflectionLib.getStaticValue(Class.forName("co.casterlabs.caffeinated.app.plugins._PluginsHandler"), "widgetFactories");
        }
    }

    // Serves the app's own chat page, with the theme added to it.
    @Override
    public Pair<String, String> getResource(String resource) throws IOException {
        Pair<String, String> response = this.original.a().getResource(resource);

        if (resource.equals("/chat")) {
            String html = response.a().replace("</head>", readTheme() + "</head>");
            return new Pair<>(html, response.b());
        }

        Matcher icon = SERVICE_ICON.matcher(resource);
        if (response.a().isEmpty() && icon.matches()) {
            // The app has no icon for some platforms (e.g. X, Rumble, Loco), use the first letter.
            return new Pair<>(
                "<svg xmlns=\"http://www.w3.org/2000/svg\" viewBox=\"0 0 24 24\"><circle cx=\"12\" cy=\"12\" r=\"12\" fill=\"#000\"/>"
                    + "<text x=\"12\" y=\"17\" text-anchor=\"middle\" font-family=\"sans-serif\" font-size=\"14\" font-weight=\"700\" fill=\"#fff\">"
                    + icon.group(1).substring(0, 1).toUpperCase()
                    + "</text></svg>",
                "image/svg+xml"
            );
        }

        return response;
    }

    private static String readTheme() throws IOException {
        try (InputStream in = JzPlatformColours.class.getResourceAsStream("/jz/theme.html")) {
            int utcOffset = OffsetDateTime.now().getOffset().getTotalSeconds() / 60;
            return new String(in.readAllBytes(), StandardCharsets.UTF_8).replace("__UTC_OFFSET__", String.valueOf(utcOffset));
        }
    }

    @Override
    public String getName() {
        return THEME_NAME;
    }

    @Override
    public String getId() {
        return ID;
    }

    @Override
    public String getVersion() {
        return "1.0.0";
    }

    @Override
    public String getAuthor() {
        return "Jz";
    }

    public static class ThemedChatWidget extends ChatWidget {

        @SuppressWarnings("deprecation")
        @Override
        protected WidgetSettingsLayout generateSettingsLayout() {
            WidgetSettingsLayout layout = super.generateSettingsLayout();
            WidgetSettingsSection messageStyle = layout.getSections().get(0);

            List<WidgetSettingsItem> items = new ArrayList<>(messageStyle.getItems());
            items.add(
                0,
                new WidgetSettingsDropdownBuilder()
                    .withId("jz_theme")
                    .withName("Theme")
                    .withDefaultValue("Default")
                    .withOptionsList("Default", THEME_NAME)
                    .build()
            );
            messageStyle.setItems(items);

            return layout;
        }

        // The page address is built under the plugin that owns the widget; step out of it and into this plugin.
        @Override
        public String getWidgetBasePath(WidgetInstanceMode mode) {
            return "/../../../" + ID + "/-/html" + super.getWidgetBasePath(mode);
        }

    }

}
