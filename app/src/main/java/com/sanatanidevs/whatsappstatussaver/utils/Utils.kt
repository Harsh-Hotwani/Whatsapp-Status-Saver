package com.sanatanidevs.whatsappstatussaver.utils

import android.content.Context
import android.content.pm.PackageManager

fun isWhatsappInstalled(context: Context): Boolean {
    return try {
        context.packageManager.getPackageInfo(PACKAGE_WHATSAPP, 0)
        true
    } catch (e: PackageManager.NameNotFoundException) {
        false
    }
}

fun isWhatsappBusinessInstalled(context: Context): Boolean {
    return try {
        context.packageManager.getPackageInfo(PACKAGE_WHATSAPP_BUSINESS, 0)
        true
    } catch (e: PackageManager.NameNotFoundException) {
        false
    }
}