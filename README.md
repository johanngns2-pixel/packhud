# Pack Ordner (Fabric, Minecraft 1.21.11)

## Bedienung
- Über **Mod Menu**: Pack Ordner auswählen und auf das Zahnrad klicken
- Eigenes GUI: Taste **O** (änderbar) oder Button **Pack Ordner** im Haupt-/Pausenmenü
- Links Ordner anlegen und wählen, rechts Packs anhaken und mit ▲▼ sortieren (oben = höchste Priorität)
- **Ausrüsten** oder Taste **1-9** aktiviert den Ordner
- Gespeichert in `config/packordner.json`

Die Ordner sind virtuell: Deine Dateien im `resourcepacks`-Ordner werden nicht verschoben.

## Jar bauen
Tab **Actions** öffnen, auf den Lauf "Build" warten, unten **pack-ordner-jar** herunterladen.
Die Jar ohne `-sources` in `mods` legen (Fabric API nötig).

Lokal mit Java 21 und Gradle 9.2.1: `gradle build`
