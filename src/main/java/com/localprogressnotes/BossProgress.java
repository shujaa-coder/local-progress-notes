package com.localprogressnotes;

import com.google.gson.JsonObject;
import net.runelite.api.Client;
import net.runelite.api.gameval.VarPlayerID;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.config.RuneScapeProfile;
import net.runelite.client.config.RuneScapeProfileType;

final class BossProgress {
    // Named counters are facts exposed by the RuneLite game API. Do not guess unmapped IDs.
    static void append(Client client, ConfigManager config, JsonObject snapshot) {
        JsonObject game = new JsonObject();
        JsonObject cache = new JsonObject();
        RuneScapeProfileType mode = RuneScapeProfileType.getCurrent(client);
        snapshot.addProperty("profile_mode", mode.name());
        if (mode == RuneScapeProfileType.STANDARD) {
            add(game, client, VarPlayerID.TOTAL_COMPLETED_GAUNTLET, "The Gauntlet");
            add(game, client, VarPlayerID.TOTAL_COMPLETED_GAUNTLET_HM, "The Corrupted Gauntlet");
            add(game, client, VarPlayerID.TOTAL_ABYSSALSIRE_KILLS, "abyssal sire");
            add(game, client, VarPlayerID.TOTAL_AMOXLIATL_KILLS, "amoxliatl");
            add(game, client, VarPlayerID.TOTAL_ARAXXOR_KILLS, "araxxor");
            add(game, client, VarPlayerID.TOTAL_ARMADYL_KILLS, "kree'arra");
            add(game, client, VarPlayerID.TOTAL_ARTIO_KILLS, "artio");
            add(game, client, VarPlayerID.TOTAL_BANDOS_KILLS, "general graardor");
            add(game, client, VarPlayerID.TOTAL_BRYOPHYTA_KILLS, "bryophyta");
            add(game, client, VarPlayerID.TOTAL_CALLISTO_KILLS, "callisto");
            add(game, client, VarPlayerID.TOTAL_CALVARION_KILLS, "calvar'ion");
            add(game, client, VarPlayerID.TOTAL_CERBERUS_KILLS, "cerberus");
            add(game, client, VarPlayerID.TOTAL_CHAOSELE_KILLS, "chaos elemental");
            add(game, client, VarPlayerID.TOTAL_CHAOSFANATIC_KILLS, "chaos fanatic");
            add(game, client, VarPlayerID.TOTAL_CORP_KILLS, "corporeal beast");
            add(game, client, VarPlayerID.TOTAL_COWBOSS_HARDMODE_KILLS, "Demonic Brutus");
            add(game, client, VarPlayerID.TOTAL_COWBOSS_KILLS, "brutus");
            add(game, client, VarPlayerID.TOTAL_CRAZYARCHAEOLOGIST_KILLS, "crazy archaeologist");
            add(game, client, VarPlayerID.TOTAL_DERANGEDARCHAEOLOGIST_KILLS, "deranged archaeologist");
            add(game, client, VarPlayerID.TOTAL_DUKE_SUCELLUS_AWAKENED_KILLS, "duke sucellus (awakened)");
            add(game, client, VarPlayerID.TOTAL_DUKE_SUCELLUS_KILLS, "duke sucellus");
            add(game, client, VarPlayerID.TOTAL_GARGBOSS_KILLS, "grotesque guardians");
            add(game, client, VarPlayerID.TOTAL_HESPORI_KILLS, "hespori");
            add(game, client, VarPlayerID.TOTAL_HILLGIANT_BOSS_KILLS, "obor");
            add(game, client, VarPlayerID.TOTAL_HUEY_KILLS, "The Hueycoatl");
            add(game, client, VarPlayerID.TOTAL_HYDRABOSS_KILLS, "alchemical hydra");
            add(game, client, VarPlayerID.TOTAL_JAD_KILLS, "tztok-jad");
            add(game, client, VarPlayerID.TOTAL_KALPHITE_KILLS, "kalphite queen");
            add(game, client, VarPlayerID.TOTAL_KBD_KILLS, "king black dragon");
            add(game, client, VarPlayerID.TOTAL_KRAKEN_BOSS_KILLS, "kraken");
            add(game, client, VarPlayerID.TOTAL_LEVIATHAN_AWAKENED_KILLS, "leviathan (awakened)");
            add(game, client, VarPlayerID.TOTAL_LEVIATHAN_KILLS, "The Leviathan");
            add(game, client, VarPlayerID.TOTAL_MIMIC_KILLS, "mimic");
            add(game, client, VarPlayerID.TOTAL_MOLE_KILLS, "giant mole");
            add(game, client, VarPlayerID.TOTAL_MUSPAH_KILLS, "phantom muspah");
            add(game, client, VarPlayerID.TOTAL_NEX_KILLS, "nex");
            add(game, client, VarPlayerID.TOTAL_NIGHTMARE_CHALLENGE_KILLS, "phosani's nightmare");
            add(game, client, VarPlayerID.TOTAL_NIGHTMARE_KILLS, "nightmare");
            add(game, client, VarPlayerID.TOTAL_PRIME_KILLS, "dagannoth prime");
            add(game, client, VarPlayerID.TOTAL_RAT_BOSS_KILLS, "scurrius");
            add(game, client, VarPlayerID.TOTAL_REX_KILLS, "dagannoth rex");
            add(game, client, VarPlayerID.TOTAL_ROYAL_TITAN_KILLS, "the royal titans");
            add(game, client, VarPlayerID.TOTAL_SARACHNIS_KILLS, "sarachnis");
            add(game, client, VarPlayerID.TOTAL_SARADOMIN_KILLS, "commander zilyana");
            add(game, client, VarPlayerID.TOTAL_SCORPIA_KILLS, "scorpia");
            add(game, client, VarPlayerID.TOTAL_SNAKEBOSS_KILLS, "zulrah");
            add(game, client, VarPlayerID.TOTAL_SOL_KILLS, "sol heredit");
            add(game, client, VarPlayerID.TOTAL_SPINDEL_KILLS, "spindel");
            add(game, client, VarPlayerID.TOTAL_SUPREME_KILLS, "dagannoth supreme");
            add(game, client, VarPlayerID.TOTAL_TEMPOROSS_KILLS, "tempoross");
            add(game, client, VarPlayerID.TOTAL_THERMY_KILLS, "thermonuclear smoke devil");
            add(game, client, VarPlayerID.TOTAL_VARDORVIS_AWAKENED_KILLS, "vardorvis (awakened)");
            add(game, client, VarPlayerID.TOTAL_VARDORVIS_KILLS, "vardorvis");
            add(game, client, VarPlayerID.TOTAL_VENENATIS_KILLS, "venenatis");
            add(game, client, VarPlayerID.TOTAL_VETION_KILLS, "vet'ion");
            add(game, client, VarPlayerID.TOTAL_VORKATH_KILLS, "vorkath");
            add(game, client, VarPlayerID.TOTAL_WHISPERER_AWAKENED_KILLS, "whisperer (awakened)");
            add(game, client, VarPlayerID.TOTAL_WHISPERER_KILLS, "The Whisperer");
            add(game, client, VarPlayerID.TOTAL_WINTERTODT_KILLS, "wintertodt");
            add(game, client, VarPlayerID.TOTAL_YAMA_KILLS, "yama");
            add(game, client, VarPlayerID.TOTAL_ZALCANO_KILLS, "zalcano");
            add(game, client, VarPlayerID.TOTAL_ZAMORAK_KILLS, "k'ril tsutsaroth");
            add(game, client, VarPlayerID.TOTAL_ZUK_KILLS, "tzkal-zuk");
        }
        String key = config.getRSProfileKey();
        long account = client.getAccountHash();
        if (key != null && account != -1L && mode == RuneScapeProfileType.STANDARD) {
            for (RuneScapeProfile profile : config.getRSProfiles()) {
                if (key.equals(profile.getKey()) && account == profile.getAccountHash() && mode == profile.getType()) {
                    for (String boss : config.getRSProfileConfigurationKeys("killcount", key, "")) {
                        if (boss.isBlank() || boss.length() > 100) continue;
                        // Read only the verified profile and only the kill-count group.
                        Integer kc = config.getConfiguration("killcount", key, boss, Integer.class);
                        if (kc != null && kc >= 0) cache.addProperty(boss, kc);
                    }
                    break;
                }
            }
        }
        snapshot.add("kill_counts_game", game);
        snapshot.add("kill_counts_local_cache", cache);
    }

    private static void add(JsonObject game, Client client, int id, String boss) {
        int value = client.getVarpValue(id);
        // A zero may also mean a counter was not sent to this client. A recorded
        // zero from the local kill-log cache is distinct from missing evidence.
        if (value > 0) game.addProperty(boss, value);
    }
}
