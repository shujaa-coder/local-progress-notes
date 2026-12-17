package com.localprogressnotes;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;

@ConfigGroup(LocalProgressConfig.GROUP)
public interface LocalProgressConfig extends Config {
    String GROUP = "localprogressnotes";

    @ConfigItem(
        keyName = "liveDashboardAddress",
        name = "Live dashboard address",
        description = "Optional HTTPS address. Copy dashboard address saves fresh progress locally before copying this link. Leave blank to copy the last offline file. Nothing is uploaded by the plugin."
    )
    default String liveDashboardAddress() {
        return "";
    }
}

