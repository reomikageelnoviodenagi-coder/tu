# Saiyan Power (Forge 1.20.1)

## Build the .jar

### Option A: no installs (GitHub)
1. Make a free account at github.com and create a new repository.
2. Upload ALL the files of this folder. If the hidden `.github` folder did not upload, use "Add file > Create new file",
   name it `.github/workflows/build.yml` and paste in the contents of that file from the zip.
3. Open the "Actions" tab -> "Build mod jar" -> wait for the green check.
4. Open the finished run, scroll to "Artifacts", download `saiyanpower-jar`. The .jar is inside.

### Option B: on your PC
1. Install JDK 17 and Gradle 8.1.1 (https://gradle.org/releases/).
2. Open a terminal in this folder and run:  gradle build
3. Your mod is in  build/libs/saiyanpower-1.0.0.jar

## Install
Put the .jar in `.minecraft/mods` with Forge 1.20.1 (47.2.0 or newer). Singleplayer or server (both need the mod).

## Controls (changeable in Options > Controls > Saiyan Power)
U menu | K Kaioken (all stats Lv 10) | O Super Saiyan (Lv 20) | X Super Saiyan 3 (Lv 35) | R Super Saiyan 4 (Lv 40)
G Kamehameha | M Ki blasts (hold) | P Genkidama | Z Punches Barrage (SSJ3) | N Dragon Fist (SSJ4) | B Meteor Smash (SSJ4)
In Super Saiyan 3 the P key plays the 36 second Genkidama cutscene and throws the giant Genkidama.
Double-tap jump to fly once Speed is level 20.

## Points
Every mob gives at least 10 points. Tougher mobs give 1 point per heart (20 hearts = 20 points).
Bosses: Warden 250, Ender Dragon 500, Wither 350, Elder Guardian 100. Edit `Points.java` to change them.
