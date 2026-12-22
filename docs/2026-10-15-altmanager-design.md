# Alt Manager: design

An Elixe-style alt manager for Forge 1.8.9 (the vanilla-launcher Forge instance, TLauncher's Forge 1.8.9, and Lunar).
Offline accounts only.

## What it does

- Keeps a list of offline usernames and switches the game's account to one of them without restarting.
- Switching to an offline name works in singleplayer, on LAN and on offline-mode (cracked) servers. Online-mode
  servers (Hypixel etc.) stop it with "Failed to login"; that's Minecraft's auth, not something a client
  can get around.
- **Main account** switches back to whatever account the launcher started the game with (kept from startup), so
  online servers work again without a restart.

## How switching works

`Minecraft.session` is replaced with a new `Session(name, offlineId, "0", "legacy")`. The field is found by type, not
by name, so it works whatever mappings the client uses (Forge, Lunar). The offline id is
`UUID.nameUUIDFromBytes("OfflinePlayer:" + name)`, the same one offline-mode servers compute, so the server and the
client agree on who you are. The new name applies to the next server you join or world you open.

## Where to open it

- **Main menu and Multiplayer screen:** an "Alt Manager" button top-left, and "Logged in as <name>" beside it.
- **`/alts`** in chat, and an **Open Alt Manager** keybind (Controls > Alt Manager, unbound by default). These are
  for Lunar, whose own menus replace the vanilla ones the button is added to.

## The screen

- A scrolling list of saved alts; the active one is green. Click to select, double-click to log in.
- A username box, and buttons: **Add**, **Login** (logs in as the typed name without saving it, or the selected alt
  when the box is empty), **Random** (fills the box with a name in one of ten styles, like `SwiftFox482`, `swift_fox`
  or `F4lc0n`), **Delete**, **Main account**, **Done**.
- Names must follow Minecraft's rules: 3-16 letters, digits and `_`. Bad names and duplicates get a red message.

## Rejoin with a new spelling (1.1)

A keybind (unbound by default) that rejoins the current server as the same name in different upper/lower case. Offline
ids are case-sensitive, so the server sees another player.

- A spelling isn't picked within 2 days of its last login; after that its entry is cleared. The log is per spelling, not
  per server. It counts every login to an offline-mode server, not only the ones made with the key.
- Works in game and on the disconnect screen. The last server is remembered by the mod, because the game forgets it on
  a kick.
- Refused with a message, without disconnecting: in singleplayer, on servers that check accounts (the connection is
  encrypted), and when every spelling is used (the message says when the next one is free).
- The rejoin runs at the end of the tick: unloading the world during key handling crashes the game.
- Logging in by hand from the screen ignores the 2 days, but restarts them.

## Storage

`config/altmanager.json` in the game folder: `{"alts": ["name", ...]}`. No passwords or tokens: offline accounts
have none. A damaged file is kept as `altmanager.json.bad` and the list starts empty. Every change rereads the file and
saves right away, so two games can share it; a change that can't be saved is undone and reported.

`config/altmanager-spellings.json`: `{"lastLogin": {"name": time in ms, ...}}`, only the last 2 days.

`config/altmanager-keys.json`: `{"keys": {"key bind name": code, ...}}`. The game keeps key binds in options.txt but
drops those of a mod that isn't loaded, so the mod keeps its own copy. At startup the copy wins; after that, a changed
code means the player changed it in Controls, and it is saved. Neither key is set by default.

## Units

- `Names`: validation and the random generator (pure).
- `OfflineIds`: offline UUID from a name (pure).
- `JsonFile`: reads and safely replaces one JSON file, keeps a damaged one aside.
- `AltStore`: the list, add/remove, saved through `JsonFile` (pure, file I/O only).
- `SpellingLog`: last login per spelling, and the pick of a free one (pure, file I/O only).
- `SavedKeys`: the mod's copy of its key binds (pure, file I/O only).
- `Rejoiner`: notices logins, remembers the server, does the rejoin.
- `SessionSwitcher`: remembers the original session, swaps `Minecraft.session`.
- `GuiAltManager` + `AltList`: the screen.
- `AltManager`: the mod; menu button, `/alts`, keybind.

## Testing

JUnit for `Names`, `OfflineIds` (against Notch's known offline UUID), `AltStore` (round trip, duplicates, corrupt, busy
and unwritable file, two games), `SpellingLog` (every spelling once, the 2 days, clearing, two games) and `SavedKeys`
(unset by default, restored, changed, cleared). Manual in game: switch to an alt, open a singleplayer world and check
the name in tab, switch back with Main account, and rejoin an offline-mode server with the key.
