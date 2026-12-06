package dev.yourstream.desktop.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * How the Windows app's navigation looks (Settings → Appearance). Each style says how much room
 * it takes at the left, top and bottom, so pages lay out around it.
 */
enum class NavStyle(val label: String, val description: String, val start: Dp, val top: Dp, val bottom: Dp) {
    SIDEBAR("Floating sidebar", "A glass pill on the left; names on hover", 100.dp, 0.dp, 0.dp),
    SIDEBAR_LABELS("Sidebar with names", "A panel on the left with icons and names", 240.dp, 0.dp, 0.dp),
    TOP_BAR("Top bar", "A floating glass bar across the top", 40.dp, 96.dp, 0.dp),
    BOTTOM_DOCK("Bottom dock", "A floating glass dock at the bottom, like the phone app", 40.dp, 0.dp, 112.dp),
}

/** The page with the navigation over it, in [style], and the room it takes given to the page. */
@Composable
fun NavShell(
    style: NavStyle, destinations: List<NavDestination>, selected: Int, onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit,
) {
    CompositionLocalProvider(LocalNavInset provides style.start, LocalNavTop provides style.top, LocalNavBottom provides style.bottom) {
        Box(modifier.fillMaxSize()) {
            content()
            when (style) {
                NavStyle.SIDEBAR -> SideBar(destinations, selected, onSelect, Modifier.align(Alignment.CenterStart).padding(start = 16.dp))
                NavStyle.SIDEBAR_LABELS -> LabelledSideBar(destinations, selected, onSelect, Modifier.align(Alignment.CenterStart))
                NavStyle.TOP_BAR -> TopNavBar(destinations, selected, onSelect, Modifier.align(Alignment.TopCenter).padding(top = 18.dp))
                NavStyle.BOTTOM_DOCK -> BottomDock(destinations, selected, onSelect, Modifier.align(Alignment.BottomCenter).padding(bottom = 22.dp))
            }
        }
    }
}

/** A full-height panel: the name of the app, then each destination with its icon and name. */
@Composable
fun LabelledSideBar(destinations: List<NavDestination>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    val manga = LocalMangaStyle.current
    val bg = MaterialTheme.colorScheme.background
    val edge = if (manga) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = .08f)
    val edgeWidth = if (manga) 3.dp else 1.dp
    Column(
        modifier.width(224.dp).fillMaxHeight()
            .background(if (manga) MaterialTheme.colorScheme.surfaceContainer else bg.copy(alpha = .94f))
            .drawBehind { // an edge: an ink rule in the manga style, a hairline in the classic one
                drawRect(edge, topLeft = androidx.compose.ui.geometry.Offset(size.width - edgeWidth.toPx(), 0f),
                    size = androidx.compose.ui.geometry.Size(edgeWidth.toPx(), size.height))
            }
            .padding(horizontal = 16.dp, vertical = 28.dp).testTag("sidebar"),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Heading("YourStream", 26.sp, Modifier.padding(start = 10.dp, bottom = 22.dp))
        destinations.forEachIndexed { i, d ->
            val on = i == selected
            val hover = remember { MutableInteractionSource() }
            val hovered by hover.collectIsHoveredAsState()
            val shape = if (manga) MaterialTheme.shapes.small else RoundedCornerShape(14.dp)
            Row(
                Modifier.fillMaxWidth().then(if (on && manga) Modifier.inkPanel(shape, shadow = 2.dp) else Modifier).clip(shape)
                    .background(when { on -> MaterialTheme.colorScheme.primary; hovered -> MaterialTheme.colorScheme.onSurface.copy(alpha = .08f); else -> Color.Transparent })
                    .hoverable(hover).clickable { onSelect(i) }.padding(horizontal = 14.dp, vertical = 13.dp).testTag("nav:${d.label}"),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                val tint = if (on) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface.copy(alpha = .85f)
                Icon(d.icon, null, tint = tint)
                Text(d.label, color = tint, fontWeight = if (on) FontWeight.Bold else FontWeight.SemiBold, fontSize = 16.sp)
            }
        }
    }
}

/** A floating glass bar at the top: the app's initials, then each destination as icon + name. */
@Composable
fun TopNavBar(destinations: List<NavDestination>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    val manga = LocalMangaStyle.current
    val shape = if (manga) MaterialTheme.shapes.large else RoundedCornerShape(32.dp)
    Row(
        modifier.height(60.dp).glass(shape, alpha = .94f).padding(horizontal = 10.dp).testTag("sidebar"),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Heading("YS", 20.sp, Modifier.padding(horizontal = 12.dp))
        destinations.forEachIndexed { i, d -> BarItem(d, i == selected, vertical = false) { onSelect(i) } }
    }
}

/** A floating glass dock at the bottom, each destination as icon over name (like the phone app). */
@Composable
fun BottomDock(destinations: List<NavDestination>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    val manga = LocalMangaStyle.current
    val shape = if (manga) MaterialTheme.shapes.large else RoundedCornerShape(36.dp)
    Row(
        modifier.height(72.dp).glass(shape, alpha = .94f).padding(horizontal = 10.dp).testTag("sidebar"),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        destinations.forEachIndexed { i, d -> BarItem(d, i == selected, vertical = true) { onSelect(i) } }
    }
}

@Composable
private fun BarItem(d: NavDestination, on: Boolean, vertical: Boolean, onClick: () -> Unit) {
    val manga = LocalMangaStyle.current
    val hover = remember { MutableInteractionSource() }
    val hovered by hover.collectIsHoveredAsState()
    val shape = if (manga) MaterialTheme.shapes.small else if (vertical) RoundedCornerShape(26.dp) else CircleShape
    val tint = if (on) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface.copy(alpha = .85f)
    val m = Modifier.clip(shape)
        .background(when { on -> MaterialTheme.colorScheme.primary; hovered -> MaterialTheme.colorScheme.onSurface.copy(alpha = .10f); else -> Color.Transparent })
        .hoverable(hover).clickable(onClick = onClick).testTag("nav:${d.label}")
    if (vertical) Column(m.width(92.dp).padding(vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Icon(d.icon, null, tint = tint, modifier = Modifier.size(24.dp))
        Text(d.label, color = tint, fontSize = 12.sp, fontWeight = if (on) FontWeight.Bold else FontWeight.SemiBold)
    } else Row(m.height(44.dp).padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(d.icon, null, tint = tint, modifier = Modifier.size(20.dp))
        Text(d.label, color = tint, fontSize = 15.sp, fontWeight = if (on) FontWeight.Bold else FontWeight.SemiBold)
    }
}
