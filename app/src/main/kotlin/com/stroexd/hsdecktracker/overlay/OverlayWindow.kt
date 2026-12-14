package com.stroexd.hsdecktracker.overlay

import android.content.Context
import android.graphics.PixelFormat
import android.graphics.Rect
import android.os.Build
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

/**
 * 전체화면/플로팅 오버레이 윈도우 관리자.
 * 기본값 touchPassthrough = true로 설정해 터치 이벤트가 오버레이 밖 영역으로 통과하도록 합니다.
 */
class OverlayWindow(
    private val context: Context,
    private val windowType: Int = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
    private val onClose: () -> Unit = {},
    private val touchPassthrough: Boolean = false,
) {
    private val windowManager: WindowManager =
        context.getSystemService(Context.WINDOW_SERVICE) as WindowManager

    private val density: Float
        get() = context.resources.displayMetrics.density

    private var overlayView: View? = null
    private var layoutParams: WindowManager.LayoutParams? = null
    private var isAttached = false
    private var isShowing = false
    private var isCollapsed = false
    private var requiresTextInput = false
    private var offsetX = 0
    private var offsetY = 0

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
        val params = layoutParams ?: createLayoutParams(touchPassthrough, requiresTextInput).also {
            layoutParams = it
        }
        applyFlags(params, touchPassthrough, requiresTextInput)
        params.x = offsetX
        params.y = offsetY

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
        val params = layoutParams ?: return
        if (!isAttached) return
        applyFlags(params, enabled, requiresTextInput)
        windowManager.updateViewLayout(view, params)
    }

    fun close() {
        hide()
        onClose()
    }

    fun destroy() {
        val view = overlayView
        overlayView = null
        layoutParams = null
        isShowing = false
        if (view != null && isAttached) {
            runCatching { windowManager.removeView(view) }
        }
        isAttached = false
    }

    private fun computePanelSize(): DpSize {
        val metrics = context.resources.displayMetrics
        val screenWidthDp = metrics.widthPixels / density
        val screenHeightDp = metrics.heightPixels / density
        val widthDp = (screenWidthDp * 0.36f).coerceIn(220f, 360f)
        val heightDp = (screenHeightDp * 0.78f).coerceIn(240f, 720f)
        return DpSize(widthDp.dp, heightDp.dp)
    }

    private fun handleDrag(dx: Float, dy: Float) {
        val params = layoutParams ?: return
        val view = overlayView ?: return
        if (!isAttached) return

        offsetX += dx.roundToInt()
        offsetY += dy.roundToInt()
        params.x = offsetX
        params.y = offsetY
        windowManager.updateViewLayout(view, params)
    }

    private fun handleDragEnd() {
        val params = layoutParams ?: return
        val view = overlayView ?: return
        if (!isAttached) return

        val screenWidth = context.resources.displayMetrics.widthPixels
        val viewWidth = view.width.takeIf { it > 0 } ?: (260f * density).roundToInt()
        val centerX = offsetX + viewWidth / 2
        offsetX = if (centerX < screenWidth / 2) {
            0
        } else {
            (screenWidth - viewWidth).coerceAtLeast(0)
        }
        params.x = offsetX
        windowManager.updateViewLayout(view, params)
    }

    private fun handleCollapsedChange(collapsed: Boolean) {
        isCollapsed = collapsed
    }

    private fun handleTextInput(needsInput: Boolean) {
        requiresTextInput = needsInput
        val view = overlayView ?: return
        val params = layoutParams ?: return
        if (!isAttached) return
        applyFlags(params, touchPassthrough, requiresTextInput)
        windowManager.updateViewLayout(view, params)
    }

    private fun ensureView(): View {
        overlayView?.let { return it }
        return ComposeView(context).apply {
            setContent {
                OverlayContent(
                    panelSize = computePanelSize(),
                    onDrag = { dx, dy -> handleDrag(dx, dy) },
                    onDragEnd = { handleDragEnd() },
                    onCollapsedChange = { collapsed -> handleCollapsedChange(collapsed) },
                    onClose = { close() },
                    onTextInput = { needsInput -> handleTextInput(needsInput) },
                )
            }
        }.also {
            overlayView = it
        }
    }

    private fun createLayoutParams(passthrough: Boolean, needsInput: Boolean): WindowManager.LayoutParams {
        return WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            windowType,
            0,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = offsetX
            y = offsetY
            applyFlags(this, passthrough, needsInput)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }
    }

    private fun applyFlags(
        params: WindowManager.LayoutParams,
        passthrough: Boolean,
        needsInput: Boolean,
    ) {
        var flags = WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or
            WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH

        if (!needsInput) {
            flags = flags or WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
        }
        if (passthrough) {
            flags = flags or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
        }
        params.flags = flags
    }
}
