# ShelfWise

Console-based library simulation for the CSCI 1202 Programming Principles II term project.

## Requirements

- JDK 17 or later (`java` and `javac`)
- Git (for team collaboration)
- No external Java libraries are used

## Compile and run

From the repository root in PowerShell:

```powershell
javac --release 17 -d out (Get-ChildItem -Recurse src/main/java -Filter *.java | ForEach-Object FullName)
java -cp out shelfwise.Main
```

To load a saved state at startup, pass its file path:

```powershell
java -cp out shelfwise.Main data/library_save.txt
```

The console menu can view and process requests, show inventory and budget, order books, display recent activity and statistics, and save or load state. The background request generator stops when you choose Exit.

## Files created while running

- `data/activity.log` - append-only activity log
- `data/library_save.txt` - state file created by Save State
- `out/` - compiled Java classes

The `data` and `out` directories are local runtime folders. The source code is under `src/main/java/shelfwise`, organized into `model`, `desk`, `service`, `logging`, `io`, and `ui` packages.

## Team workflow

Pull the latest `main` branch before starting work. Commit focused changes, then push your branch or open a pull request according to the team’s agreement. Repository: https://github.com/Nihat113/ShelfWise
