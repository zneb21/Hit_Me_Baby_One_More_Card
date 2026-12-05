# Builds "Hit Me Baby, One More Card.exe" from the code in src/
# Run it from the OOP_Finals folder:   .\build-exe.ps1
# Needs a JDK (version 14 or newer) that has the jpackage tool.

$ErrorActionPreference = "Stop"

# The name of the game: used for the jar, the exe and the zip.
# No "!" here: Java cannot read files inside a jar when its path has "!/" in it.
$Name = "Hit Me Baby, One More Card"

# 1. Find the JDK tools (javac, jar, jpackage all live in the same bin folder).
#    Use JAVA_HOME if it is set, otherwise the jpackage found on PATH.
if ($env:JAVA_HOME -and (Test-Path "$env:JAVA_HOME\bin\jpackage.exe")) {
   $jdkBin = "$env:JAVA_HOME\bin"
} else {
   $jpackage = Get-Command jpackage -ErrorAction SilentlyContinue
   if ($jpackage -eq $null) {
      Write-Host "jpackage was not found. Install a JDK 14 or newer and add its bin folder to PATH."
      exit 1
   }
   $jdkBin = Split-Path $jpackage.Source
}
Write-Host "Using the JDK in $jdkBin"

# 2. Start clean: remove the old build files and the old exe
Remove-Item -Recurse -Force build, "dist\$Name", "dist\$Name - Windows.zip", "dist\$Name.jar" -ErrorAction SilentlyContinue
New-Item -ItemType Directory -Force build\classes, build\jar, dist | Out-Null

# 3. Compile every .java file in src.
#    --release 8 makes the .class files readable by Java 8 and newer, so the jar
#    opens on any PC with Java installed (not only on the newest Java).
Write-Host "Compiling..."
& "$jdkBin\javac.exe" --release 8 -Xlint:-options -d build\classes (Get-ChildItem src\*.java).FullName

# 4. Put the .class files and the assets folder (pictures + fonts) into one jar.
#    Main is the class that starts the game.
Write-Host "Making the jar..."
& "$jdkBin\jar.exe" --create --file "build\jar\$Name.jar" --main-class Main -C build\classes . -C . assets
Copy-Item "build\jar\$Name.jar" "dist\$Name.jar"

# 5. Turn the jar into an .exe that includes its own Java, so it runs on any Windows PC
Write-Host "Making the exe (this takes a minute)..."
#    --add-modules java.desktop: the game only needs Swing (java.desktop and the modules it uses),
#    so the exe gets a small Java inside instead of the whole JDK.
& "$jdkBin\jpackage.exe" --type app-image --name $Name --description $Name --input build\jar --main-jar "$Name.jar" --main-class Main --add-modules java.desktop --dest dist
if ($LASTEXITCODE -ne 0) {
   Write-Host "Making the exe failed. The jar still works: java -jar `"dist\$Name.jar`""
   exit 1
}

# 6. Zip the exe folder so it is easy to send to others
Compress-Archive -Path "dist\$Name" -DestinationPath "dist\$Name - Windows.zip"

Write-Host ""
Write-Host "Done! Run dist\$Name\$Name.exe  (or send `"dist\$Name - Windows.zip`")"
