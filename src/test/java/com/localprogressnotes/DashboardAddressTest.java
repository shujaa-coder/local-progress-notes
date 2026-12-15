package com.localprogressnotes;

import java.util.concurrent.atomic.AtomicReference;

public final class DashboardAddressTest {
    public static void main(String[] args) {
        AtomicReference<String> clipboard = new AtomicReference<>("offline");
        String link = "https://dashboard.example/?character=moto";
        if (!DashboardAddress.copyConfigured("  " + link + "  ", clipboard::set)
            || !link.equals(clipboard.get())) throw new AssertionError("live address lost its character selector");
        if (DashboardAddress.copyConfigured("  ", clipboard::set)
            || !link.equals(clipboard.get())) throw new AssertionError("blank setting must defer to offline");
        for (String bad : new String[]{"http://example.com", "file:///local.html",
                                       "https:/missing-host", "https://example.com@other.example", "not a link"}) {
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
