package com.jz.gifts;

import co.casterlabs.caffeinated.pluginsdk.widgets.Widget;
import co.casterlabs.caffeinated.pluginsdk.widgets.WidgetDetails;
import co.casterlabs.caffeinated.pluginsdk.widgets.WidgetDetails.WidgetDetailsCategory;
import co.casterlabs.caffeinated.pluginsdk.widgets.WidgetInstanceMode;
import co.casterlabs.caffeinated.pluginsdk.widgets.settings.WidgetSettingsLayout;
import co.casterlabs.caffeinated.pluginsdk.widgets.settings.WidgetSettingsSection;
import co.casterlabs.caffeinated.pluginsdk.widgets.settings.items.*;

/** Only declares the settings; the page (superchat.html) receives the events and runs the queue. */
public class SuperChat extends Widget {
    static final WidgetDetails DETAILS = JzGifts.withTestButton(
        new WidgetDetails()
            .withNamespace("com.jz.super_chat")
            .withIcon("currency-dollar")
            .withCategory(WidgetDetailsCategory.ALERTS)
            .withFriendlyName("Super Chat")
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
                    new WidgetSettingsSection("style", "Style")
                        .addItem(new WidgetSettingsNumberBuilder().withId("duration").withName("Duration (Seconds)").withDefaultValue(10).withStep(1).withMin(1).withMax(600).build())
                        .addItem(new WidgetSettingsFontBuilder().withId("font").withName("Font").withDefaultValue("Poppins").build())
                        .addItem(new WidgetSettingsRangeBuilder().withId("font_size").withName("Font Size").withDefaultValue(28).withStep(1).withMin(10).withMax(64).build())
                        .addItem(new WidgetSettingsColorBuilder().withId("text_color").withName("Text Color").withDefaultValue("#ffffff").build())
                        .addItem(new WidgetSettingsDropdownBuilder().withId("vertical_align").withName("Vertical Position").withDefaultValue("Center").withOptionsList("Top", "Center", "Bottom").build())
                )
        );
    }

    @Override
    public String getWidgetBasePath(WidgetInstanceMode mode) {
        return "/superchat.html";
    }

}
