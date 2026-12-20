package com.konarkeys;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;

@ConfigGroup("konarkeys")
public interface KonarKeysConfig extends Config
{
    @ConfigItem(
            keyName = "eliteDiary",
            name = "Elite combat achievements",
            description = "Use the expected rate with the elite combat diary superiors boost",
            position = 1
    )
    default boolean eliteDiary()
    {
        return false;
    }

    @ConfigItem(
            keyName = "showOverlay",
            name = "Show overlay",
            description = "Show the key rate overlay on screen",
            position = 2
    )
    default boolean showOverlay()
    {
        return true;
    }

    @ConfigItem(
            keyName = "chatMessage",
            name = "Chat message on key",
            description = "Post a game message when a task is assigned or checked",
            position = 3
    )
    default boolean chatMessage()
    {
        return true;
    }

    @ConfigItem(
            keyName = "advancedMetrics",
            name = "Advanced metrics",
            description = "Show setup, sheet rate, hours, and your actual keys and kills for the task",
            position = 4
    )
    default boolean advancedMetrics()
    {
        return false;
    }
}