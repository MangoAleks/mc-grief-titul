param(
    [string]$Libraries = "$HOME\DreamStudioGrief\libraries",
    [string]$Jdk = 'C:\Program Files\Java\jdk-25.0.2'
)
$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
$cp = @((Resolve-Path (Join-Path $Libraries '..\plugins\PlaceholderAPI.jar')).Path)
$cp += (Resolve-Path (Join-Path $Libraries '..\plugins\PlayerPoints.jar')).Path
foreach ($pattern in 'leaf-api-1.21.11-*.jar','adventure-*-4.26.1.jar','examination-*.jar','bungeecord-chat-*.jar','annotations-26.1.0.jar','guava-*.jar') {
    $cp += (Get-ChildItem -LiteralPath $Libraries -Filter $pattern -File -Recurse).FullName
}
$out = 'build/classes'
New-Item -ItemType Directory -Force -Path $out | Out-Null
& "$Jdk\bin\javac.exe" -encoding UTF-8 -d build tools/DrawMenu.java
if ($LASTEXITCODE) {throw 'Cannot compile menu renderer'}
& "$Jdk\bin\java.exe" "-Djava.awt.headless=true" -cp build DrawMenu
if ($LASTEXITCODE) {throw 'Resource pack failed'}
& "$Jdk\bin\javac.exe" -proc:none --release 21 -encoding UTF-8 -cp ($cp -join ';') -d $out src/main/java/local/titlemenu/TitleMenu.java src/main/java/local/titlemenu/Purchase.java
if ($LASTEXITCODE) {throw 'Compilation failed'}
& "$Jdk\bin\javac.exe" -encoding UTF-8 -cp $out -d build/tests tools/PurchaseTest.java
if ($LASTEXITCODE) {throw 'Test compilation failed'}
& "$Jdk\bin\java.exe" -ea -cp "$out;build/tests" local.titlemenu.PurchaseTest
if ($LASTEXITCODE) {throw 'Purchase tests failed'}
& "$Jdk\bin\jar.exe" --create --file TitleMenu-0.7.6.jar -C $out local/titlemenu -C src/main/resources plugin.yml -C build FG.zip
if ($LASTEXITCODE) {throw 'Packaging failed'}
& "$Jdk\bin\jar.exe" tf TitleMenu-0.7.6.jar
