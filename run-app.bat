@echo off
setlocal
cd /d %~dp0
if exist out rmdir /s /q out
mkdir out
javac -d out src\com\lpfinder\Main.java src\com\lpfinder\config\AppConfig.java src\com\lpfinder\model\AppState.java src\com\lpfinder\model\PetReport.java src\com\lpfinder\model\PetStatus.java src\com\lpfinder\model\Sighting.java src\com\lpfinder\model\UserProfile.java src\com\lpfinder\repository\JdbcPetDataStore.java src\com\lpfinder\repository\JsonPetDataStore.java src\com\lpfinder\repository\PetDataStore.java src\com\lpfinder\service\LostPetFinderService.java src\com\lpfinder\ui\ConsoleUI.java src\com\lpfinder\ui\DesktopAppFrame.java src\com\lpfinder\util\Ansi.java src\com\lpfinder\util\SimpleJson.java
if errorlevel 1 (
  echo.
  echo Build failed. Please check that the JDK is installed.
  pause
  exit /b 1
)
start "" javaw -cp out com.lpfinder.Main
exit /b 0
