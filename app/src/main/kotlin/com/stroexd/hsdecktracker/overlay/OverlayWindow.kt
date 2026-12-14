package com.stroexd.hsdecktracker.overlay

import android.content.Context
import android.graphics.PixelFormat
import android.os.Build
import android.view.Gravity
import android.view.View
import android.view.WindowManager

/**
 * 전체화면 오버레이 윈도우 관리자.
 * touchPassthrough = true 일 때 화면 터치가 오버레이 아래 앱(게임)으로 그대로 통과합니다.
 */
class OverlayWindow(
    private val context: Context,
    private val touchPassthrough: Boolean = true
) {
    private val windowManager: WindowManager =
        context.getSystemService(Context.WINDOW_SERVICE) as WindowManager

    private var overlayView: View? = null
    private var isAttached: Boolean = false

    fun show(contentView: View) {
        if (isAttached) {
            updateContent(contentView)
            return
        }

        val layoutType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            layoutType,
            buildFlags(touchPassthrough),
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }

        overlayView = contentView
        windowManager.addView(contentView, params)
        isAttached = true
    }

    fun updateContent(contentView: View) {
        if (!isAttached) {
            show(contentView)
            return
        }
        overlayView?.let { oldView ->
            windowManager.removeViewImmediate(oldView)
        }
        val params = createLayoutParams(touchPassthrough)
        overlayView = contentView
        windowManager.addView(contentView, params)
    }

    fun setTouchPassthrough(enabled: Boolean) {
        val currentView = overlayView ?: return
        if (!isAttached) return
        val params = createLayoutParams(enabled)
        windowManager.updateViewLayout(currentView, params)
    }

    fun dismiss() {
        val currentView = overlayView ?: return
        if (isAttached) {
            windowManager.removeView(currentView)
            isAttached = false
        }
        overlayView = null
    }

    private fun createLayoutParams(passthrough: Boolean): WindowManager.LayoutParams {
        val layoutType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        return WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            layoutType,
            buildFlags(passthrough),
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }
    }

    private fun buildFlags(passthrough: Boolean): Int {
        var flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS

        if (passthrough) {
            // 터치 이벤트를 오버레이가 소비하지 않고 아래 화면으로 통과시킴
            flags = flags or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
        }
        return flags
    }
}
