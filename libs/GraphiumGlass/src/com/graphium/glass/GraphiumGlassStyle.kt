/*
 * Copyright (C) 2026 GraphiumOS
 * SPDX-License-Identifier: Apache-2.0
 */

package com.graphium.glass

import android.content.ContentResolver
import android.provider.Settings

/**
 * The one stored value that decides whether glass is drawn and which look it uses.
 * Quick Settings tiles and the Settings page both write it, so they cannot disagree.
 */
object GraphiumGlassStyle {
    const val KEY = "graphium_glass_style"

    const val OFF = 0
    const val CLEAR = 1
    const val FROSTED = 2

    /** Frosted is on by default. */
    const val DEFAULT = FROSTED

    @JvmStatic
    fun get(resolver: ContentResolver): Int =
        Settings.Global.getInt(resolver, KEY, DEFAULT).coerceIn(OFF, FROSTED)

    @JvmStatic
    fun isOn(resolver: ContentResolver): Boolean = get(resolver) != OFF
}
