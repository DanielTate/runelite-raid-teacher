# Raid Teacher

A RuneLite plugin for teaching raids. Every raid is listed with every boss and room monster,
and every attack is a button: click it and the boss appears near you and does that attack, on
your screen only, with a caption saying what it is and what to do about it. Made for showing
other people on stream or in a video what attacks look like and what they do.

Started 2026-12-06 as "CoX Prep" (gear and supply prep for Chambers of Xeric). Turned into a
teaching tool on 2026-12-19 (Dan): no gear setups and no prep at all any more.

Run it: `~/Sync/Runelite/run-dev.sh raid-teacher-plugin` (start RuneLite from the Jagex
Launcher first). No git repo yet.

## Decisions (numbered so we can talk about them)

1. **Name: Raid Teacher** (Dan, 2026-12-19; folder `raid-teacher-plugin`, package
   `nz.tate.raidteacher`).
2. **Teaching only.** No gear setups, supplies, checklists or scouting. Gear setups live in
   the Bank Improvements plugin.
3. **Every raid, every boss, every attack.** Chambers of Xeric, Theatre of Blood and Tombs of
   Amascut. Each raid lists its bosses and room monsters, and each of those lists its
   attacks as buttons.
4. **Preview = the real thing, drawn locally.** The boss's own model appears a few tiles away,
   plays the attack's animation, and fires the attack's own projectile and effects at you,
   in the game's colours. Everything is on this client only; nobody else sees it.
5. **Caption on screen** while an attack plays: the attack's name, what it does, and how to
   deal with it (for example "Magic orb: pray Magic"). This is what makes it a teaching tool
   on stream.
