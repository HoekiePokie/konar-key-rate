package com.konarkeys;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import javax.inject.Inject;
import net.runelite.client.ui.overlay.OverlayPanel;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.components.LineComponent;
import net.runelite.client.ui.overlay.components.TitleComponent;

public class KonarKeysOverlay extends OverlayPanel
{
    private static final Color GREEN = new Color(0x6AA84F);
    private static final Color PURPLE = new Color(0x8E7CC3);
    private static final Color BLUE = new Color(0x4A86E8);
    private static final Color YELLOW = new Color(0xF1C232);
    private static final Color RED = new Color(0xE06666);
    private static final Color GRAY = new Color(0xB7B7B7);

    private final KonarKeysPlugin plugin;
    private final KonarKeysConfig config;

    @Inject
    private KonarKeysOverlay(KonarKeysPlugin plugin, KonarKeysConfig config)
    {
        super(plugin);
        this.plugin = plugin;
        this.config = config;
        setPosition(OverlayPosition.TOP_LEFT);
        // Hold Alt to drag it around, and Alt plus drag an edge to resize it
        setResizable(true);
    }

    @Override
    public Dimension render(Graphics2D graphics)
    {
        if (!config.showOverlay() || plugin.getTaskName() == null)
        {
            return null;
        }

        TaskRates.Verdict verdict = plugin.getVerdict();
        TaskRates.Match match = plugin.getMatch();
        TaskRates.Entry en = plugin.getQuotedEntry();
        boolean elite = config.eliteDiary();

        panelComponent.getChildren().add(TitleComponent.builder()
                .text(shortText(verdict))
                .color(colorFor(verdict))
                .build());

        panelComponent.getChildren().add(LineComponent.builder()
                .left("Task")
                .right(plugin.getTaskAmount() > 0
                        ? plugin.getTaskAmount() + " " + plugin.getTaskName()
                        : plugin.getTaskName())
                .build());

        // Green when a cannon is used for this area on the sheet
        String loc = plugin.getTaskLocation();
        boolean hasLoc = loc != null && !loc.isEmpty();
        panelComponent.getChildren().add(LineComponent.builder()
                .left("Location")
                .right(hasLoc ? loc : "none given")
                .rightColor(plugin.isCannonable() ? GREEN : Color.WHITE)
                .build());

        // Expected keys for the amount left, with the elite rate if ticked.
        // If the sheet has no numbers for this area (a skip, block or locked
        // row), it says Skip instead.
        if (verdict != TaskRates.Verdict.UNKNOWN)
        {
            String value;
            if (en != null && en.hasRates())
            {
                value = String.format("%.1f", en.expectedKeys(plugin.getTaskAmount(), elite));
            }
            else if (verdict.isDo())
            {
                value = "no sheet data";
            }
            else
            {
                value = "Skip";
            }
            panelComponent.getChildren().add(LineComponent.builder()
                    .left(elite ? "Expected keys (elite)" : "Expected keys")
                    .right(value)
                    .build());
        }

        // A short warning when the location could not be pinned to a sheet row
        boolean warn = match != null && match.note.startsWith("Konar");
        if (config.advancedMetrics())
        {
            if (match != null && !match.note.isEmpty())
            {
                panelComponent.getChildren().add(LineComponent.builder()
                        .left("Note")
                        .right(match.note)
                        .rightColor(Color.LIGHT_GRAY)
                        .build());
            }
        }
        else if (warn)
        {
            panelComponent.getChildren().add(LineComponent.builder()
                    .left("Check")
                    .right("area not matched")
                    .rightColor(Color.LIGHT_GRAY)
                    .build());
        }

        if (config.advancedMetrics())
        {
            if (en != null)
            {
                panelComponent.getChildren().add(LineComponent.builder()
                        .left("Sheet area")
                        .right(en.area)
                        .build());
                panelComponent.getChildren().add(LineComponent.builder()
                        .left("Setup")
                        .right(en.setup == null ? "see sheet" : en.setup)
                        .build());

                if (en.hasRates())
                {
                    panelComponent.getChildren().add(LineComponent.builder()
                            .left("Sheet rate")
                            .right(String.format("%.1f keys/hr", plugin.getRate(en)))
                            .build());
                    panelComponent.getChildren().add(LineComponent.builder()
                            .left("Time to finish")
                            .right(String.format("about %.1f hrs", en.hoursFor(plugin.getTaskAmount())))
                            .build());
                }
            }

            if (plugin.getKills() > 0)
            {
                panelComponent.getChildren().add(LineComponent.builder()
                        .left("Your keys")
                        .right(plugin.getKeys() + " from " + plugin.getKills() + " kills")
                        .build());
                panelComponent.getChildren().add(LineComponent.builder()
                        .left("Your rate")
                        .right(String.format("%.1f keys/hr", plugin.getKeysPerHour()))
                        .build());
            }
        }

        return super.render(graphics);
    }

    private static String shortText(TaskRates.Verdict v)
    {
        switch (v)
        {
            case DO:
                return "DO THIS TASK";
            case DO_UNTIL_FILLED:
                return "DO UNTIL SLOTS FILLED";
            case DO_ALT_DANCERS:
                return "DO: 1 ALT + DANCERS";
            case SKIP:
                return "SKIP THIS TASK";
            case BLOCK:
                return "BLOCK THIS TASK";
            case LOCKED:
                return "LOCKED";
            default:
                return "NOT ON SHEET";
        }
    }

    private static Color colorFor(TaskRates.Verdict v)
    {
        switch (v)
        {
            case DO:
                return GREEN;
            case DO_UNTIL_FILLED:
                return PURPLE;
            case DO_ALT_DANCERS:
                return BLUE;
            case SKIP:
                return YELLOW;
            case BLOCK:
                return RED;
            case LOCKED:
                return GRAY;
            default:
                return Color.WHITE;
        }
    }
}