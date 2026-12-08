# cog-gen.ps1 -- materialize the Fabric cell from _codegen (single cell, no version drift yet).
param([string]$Cell = 'Fabric')
$ErrorActionPreference = 'Stop'
$root = Split-Path $PSScriptRoot -Parent
$cg = Join-Path $root '_codegen'
$cellDir = Join-Path $root $Cell

Remove-Item $cellDir -Recurse -Force -ErrorAction SilentlyContinue
New-Item -ItemType Directory -Force -Path (Join-Path $cellDir 'gradle\wrapper') | Out-Null
Copy-Item (Join-Path $cg "cell_templates\$Cell\*") $cellDir -Recurse -Force
Copy-Item (Join-Path $cg 'wrapper\gradlew'), (Join-Path $cg 'wrapper\gradlew.bat') $cellDir -Force
Copy-Item (Join-Path $cg 'wrapper\gradle-wrapper.jar') (Join-Path $cellDir 'gradle\wrapper') -Force
Copy-Item (Join-Path $cg 'wrapper\gradle-wrapper.properties') (Join-Path $cellDir 'gradle\wrapper') -Force
Set-Content (Join-Path $cellDir 'gradle\gradle-daemon-jvm.properties') -Encoding ascii -Value 'toolchainVersion=25'

$genJ = Join-Path $cellDir 'gen\src\main\java'
$genR = Join-Path $cellDir 'gen\src\main\resources'
New-Item -ItemType Directory -Force -Path $genJ, $genR | Out-Null
Copy-Item (Join-Path $cg 'cog_sources\fabric\com') $genJ -Recurse -Force
Copy-Item (Join-Path $cg 'cog_sources\resources\*') $genR -Recurse -Force
('{"pack":{"description":"Chunk Shift","pack_format":104,"min_format":104,"max_format":104}}') |
    Set-Content (Join-Path $genR 'pack.mcmeta') -Encoding utf8NoBOM
Write-Host "cog-gen OK: $Cell"
