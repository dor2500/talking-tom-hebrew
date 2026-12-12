param(
    [string]$WorkDir = $PSScriptRoot + "\..",
    [string]$BuildTools = "C:\Android\Sdk\build-tools\35.0.0",
    [string]$AndroidJar = "C:\Android\Sdk\platforms\android-35\android.jar"
)

$ErrorActionPreference = "Stop"
$apktoolJar = Join-Path $WorkDir "tools\apktool.jar"
$clsOut = Join-Path $WorkDir "build\classes"
$dexOut = Join-Path $WorkDir "build\dex"
$dexMergeDir = Join-Path $WorkDir "build\merged_dex"
$unsignedApk = Join-Path $WorkDir "talkingtom_hebrew_unsigned.apk"
$alignedApk = Join-Path $WorkDir "talkingtom_hebrew_aligned.apk"
$finalApk = Join-Path $WorkDir "TalkingTom_2.7_Hebrew_ModernAndroid.apk"
$keystore = Join-Path $WorkDir "tools\release.keystore"

New-Item -ItemType Directory -Force -Path $clsOut, $dexOut, $dexMergeDir | Out-Null

Write-Host "1. Compiling ArsModeHelper.java..."
javac -source 8 -target 8 -encoding UTF-8 -bootclasspath $AndroidJar -d $clsOut (Join-Path $WorkDir "src\java\com\outfit7\talkingtom\hebrew\ArsModeHelper.java")

Write-Host "2. Converting to DEX..."
$classFiles = Get-ChildItem $clsOut -Recurse -Filter "*.class" | ForEach-Object { $_.FullName }
& "$BuildTools\d8.bat" --min-api 14 --lib $AndroidJar --output $dexOut $classFiles

Write-Host "3. Building APK with apktool..."
java -jar $apktoolJar b (Join-Path $WorkDir "decompiled") -o $unsignedApk

Write-Host "4. Merging ArsModeHelper into classes2.dex..."
python -c "import zipfile; zf=zipfile.ZipFile(r'$unsignedApk','r'); open(r'$dexMergeDir\orig_classes2.dex','wb').write(zf.read('classes2.dex'))"
& "$BuildTools\d8.bat" --min-api 14 --lib $AndroidJar --output $dexMergeDir "$dexMergeDir\orig_classes2.dex" "$dexOut\classes.dex"
python -c "import zipfile,os; s=r'$unsignedApk'; t=s+'.tmp'; m=open(r'$dexMergeDir\classes.dex','rb').read(); zin=zipfile.ZipFile(s,'r'); zout=zipfile.ZipFile(t,'w'); [zout.writestr(i, m if i.filename=='classes2.dex' else zin.read(i.filename)) for i in zin.infolist()]; zin.close(); zout.close(); os.replace(t,s)"

Write-Host "5. Zipaligning & Signing..."
& "$BuildTools\zipalign.exe" -p -f 4 $unsignedApk $alignedApk
& "$BuildTools\apksigner.bat" sign --ks $keystore --ks-key-alias talkingtom --ks-pass pass:android123 --key-pass pass:android123 --v1-signing-enabled true --v2-signing-enabled true --v3-signing-enabled true --out $finalApk $alignedApk
& "$BuildTools\apksigner.bat" verify --verbose $finalApk
