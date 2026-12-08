# Ice-Cream-Wars

A small Java tower-defense game.

## Requirements

- JDK 25 or newer (only the JDK is needed, no Maven/Gradle/Ant)

This targets Java 25 LTS so the jar stays current through 2031.

## Build

The build compiles `src/` and creates a self-contained `Ice-Cream-Wars.jar` that
includes all images and sounds from `res/`.

### Linux / macOS

```bash
./build.sh
```

### Windows (PowerShell)

```powershell
.\build.ps1
```

If PowerShell blocks local scripts, run it with:

```powershell
powershell -ExecutionPolicy Bypass -File .\build.ps1
```

## Run

### Linux / macOS

```bash
./run.sh
```

### Windows (PowerShell)

```powershell
.\run.ps1
```

Or run the jar directly on any platform:

```bash
java -jar Ice-Cream-Wars.jar
```

## Controls

- Click **PLAY** to start.
- Keys `1`-`5` spawn player units.
- Close the window or click **QUIT** to exit.
