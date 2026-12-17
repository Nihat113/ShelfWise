ShelfWise - Team Submission Readme

Requirements: JDK 17 or later. The project uses only the standard Java library.

Compile from the repository root in PowerShell:
  javac --release 17 -d out (Get-ChildItem -Recurse src/main/java -Filter *.java | ForEach-Object FullName)

Run with the built-in catalog and starting state:
  java -cp out shelfwise.Main

Load a save file at startup:
  java -cp out shelfwise.Main data/library_save.txt

The console menu supports viewing and processing pending requests, viewing inventory and budget, ordering copies, reading activity and statistics, saving and loading the state, and exiting. The request generator runs in the background and stops on Exit.

Runtime files:
  data/activity.log       Appended activity history
  data/library_save.txt   Sample loadable save state
  out/                    Compiled classes (do not include in the submission ZIP)

The source is in src/main/java/shelfwise and its model, desk, service, logging, io, and ui packages.
