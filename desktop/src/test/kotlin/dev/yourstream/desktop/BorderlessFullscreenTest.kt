package dev.yourstream.desktop

import com.sun.jna.Native
import com.sun.jna.platform.win32.User32
import com.sun.jna.platform.win32.WinDef
import com.sun.jna.platform.win32.WinUser
import org.junit.Assume.assumeFalse
import org.junit.Assume.assumeTrue
import org.junit.Test
import java.awt.Frame
import java.awt.GraphicsEnvironment
import javax.swing.JFrame
import javax.swing.SwingUtilities
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Fullscreen on Windows with a real window (runs on the Windows CI machine; skipped elsewhere):
 * no border, the whole monitor, an ordinary window (not Java's exclusive fullscreen, which Windows
 * minimises when the Windows key is pressed), and back to exactly what it was, maximised included.
 */
class BorderlessFullscreenTest {
    private fun onEdt(block: () -> Unit) = SwingUtilities.invokeAndWait(block)
    private fun hwnd(f: Frame) = WinDef.HWND(Native.getComponentPointer(f))
    private fun rect(f: Frame) = WinDef.RECT().also { User32.INSTANCE.GetWindowRect(hwnd(f), it) }
    private fun style(f: Frame) = User32.INSTANCE.GetWindowLong(hwnd(f), -16)
    private fun monitor(f: Frame) = WinUser.MONITORINFO().also { User32.INSTANCE.GetMonitorInfo(User32.INSTANCE.MonitorFromWindow(hwnd(f), 2), it) }.rcMonitor
    private fun settle() { Thread.sleep(300); onEdt {} }

    @Test
    fun coversTheMonitorWithoutABorderAndComesBack() {
        assumeTrue("Windows only", AppPaths.isWindows)
        assumeFalse("needs a desktop", GraphicsEnvironment.isHeadless())
        lateinit var frame: JFrame
        onEdt { frame = JFrame("fullscreen test").apply { setSize(800, 600); setLocation(100, 100); isVisible = true } }
        try {
            settle()
            val before = rect(frame); val beforeStyle = style(frame)
            assertTrue(beforeStyle and 0x00C00000 != 0, "a normal window has a caption")
            var ok = false
            onEdt { ok = BorderlessFullscreen.enter(frame) }
            settle()
            assertTrue(ok)
            val m = monitor(frame); val r = rect(frame)
            assertEquals(listOf(m.left, m.top, m.right, m.bottom), listOf(r.left, r.top, r.right, r.bottom), "covers the monitor")
            assertEquals(0, style(frame) and 0x00C00000, "no caption")
            assertFalse(GraphicsEnvironment.getLocalGraphicsEnvironment().screenDevices.any { it.fullScreenWindow == frame }, "not Java's exclusive fullscreen")
            onEdt { BorderlessFullscreen.exit(frame) }
            settle()
            val after = rect(frame)
            assertEquals(listOf(before.left, before.top, before.right, before.bottom), listOf(after.left, after.top, after.right, after.bottom), "back where it was")
            assertEquals(beforeStyle, style(frame))

            // A maximised window comes back maximised.
            onEdt { frame.extendedState = Frame.MAXIMIZED_BOTH }
            settle()
            onEdt { BorderlessFullscreen.enter(frame) }
            settle()
            assertEquals(0, frame.extendedState and Frame.MAXIMIZED_BOTH, "not maximised while fullscreen")
            onEdt { BorderlessFullscreen.exit(frame) }
            settle()
            assertEquals(Frame.MAXIMIZED_BOTH, frame.extendedState and Frame.MAXIMIZED_BOTH, "maximised again")
        } finally {
            onEdt { frame.dispose() }
        }
    }
}
