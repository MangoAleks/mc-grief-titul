param(
    [string]$Libraries = "$HOME\DreamStudioGrief\libraries",
    [string]$Jdk = 'C:\Program Files\Java\jdk-25.0.2'
)
$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
$cp = @()
foreach ($pattern in 'leaf-api-1.21.11-*.jar','adventure-*-4.26.1.jar','examination-*.jar','bungeecord-chat-*.jar','annotations-26.1.0.jar','guava-*.jar') {
    $cp += (Get-ChildItem -LiteralPath $Libraries -Filter $pattern -File -Recurse).FullName
}
$out = 'build/classes'
New-Item -ItemType Directory -Force -Path $out | Out-Null
& "$Jdk\bin\javac.exe" -proc:none --release 21 -encoding UTF-8 -cp ($cp -join ';') -d $out src/main/java/local/titlemenu/TitleMenu.java
if ($LASTEXITCODE) {throw 'Compilation failed'}
& "$Jdk\bin\jar.exe" --create --file TitleMenu-0.1.0.jar -C $out local/titlemenu -C src/main/resources plugin.yml
if ($LASTEXITCODE) {throw 'Packaging failed'}
& "$Jdk\bin\jar.exe" tf TitleMenu-0.1.0.jar
