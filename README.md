# Local Progress Notes 0.6.3

An offline RuneLite dashboard for quests, diaries, skills, bosses, combat
achievements, collection logs and goal planning. This is an independent
tracker, not an official ProgressScape client or an account sync service.

## Install and pull your progress

1. In normal RuneLite, open **Plugin Hub**, search for **Local Progress Notes**,
   and select **Install**.
2. Log into a game world on the character you want to track. Click the cyan
   **P** sidebar icon, then **Save dashboard**.
3. When RuneLite shows the saved path, copy it into the File Explorer address
   bar (Windows) or use Finder’s **Go → Go to Folder** to open the containing
   folder (Mac). Open the HTML file in your browser. Click **Unfinished quests**
   to see what remains.
4. Bookmark the saved page. **Save dashboard** overwrites the same HTML for
   that character and game mode. After saving again, refresh the bookmarked
   page. It is a snapshot, not a live feed.

**Export progress** saves a JSON snapshot only, useful for importing or
comparing. Files stay in `~/.runelite/plugin-data/local-progress-notes`. Share
only files you intend others to see: exports contain your in-game name and
character progress. No separate account, upload, or WikiSync is required.

## One-click Collection Log capture

1. In RuneLite, open the **Quests** tab, then **Character Summary → Collection Log**.
   Leave your own Collection Log window open. If it's already in Search, click Back first.
2. Click **cyan P → Capture full Collection Log**. Do not click the in-game WikiSync
   button. This plugin reads the client-side Collection Log Search results and
   saves the dashboard with **Collection Log** selected. Open the saved HTML
   using the path displayed in the sidebar. You may see the Search view
   in RuneLite; use Back to get back to the normal log.
3. Compare **Full-log capture** with your in-game obtained count. If the counts
   differ, the dashboard flags the discrepancy instead of assuming which entries
   are missing. Only entries actually seen as obtained are marked from capture.
   Click it again after new drops when you want to refresh the saved snapshot.

No WikiSync account, browser permission, or upload is needed for this capture.
The regular export buttons still work even if the Collection Log isn't open.

## What the snapshot includes

- **Quests:** Open **Quests** or click **Unfinished quests** on the dashboard.
  Unfinished is the default; started quests are listed first, then quests
  not yet started. Switch to **All quests** or **Complete** to see completed
  quests. Click a quest name for its Wiki entry or **Build path** for the
  local prerequisite checklist.

- **Bosses:** 92 roster entries, with expandable details, difficulty filters,
  selected unlock requirements, drop and pet rates, a fixed-roll pet odds
  calculator, and a rotation picker. KC can come from game counters, this
  session's messages, or RuneLite's current-character local kill-count cache.
  Hover or expand a count to see its source. Open your **Ring of Wealth →
  Boss Kill Log** with RuneLite's built-in **Chat Commands** enabled to
  populate more entries, then export again. No chat command needs to be sent.
  The listed gates are incomplete for some bosses and do not check items,
  Slayer tasks or safety. Pet math assumes constant independent rolls; use
  the Wiki for scaled, conditional or changing rates.
- **Collection Log:** Search the catalog by source, category, item and status.
  The overall in-game count appears when delivered by the client. Open your
  own in-game log pages, then export to record observed obtained slots for
  that session. Unseen slots stay **Unknown**. You can manually mark
  any slot or import a local export from the
  [Collection Log plugin](https://github.com/evansloan/collection-log)
  with its original `YYYYMMDDTHHMMSS-collectionlog-character.json` name.
  This only reads file(s) you select. Updated pages are recognized by source
  and item ID; no cloud upload is needed by Local Progress Notes.
- **Progression / My Path:** Browse quests, diaries, bosses, activities and
  unlocks. Sort by readiness using the listed gates, preview the route, then
  add ordered prerequisites to My Path. Use the linked guides for special
  steps, item requirements, partial completion, and boosts. The planner is
  a checklist, not an XP optimizer or a guide to resuming the exact quest step.
  **Boostable** means a temporary in-game stat boost. Download a **Path & Log
  backup** to keep edits; import it with the same character snapshot later.
- **Combat achievements:** Tier, status and search filters; suggest an
  unfinished task or add one to your path. **Compare** puts two exports
  side by side. A friend can export from their own PC and choose whether to
  share their JSON. No credential sharing.

The plugin does not fetch account data over the network, send credentials,
send gameplay inputs, or change other plugins. The one-click collection read uses the client-side Collection Log Search command and its local result script. RuneLite itself still
connects normally for login and play. Wiki links and optional official
Hiscores JSON links go online only when clicked. The Hiscores link sends the
character name to Jagex. Save the response as JSON and import it to fill
missing standard-world counts. Unranked counts stay unknown. Existing
Local Progress Notes v1 JSON snapshots still import.

## Scope and checks

The build covers the main workflows locally. It does not replicate
ProgressScape's public profiles, cloud sync, custom editorial route, or
automatically pull every collection slot at login. Catalog values can change
with game updates; the Wiki is the lookup for an individual drop or guide.

For development, use JDK 21 with the included Gradle wrapper. The code targets
Java 11; only RuneLite-provided dependencies are used in the Hub build.

```sh
./gradlew check jar
node checks/dashboard.cjs
./gradlew run
```

The run task launches a development client; only a developer testing the
plugin needs it. Use RuneLite’s official
[Jagex account test-client sign-in instructions](https://github.com/runelite/runelite/wiki/Using-Jagex-Accounts)
and test an export plus a full-log capture against the in-game count.

## Sources

- [WikiSync Collection Log instructions](https://oldschool.runescape.wiki/w/RuneScape:WikiSync#Collection_log)
  and [Hub-pinned WikiSync search workflow](https://github.com/weirdgloop/WikiSync/blob/1ff4ea0653395b552844d658d3668815d82e0a79/src/main/java/com/andmcadams/wikisync/SyncButtonManager.java).
  Local Progress Notes implements its own client-side capture and does not
  include WikiSync networking.
- [RuneLite Plugin Hub guidance](https://github.com/runelite/wiki/blob/master/Rejected-or-Rolled-Back-Features.md)
  documents the Collection Log Search action as the specific accepted menuAction use.

- [OSRS Wiki Bucket quest data](https://oldschool.runescape.wiki/w/RuneScape:Bucket):
  distilled quest skill thresholds and prerequisite relationships.
- [ProgressScape](https://progressscape.net/): reference for workflows and
  public game-data catalog (factual names, slots, rates and requirement data,
  not site layout, prose or online behavior).
- [RuneLite Hiscores catalog](https://github.com/runelite/runelite/blob/master/runelite-client/src/main/java/net/runelite/client/hiscore/HiscoreSkill.java),
  [RuneLite game counters](https://github.com/runelite/runelite/blob/master/runelite-api/src/main/java/net/runelite/api/gameval/VarPlayerID.java),
  and [Chat Commands](https://github.com/runelite/runelite/wiki/Chat-Commands).
  [Character Snapshot](https://github.com/runelite/plugin-hub/blob/master/plugins/character-snapshot)
  helped identify the public boss-counter mappings.
- The diary and combat-achievement mappings are adapted from Whippahh's
  BSD-licensed ProgressScape source (commit 4cb0f9a2). See
  LICENSE-ProgressScape. Its networking code is not included.

Original source: BSD 2-Clause (see LICENSE). Third-party BSD notices are
retained separately. OSRS Wiki source material and attribution are subject
to the [Wiki’s terms](https://oldschool.runescape.wiki/w/RuneScape:Copyrights);
the original source license does not relicense third-party material.
