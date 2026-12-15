package com.localprogressnotes;

import java.net.URI;
import java.util.function.Consumer;

final class DashboardAddress {
    private DashboardAddress() { }

    // Returns false when the existing offline copy path should handle the click.
    static boolean copyConfigured(String setting, Consumer<String> clipboard) {
        String link = validated(setting);
        if (link.isEmpty()) return false;
        clipboard.accept(link);
        return true;
    }

    static String validated(String setting) {
        String value = setting == null ? "" : setting.strip();
        if (value.isEmpty()) return "";
        URI url = URI.create(value);
        if (!"https".equalsIgnoreCase(url.getScheme()) || url.getHost() == null || url.getUserInfo() != null) {
            throw new IllegalArgumentException("Enter an HTTPS dashboard address.");
        }
        return url.toASCIIString();
    }
}
