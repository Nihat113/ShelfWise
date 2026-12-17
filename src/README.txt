javac --release 17 -d out (Get-ChildItem -Recurse src/main/java -Filter *.java | ForEach-Object FullName)
java -cp out shelfwise.Main
java -cp out shelfwise.Main data/library_save.txt