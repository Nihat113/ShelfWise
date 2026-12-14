# ShelfWise

Team workspace for the CSCI 1202 Programming Principles II term project.

## Requirements

- JDK 17 or later (includes `java` and `javac`)
- Git
- Any Java editor or IDE; VS Code with the Java extensions or IntelliJ IDEA are both suitable

This starter intentionally uses only the standard Java library and does not add a build tool. The source layout uses Java packages and can be compiled from a terminal.

## Run

From this `shelfwise` folder in PowerShell:

```powershell
javac --release 17 -d out (Get-ChildItem -Recurse src/main/java -Filter *.java | ForEach-Object FullName)
java -cp out shelfwise.Main
```

The current `Main` is only a starter entry point. Replace or extend it as the team agrees on the design.

## Folders

- `src/main/java/shelfwise/` - Java source code, grouped into packages
- `data/` - local save files while developing (ignored by Git)
- `docs/` - report notes and the UML diagram
- `out/` - compiled classes (ignored by Git)

## Team Git workflow

Commit focused changes with descriptive messages. Before sharing changes, pull the latest team work and resolve conflicts with the relevant teammate. This folder is linked to the team’s GitHub repository. Once teammates are invited, they can clone it from `https://github.com/Nihat113/ShelfWise.git`.

## Project status

Workspace setup only. No library behavior has been implemented yet.

