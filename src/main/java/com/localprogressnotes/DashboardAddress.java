package com.localprogressnotes;

import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class DashboardAddress {
    private static final String HOST_LABEL = "[a-z0-9](?:[a-z0-9-]{0,61}[a-z0-9])?";
    private static final String URL_ESCAPE = "%[0-9a-f]{2}";
    private static final Pattern HTTPS_ADDRESS = Pattern.compile(
        "https://" + HOST_LABEL + "(?:\\." + HOST_LABEL + ")*+\\.?"
            + "(?::([0-9]{1,5}))?"
            + "(?:/(?:[a-z0-9._~!$&'()*+,;=:@/-]|" + URL_ESCAPE + ")*+)?"
            + "(?:\\?(?:[a-z0-9._~!$&'()*+,;=:@/?\\[\\]-]|" + URL_ESCAPE + ")*+)?"
            + "(?:#(?:[a-z0-9._~!$&'()*+,;=:@/?\\[\\]-]|" + URL_ESCAPE + ")*+)?",
        Pattern.CASE_INSENSITIVE);

    private DashboardAddress() { }

    // Returns false when the existing offline copy path should handle the click.
    static boolean copyConfigured(String setting, Consumer<String> clipboard) {
        String link = validated(setting);
        if (link.isEmpty()) return false;
        clipboard.accept(link);
        return true;
    }

    // Do not copy an address different from the one chosen when the snapshot started.
    static boolean copyAfterSave(String requested, String current, Consumer<String> clipboard) {
        if (requested == null || requested.isEmpty()) return false;
        final String latest;
        try {
            latest = validated(current);
        } catch (IllegalArgumentException invalidEdit) {
            return false;
        }
        return requested.equals(latest) && copyConfigured(latest, clipboard);
    }

    static String validated(String setting) {
        String value = setting == null ? "" : setting.strip();
        if (value.isEmpty()) return "";
        Matcher address = HTTPS_ADDRESS.matcher(value);
        if (!address.matches() || (address.group(1) != null && Integer.parseInt(address.group(1)) > 65535)) {
            throw new IllegalArgumentException("Enter an HTTPS dashboard address.");
        }
        return value;
    }
}

