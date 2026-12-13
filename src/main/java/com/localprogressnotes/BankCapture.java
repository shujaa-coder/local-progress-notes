package com.localprogressnotes;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.time.Instant;
import java.util.function.IntFunction;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.Item;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.ItemID;
import net.runelite.client.config.RuneScapeProfileType;

/** Reads the visible, logged-in player's bank only on the client thread. */
final class BankCapture {
    private BankCapture() {}

    static JsonObject read(Client client, String character) {
        try {
            if (client.getGameState() != GameState.LOGGED_IN
                || RuneScapeProfileType.getCurrent(client) != RuneScapeProfileType.STANDARD) return null;
            var widget = client.getWidget(InterfaceID.Bankmain.ITEMS);
            if (widget == null || widget.isHidden()) return null;
            var bank = client.getItemContainer(InventoryID.BANK);
            if (bank == null) return null;
            return snapshot(character, bank.getItems(), id -> {
                var composition = client.getItemDefinition(id);
                if (composition == null || composition.getPlaceholderTemplateId() != -1) return null;
                return composition.getName();
            });
        } catch (RuntimeException unavailable) {
            return null; // A transient bank read must not block a progress export.
        }
    }

    static JsonObject snapshot(String character, Item[] bank, IntFunction<String> itemName) {
        JsonObject result = new JsonObject();
        result.addProperty("schema_version", 1);
        result.addProperty("character", character);
        result.addProperty("profile_mode", "STANDARD");
        result.addProperty("scanned_at_utc", Instant.now().toString());
        JsonArray items = new JsonArray();
        for (Item item : bank) {
            if (item == null || item.getId() <= 0 || item.getQuantity() <= 0 || item.getId() == ItemID.BANK_FILLER) continue;
            String name = itemName.apply(item.getId());
            if (name == null) continue;
            if (name.isBlank() || name.equalsIgnoreCase("null")) name = "Item " + item.getId();
            JsonObject stack = new JsonObject();
            stack.addProperty("id", item.getId());
            stack.addProperty("name", name);
            stack.addProperty("quantity", item.getQuantity());
            items.add(stack);
        }
        result.add("items", items);
        return result;
    }
}
