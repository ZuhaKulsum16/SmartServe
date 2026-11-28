
@echo on
cd /d "%~dp0"

echo Starting SmartServe...
java -cp ".;lib\mysql-connector-j-26.10.0.jar" RestaurantApp

echo.
echo SmartServe stopped. Check any error above.
pause
