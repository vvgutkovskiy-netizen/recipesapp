package com.example.recipesapp.data.storage

import android.content.Context
import eu.anifantakis.lib.ksafe.KSafe

private lateinit var appContext: Context

fun initAndroidContext(context: Context) {
    appContext = context.applicationContext
}

internal fun getAndroidContext(): Context = appContext

actual fun createKSafe(): KSafe = KSafe(appContext)