6. **Never inside a raid.** Previews are turned off inside CoX, ToB and ToA, so the plugin
   never helps during a real fight (RuneLite isn't taking new high-end PvM boss plugins).
7. **Vision impaired mode: dev builds only** (Dan, 2026-12-19). The prayer-coloured outlines
   around Olm's real attacks stay in the code for development but aren't in a release "just
   yet". It only shows when RuneLite runs in developer mode.
8. **Data is bundled.** Animation, projectile and NPC IDs come from RuneLite's game value
   names; captions are written from the OSRS wiki. No lookups while playing.

12. **Simulation mode: option 3** (Dan, 2026-12-19). The boss's room around you, its ground
    marks, and the rest of the world greyed out, built in steps: (a) ground marks, (b) room
    props (walls, Olm's head and hands), (c) greying the world and hiding other players and
    NPCs.
13. **Spawn / despawn** (Dan, 2026-12-19). Each boss has a Spawn button (first in its grid,
    orange edge while spawned). The boss stays standing on its idle; attacks play from it.
14. **The Fractured Archive (raid 4) added** (Dan, 2026-12-19) as a fourth tab, with all 8
    bosses (Ocellus in 4 phases).

15. **Description and tags** (Dan, 2026-12-19): "Learn and teach raid boss attacks: preview
    any attack from CoX, ToB, ToA or TFA near you, with a caption, so you know what to
    expect or can show others on stream". Tags add `tfa` and `learning`.
16. **ID checker before release** (Dan, 2026-12-19; answers question 10). Dev mode only.
    Then check every raid in game, then release prep (README, icon, CHANGELOG, GitHub repo,
    .gitignore), then publish as 1.0.

17. **Crowd-sourced fixes** (Dan, 2026-12-19). The sidebar links to the GitHub issues page
    ("Something look wrong? Tell us on GitHub"), so players report wrong animations there;
    the ID checker stays a dev tool for fixing them. Repo name assumed:
    DanielTate/runelite-raid-teacher (not created yet).

## Build order

1. Rename CoX Prep to Raid Teacher and drop the prep code. *Done 2026-12-19.*
2. A general preview engine (`Preview.java`): any NPC model, animation, projectile and
   impact, with the caption overlay (`CaptionOverlay.java`). Olm keeps his hand-made routines
   (`OlmDemo.java`), and Preview waits for each to finish. *Done 2026-12-19.*
3. Chambers of Xeric (`CoxCatalogue.java`): Tekton, Vasa, Vanguards, Vespula, Muttadiles,
   Guardians, Lizardman shamans, Ice demon, Skeletal mystics, Deathly rangers and mages, Olm.
   *Done 2026-12-19.*
4. Theatre of Blood (`TobCatalogue.java`): Maiden, Bloat, Nylocas waves, Nylocas Vasilias,
   Sotetseg, Xarpus, Verzik phases 1-3. *Done 2026-12-19.*
5. Tombs of Amascut (`ToaCatalogue.java`): Kephri and her scarabs, Akkha and his shadow, Zebak,
   the Apmeken baboons, Ba-Ba, Wardens phases 1-3 (with the phase 3 phantoms).
   *Done 2026-12-19.*
6. Sidebar: raid tabs, a card per boss with "Play all", attack buttons with the caption as a
   tooltip, Stop. *Done 2026-12-19.*
7. Check every attack in game (not done yet).
8. Spawn / despawn. *Done 2026-12-19.*
9. The Fractured Archive (`TfaCatalogue.java`): Archive Guardian, Ezekiel, Bork and Smorks,
   Moia, Dreadnoth, the Dagon'hai, Xarth, Ocellus phases 1-4. About 95 of ~105 IDs confirmed
   from packet-capture write-ups (MRobertEvers/oldschool-clientc) and luuj/fracturedarchive.
   *Done 2026-12-19.*
10. Simulation step (a), ground marks: every boss's room (`Rooms.java`, made from the game's
    walkable tiles, plugin source and wiki maps), drawn by `RoomOverlay.java`: dashed room
    edge, fixed spots, attack tiles. "Show the room" switch in the panel. *Done 2026-12-19,
    not checked in game.* Low-confidence rooms: Muttadiles, Verzik phase 3, Kephri's scarabs,
    Akkha's shadow, Ocellus phase 4.
11. Simulation step (b), room props. Not started.
13. ID checker (`IdChecker.java`, dev mode only): click an attack, step its idle, animation,
    projectile and impact through the game's named IDs (filter by name), Play, Copy as
    catalogue code, Reset. *Done 2026-12-19.*
14. Reporting (`Report.java`, `.github/ISSUE_TEMPLATE/wrong-attack.yml`): "Looks wrong?
    Report it or copy details" under the panel title. Report opens GitHub's issue form filled
    in with the raid, boss, attack and details (every ID with its game name, settings,
    RuneLite version, GPU / 117 HD); the form explains what makes a good report (video or
    screenshot, what the real attack looks like). *Done 2026-12-19.*
15. Release prep: version 1.0, README (with the reporting guide and data credits),
    CHANGELOG, icon and sidebar icon (`tools/make_icon.py`), .gitignore, TFA added to the
    never-inside-a-raid check (TFA NPCs in an instance). *Done 2026-12-19;* code review
    reviewed and fixed. Released 2026-12-19: github.com/DanielTate/runelite-raid-teacher
    (commit 7e4c166), plugin-hub PR runelite/plugin-hub#22686.
12. Simulation step (c), grey the world: a dark wash over the game view except the room's
    floor and the boss, and other players and NPCs hidden ("Grey out the world" switch). A
    plugin can't recolour the 3D scene, so it's dimmed rather than truly grey. *First version
    2026-12-19, not checked in game.* Spawn button now fills orange and reads Despawn.

## How the data was made and checked (2026-12-19)

- Research agents wrote each raid's data from the OSRS wiki and the game's ID names; review
  agents then checked it against the wiki, the public NPC config dump (Joshua-F/osrs-dumps)
  and open-source raid plugins (coxhelper, runelite-toaextended, ToaMistakeTracker,
  toahelper), and fixed what they found: swapped Warden balls and slams, Kephri and Ba-Ba
  projectiles, Olm's fire wall and clench tips, Tekton's anvil, wrong prayers, an invisible
  Nylocas pillar (removed), names that didn't fit the buttons.
- IDs still unconfirmed are marked in the code with "check in game" / "Unconfirmed"
  comments (mainly: ice demon, skeletal mystic and Deathly ranger/mage attacks, Muttadile
  projectiles, Ba-Ba's shockwave/scream/boulders, Akkha's detonate, a few scarabs).
- Can't be drawn yet: things on the ground (pools, the Sotetseg maze, warning shadows,
  Ba-Ba's coffins, Zebak's waves) and effects on the boss itself. They're shown as
  projectiles landing on tiles or effects on the viewer, and the captions explain them.
- Code review fixes: Olm routines were cut short, models without an idle dropped to their
  unposed shape, buttons missed clicks if the mouse moved a pixel.

## Open questions

9. Ground hazards: draw tile highlights (pools, shadows, maze, safe tiles) during previews,
   so ground attacks show properly? Recommended: yes.
10. Checking the unconfirmed IDs: a dev-mode tool to step through animation and projectile
    IDs on the preview model and copy the right one? Recommended: yes, it makes the in-game
    check quick.
11. Release: hub submission once the in-game check is done (version 1.0), or keep it local
    for now?

## History (CoX Prep, kept for reference)

- Vision impaired mode: recolouring projectile models works in memory but the GPU plugin
  still draws the old colours, so recolouring isn't reliable with GPU on. A prayer-coloured
  outline drawn around each projectile works with any renderer. Dan shelved the choice.
- Olm previews (built 2026-12-13): every Olm attack and every melee hand state, drawn near
  the player in the original colours. Falling crystals have no floor shadow (its effect ID
  wasn't found). Positions and timings are for demonstration, not tick for tick.
