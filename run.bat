@echo off
title Kutuphane Projesi Baslatiliyor...
color 0A

echo ==========================================
echo        KUTUPHANE YONETIM SISTEMI
echo ==========================================
echo.
echo [1/2] Proje derleniyor (Compiling)...
cd src
javac -encoding UTF-8 -cp ".;../lib/*" Main.java

if %errorlevel% neq 0 (
    color 0C
    echo.
    echo [HATA] Derleme sirasinda hata olustu!
    echo Lutfen kodunuzu kontrol edin.
    pause
    exit /b
)

echo [OK] Derleme basarili.
echo.
echo [2/2] Uygulama arkaplanda aciliyor...
echo.
echo Cmd penceresi kapaniyor...

REM "start" komutu bagimsiz baslatir, "javaw" konsol penceresi acmaz.
start javaw -cp ".;../lib/*" Main

exit
