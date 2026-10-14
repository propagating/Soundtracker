# Soundtracker

A RuneLite plugin for chasing the music cape. It lists every music track, shows
live which ones you have unlocked, and opens a guide page per track with the
unlock hint, where it plays, the related quest, how to get there (the nearest
teleports, your live distance, a line on the world map, and a Route button that
hands the spot to the Shortest Path plugin when it is installed), a world-map
marker and a wiki link.

## How it works

- The track list, unlock hints and your unlock state come from the game client
  itself, so new tracks appear the day they are released and nothing needs the
  music tab to be open.
- Locations, quests, map points and wiki links come from the OSRS Wiki, bundled
  as `src/main/resources/com/soundtracker/tracks.json`.
- "Map" drops a music-note marker where the track plays (opening a track does
  this by itself unless turned off). When that spot is underground, a second
  marker goes on the dungeon's surface entrance (taken from RuneLite's own
  world-map dungeon list) and the map opens there instead, since the surface
  map cannot show the underground point.
- A track page's "Getting there" card lists the three bundled teleports that
  land nearest the spot with the walk left from each, the wiki's own teleport
  hint for the area when it has one, and a live "You are about N tiles ... of
  it" line. While the world map is open an orange line runs from you to the
  spot, and within 100 tiles on the same floor the in-game hint arrow points
  at it. "Route" hands the spot to the Shortest Path plugin when that is
  enabled. Tracks whose own wiki page has no map borrow their area's pin and
  say so.
- The filter beside the search box shows all, locked or unlocked tracks, or
  "Needed for cape": the locked tracks that still count toward the music cape,
  with holiday tracks left out.
- The same file marks the tracks Cecilia in Falador Park can ask for during a
  Treasure Trails step (taken from her wiki page). Tick "Clue tracks only" to
  see just those, with their clue tier and any requirement note; the header
  then counts how many of them you have unlocked.

## Refreshing the wiki data

```
python tools/fetch_tracks.py
python tools/fetch_teleports.py
python -m unittest discover -s tools
```

The scripts need only the Python standard library and print a summary; commit
the regenerated `tracks.json` and `teleports.json`. The teleport list is the
wiki's fairy rings plus `tools/teleports_curated.json`, the hand-maintained
part. Dungeon entrances come from
`tools/dungeon_entrances.json`, a dump of RuneLite's world-map dungeon list made
by `tools/DumpDungeonEntrances.java` (run it with the RuneLite client jar on the
classpath when RuneLite adds dungeons). `tools/make_icon.py` regenerates the
panel's toolbar icon and the map marker.

## Developing

```
./gradlew test      # unit tests
./gradlew run       # dev client with the plugin loaded
./gradlew sideload  # build the jar and copy it to ~/.runelite/sideloaded-plugins
```

## Configuration

- **Show holiday tracks** (default: on) - list holiday event tracks, which never
  count toward the music cape.
- **Start on locked tracks** (default: off) - open the panel with the filter
  already set to locked tracks only.
- **Mark map when opening a track** (default: on) - put the track's marker on
  the world map as soon as its page opens.
- **Hint arrow when close** (default: on) - show the in-game hint arrow once the
  open track's location is within 100 tiles of you on the same floor.
- **Route automatically with Shortest Path** (default: off) - when the Shortest
  Path plugin is enabled, send it the track's location as soon as its page
  opens.
