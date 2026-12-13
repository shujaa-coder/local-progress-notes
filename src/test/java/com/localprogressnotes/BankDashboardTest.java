package com.localprogressnotes;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumSet;
import java.util.function.Function;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.Item;
import net.runelite.api.ItemComposition;
import net.runelite.api.ItemContainer;
import net.runelite.api.WorldType;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.ItemID;
import net.runelite.api.widgets.Widget;
import net.runelite.client.util.Filepath;

public final class BankDashboardTest {
    private static void check(boolean ok, String why) {
        if (!ok) throw new AssertionError(why);
    }
    private static <T> T stub(Class<T> type, Function<String,Object> values) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type},
            (proxy, method, args) -> values.apply(method.getName())));
    }
    private static Client client(GameState state, EnumSet<WorldType> worlds, boolean hidden, Item[] items) {
        return Client.class.cast(Proxy.newProxyInstance(Client.class.getClassLoader(), new Class<?>[]{Client.class},
            (proxy, method, args) -> {
                switch (method.getName()) {
                    case "getGameState": return state;
                    case "getWorldType": return worlds;
                    case "getWidget": return stub(Widget.class, name -> hidden);
                    case "getItemContainer":
                        check(args[0].equals(InventoryID.BANK), "Only normal bank container requested");
                        return stub(ItemContainer.class, name -> items);
                    case "getItemDefinition":
                        int id = (Integer)args[0];
                        return stub(ItemComposition.class, name -> name.equals("getPlaceholderTemplateId")
                            ? id == 331 ? 14401 : -1 : id == 995 ? "Coins" : "Extra item");
                    default: throw new AssertionError("Unexpected client call " + method.getName());
                }
            }));
    }

    private static String read(Filepath file) throws Exception {
        try (var in = file.openInputStream()) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private static JsonObject progress(String name, String mode) {
        JsonObject p = new JsonObject();
        p.addProperty("schema_version", 1);
        p.addProperty("character", name);
        p.addProperty("profile_mode", mode);
        p.addProperty("exported_at_utc", "2026-12-13T01:00:00Z");
        p.addProperty("quest_points", 0);
        for (String field : new String[]{"quests","skills","diary_tiers_complete","kill_counts_seen_in_game_messages"}) p.add(field,new JsonObject());
        p.add("combat_achievements_complete",new JsonArray());
        return p;
    }

    public static void main(String[] args) throws Exception {
        var normal = EnumSet.noneOf(WorldType.class);
        Item[] items = {new Item(995,123456), new Item(100,1), new Item(331,1), new Item(ItemID.BANK_FILLER,1), new Item(6,0), null};
        check(BankCapture.read(client(GameState.LOGIN_SCREEN,normal,false,items),"Example Main") == null, "Logged out");
        check(BankCapture.read(client(GameState.LOGGED_IN,normal,true,items),"Example Main") == null, "Hidden bank");
        check(BankCapture.read(client(GameState.LOGGED_IN,EnumSet.of(WorldType.BETA_WORLD),false,items),"Example Main") == null, "Beta");
        JsonObject bank = BankCapture.read(client(GameState.LOGGED_IN,normal,false,items),"Example Main");
        check(bank != null && bank.getAsJsonArray("items").size() == 2, "Read owned stacks only");
        Path path = Files.createTempDirectory("lpn-bank-fixture-");
        Filepath dir = Filepath.Unchecked.getRooted(path);
        LocalExport export = new LocalExport(new Gson());
        try {
            JsonObject main = progress("Example Main","STANDARD");
            var dashboard = export.writeDashboard(dir,"Example Main",main);
            check(!read(dashboard).contains("Extra item"), "Missing capture still saves");
            export.writeBank(dir,"Example Main",bank);
            check(dashboard.equals(export.writeDashboard(dir,"Example Main",main)), "Existing bookmark path unchanged");
            String html = read(dashboard);
            check(html.contains("123456") && html.contains("Extra item"), "Correct bank in dashboard");
            check(!main.has("local_bank") && !read(export.write(dir,"Example Main",main)).contains("Extra item"), "Normal export stays bank-free");
            check(LocalExport.savedDashboard(dir,"Example Alt","STANDARD")==null, "No other character fallback");
            check(!read(export.writeDashboard(dir,"Example Alt",progress("Example Alt","STANDARD"))).contains("Extra item"), "Character isolation");
            check(!read(export.writeDashboard(dir,"Example Main",progress("Example Main","BETA"))).contains("Extra item"), "Mode isolation");
            Path fixture=Path.of(System.getProperty("bankDashboardFixture","build/test-fixtures/bank-dashboard.html"));
            Files.createDirectories(fixture.getParent());
            Files.writeString(fixture,html);
            Files.writeString(path.resolve("dashboard-bank-example alt.json"),bank.toString());
            check(!read(export.writeDashboard(dir,"Example Alt",progress("Example Alt","STANDARD"))).contains("Extra item"), "Reject misplaced capture");
        } finally {
            try (var files = Files.list(path)) { for(Path f:(Iterable<Path>)files::iterator) Files.delete(f); }
            Files.delete(path);
        }
        System.out.println("PASS: native bank visibility gates, snapshot, offline dashboard, stable bookmark, and character/mode isolation.");
    }
}
