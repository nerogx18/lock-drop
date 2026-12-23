# Item Lock (Fabric 1.21.11)

Sperrt ausgewählte Items, damit du sie nicht aus Versehen droppst. Die Mod läuft nur auf deinem Client.

## Bedienung
- **L** im Spiel: Menü öffnen. Nochmal **L** (Maus nicht auf einem Item): Menü schließen.
- Im Menü: **Klick** oder **L** auf ein Item sperrt oder entsperrt es.
- Im Inventar oder in einer Kiste: Maus auf ein Item und **L** drücken.
- Gesperrte Items haben einen roten Rahmen mit Schloss.

Gesperrt wird die Item-Art, zum Beispiel alle End-Kristalle. Die Auswahl steht in `config/itemlock.json`.

L ist in Minecraft auch für "Fortschritte" belegt. Solange beide auf L liegen, öffnet sich nur das Item-Lock-Menü.
Beide Tasten lassen sich unter Optionen > Steuerung > Tastenbelegung ändern.

## Bauen
Du brauchst JDK 21 (https://adoptium.net) und Internet.
- Windows: `BAUEN.bat` doppelklicken
- Mac/Linux: `sh gradlew build`

Die fertige Datei ist `build/libs/itemlock-1.0.0+1.21.11.jar`.

## Installieren
Die Jar zusammen mit Fabric API für 1.21.11 in den Ordner `.minecraft/mods` legen.

## Nicht verhindert
- Items, die du beim Tod verlierst
- Items, die der Server selbst droppt, zum Beispiel wenn du das Inventar mit einem Item am Cursor schließt und kein Platz frei ist
- Items, die du aus einem Bündel ausschüttest
