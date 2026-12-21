FLAKE CLIENT - Fabric 1.21.11 (client-side)

BUILD (recommended path, most reliable):
 1. Go to https://fabricmc.net/develop/template , pick Minecraft 1.21.11, Yarn mappings, mod id "flake", package "dev.flake", Java 21, client-only. Download it.
 2. Replace its src/ folder with the src/ folder from this zip (keep the template's gradle wrapper, build.gradle and gradle.properties).
 3. Run:  gradlew build        (needs JDK 21)
 4. The jar is in build/libs/ (use the one WITHOUT -sources).

BUILD (alternative): upload this whole folder to a GitHub repo; Actions > build > download the artifact.

INSTALL: put the jar and Fabric API into .minecraft/mods with Fabric Loader for 1.21.11.
USE: Right Shift opens the GUI. Left click = toggle / increase. Right click on a module = show its settings; right click on a setting = decrease.
Settings are saved to .minecraft/config/flake-client.json. Modules start OFF every launch.
"Singleplayer only" (top of the GUI) is ON by default: combat modules do nothing on multiplayer until you switch it off.
