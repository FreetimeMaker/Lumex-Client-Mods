# Lumex-Client-Mods

Jede Mod liegt in einem eigenen Ordner. Darunter hat jede unterstützte Minecraft-Version ein eigenes Gradle-Projekt (`<Mod>/<Minecraft-Version>/`).

## HUD

[`HUD/1.21.1/`](HUD/1.21.1/) enthält die clientseitige HUD-Mod für Minecraft 1.21.1. Sie benötigt Java 21, Fabric Loader und Fabric API.

- **Rechte Umschalttaste** öffnet im Spiel das Lumex-HUD-Menü. Die Taste lässt sich in der Minecraft-Steuerung ändern; `Esc` schließt das Menü.
- **FPS**, **Blockkoordinaten (XYZ)** und **Ping** lassen sich einzeln ein- und ausschalten. Ping wird nur auf Multiplayer-Servern angezeigt.
- Die Einstellungen bleiben in `config/lumex-client-mods.properties` gespeichert.

Zum Bauen in `HUD/1.21.1/` wechseln und unter Windows `gradlew.bat build` ausführen (Linux/macOS: `./gradlew build`). Die JAR ohne `-sources` aus `HUD/1.21.1/build/libs/` kommt zusammen mit Fabric API in den `mods`-Ordner der Minecraft-Instanz.
