NYLO (Minecraft 1.21.4, Fabric)

BUDOWANIE (szybko): uruchom build.bat (Windows) lub build.sh (Linux/Mac) - zbuduje i skopiuje jar do .minecraft/mods.
Inny folder: dodaj do gradle.properties linie  modsDir=C:/twoja/sciezka

BUDOWANIE (recznie):
1. JDK 21
2. gradle wrapper --gradle-version 8.11
3. ./gradlew build  ->  build/libs/killaura-1.0.0.jar
4. Jar do folderu mods (+ Fabric Loader i Fabric API 1.21.4)

STEROWANIE:
 Right Shift - menu NYLO (klik = wlacz modul, klik w nazwe = ustawienia, suwaki przeciagasz myszka)
 R - KillAura, G - AutoTrap
