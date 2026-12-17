# Local Progress Notes 0.8.10

**Copy a live dashboard link:** In RuneLite settings, open Local Progress Notes and set **Live dashboard address** to your existing HTTPS dashboard link once. **Copy dashboard address** then copies that exact link, including any character selector in the URL. Leave the setting empty to keep copying the offline dashboard file. This does not change how exports are saved or grant browser folder access.

**Bank tab:** In a standard world, open your in-game bank and click **Save dashboard** in the cyan P sidebar. Reopen or refresh the local dashboard and choose **Bank** to search item names and see quantities. The dashboard keeps your last manually captured bank for that character and shows the capture time. Bank data stays on disk and is not included in With a **Live dashboard address** configured, **Copy dashboard address** saves a
fresh progress JSON and HTML dashboard first, then copies the HTTPS address.
The plugin does not upload either file. If your dashboard supports sync, connect
the saved HTML in your browser once and keep that browser's file permission.
Without a configured live address, the button still copies the last offline
dashboard path.

**Export progress** JSON. The dashboard HTML itself contains the bank snapshot after capture, so share that file only if intended.

v0.8.5 adds an always-visible local dashboard address and one-click copying.

v0.8.4 shows completed tasks by default, with green checkmarks, separate requirement lines and a per-tier hide button.
v0.8.3 separates diary task completion from completed skill and quest requirements. The diary reader is shared across all regions. The Desert replay covers all four tiers.
An offline RuneLite dashboard for quests, diaries, skills, bosses, combat
achievements, collection logs and goal planning. This is an independent
tracker, not an official ProgressScape client or an account sync service.

## Install and pull your progress

1. In normal RuneLite, open **Plugin Hub**, search for **Local Progress Notes**,
   and select **Install**.
2. Log into a game world on the character you want to track. Click the cyan
   **P** sidebar icon, then **Save dashboard**.
3. Click **Copy dashboard address** at the top of the sidebar, then paste it
   into your browser's address bar. The latest saved address is available
   even after restarting RuneLite. Click **Unfinished quests** to see what remains.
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
   using **Copy dashboard address**. You may see the Search view
   in RuneLite; use Back to get back to the normal log.
3. Compare **Full-log capture** with your in-game obtained count. If the counts
   differ, the dashboard flags the discrepancy instead of assuming which entries
   are missing. Only entries actually seen as obtained are marked from capture.
   Click it again after new drops when you want to refresh the saved snapshot.

No WikiSync account, browser permission, or upload is needed for this capture.
The regular export buttons still work even if the Collection Log isn't open.

## Capture individual diary tasks

1. In a standard world, open **Achievement Diaries** in game, then open a
   region such as **Ardougne**. Wait for the cyan **P** panel’s diary indicator.
2. Visit the other regions you want to capture. The plugin reads each open
   journal without a separate click or export. It never opens or closes the
   game’s interfaces for you, and holds captures for this login.
3. Click **Save dashboard** or **Export progress** once at the end.
   Import the latest JSON on the website for your combined diary progress.
   **Capture open diary** is still available to retry a region and show exact
   verification counts if the region could not be read.

A tier is captured only when the full task list and game completion count agree.
If the count changes after capture, reopen and capture that region again.
Captured pages are held for the current login and never uploaded. A captured
tier shows native journal wording instead of guessing which Wiki row matches.

Reference for the open-journal widget format:
[Character Export](https://github.com/DZWNK/Character-Export).
See LICENSE-Character-Export for attribution to the journal-reading precedent.
The native journal path additionally handles the line-scoped strike styles and
pre-wrapped task layout documented by [ClockworkRS journal capture notes](https://clockworkrs.com/docs/content/interfaces/achievement-diaries/status).
Tests reconstruct the observed count mismatches; live capture still needs a check.
Bundled diary checklist facts are sourced from the
[OSRS Wiki Achievement Diary](https://oldschool.runescape.wiki/w/Achievement_Diary);
each tier links to its guide.

## Goal Builder and Bosses

- In the dashboard, click **Goal Builder**, then choose **Quest Cape**,
  **Infernal Cape**, or **Dizana’s Quiver**. See the real gates, any skills or
  quests in the way, and optional prep separately. Click **Copy Discord
  checklist** to share text, not your export file.
- The Inferno needs a one-time Fire Cape sacrifice. A captured Fire Cape only
  confirms a past reward, not that the cape is still in your bank or has been
  sacrificed. Mark the entrance step only if you verify it in game. Manual
  checks are character-specific; use **Path & Log backup** to transfer them.
- Open **Bosses** and expand a portrait card. **Collected** means the log
  records it or you marked it, **Confirmed missing** is an explicit missing
  status, and **Not checked** means the snapshot did not establish either.
  Variant encounters may share a Collection Log page. Listed rates are not a
  guarantee and may differ by version, difficulty, or reward roll.
- Portraits are bundled and displayed offline. No automatic requests are made to
  the Wiki or ProgressScape. Portrait source URLs are included in the template’s
  `boss-portraits` data; some entries reuse the same encounter art, and entries
  without art show initials. Game illustrations are not licensed under this
  project's source-code license.

Created using intellectual property belonging to Jagex Limited under the terms
of Jagex's Fan Content Policy. See the [Jagex policy](https://legal.jagex.com/docs/policies/fan-content-policy).
Portrait images are sourced from the [OSRS Wiki](https://oldschool.runescape.wiki/).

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

