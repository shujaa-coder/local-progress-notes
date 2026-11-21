package com.localprogressnotes;

import java.util.Map;
import java.util.TreeMap;

/** Collect the unique positive item IDs from one explicit, local search. */
final class CollectionCapture {
    // Script arguments exposed by the live game-client collection search.
    static final int ITEM_RESULT = 4100;
    static final int SEARCH_SETUP = 2240;
    private static final int WAIT_TICKS = 6;
    private static final int QUIET_TICKS = 2;
    private final Map<Integer, Integer> items = new TreeMap<>();
    private final int expected;
    private int ticks;
    private int lastFound = -1;

    CollectionCapture(int expected) {
        this.expected = expected;
    }

    void observe(int script, Object[] args) {
        if (script != ITEM_RESULT || args == null || args.length < 3
            || !(args[1] instanceof Integer) || !(args[2] instanceof Integer)) return;
        int id = (int)args[1];
        int quantity = (int)args[2];
        if (id <= 0 || items.size() >= 5000) return;
        items.merge(id, Math.max(0, quantity), Math::max);
        lastFound = ticks;
    }

    boolean advance() {
        ++ticks;
        return ticks >= WAIT_TICKS || (lastFound >= 0 && ticks - lastFound >= QUIET_TICKS);
    }

    boolean hasResult() {
        return !items.isEmpty() || expected == 0;
    }

    Map<Integer, Integer> items() {
        return Map.copyOf(items);
    }

    int expected() {
        return expected;
    }
}
