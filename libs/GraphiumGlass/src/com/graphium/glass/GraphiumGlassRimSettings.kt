/*
 * Copyright (C) 2026 AxionOS
 * SPDX-License-Identifier: Apache-2.0
 */

package com.graphium.glass

import com.android.internal.graphics.drawable.GraphiumGlassCustomization

internal fun GraphiumGlassCustomization.State.resolveRim(requested: GraphiumGlassRim): GraphiumGlassRim =
    if (rim.enabled) GraphiumGlassRimSettings.resolve(rim) else requested

private object GraphiumGlassRimSettings {
    private var config: GraphiumGlassCustomization.Rim? = null
    private var style = GraphiumGlassRim.None

    @Synchronized
    fun resolve(value: GraphiumGlassCustomization.Rim): GraphiumGlassRim {
        if (config !== value) {
            style =
                GraphiumGlassRim(
                    enabled = value.enabled,
                    color = value.color,
                    strength = value.strength,
                    topAlpha = value.topAlpha,
                    bottomAlpha = value.bottomAlpha,
                    sideAlpha = value.sideAlpha,
                    edgeWidthDp = value.edgeWidthDp,
                    glowDepthDp = value.glowDepthDp,
                    glowAlpha = value.glowAlpha,
                    cornerWidthScale = value.cornerWidthScale,
                    cornerAlphaScale = value.cornerAlphaScale,
                    cornerTaperPower = value.cornerTaperPower,
                    style = value.style,
                    lightAngleDeg = value.lightAngleDeg,
                    lightIntensity = value.lightIntensity,
                    oppositeLightIntensity = value.oppositeLightIntensity,
                    lightAngleRange = value.lightAngleRange,
                    glassEdgeWidthDp = value.glassEdgeWidthDp,
                    glassEdgePower = value.glassEdgePower,
                )
            config = value
        }
        return style
    }
}
