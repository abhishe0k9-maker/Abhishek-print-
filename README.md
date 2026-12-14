# Aman Print

Free Android app to print **photos, images and PDFs** straight to your Wi-Fi / Wi-Fi Direct / USB printer.
No ads, no account, no cloud. Everything happens on your phone. Built and tested for the **HP Smart Tank 589**
and should work with most IPP-capable (driverless) printers.

> The app asks for the internet permission only to talk to your printer on your local Wi-Fi.
> It contains no ad or tracking libraries.

## Features

**Printing**
- Wi-Fi, Wi-Fi Direct and USB OTG connection, automatic printer discovery, saved printers
- Double-sided helpers: front (odd) pages, back (even) pages normal / reverse, and guided manual duplex (odd, flip, even)
- Page range (`1-5`, `1,3,7`), copies with collate, reverse order, portrait / landscape
- 2-in-1, 4-in-1, 6-in-1, 9-in-1, booklet, 2x2 poster
- Paper sizes: A4, A5, Legal, 4x6, 5x7 and custom sheets; plain / glossy / matte quality, ink saver
- Presets and print history with one-tap reprint
- Live printer status, ink levels, nozzle-check page, cleaning help

**Pages (PDF)**
- Page Manager: select All / None / Odd / Even / Invert, **Copy, Cut, Paste, Delete**, reorder, rotate, zoom
- Save the edited PDF, compress PDF, merge PDFs, photos to PDF, PDF pages to JPG

**Photo and page editing**
- Brightness, contrast, colour, warmth, shadow fix, auto enhance, rotate, free crop
- Background clean / change (white, blue, red, gray) with an adjustable strength slider
- Sign with your finger, add text, watermark, header and page numbers
- Compress a photo to under 50 / 100 / 200 KB
- Printer scan (eSCL), WebScan, camera scan, multi-page scan to one PDF
- ID card (front + back on one sheet, with number masking) and passport photo sheets

**Convenience**
- Open files from other apps (Share / Open with), Hindi and English UI, dark mode, crash recovery

## What it can NOT do (yet)
- Background removal is colour based, so it works best on plain backgrounds. It is not AI cut-out.
- Changing clothes or other generative photo edits need an AI model that is too big to run offline in this app.

## How to get the app on your phone (no computer needed)
1. Open this repository on GitHub -> **Releases** -> **Aman Print (latest build)**.
2. Download **AmanPrint.apk** and tap it to install (allow "install unknown apps" if Android asks).
3. Every time you commit a change to `main`, GitHub builds a new APK automatically (Actions tab -> *Build Android APK*).
   The new APK installs over the old one and keeps your settings.

## First-time printer setup (Hinglish)
- **Home Wi-Fi:** phone aur printer same Wi-Fi par hon -> app khole -> "Wi-Fi" chunein. Printer apne aap mil jata hai, nahi mile to header me printer line par tap karke IP likhein.
- **Wi-Fi Direct:** printer ka Wi-Fi Direct network phone me connect karein -> app me "Wi-Fi Direct" chunein (IP 192.168.223.1).
- **USB:** USB-OTG cable se printer jodein -> "USB OTG" chunein -> permission popup allow karein.

## Project structure
- `app/src/main/java/com/abhishek/smarttankpro/MainActivity.java` - the whole app screen and logic
- `app/src/main/java/com/abhishek/smarttankpro/PrintSheets.java` - memory-safe print sheets and PDF writer
- `.github/workflows/main.yml` - builds the APK and publishes it under Releases
- `.github/aman-debug.keystore.b64` - fixed debug signing key so updates install over old versions
