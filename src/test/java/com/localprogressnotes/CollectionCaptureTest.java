package com.localprogressnotes;

import java.util.Map;

public final class CollectionCaptureTest {
    private static void check(boolean ok) {
        if (!ok) throw new AssertionError("Collection capture regression");
    }

    public static void main(String[] args) {
        CollectionCapture c = new CollectionCapture(3);
        c.observe(0, new Object[]{0, 123, 99});
        c.observe(4100, new Object[]{4100, "bad", 10});
        c.observe(4100, new Object[]{4100, 4});
        c.observe(4100, null);
        c.observe(4100, new Object[]{4100, -1, 10});
        check(!c.hasResult());
        c.observe(4100, new Object[]{4100, 12922, 1});
        check(!c.advance());
        c.observe(4100, new Object[]{4100, 12922, 3});
        c.observe(4100, new Object[]{4100, 12922, 2});
        c.observe(4100, new Object[]{4100, 21907, 0});
        c.observe(4100, new Object[]{4100, 4201, 2});
        check(!c.advance() && c.advance());
        check(c.hasResult() && c.expected() == 3 && c.items().equals(Map.of(12922,3,21907,0,4201,2)));
        CollectionCapture empty = new CollectionCapture(0);
        check(empty.hasResult() && empty.items().isEmpty());
        CollectionCapture unknown = new CollectionCapture(-1);
        for (int i=0; i<5; i++) check(!unknown.advance());
        check(unknown.advance() && !unknown.hasResult());
        System.out.println("PASS: collection script arg validation, duplicate handling, quiet ticks, timeout and empty result");
    }
}
