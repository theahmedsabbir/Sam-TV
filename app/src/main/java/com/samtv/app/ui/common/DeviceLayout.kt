package com.samtv.app.ui.common

import android.app.UiModeManager
import android.content.Context
import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

data class DeviceLayout(
    val isTelevision: Boolean,
    val screenPaddingH: Dp,
    val screenPaddingV: Dp,
    val movieGridColumns: Int,
    val categoryCardWidth: Dp,
)

@Composable
fun rememberDeviceLayout(): DeviceLayout {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    return remember(configuration.screenWidthDp, configuration.uiMode) {
        val isTv = context.isTelevisionDevice()
        if (isTv) {
            DeviceLayout(
                isTelevision = true,
                screenPaddingH = 48.dp,
                screenPaddingV = 28.dp,
                movieGridColumns = 5,
                categoryCardWidth = 220.dp,
            )
        } else {
            val narrow = configuration.screenWidthDp < 600
            DeviceLayout(
                isTelevision = false,
                screenPaddingH = if (narrow) 16.dp else 28.dp,
                screenPaddingV = if (narrow) 16.dp else 24.dp,
                movieGridColumns = if (narrow) 3 else 4,
                categoryCardWidth = if (narrow) 160.dp else 200.dp,
            )
        }
    }
}

fun Context.isTelevisionDevice(): Boolean {
    val uiMode = getSystemService(Context.UI_MODE_SERVICE) as? UiModeManager
    if (uiMode?.currentModeType == Configuration.UI_MODE_TYPE_TELEVISION) {
        return true
    }
    return packageManager.hasSystemFeature("android.software.leanback")
}
