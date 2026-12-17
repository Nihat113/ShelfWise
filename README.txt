ShelfWise - Team Submission Readme

Requirements: JDK 17 or later. The project uses only the standard Java library.

Start from the repository root in Windows PowerShell:
  .\run.ps1

Load a saved state at startup:
  .\run.ps1 data/library_save.txt

The launcher compiles the Java source and centers the console menu using the current terminal dimensions. The menu supports viewing and processing requests, viewing inventory and budget, ordering copies, reading activity and statistics, saving/loading state, and exiting.

Manual compile and run commands:
  javac --release 17 -d out (Get-ChildItem -Recurse src/main/java -Filter *.java | ForEach-Object FullName)
  java -cp out shelfwise.Main

Runtime files:
  data/activity.log       Appended activity history
  data/library_save.txt   Sample loadable save state
  out/                    Compiled classes (exclude from the submission ZIP)
