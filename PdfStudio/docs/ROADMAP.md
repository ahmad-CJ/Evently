# Roadmap

## Step 1 - Foundation (this commit)  [written, NOT yet compiled]
- [x] Gradle project, version catalog, Compose + Material 3 (dynamic color), EN/AR strings
- [x] Open PDFs via SAF + "Open with" from other apps (ACTION_VIEW), recent files
- [x] Viewer: vertical scroll, 2-finger pinch/pan zoom, night mode, page indicator, bitmap LRU cache
- [x] Tools: merge, extract pages, delete pages, rotate pages (PDFBox-Android), save via SAF
- [x] AdMob banner (Google TEST ids) on Home + Tools only

## Step 2 - Make the bootstrap solid
- [ ] Compile + fix on a real device; add the Gradle wrapper (Android Studio does it on first sync)
- [ ] UMP consent flow BEFORE MobileAds.initialize; Data Safety form
- [ ] Password-protected PDFs (prompt + PDFBox/PDFium open with password)
- [ ] Reorder-pages UI (thumbnails grid, drag & drop), merge ordering UI
- [ ] Images -> PDF, PDF -> images, compress
- [ ] Interstitial after completed tools (frequency capped)

## Step 3 - PDFium engine (NDK)
- [ ] Add PDFium prebuilt (BSD-3) + thin JNI wrapper behind PdfRenderEngine
- [ ] Tiled rendering (sharp at 5x zoom), text layer, search, selection
- [ ] Annotations (highlight/underline/strike/ink/notes) saved into the PDF

## Step 4 - TEXT EDITING (mandatory v1)
- [ ] Feasibility spike: edit text object in place (Latin)
- [ ] Replace-run with embedded Noto fonts
- [ ] Arabic shaping with HarfBuzz + RTL
- [ ] Images: replace/move/resize

## Step 5 - Scan + OCR + conversion
- [ ] CameraX scanner + edge detection; OCR (ML Kit/Tesseract ara+eng)
- [ ] PDF <-> Word/Excel/PPT best-effort; redaction; watermark; page numbers

## Before release
- [ ] Real applicationId, signing, real AdMob ids (replace test ids in app/build.gradle.kts), privacy policy URL
