# ResourcePackOrganizer (Fabric, Minecraft 1.21.11)

Sort your texture packs into folders and equip a whole folder at once, for example one folder per PvP gamemode (Cart, Mace, Crystal).

## Usage
- Open it with **O**, the **ResourcePackOrganizer** button in the title/pause menu, or **Mod Menu**
- Left: create and select folders. Right: tick packs and sort them with ▲▼ (top = highest priority)
- Folders also show up at the top of **Available** in the vanilla resource pack menu: click to equip
- Search bar above the pack list
- Folder type **Equip set** or **Sort only** (only groups packs; opens/closes in the vanilla menu)
- Clicking a set in the vanilla menu asks **Equip** or **Cancel**
- **Equip** or the folder's own key activates a folder
- Folder keys: click the key button, then press a key or mouse button. Esc, Backspace or right click = none
- **Settings**: open key, menu buttons, folders in the pack menu, pack pictures, close after equip
- Saved in `config/resourcepackorganizer.json`

Folders are virtual: the files in your `resourcepacks` folder are not moved.

## Get the jar
Open the **Actions** tab, pick the latest "Build" run and download **resourcepack-organizer-jar**.
Put the jar without `-sources` into `mods` (Fabric API required).
