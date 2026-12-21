/*
 * Copyright (C) 2025-2026 AxionOS
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.graphium.glass.domain.interactor

import android.content.Context
import android.os.Handler
import com.graphium.glass.GraphiumGlassStyle
import com.graphium.glass.data.repository.GraphiumGlassBackdropSettingsRepository
import com.graphium.glass.model.GraphiumGlassBackdropSettingsModel
import com.graphium.glass.model.GraphiumGlassBackdropSettingsSpec
import com.graphium.glass.model.GraphiumGlassBackdropSettingsSubscription
import com.android.internal.graphics.drawable.GraphiumGlassCustomization

internal class GraphiumGlassBackdropInteractor(
    context: Context,
    private val spec: GraphiumGlassBackdropSettingsSpec = GraphiumGlassBackdropSettingsSpec.system(),
) {
    private val appContext = context.applicationContext ?: context
    private val repository = GraphiumGlassBackdropSettingsRepository(appContext)
    private val customization = GraphiumGlassCustomization.getInstance(appContext)

    fun settings(): GraphiumGlassBackdropSettingsModel {
        val overrides = customization.state
        val maxRadius = spec.maxRadiusPx ?: maxBlurRadiusPx(appContext)
        val defaultRadius = spec.defaultRadiusPx ?: maxRadius
        val enabled = repository.globalBlurEnabled() && repository.settingEnabled(spec)
        if (!enabled) {
            return GraphiumGlassBackdropSettingsModel(
                enabled = false,
                blurRadiusPx = 0f,
                customization = overrides,
            )
        }
        val radius = repository.secureFloat(spec.radiusKey, defaultRadius)
        // Clear keeps the same controls but blurs less than Frosted.
        val styleScale =
            if (repository.glassStyle() == GraphiumGlassStyle.CLEAR) CLEAR_RADIUS_SCALE else 1f
        return GraphiumGlassBackdropSettingsModel(
            enabled = true,
            blurRadiusPx = overrides.resolveRadius(appContext, radius.sanitize(maxRadius)) * styleScale,
            customization = overrides,
        )
    }

    fun createSubscription(
        observeCustomization: Boolean = true,
        handler: Handler? = null,
        onSettingsChanged: () -> Unit,
    ): GraphiumGlassBackdropSettingsSubscription {
        val observerRepository = if (handler == null) repository
            else GraphiumGlassBackdropSettingsRepository(appContext, handler)
        return observerRepository.createSubscription(spec, observeCustomization, onSettingsChanged)
    }

    private fun Float.sanitize(maxRadius: Float): Float {
        val ceiling = if (maxRadius.isFinite() && maxRadius > 0f) maxRadius else 0f
        return if (isFinite()) coerceIn(0f, ceiling) else ceiling
    }

    companion object {
        private const val CLEAR_RADIUS_SCALE = 0.5f

        fun maxBlurRadiusPx(context: Context): Float {
            return GraphiumGlassBackdropSettingsRepository.maxBlurRadiusPx(context)
        }
    }
}
