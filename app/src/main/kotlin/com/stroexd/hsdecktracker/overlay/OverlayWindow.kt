package com.stroexd.hsdecktracker.overlay

import android.content.Context
import android.graphics.PixelFormat
import android.graphics.Rect
import android.os.Build
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import androidx.compose.ui.platform.ComposeView

/**
 * 전체화면 오버레이 윈도우 관리자.
 * 기본값 touchPassthrough = true로 설정해 화면 터치가 뒤쪽 화면으로 그대로 통과합니다.
 */
class OverlayWindow(
    private val context: Context,
    private val windowType: Int = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
    private val onClose: () -> Unit = {},
    private val touchPassthrough: Boolean = true,
) {
    private val windowManager: WindowManager =
        context.getSystemService(Context.WINDOW_SERVICE) as WindowManager

    private var overlayView: View? = null
    private var isAttached = false
    private var isShowing = false

    val bounds: Rect?
        get() {
            val view = overlayView ?: return null
            if (!isAttached || !isShowing || view.visibility != View.VISIBLE) return null
            val loc = IntArray(2)
            view.getLocationOnScreen(loc)
            return Rect(loc[0], loc[1], loc[0] + view.width, loc[1] + view.height)
        }

    fun show() {
        val view = ensureView()
        val params = createLayoutParams(touchPassthrough)
        if (!isAttached) {
            windowManager.addView(view, params)
            isAttached = true
        } else {
            windowManager.updateViewLayout(view, params)
        }
        view.visibility = View.VISIBLE
        isShowing = true
    }

    fun hide() {
        val view = overlayView ?: return
        view.visibility = View.GONE
        isShowing = false
    }

    fun setTouchPassthrough(enabled: Boolean) {
        val view = overlayView ?: return
        if (!isAttached) return
        windowManager.updateViewLayout(view, createLayoutParams(enabled))
    }

    fun close() {
        hide()
        onClose()
    }

    fun destroy() {
        val view = overlayView
        overlayView = null
        isShowing = false
        if (view != null && isAttached) {
            runCatching { windowManager.removeView(view) }
        }
        isAttached = false
    }

    private fun ensureView(): View {
        overlayView?.let { return it }
        return ComposeView(context).apply {
            setContent {
                OverlayContent(onClose = { close() })
            }
        }.also {
            overlayView = it
        }
    }

    private fun createLayoutParams(passthrough: Boolean): WindowManager.LayoutParams {
        var flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS

        if (passthrough) {
            flags = flags or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
        }

        return WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            windowType,
            flags,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }
    }
}
