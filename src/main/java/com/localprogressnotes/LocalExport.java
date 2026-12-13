package com.localprogressnotes;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import net.runelite.client.util.Filepath;

final class LocalExport {
    private final Gson json;

    LocalExport(Gson gson) {
        json = gson.newBuilder().serializeNulls().setPrettyPrinting().create();
    }

    private static String characterKey(String character) {
        String name = character.replace('\u00a0', ' ').strip();
        if (!name.matches("[A-Za-z0-9 _-]{1,12}")) {
            throw new IllegalArgumentException("Unexpected character name");
        }
        return name.toLowerCase(Locale.ROOT).replace('_', ' ').replace('-', ' ');
    }

    private static String snapshotKey(String character, JsonObject data) {
        String key = characterKey(character);
        if (!data.has("profile_mode")) return key;
        String mode = data.get("profile_mode").getAsString();
        if (!mode.matches("[A-Z_]{1,30}")) throw new IllegalArgumentException("Unexpected game mode");
        return mode.equals("STANDARD") ? key : key + "--" + mode.toLowerCase(Locale.ROOT);
    }

    Filepath write(Filepath root, String character, JsonObject data) throws IOException {
        return atomicWrite(root, "progress-" + snapshotKey(character, data) + ".json", json.toJson(data) + "\n");
    }

    static Filepath savedDashboard(Filepath root, String name, String mode) throws IOException {
        JsonObject scope = new JsonObject();
        scope.addProperty("profile_mode", mode);
        Filepath file = root.joinSegment("dashboard-" + snapshotKey(name, scope) + ".html");
        return file.isFile() ? file : null;
    }

    Filepath writeBank(Filepath root, String character, JsonObject bank) throws IOException {
        String key = characterKey(character);
        if (!matchesBank(bank, key)) throw new IllegalArgumentException("Unexpected bank snapshot");
        return atomicWrite(root, "dashboard-bank-" + key + ".json", json.toJson(bank) + "\n");
    }

    private static boolean matchesBank(JsonObject bank, String key) {
        return bank != null && bank.get("schema_version").getAsInt() == 1
            && "STANDARD".equals(bank.get("profile_mode").getAsString())
            && key.equals(characterKey(bank.get("character").getAsString()))
            && bank.get("items").isJsonArray();
    }

    private JsonObject readBank(Filepath root, String key) {
        try (InputStream in = root.joinSegment("dashboard-bank-" + key + ".json").openInputStream()) {
            byte[] raw = in.readNBytes(1_048_577);
            if (raw.length > 1_048_576) return null;
            JsonObject bank = json.fromJson(new String(raw, StandardCharsets.UTF_8), JsonObject.class);
            return matchesBank(bank, key) ? bank : null;
        } catch (IOException | RuntimeException missingOrInvalid) {
            return null; // Missing bank data must not prevent saving progress.
        }
    }

    Filepath writeDashboard(Filepath root, String character, JsonObject data) throws IOException {
        String key = snapshotKey(character, data);
        String template;
        try (InputStream resource = LocalExport.class.getResourceAsStream("/local-progress-dashboard.html")) {
            if (resource == null) throw new IOException("Dashboard template missing");
            template = new String(resource.readAllBytes(), StandardCharsets.UTF_8);
        }
        String prefix = "<script type=\"application/json\" id=\"embedded-data\">";
        String suffix = "</script>";
        String marker = prefix + "null" + suffix;
        int pos = template.indexOf(marker);
        if (pos < 0 || pos != template.lastIndexOf(marker)) throw new IOException("Invalid dashboard template");
        // Gson escapes HTML-sensitive characters by default. Also guarantee no literal '<'
        // in the payload so an imported string cannot close the inert script element.
        JsonObject embedded = data.deepCopy();
        embedded.remove("local_bank");
        JsonObject bank = key.equals(characterKey(character)) ? readBank(root, key) : null;
        if (bank != null) embedded.add("local_bank", bank);
        String payload = json.toJson(embedded).replace("<", "\\u003c");
        String html = template.substring(0, pos) + prefix + payload + suffix + template.substring(pos + marker.length());
        return atomicWrite(root, "dashboard-" + key + ".html", html);
    }

    private static Filepath atomicWrite(Filepath root, String filename, String body) throws IOException {
        root.createDirectories();
        Filepath target = root.joinSegment(filename);
        Filepath tmp = root.createTempFile(".progress-", ".tmp");
        try {
            tmp.write(body.getBytes(StandardCharsets.UTF_8));
            try {
                tmp.moveTo(target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException ignored) {
                tmp.moveTo(target, StandardCopyOption.REPLACE_EXISTING);
            }
            return target;
        } finally {
            tmp.deleteIfExists();
        }
    }
}
