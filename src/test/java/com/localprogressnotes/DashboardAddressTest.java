package com.localprogressnotes;

import java.util.concurrent.atomic.AtomicReference;

public final class DashboardAddressTest {
    public static void main(String[] args) {
        String target = "https://example.com/?character=moto";
        java.util.List<String> copied = new java.util.ArrayList<>();
        if (!DashboardAddress.copyAfterSave(target, " " + target + " ", copied::add)
            || DashboardAddress.copyAfterSave(target, "https://example.com/?character=mkuu", copied::add)
            || DashboardAddress.copyAfterSave(target, "file:///old.html", copied::add)
            || DashboardAddress.copyAfterSave(target, "", copied::add)
            || !copied.equals(java.util.List.of(target))) {
            throw new AssertionError("Live copy must use only the same validated address after save");
        }

        AtomicReference<String> clipboard = new AtomicReference<>("offline");
        String link = "https://dashboard.example/?character=moto";
        if (!DashboardAddress.copyConfigured("  " + link + "  ", clipboard::set)
            || !link.equals(clipboard.get())) throw new AssertionError("live address lost its character selector");
        for (String valid : new String[]{"HTTPS://dashboard.example",
            "https://dash-board.example:8443/path%20name?a=%2F&character=moto#bank",
            "https://127.0.0.1:443/?tags[]=one"}) {
            if (!valid.equals(DashboardAddress.validated(valid))) throw new AssertionError("altered valid address");
        }
        if (DashboardAddress.copyConfigured(null, clipboard::set)
            || DashboardAddress.copyConfigured("  ", clipboard::set)
            || !link.equals(clipboard.get())) throw new AssertionError("blank setting must defer to offline");
        for (String bad : new String[]{"http://example.com", "file:///local.html",
                                       "https:/missing-host", "https://example.com@other.example",
                                       "https://user:pass@example.com", "https://example.com\\evil.example",
                                       "https://example.com:70000", "https://dash..example",
                                       "https://-dash.example", "https://example.com/%ZZ",
                                       "https://example.com/?character=mo to", "https://example.com/#x\nother",
                                       "not a link"}) {
            try {
                DashboardAddress.copyConfigured(bad, clipboard::set);
                throw new AssertionError("copied invalid address");
            } catch (IllegalArgumentException expected) {
                if (!link.equals(clipboard.get())) throw new AssertionError("invalid address changed the clipboard");
            }
        }
        System.out.println("Dashboard address tests passed");
    }
}

