# Alt Manager

Offline account switcher for Minecraft 1.8.9 (Forge, works in Lunar Client). It keeps a list of usernames and switches the account you play as to one of them without restarting the game, like the alt managers built into some PvP clients.

Offline accounts only. An offline name works in singleplayer, on LAN and on offline-mode (cracked) servers. On online-mode servers like Hypixel, joining stops with "Failed to login": that is Minecraft's login check, not something a client mod can get around. **Main account** switches you back to the account the launcher started the game with, so online servers work again without a restart.

## Install

1. Download the jar from the releases page.
2. Put it in your Forge 1.8.9 mods folder. For Lunar Client that is `%USERPROFILE%\.lunarclient\profiles\1.8\mods\forge-1.8.9\`.
3. Start the game and open the Alt Manager (see below).

## Opening it

| Where | How |
| --- | --- |
| Main menu and Multiplayer screen | The **Alt Manager** button in the top-left corner. "Logged in as" next to it shows the current name |
| In game | Type `/alts` in chat |
| Anywhere outside a menu | The **Open Alt Manager** key. It has no key until you set one under Controls, in the Alt Manager category |

Lunar replaces the vanilla main menu and Multiplayer screen with its own, so the button doesn't show there. In Lunar, use `/alts` or the key.

## The screen

The top shows who you are logged in as, and whether that is your main account or an offline name. Below it is the list of saved alts. The one you are using is green and marked active.

| Button | What it does |
| --- | --- |
| Add | Save the name typed in the box to the list |
| Random | Fill the box with a random name in one of ten styles, like `SwiftFox482`, `swift_fox`, `ItsFalcon`, `Jake_2009`, `F4lc0n`, `xX_Falcon_Xx` or a made-up `Zorvexa` |
| Login | Log in as the typed name (without saving it), or as the selected alt when the box is empty. Enter does the same |
| Delete | Remove the selected alt from the list |
| Main account | Switch back to the account the launcher started the game with |
| Done | Close the screen. Esc does the same |

Click an alt to select it and double-click to log in as it. Names have to follow Minecraft's rules: 3 to 16 letters, numbers or `_`. Invalid names and names already in the list (ignoring case) get a red message.

If you switch while you're in a world or on a server, that world keeps your old name. The new one is used from the next world or server you join.

## Rejoin with a new spelling

The **Rejoin with new spelling** key leaves the server you're on and joins it again as the same name with different upper and lower case letters, like `SwiftFox482` to `sWiFtfOX482`. An offline-mode server sees each spelling as a different player. It has no key until you set one under Controls, in the Alt Manager category. It also works on the disconnect screen, so you can rejoin after a kick.

- It never picks a spelling that logged in to a server in the last 2 days. After 2 days that spelling is cleared and can be picked again. Logging in to a spelling again restarts its 2 days.
- Every login to an offline-mode server counts, on any server and however you joined.
- A name with n letters has 2^n spellings. When all of them are used, you stay where you are and a message says when the next one is free.
- It does nothing in singleplayer or on online-mode servers, where a different spelling can't join.
- Some servers' login plugins refuse a registered name in a different spelling. The mod can't change that.

Picking an alt yourself in the Alt Manager always works, even if its spelling was used recently.

## How switching works

Alt Manager replaces the game's session with an offline one: the new name, and the same UUID an offline-mode server works out for that name (`OfflinePlayer:<name>`), so the server and your client agree on who you are. It finds the session by its type instead of by field name, so it works with Forge's and Lunar's mappings alike.

## Storage

The list is saved to `.minecraft\config\altmanager.json` as `{"alts": ["name", ...]}`. It holds usernames only: offline accounts have no password or token, and your main account's login is never written anywhere. If the file is damaged, it is kept as `altmanager.json.bad` and the list starts empty. Two games can share the list.

The spellings used in the last 2 days are in `altmanager-spellings.json` next to it: each name and when it last logged in.

The two keys you set in Controls are also kept in `altmanager-keys.json`. Minecraft forgets a mod's keys when it runs once without the mod; Alt Manager puts yours back. To change or clear a key, use Controls as usual.

## Build

Needs JDK 8. Run `gradlew build` in this folder (it runs the tests too). The jar ends up in `build\libs\`.

## License

MIT. See [LICENSE](LICENSE).
