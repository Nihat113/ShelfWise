# ShelfWise

Console-based library simulation for the CSCI 1202 Programming Principles II term project.

## Requirements

- JDK 17 or later (`java` and `javac`)
- Git (for team collaboration)
- No external Java libraries are used

## Start the app (Windows PowerShell)

From the repository root:

```powershell
.\run.ps1
```

To load a saved state at startup:

```powershell
.\run.ps1 data/library_save.txt
```

The launcher compiles the Java files, reads the terminal dimensions, and starts the app with its menu centered. The console menu can view/process requests, show stock and budget, order books, display activity and statistics, save/load state, and exit. The background generator stops when you choose Exit.

## Compile and run manually

```powershell
javac --release 17 -d out (Get-ChildItem -Recurse src/main/java -Filter *.java | ForEach-Object FullName)
java -cp out shelfwise.Main
```

## Runtime files

- `data/activity.log` - append-only activity log
- `data/library_save.txt` - sample save state and default save location
- `out/` - compiled classes (exclude from the submission ZIP)

Source is under `src/main/java/shelfwise`, organized into `model`, `desk`, `service`, `logging`, `io`, and `ui` packages.

## Team workflow

Pull the latest `main` branch before starting work. Commit focused changes and push or open a pull request according to the team agreement. Repository: https://github.com/Nihat113/ShelfWise
