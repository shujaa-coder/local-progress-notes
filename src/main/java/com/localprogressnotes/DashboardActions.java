package com.localprogressnotes;

import java.io.IOException;
import java.nio.file.attribute.FileTime;
import java.util.Iterator;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import net.runelite.client.util.Filepath;

/** Resolve only an existing generated dashboard in this plugin's local folder. */
final class DashboardActions {
    private static final Pattern NAME = Pattern.compile("dashboard-[a-z0-9 ]{1,12}(?:--[a-z_]{1,30})?\\.html");

    private DashboardActions() { }

    static Filepath latest(Filepath folder) throws IOException {
        if (!folder.isDirectory()) return null;
        Filepath latest = null;
        FileTime modified = null;
        try (Stream<Filepath> entries = folder.walk(1)) {
            Iterator<Filepath> files = entries.iterator();
            while (files.hasNext()) {
                Filepath file = files.next();
                if (file.equals(folder) || !NAME.matcher(file.getFileName()).matches() || !file.isFile()) continue;
                FileTime time = file.getLastModifiedTime();
                if (latest == null || time.compareTo(modified) > 0
                    || time.equals(modified) && file.compareTo(latest) > 0) {
                    latest = file;
                    modified = time;
                }
            }
        }
        return latest;
    }
}
