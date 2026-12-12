package com.rooted.app.core.design

import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.platform.LocalContext

object RootedMotion {
    const val durationShort = 150
    const val durationMedium = 250
    const val durationLong = 400

    val standard = CubicBezierEasing(0.2f, 0f, 0f, 1f)
    val emphasizedDecelerate = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)
}

@Composable
fun rememberReducedMotion(): Boolean {
    val context = LocalContext.current
    val contentResolver = context.contentResolver
    var animatorScale by remember {
        mutableStateOf(
            try {
                Settings.Global.getFloat(
                    contentResolver,
                    Settings.Global.ANIMATOR_DURATION_SCALE,
                    1f
                )
            } catch (e: Exception) {
                1f
            }
        )
    }

    DisposableEffect(contentResolver) {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                super.onChange(selfChange)
                animatorScale = try {
                    Settings.Global.getFloat(
                        contentResolver,
                        Settings.Global.ANIMATOR_DURATION_SCALE,
                        1f
                    )
                } catch (e: Exception) {
                    1f
                }
            }
        }
        try {
            contentResolver.registerContentObserver(
                Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE),
                false,
                observer
            )
        } catch (e: Exception) {
            // ignore
        }
        onDispose {
            try {
                contentResolver.unregisterContentObserver(observer)
            } catch (e: Exception) {
                // ignore
            }
        }
    }

    return animatorScale == 0f
}