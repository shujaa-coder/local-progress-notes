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
        description = "Optional HTTPS address copied by Copy dashboard address. Leave blank to copy the offline file. This setting does not upload anything."
    )
    default String liveDashboardAddress() {
        return "";
    }
}
