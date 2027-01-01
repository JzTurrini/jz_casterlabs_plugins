package com.jz.gifts;

import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

import co.casterlabs.caffeinated.pluginsdk.widgets.Widget;
import co.casterlabs.caffeinated.pluginsdk.widgets.WidgetDetails;
import co.casterlabs.caffeinated.pluginsdk.widgets.WidgetDetails.WidgetDetailsCategory;
import co.casterlabs.caffeinated.pluginsdk.widgets.WidgetInstance;
import co.casterlabs.caffeinated.pluginsdk.widgets.WidgetInstanceMode;
import co.casterlabs.caffeinated.pluginsdk.widgets.settings.WidgetSettingsButton;
import co.casterlabs.caffeinated.pluginsdk.widgets.settings.WidgetSettingsLayout;
import co.casterlabs.caffeinated.pluginsdk.widgets.settings.WidgetSettingsSection;
import co.casterlabs.caffeinated.pluginsdk.widgets.settings.items.*;
import co.casterlabs.rakurai.json.element.JsonArray;

/** Shows the top 3 of {@link GiftTally}. */
public class GiftPodium extends Widget {
    static final WidgetDetails DETAILS = JzGifts.withTestButton(
        new WidgetDetails()
            .withNamespace("com.jz.gift_podium")
            .withIcon("trophy")
            .withCategory(WidgetDetailsCategory.INTERACTION)
            .withFriendlyName("Gift Podium")
            .withShowDemo(true, 3 / 4d)
    );

    private Runnable onChange;

    @Override
    public void onInit() {
        this.render();
        this.onChange = () -> this.broadcastToAll("podium", this.top());
        this.tally().addListener(this.onChange);
    }

    @Override
    protected void onDestroy() {
        this.tally().removeListener(this.onChange);
    }

    private GiftTally tally() {
        return JzGifts.tally();
    }

    private void render() {
        this.setSettingsLayout(
            new WidgetSettingsLayout()
                .addSection(
                    new WidgetSettingsSection("style", "Style")
                        .addItem(new WidgetSettingsTextBuilder().withId("title").withName("Title").withDefaultValue("Top Gifters").withPlaceholder("").build())
                        .addItem(new WidgetSettingsFontBuilder().withId("font").withName("Font").withDefaultValue("Poppins").build())
                        .addItem(new WidgetSettingsRangeBuilder().withId("font_size").withName("Size").withDefaultValue(13).withStep(1).withMin(8).withMax(64).build())
                        .addItem(new WidgetSettingsColorBuilder().withId("text_color").withName("Text Color").withDefaultValue("#ffffff").build())
                )
                .addSection(JzGifts.unitsSection())
                .addSection(JzGifts.platformSection(this, "Use from (coins, Bits and Kicks only)", "TIKTOK", "TWITCH", "KICK"))
                .addButton(
                    new WidgetSettingsButton("reset")
                        .withIcon("no-symbol")
                        .withIconTitle("Reset Podium")
                        .withText("Reset Podium")
                        .withOnClick(() -> this.tally().reset(this.platforms()))
                )
        );
    }

    private JsonArray top() {
        return this.tally().top(this.platforms(), 3);
    }

    private Set<String> platforms() {
        Set<String> selected = new HashSet<>();
        JsonArray platforms = this.settings().getArray("platform.platforms");
        if (platforms != null) platforms.forEach((p) -> selected.add(p.getAsString()));

        return selected;
    }

    @Override
    protected void onSettingsUpdate() {
        this.render();
        this.broadcastToAll("podium", this.top()); // The selected platforms may have changed.
    }

    @Override
    public void onNewInstance(WidgetInstance instance) {
        // The page asks once it is listening; anything sent now could be lost.
        instance.on("get-podium", () -> {
            try {
                instance.emit("podium", this.top());
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
    }

    @Override
    public String getWidgetBasePath(WidgetInstanceMode mode) {
        return "/podium.html";
    }

}
