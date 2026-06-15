# ⊕ Aim Assist Mod — Fabric 1.21.1

Fortnite-style aim assist for Minecraft Java 1.21.1. Targets **players only**. Smooth per-tick camera pull with a full in-game config screen.

---

## ✅ How to Build & Install (5 minutes)

### Requirements
- [Java 21](https://adoptium.net/) (must be on your PATH — run `java -version` to check)
- Internet connection (Gradle downloads Fabric automatically)

### Steps

**1. Download and extract** the zip from Claude, then open a terminal in the `aimassist-mod` folder.

**2. Run the build:**

```bash
# Mac / Linux
./gradlew build

# Windows (Command Prompt or PowerShell)
gradlew.bat build
```

> First run downloads Gradle + Fabric API (~200MB). Subsequent builds are instant.

**3. Find your jar:**
```
build/libs/aimassist-1.0.0.jar
```

**4. Copy it to your mods folder:**
- Windows: `%appdata%\.minecraft\mods\`
- Mac: `~/Library/Application Support/minecraft/mods/`
- Linux: `~/.minecraft/mods/`

**5. Also install [Fabric API](https://modrinth.com/mod/fabric-api)** for 1.21.1 if you haven't already.

**6. Launch Minecraft** with the Fabric 1.21.1 profile. ✓

---

## Controls

| Key | Action |
|---|---|
| **G** | Open config screen |
| **H** | Toggle aim assist on/off (shows HUD message) |

Rebindable in **Options → Controls → Aim Assist**.

---

## Config Screen (press G)

- **ON/OFF toggle** — master switch
- **Assist Strength (0–100%)** — pull force per tick. ~50% feels like Fortnite. 100% is very aggressive.
- **Detection Range (4–64 blocks)** — sphere radius around you checked for players
- **Tracking FOV (5–90°)** — cone in front of crosshair. Players outside this angle are ignored. ~30° is default.

Settings save to `.minecraft/config/aimassist.json`.

---

## How it works

Each client tick:
1. Find all `PlayerEntity` within your detection range (mobs ignored entirely)
2. Compute each player's angle from your look direction via dot product
3. Discard anyone outside the FOV cone
4. Pick the one **closest to your crosshair**
5. Lerp your yaw/pitch toward their eye level by `strength × 15%` — smooth, not instant

---

## Files

```
src/main/java/com/aimassist/
├── client/AimAssistMod.java      ← Entrypoint + aim algorithm
├── config/AimAssistConfig.java   ← Settings + JSON save/load  
└── screen/ConfigScreen.java      ← In-game GUI
src/main/resources/
├── fabric.mod.json
└── assets/aimassist/lang/en_us.json
build.gradle                      ← Fabric 1.21.1 deps
```
