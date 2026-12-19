# Nyx Client - Beginner guide (Minecraft Java 1.21.11)

## Step 1 - Get the .jar (pick ONE way)

### Way A: build it online (no Java or Gradle on your PC) - recommended
1. Make a free account at github.com and click "New repository" (name it nyx-client, Public or Private).
2. Unzip this project. On the new repository page click "uploading an existing file", drag in EVERYTHING
   from inside the `nyx` folder (including the hidden `.github` folder), and click "Commit changes".
3. Open the repository's "Actions" tab. The "Build Nyx jar" job starts by itself (about 3-6 minutes).
4. When it shows a green check, open it and download `nyx-client-jar` at the bottom ("Artifacts").
   Unzip it: inside is `nyx-client-0.1.0.jar`.
   If the job is red, open it, copy the red error text and send it to me - I'll fix the code.

### Way B: build on your PC
Install Java 21 (https://adoptium.net/temurin/releases/?version=21), then double-click `build.bat`
(Windows) or run `./build.sh` (Mac/Linux). The jar appears in `build/libs/nyx-client-0.1.0.jar`.

## Step 2 - Install Fabric (once)
1. Download the Fabric installer from https://fabricmc.net/use/installer/
2. Choose Minecraft version 1.21.11, click Install. Open the Minecraft Launcher and pick the "fabric-loader-1.21.11" profile.

## Step 3 - Add the mods
Open your mods folder (Win+R, type `%appdata%\.minecraft\mods`; create it if missing) and put in BOTH:
- `nyx-client-0.1.0.jar`
- Fabric API for 1.21.11 (version 0.141.7 or newer) from https://modrinth.com/mod/fabric-api

## Step 4 - Play
Launch the Fabric 1.21.11 profile, join a world, press RIGHT SHIFT to open the ClickGUI.
Use it in singleplayer or on servers that allow client mods - many servers ban cheat clients.
