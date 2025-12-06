package com.sullivan496.apps.jstorm

import android.app.Activity
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.View.OnAttachStateChangeListener
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.sullivan496.apps.jstorm.navigation.Screens
import com.sullivan496.apps.jstorm.screen.flashlight.FlashlightScreen
import com.sullivan496.apps.jstorm.screen.settings.SettingsScreen
import com.sullivan496.apps.jstorm.ui.theme.FlameOnTheme
import java.util.function.Consumer

fun Activity.isBlurEnabled(): Boolean =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        windowManager.isCrossWindowBlurEnabled
    }
    else { false }


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContent {
            FlameOnTheme {
                MainNavContainer()
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            // Enable blur behind. This can also be done in xml with R.attr#windowBlurBehindEnabled
            window.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND);
//            setBlurBackground(true)

            // Register a listener to adjust window UI whenever window blurs are enabled/disabled
            setupWindowBlurListener();
//            updateWindowForBlurs(true)
        } else {
            // Window blurs are not available prior to Android S
            setBlurBackground(false)
//            updateWindowForBlurs(false /* blursEnabled */);
        }

//        overrideActivityTransition(OVERRIDE_TRANSITION_OPEN,0, 0)
        overridePendingTransition(0, 0)
    }

    fun setBlurBackground(isEnabled: Boolean) {
        if (isEnabled) {
            window.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
            window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
        }
        else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
            window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
        }
    }

    @RequiresApi(api = Build.VERSION_CODES.S)
    private fun setupWindowBlurListener() {
        val windowBlurEnabledListener: Consumer<Boolean> =
            Consumer { blursEnabled: Boolean -> this.updateWindowForBlurs(blursEnabled) }
        window.decorView.addOnAttachStateChangeListener(
            object : OnAttachStateChangeListener {
                override fun onViewAttachedToWindow(v: View) {
                    windowManager.addCrossWindowBlurEnabledListener(windowBlurEnabledListener)
                }

                override fun onViewDetachedFromWindow(v: View) {
                    windowManager.removeCrossWindowBlurEnabledListener(windowBlurEnabledListener)
                }
            })
    }

    private val mBackgroundBlurRadius = 80
//    private val mBlurBehindRadius = 20

//    // We set a different alpha depending on whether window blur is enabled or disabled
//    private val mWindowBackgroundAlphaWithBlur = 170
//    private val mWindowBackgroundAlphaNoBlur = 255
//
//    // Use a rectangular shape drawable for the window background. The outline of this drawable
//    // dictates the shape and rounded corners for the window background blur area.
//    private val mWindowBackgroundDrawable: Drawable? = null

    private fun updateWindowForBlurs(blursEnabled: Boolean) {
//        mWindowBackgroundDrawable?.alpha = if (blursEnabled && mBackgroundBlurRadius > 0) mWindowBackgroundAlphaWithBlur else mWindowBackgroundAlphaNoBlur
//        window.setDimAmount(if (blursEnabled && mBlurBehindRadius > 0) mDimAmountWithBlur else mDimAmountNoBlur)
//        window.setDimAmount(0.5f)
        window.setDimAmount(0f)
//        window.setDimAmount(if (blursEnabled && mBlurBehindRadius > 0) mDimAmountWithBlur else mDimAmountNoBlur)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            // Set the window background blur and blur behind radii
            window.setBackgroundBlurRadius(mBackgroundBlurRadius)
//            window.attributes.blurBehindRadius = mBlurBehindRadius
//            window.setAttributes(window.attributes)
        }
    }
}

@Composable
fun MainNavContainer() {
    val backStack = remember { mutableStateListOf<Any>(Screens.Flashlight) }

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = entryProvider {
            entry<Screens.Flashlight> {
                FlashlightScreen(backStack)
            }
            entry<Screens.Settings> {
                SettingsScreen(backStack)
            }
        }
    )
}