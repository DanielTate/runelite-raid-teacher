# Raid Teacher

A RuneLite plugin by **DanielTate** for learning and teaching raid boss attacks. Preview any
attack from the Chambers of Xeric, Theatre of Blood, Tombs of Amascut or The Fractured Archive
near you, with a caption that says what it does and how to deal with it. Use it to know what to
expect before your first raid, or to show others on stream or in a video.

Everything is drawn on your screen only. Nobody else sees it, and it never runs inside a raid.

## How to use it

1. Open the **Raid Teacher** panel from the sidebar (orange play button).
2. Pick a raid: **CoX**, **ToB**, **ToA** or **TFA**.
3. Click an attack. The boss's real model appears in front of you, plays the attack, and fires
   the real projectile at you, while a caption at the top of the screen says:
   - the boss and the attack,
   - what it does,
   - the prayer to use (in that prayer's colour), and
   - a tip.
4. **Play all** plays every attack of a boss in turn. **Stop** ends it.
5. **Spawn** leaves the boss standing on its idle, so attacks play from it without it popping in
   and out. The button turns orange and reads **Despawn** while the boss is there; click it
   again to remove the boss.

## Simulation

- **Show the room**: the boss's room is marked on the ground around you, at its real size, with
  the boss in its real spot. Fixed spots (pillars, Olm's hands, lanes) are shaded and
  labelled, and the tiles an attack lands on light up. Olm's head and claws are drawn in his
  wall.
- **Grey out the world**: while a boss is shown, everything outside its room is dimmed, and
  other players and NPCs are hidden, so the lesson stands out on stream.

Both are switches in the panel's Simulation card.

## Settings

- **Captions**: show the caption at the top of the screen (on by default). Turn it off for
  clean footage.
- **Show the room** and **Grey out the world**: as above.

## Something looks wrong?

The plugin has 277 attacks across 44 bosses, and some animations were matched from names in
the game's data, so a few may be off. Reports help everyone:

1. In game, play the attack that looks wrong.
2. In the Raid Teacher panel, click **Report it** (under the title). A GitHub issue form opens
   with the raid, boss, attack and the plugin's details already filled in.
3. Say what you saw and what the real attack looks like.
4. Add a short **video or screenshot** of the preview, and if you can, of the real attack: a
   clip from your own raid, or a YouTube link with the time (for example
   `youtu.be/abc?t=95`). Drag files straight into the form.

No browser in game? Click **copy details** instead and paste them into a
[new issue](https://github.com/DanielTate/runelite-raid-teacher/issues/new?template=wrong-attack.yml).

## Where the data comes from

The data is bundled with the plugin; nothing is looked up while you play.

- Attack descriptions, prayers and tips: the [Old School RuneScape Wiki](https://oldschool.runescape.wiki/).
- Animation, projectile and NPC IDs: RuneLite's game values, checked against the public cache
  dumps ([Joshua-F/osrs-dumps](https://github.com/Joshua-F/osrs-dumps)) and open-source
  RuneLite raid plugins (CoX Helper, ToA Extended, ToA Mistake Tracker, ToA Helper,
  [luuj/fracturedarchive](https://github.com/luuj/fracturedarchive)), and The Fractured
  Archive's fight recordings in
  [MRobertEvers/oldschool-clientc](https://github.com/MRobertEvers/oldschool-clientc).
- Room sizes: the game's walkable tiles, from the Shortest Path plugin's collision map, with
  boss spots and features from open-source plugins and wiki maps.

## Licence

BSD 2-Clause; see [LICENSE](LICENSE).
