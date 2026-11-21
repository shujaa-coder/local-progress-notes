package com.localprogressnotes;

import com.google.gson.JsonArray;
import java.util.List;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Collectors;
import java.util.function.IntUnaryOperator;
import java.util.ArrayList;
import net.runelite.api.gameval.VarbitID;

public final class DiaryJournalTest {
    public static void main(String[] args) throws Exception {
        String title = "Achievement Diary - Ardougne";
        List<String> widgets = List.of(
            "<col=800000>ARDOUGNE AREA TASKS</col>",
            "<col=800000>Hard Tasks</col>",
            "<str>Recharge jewellery at the Legends Guild.</str>",
            "<str>Enter the Magic Guild.</str>",
            "<str>Steal from an Ardougne Castle chest. (72 Thieving)</str>",
            "<str>Have a zookeeper put you in Ardougne Zoo’s monkey<br>cage. (Started Monkey Madness I)</str>",
            "<str>Teleport to the Watchtower. (58 Magic)</str><br><str>Catch a Red Salamander. (59 Hunter)</str>",
            "<str>Check a palm tree near Tree Gnome Village. (68 Farming)</str>",
            "Pick poison ivy berries from the patch south of<br>Ardougne. (70 Farming)",
            "<str>Smith a mithril platebody near Ardougne. (68 Smithing)</str>",
            "<str>Enter your POH from Yanille. (50 Construction)</str>",
            "Smith a dragon square shield in West Ardougne.",
            "Craft death runes from essence.",
            "If I ever lose my cloak, I can return to<br>the diary master."
        );
        DiaryJournal.Page page = DiaryJournal.parse(title, widgets, v -> v==VarbitID.ARDOUGNE_HARD_COUNT?9:0);
        check(page != null && page.area.name.equals("Ardougne"),"Ardougne page accepted");
        JsonArray rows = page.current(v -> 9).getAsJsonArray("hard");
        check(rows.size()==12,"twelve tasks");
        check(rows.get(3).getAsJsonObject().get("text").getAsString().contains("monkey cage"),"wrapped row joins");
        check(rows.get(3).getAsJsonObject().get("complete").getAsBoolean(),"strikethrough recognized");
        check(!rows.get(7).getAsJsonObject().get("complete").getAsBoolean(),"plain berry row not complete");
        check(page.current(v -> 10).size()==0,"later changed count invalidates stale tier");
        check(DiaryJournal.parse("Desert Treasure II",widgets,v -> 9)==null,"quest journal rejected");
        check(DiaryJournal.parse("Achievement Diary - Desert",widgets,v -> 9)==null,"mismatched regions rejected");
        check(DiaryJournal.parse(title,widgets.subList(0,widgets.size()-3),v -> 9)==null,"truncated tier rejected");
        check(DiaryJournal.parse(title,widgets,v -> 8)==null,"wrong completed count rejected");
        List<String> bad=new ArrayList<>(widgets);bad.set(12,bad.get(11));
        check(DiaryJournal.parse(title,bad,v -> 9)==null,"duplicate text rejected");
        List<String> bare = new ArrayList<>();
        bare.add("LUMBRIDGE AND DRAYNOR DIARY TASKS");
        bare.add("Easy Diary Tasks (6/12)");
        for (int n=0;n<12;n++) {
            String task="Visit location "+(n+1);
            bare.add(n<6?"<str>"+task+"</str>":task);
        }
        DiaryJournal.Frame lum = new DiaryJournal.Frame("Achievement Diary – Lumbridge and Draynor",List.of(bare));
        DiaryJournal.Result lumRead = DiaryJournal.analyze(lum,v -> 6);
        check(lumRead.page!=null && lumRead.page.current(v -> 6).getAsJsonArray("easy").size()==12,
            "unpunctuated rows, expanded tier headers and ampersand aliases");
        List<String> badEasy=new ArrayList<>(widgets);
        badEasy.add(1,"Easy Tasks");badEasy.add(2,"(an orphan fragment)");
        DiaryJournal.Result recovery=DiaryJournal.analyze(new DiaryJournal.Frame(title,List.of(badEasy)),v -> 9);
        check(recovery.page!=null&&recovery.page.tiers.containsKey(2),"unreadable tier does not discard good tier");
        check(recovery.diagnostic.contains("easy unclear"),"diagnostic isolates invalid tier");
        DiaryJournal.Frame ard=new DiaryJournal.Frame(title,List.of(widgets));
        DiaryJournal.ReadWindow window=new DiaryJournal.ReadWindow();
        check(window.shouldRead(ard,"ownerA"),"first journal seen without click");
        window.analyzed(DiaryJournal.analyze(ard,v -> 9));
        for(int iRetry=0;iRetry<3;iRetry++)check(!window.shouldRead(ard,"ownerA"),"no repeated parse during settle");
        check(window.shouldRead(ard,"ownerA"),"partial journal gets exactly one settled retry");
        window.analyzed(DiaryJournal.analyze(ard,v -> 9));
        check(!window.shouldRead(ard,"ownerA"),"same partial journal goes idle");
        check(window.shouldRead(lum,"ownerA"),"another region captured without save");
        check(window.shouldRead(lum,"ownerB"),"reads isolated by owner");
        check(!window.shouldRead(null,"ownerB"),"closed page is not captured");
        check(window.shouldRead(ard,"ownerB"),"reopening refreshes capture");
        // Synthetic replays of the observed mismatch classes, not captured raw widget text.
        // Ardougne: wrapping onto a capitalized name adds a phantom checked row in split mode.
        // The adjacent unpunctuated task still has a distinct action verb.
        List<String> nativeArd = List.of("<col=ffff00>Ardougne Area Tasks", "<col=ffff00>Hard",
            "<str>Recharge jewellery at the Legends Guild.",
            "<str>Enter the Magic Guild.",
            "<str>Steal from an Ardougne Castle chest. (72 Thieving)",
            "<str>Have a zookeeper put you in Ardougne Zoo’s monkey<br><str>cage. (Started Monkey Madness I)",
            "<str>Teleport to the Watchtower. (58 Magic)<br><str>Catch a Red Salamander. (59 Hunter)",
            "<str>Check the health of a fully grown palm tree near<br><str>Tree Gnome Village. (68 Farming)",
            "<col=000000>Pick poison ivy berries from the patch south of<br><col=000000>ardougne. (70 Farming)",
            "<str>Smith a mithril platebody near Ardougne. (68 Smithing)",
            "<str>Enter your POH from Yanille",
            "<str>Smith a dragon square shield in West Ardougne.",
            "<col=000000>Craft death runes from essence.");
        DiaryJournal.Page ardNative = DiaryJournal.parse(title, nativeArd, v -> 10);
        check(ardNative != null, "Ardougne Hard with ten completed tasks verifies");
        JsonArray ardNativeRows = ardNative.current(v -> 10).getAsJsonArray("hard");
        check(ardNativeRows.size() == 12, "native wrap keeps the Hard checklist at 12 tasks");
        check(ardNativeRows.get(6).getAsJsonObject().get("text").getAsString().contains("near Tree Gnome Village"), "uppercase completed continuation stays with its task");
        check(!ardNativeRows.get(7).getAsJsonObject().get("complete").getAsBoolean(), "uppercase incomplete continuation does not manufacture a checkmark");
        check(ardNativeRows.get(11).getAsJsonObject().get("text").getAsString().startsWith("Craft"), "separate neighboring task is not merged");

        List<String> desert = List.of("<col=ffff00>Desert Area Tasks", "<col=ffff00>Hard",
            "<str>Knock out and pickpocket a Menaphite Thug.<br><col=000000>Mine some Granite.<br><col=000000>Refill your waterskins in the Desert using Lunar magic.",
            "<str>Kill the Kalphite Queen.<br><col=000000>Complete a lap of the Pollnivneach agility course.",
            "<str>Slay a Dust Devil in the desert cave with a Slayer<br><str>helmet equipped.",
            "<col=000000>Activate Ancient Magicks at the altar in the<br><col=000000>Jaldraocht Pyramid.",
            "<str>Defeat a Locust Rider with Keris.<br><col=000000>Burn some yew logs on the Nardah Mayor's balcony.<br><col=000000>Create a Mithril Platebody in Nardah.");
        DiaryJournal.Page desertPage = DiaryJournal.parse("Achievement Diary - Desert", desert, v -> 4);
        check(desertPage != null, "native line scope keeps four Desert Hard completions, not seven");
        JsonArray desertRows = desertPage.current(v -> 4).getAsJsonArray("hard");
        check(desertRows.size() == 10 && !desertRows.get(1).getAsJsonObject().get("complete").getAsBoolean(), "unclosed strike must not leak to next task");
        check(DiaryJournal.parse("Achievement Diary - Desert", desert, v -> 3) == null, "wrong count still rejected");
        desertJournalReplay();
        System.out.println("PASS: diary title, wraps, strike states, region ownership, counts, partial/stale/duplicate rejection, alternate formatting, native wrap and strike regressions, and passive capture gates.");
    }
    private static void desertJournalReplay() throws Exception {
        // Real formatting, with task completion states changed for the public fixture.
        List<String> capture;
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
            DiaryJournalTest.class.getResourceAsStream("/desert-journal.txt"), StandardCharsets.UTF_8))) {
            capture = reader.lines().collect(Collectors.toList());
        }
        IntUnaryOperator count = v -> v == VarbitID.DESERT_EASY_COUNT || v == VarbitID.DESERT_MED_COUNT
            || v == VarbitID.DESERT_HARD_COUNT ? 4 : 0;
        List<String> widgets = capture.subList(1, capture.size());
        com.google.gson.JsonObject exportedTiers = null;
        for (List<String> input : List.of(widgets, List.of(String.join("<br>", widgets)))) {
            DiaryJournal.Result replay = DiaryJournal.analyze(new DiaryJournal.Frame(capture.get(0), List.of(input)), count);
            check(replay.page != null && replay.page.tiers.size() == 4, "Desert replay: " + replay.diagnostic);
            com.google.gson.JsonObject export = replay.page.current(count);
            exportedTiers = export;
            String[] tiers = {"easy", "medium", "hard", "elite"};
            String[] states = {"10011000001", "100110000100", "0101101000", "000000"};
            for (int t = 0; t < tiers.length; t++) {
                JsonArray rows = export.getAsJsonArray(tiers[t]);
                check(rows.size() == states[t].length(), "Desert replay row count " + tiers[t]);
                for (int row = 0; row < rows.size(); row++) {
                    check(rows.get(row).getAsJsonObject().get("complete").getAsBoolean() == (states[t].charAt(row) == '1'),
                        "Desert replay checkmark " + tiers[t] + " row " + (row + 1));
                }
            }
            check(export.getAsJsonArray("easy").get(8).getAsJsonObject().get("text").getAsString()
                .contains("Pyramid Plunder."), "Desert replay uppercase wrap");
            check(export.getAsJsonArray("hard").get(2).getAsJsonObject().get("text").getAsString()
                .contains("(68 Magic, Dream Mentor)"), "Desert replay separate requirement row retained");
            check(export.getAsJsonArray("elite").get(4).getAsJsonObject().get("text").getAsString()
                .contains("Pyramid Plunder."), "Desert replay Elite uppercase wrap");
        }
        if (System.getProperty("diaryReplayOutput") != null) {
            Path output = Path.of(System.getProperty("diaryReplayOutput"));
            Files.createDirectories(output.getParent());
            Files.writeString(output, exportedTiers.toString());
        }
        System.out.println("PASS: representative Desert diary; exact ordered checkmarks for all 39 tasks and four exported tiers.");
    }
    private static void check(boolean passed,String label){if(!passed)throw new AssertionError(label);}
}
