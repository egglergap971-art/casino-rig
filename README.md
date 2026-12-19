# Casino Rig (Fabric, Minecraft 26.3)

Look at a dispenser or dropper, press **G** (rebind under Controls -> Casino Rig), and a copy of its
contents opens. Click the slot you want and that slot is what the dispenser drops the next time it fires.
Your custom cards, blocks and "2x" signs are used exactly as they are. Nothing is moved or taken.

Looking at a lever or button stuck on the dispenser works too.

## Where it works
- Single-player: always.
- Dedicated server: off by default. The server owner can turn it on with `-Dcasinorig.allow=true`.

## Install
Put the built jar AND Fabric API (0.170.0+26.3 or newer) in your instance's mods folder.
In the Modrinth app: your instance -> Mods -> Add/Upload files.

## Build the jar

### Option A: GitHub (no setup on your PC)
1. Make a free GitHub account, create a new repository, upload everything in this folder
   (keep the `.github` folder).
2. Open the repository's Actions tab, run "build" (or it runs on upload).
3. When it's green, open the run and download the `casino-rig-jar` artifact. Unzip it to get the jar.

### Option B: On your PC
1. Install JDK 25 (e.g. Temurin) and Gradle 9.x.
2. In this folder run: `gradle build`
3. The jar is in `build/libs/` (use `casino-rig-1.0.0.jar`, not the `-sources` one).

## If the build fails
Open `gradle.properties`. The most likely fix is `loom_version` (try 1.17-SNAPSHOT) or the Fabric
loader/API versions. If you get a Java compile error, send me the error text and I'll fix the code.
