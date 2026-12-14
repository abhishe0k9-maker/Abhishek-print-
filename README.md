# Aman Print (v2.0)

Free, ad-free Android app to print **photos, images, PDFs, and web pages** straight to your Wi-Fi / Wi-Fi Direct / USB printer.
No ads, no login/account, no tracking. Built and tested for the **HP Smart Tank 589** and compatible with most IPP-capable (driverless) printers.

> **Smart Dual-Network & Privacy:** Local printer jobs route directly over your Wi-Fi socket, while optional online tools (Web Print, URL Download, and GitHub Update Check) use your active internet connection — so 5G/4G stays usable even while connected to Wi-Fi Direct. Contains no ad or tracking libraries.

## Features

### Printing
- **Connections:** Wi-Fi, Wi-Fi Direct (`192.168.223.1`), and USB OTG with automatic printer discovery, saved printers, and auto-reconnect
- **Double-sided helpers:** Front (odd) pages, back (even) pages normal/reverse, and guided manual duplex (odd → flip → even)
- **Layout & control:** Page range (`1-5`, `1,3,7`), copies with collate/uncollate, reverse order, portrait/landscape, 2-in-1, 4-in-1, 6-in-1, 9-in-1, booklet, and 2×2 poster
- **Paper & ink:** A4, A5, Legal, 4×6, 5×7, and custom sheets; plain / glossy / matte / cardstock quality, ink saver, presets, and print history with one-tap reprint
- **Printer maintenance:** Live printer status, ink levels, built-in CMYK nozzle-check page, printhead cleaning guide, and HP EWS/WebScan with encrypted PIN auto-fill

### PDF & AI Studio Tools
- **Unlock Password PDF:** Automatically prompts for password on locked PDFs, opens them, and optionally saves an unlocked copy in Downloads
- **AI Background Cutout (ML Kit):** On-device person segmentation with feathered edges for Studio White, Passport Blue, Deep Blue, Red, or Gray backgrounds
- **AI OCR Text Scanner (Hindi + English):** Extract editable text from photos, scanned notes, or PDF pages — copy, share, or turn into a clean A4 print page
- **Page Manager:** Select All / None / Odd / Even / Invert, **Copy, Cut, Paste, Delete**, reorder, per-page rotate, and pinch-to-zoom preview
- **PDF utilities:** Save edited PDF, compress PDF (100 / 150 / 220 DPI), merge multiple PDFs, photos to PDF, and export PDF pages to JPG

### Web, QR & Photo Editing
- **Web & URL Print:** Built-in browser to capture and print webpages or admit cards, plus direct PDF/image URL download
- **Printable QR Studio:** Generate 300 DPI printable **UPI Payment QR posters**, **Wi-Fi Share QR cards**, and custom link/text QR posters
- **Photo & Page Editor:** Brightness, contrast, saturation, warmth, shadow fix, auto enhance, rotate, free crop, color-based background clean with strength slider, finger signature, text stamp, watermark, headers, and page numbers
- **Form & ID tools:** Compress photos under 50 / 100 / 200 KB, auto 2-in-1 ID card sheet (with number masking), custom passport photo sheets (1–30 photos), eSCL printer scan, full-res camera scan, and multi-page scan to PDF

### Convenience & Modern UI
- Animated Material UI with ripple/spring buttons, pulsing status indicator, dark mode, Hindi & English UI, Share / Open-with support, crash recovery, and **one-tap in-app GitHub update check**

## What it can NOT do (yet)
- Generative photo edits (such as changing clothes or AI face/style generation) are not included because they require heavy cloud/LLM models.

## How to get the app on your phone (no computer needed)
1. Open this repository on GitHub → **Releases** → **Aman Print (latest build)** (or tap **Check Update** inside the app).
2. Download **AmanPrint.apk** and tap it to install (allow "install unknown apps" if Android asks).
3. Every commit to `main` automatically builds a new APK via GitHub Actions. Because it uses a fixed signing key, updates install directly over the old version and keep your settings.

## First-time printer setup (Hinglish)
- **Home Wi-Fi:** Phone aur printer same Wi-Fi par hon → app kholein → **"Wi-Fi"** chunein. Printer apne aap mil jata hai; nahi mile toh header mein printer line par tap karke IP likhein.
- **Wi-Fi Direct:** Printer ka Wi-Fi Direct network phone mein connect karein → app mein **"Wi-Fi Direct"** chunein (IP `192.168.223.1`). Dual-network ki wajah se aapka 5G/4G internet bhi chalta rahega.
- **USB:** USB-OTG cable se printer jodein → **"USB OTG"** chunein → permission popup allow karein.

## Project structure
- `app/src/main/java/com/abhishek/smarttankpro/MainActivity.java` — Main UI, printing, scanning, AI/PDF, Web, and QR features
- `app/src/main/java/com/abhishek/smarttankpro/PrintSheets.java` — Memory-safe JPEG print sheets and pure-Java PDF writer
- `app/build.gradle` — Android config and libraries (PDFBox, ML Kit Segmentation & OCR, ZXing)
- `.github/workflows/main.yml` — Automated APK build and GitHub Release publishing
- `.github/aman-debug.keystore.b64` — Fixed debug signing key so updates install over old versions
