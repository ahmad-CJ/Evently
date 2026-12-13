package com.example.pdfstudio

import android.app.Application
import com.google.android.gms.ads.MobileAds
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader

class PdfStudioApp : Application() {
    override fun onCreate() {
        super.onCreate()
        PDFBoxResourceLoader.init(applicationContext)
        // TODO: initialize only AFTER UMP consent is gathered (see docs/ROADMAP.md).
        Thread { MobileAds.initialize(this) }.start()
    }
}
