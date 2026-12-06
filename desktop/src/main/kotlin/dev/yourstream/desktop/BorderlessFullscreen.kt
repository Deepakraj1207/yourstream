package dev.yourstream.desktop

import com.sun.jna.Native
import com.sun.jna.platform.win32.User32
import com.sun.jna.platform.win32.WinDef
import com.sun.jna.platform.win32.WinUser
import java.awt.Frame

/**
 * Fullscreen on Windows the way browsers and VLC do it: the window loses its border and covers its
 * monitor, and stays an ordinary window.
 *
 * Compose's own fullscreen uses Java's *exclusive* fullscreen (`GraphicsDevice.setFullScreenWindow`)
 * on Windows, and Windows minimises an exclusive-fullscreen window as soon as it loses focus: the
 * Windows key, Alt+Tab or a notification put the player away. A borderless window that covers the
 * monitor does not lose its place: the Start menu opens over it, and the video is still there after.
 *
 * Win32 through JNA (shipped with vlcj): the window's caption and sizing border are taken out of its
 * style and it is moved over the monitor; leaving restores the style, the exact rectangle, and the
 * maximised state it had.
 */
internal object BorderlessFullscreen {
    /** Only Windows; elsewhere Compose's fullscreen is fine (macOS: its own fullscreen space). */
    val supported: Boolean = AppPaths.isWindows

    private class Saved(val style: Int, val left: Int, val top: Int, val right: Int, val bottom: Int, val maximized: Boolean)
    private var saved: Saved? = null

    val active: Boolean get() = saved != null

    /** Makes [frame] cover its monitor without a border. False when it could not (the caller falls back). */
    fun enter(frame: Frame): Boolean {
        if (!supported) return false
        if (saved != null) return true
        return runCatching {
            val user = User32.INSTANCE
            val hwnd = WinDef.HWND(Native.getComponentPointer(frame))
            val maximized = frame.extendedState and Frame.MAXIMIZED_BOTH == Frame.MAXIMIZED_BOTH
            // A maximised window would stay "maximised" under the new size: restore it first, so the
            // rectangle saved below is the one to come back to (then maximised again).
            if (maximized) frame.extendedState = Frame.NORMAL
            val style = user.GetWindowLong(hwnd, GWL_STYLE)
            val rect = WinDef.RECT().also { user.GetWindowRect(hwnd, it) }
            val info = WinUser.MONITORINFO()
            user.GetMonitorInfo(user.MonitorFromWindow(hwnd, MONITOR_DEFAULTTONEAREST), info)
            user.SetWindowLong(hwnd, GWL_STYLE, style and (WS_CAPTION or WS_THICKFRAME).inv())
            val m = info.rcMonitor
            user.SetWindowPos(hwnd, null, m.left, m.top, m.right - m.left, m.bottom - m.top, SWP_FRAMECHANGED or SWP_NOZORDER or SWP_NOOWNERZORDER)
            saved = Saved(style, rect.left, rect.top, rect.right, rect.bottom, maximized)
            true
        }.getOrDefault(false)
    }

    /** Back to the window it was: border, size, place, maximised or not. */
    fun exit(frame: Frame) {
        val s = saved ?: return
        saved = null
        runCatching {
            val user = User32.INSTANCE
            val hwnd = WinDef.HWND(Native.getComponentPointer(frame))
            user.SetWindowLong(hwnd, GWL_STYLE, s.style)
            user.SetWindowPos(hwnd, null, s.left, s.top, s.right - s.left, s.bottom - s.top, SWP_FRAMECHANGED or SWP_NOZORDER or SWP_NOOWNERZORDER)
            if (s.maximized) frame.extendedState = Frame.MAXIMIZED_BOTH
        }
    }

    // winuser.h
    private const val GWL_STYLE = -16
    private const val WS_CAPTION = 0x00C00000
    private const val WS_THICKFRAME = 0x00040000
    private const val SWP_NOZORDER = 0x0004
    private const val SWP_FRAMECHANGED = 0x0020
    private const val SWP_NOOWNERZORDER = 0x0200
    private const val MONITOR_DEFAULTTONEAREST = 2
}
