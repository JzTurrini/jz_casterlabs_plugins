package com.jz.gifts;

import co.casterlabs.caffeinated.pluginsdk.widgets.Widget;
import co.casterlabs.caffeinated.pluginsdk.widgets.WidgetDetails;
import co.casterlabs.caffeinated.pluginsdk.widgets.WidgetDetails.WidgetDetailsCategory;
import co.casterlabs.caffeinated.pluginsdk.widgets.WidgetInstanceMode;
import co.casterlabs.caffeinated.pluginsdk.widgets.settings.WidgetSettingsLayout;
import co.casterlabs.caffeinated.pluginsdk.widgets.settings.WidgetSettingsSection;
import co.casterlabs.caffeinated.pluginsdk.widgets.settings.items.*;

/** Only declares the settings; the page (alert.html) receives the events and runs the queue. */
public class GiftAlert extends Widget {
    static final WidgetDetails DETAILS = JzGifts.withTestButton(
        new WidgetDetails()
            .withNamespace("com.jz.gift_alert")
            .withIcon("gift")
            .withCategory(WidgetDetailsCategory.ALERTS)
            .withFriendlyName("Gift Alert")
            .withShowDemo(true, 3 / 4d)
    );

    @Override
    public void onInit() {
        this.render();
    }

    /** The app empties the settings of a new widget after onInit, so the defaults are applied on every update. */
    @Override
    protected void onSettingsUpdate() {
        this.render();
    }

    private void render() {
        this.setSettingsLayout(
            new WidgetSettingsLayout()
                .addSection(
                    new WidgetSettingsSection("text", "Text")
                        .addItem(
                            new WidgetSettingsTextBuilder()
                                .withId("message")
                                .withName("Text ({name}, {gift}, {amount})")
                                .withDefaultValue("{name} sent {gift}!")
                                .withPlaceholder("")
                                .build()
                        )
                )
                .addSection(
                    new WidgetSettingsSection("style", "Style")
                        .addItem(new WidgetSettingsNumberBuilder().withId("duration").withName("Duration (Seconds)").withDefaultValue(5).withStep(1).withMin(1).withMax(60).build())
                        .addItem(new WidgetSettingsRangeBuilder().withId("image_size").withName("Gift Image Size").withDefaultValue(220).withStep(10).withMin(40).withMax(800).build())
                        .addItem(new WidgetSettingsFontBuilder().withId("font").withName("Font").withDefaultValue("Poppins").build())
                        .addItem(new WidgetSettingsRangeBuilder().withId("font_size").withName("Font Size").withDefaultValue(40).withStep(1).withMin(10).withMax(128).build())
                        .addItem(new WidgetSettingsColorBuilder().withId("text_color").withName("Text Color").withDefaultValue("#ffffff").build())
                )
                .addSection(
                    new WidgetSettingsSection("audio", "Alert Audio")
                        .addItem(new WidgetSettingsFileBuilder().withId("file").withName("Audio File").withAllowedTypes("audio").build())
                        .addItem(new WidgetSettingsRangeBuilder().withId("volume").withName("Volume").withDefaultValue(.5).withStep(.01).withMin(0).withMax(1).build())
                )
                .addSection(
                    new WidgetSettingsSection("filter", "Filter")
                        .addItem(new WidgetSettingsNumberBuilder().withId("minimum").withName("Minimum Value (coins, Bits, Kicks...)").withDefaultValue(0).withStep(1).withMin(0).withMax(1000000).build())
                )
                .addSection(JzGifts.unitsSection())
                .addSection(JzGifts.platformSection(this, "Use from", "TIKTOK", "TWITCH", "KICK"))
        );
    }

    @Override
    public String getWidgetBasePath(WidgetInstanceMode mode) {
        return "/alert.html";
    }

}
