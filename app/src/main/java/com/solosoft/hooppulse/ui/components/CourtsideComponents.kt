package com.solosoft.hooppulse.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.solosoft.hooppulse.ui.theme.CourtsideColors
import com.solosoft.hooppulse.ui.theme.DisplayFont
import com.solosoft.hooppulse.ui.theme.UiFont

@Composable
fun CourtsidePanel(
    modifier: Modifier = Modifier,
    accentBorder: Color = CourtsideColors.ChalkBorder,
    backgroundColor: Color = CourtsideColors.SlateCard,
    cornerRadius: Dp = 14.dp,
    contentPadding: PaddingValues = PaddingValues(14.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(cornerRadius)
    Surface(
        modifier = modifier.then(
            if (onClick != null) Modifier.clip(shape).clickable(onClick = onClick) else Modifier
        ),
        shape = shape,
        color = backgroundColor,
        border = BorderStroke(1.dp, accentBorder),
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
}

enum class ButtonTone { PRIMARY, GOLD, SECONDARY, DANGER, GHOST }

@Composable
fun CourtsideButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tone: ButtonTone = ButtonTone.PRIMARY,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    compact: Boolean = false,
) {
    val shape = RoundedCornerShape(10.dp)
    val bgBrush = when (tone) {
        ButtonTone.PRIMARY -> Brush.horizontalGradient(listOf(CourtsideColors.BlazeOrange, Color(0xFFE05206)))
        ButtonTone.GOLD -> Brush.horizontalGradient(listOf(CourtsideColors.ScoreboardGold, Color(0xFFD99400)))
        ButtonTone.SECONDARY -> SolidColor(CourtsideColors.ElevatedSlate)
        ButtonTone.DANGER -> SolidColor(CourtsideColors.RimCrimson.copy(alpha = 0.18f))
        ButtonTone.GHOST -> SolidColor(Color.Transparent)
    }
    val borderColor = when (tone) {
        ButtonTone.PRIMARY -> Color(0xFFFF8F4D)
        ButtonTone.GOLD -> Color(0xFFFFD35C)
        ButtonTone.SECONDARY -> CourtsideColors.ChalkBorder
        ButtonTone.DANGER -> CourtsideColors.RimCrimson.copy(alpha = 0.6f)
        ButtonTone.GHOST -> CourtsideColors.SubtleBorder
    }
    val textColor = when (tone) {
        ButtonTone.PRIMARY -> Color.White
        ButtonTone.GOLD -> CourtsideColors.Obsidian
        ButtonTone.SECONDARY -> CourtsideColors.TextPrimary
        ButtonTone.DANGER -> Color(0xFFFCA5A5)
        ButtonTone.GHOST -> CourtsideColors.TextSecondary
    }

    Box(
        modifier = modifier
            .height(if (compact) 40.dp else 48.dp)
            .clip(shape)
            .background(bgBrush, alpha = if (enabled) 1f else 0.45f)
            .border(1.dp, borderColor.copy(alpha = if (enabled) 1f else 0.35f), shape)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = if (compact) 12.dp else 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = textColor, modifier = Modifier.size(if (compact) 16.dp else 18.dp))
                Spacer(Modifier.width(6.dp))
            }
            Text(
                text = label.uppercase(),
                fontFamily = DisplayFont,
                fontWeight = FontWeight.Bold,
                fontSize = if (compact) 14.sp else 16.sp,
                letterSpacing = 0.8.sp,
                color = textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun CourtsideSegmentedToggle(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val outerShape = RoundedCornerShape(10.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(outerShape)
            .background(CourtsideColors.InsetPanel)
            .border(1.dp, CourtsideColors.ChalkBorder, outerShape)
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        options.forEachIndexed { idx, label ->
            val selected = idx == selectedIndex
            val itemShape = RoundedCornerShape(8.dp)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(36.dp)
                    .clip(itemShape)
                    .background(if (selected) CourtsideColors.BlazeOrange else Color.Transparent)
                    .clickable { onSelect(idx) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label.uppercase(),
                    fontFamily = DisplayFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    letterSpacing = 0.7.sp,
                    color = if (selected) Color.White else CourtsideColors.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun CourtsideTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String = "",
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
) {
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(10.dp)
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(
            text = label.uppercase(),
            fontFamily = UiFont,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            letterSpacing = 0.8.sp,
            color = if (focused) CourtsideColors.BlazeOrange else CourtsideColors.TextSecondary,
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
                .clip(shape)
                .background(CourtsideColors.InsetPanel)
                .border(1.2.dp, if (focused) CourtsideColors.BlazeOrange else CourtsideColors.ChalkBorder, shape)
                .padding(horizontal = 12.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            if (value.isEmpty() && placeholder.isNotEmpty()) {
                Text(placeholder, color = CourtsideColors.TextMuted, fontSize = 14.sp, fontFamily = UiFont)
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                cursorBrush = SolidColor(CourtsideColors.BlazeOrange),
                textStyle = TextStyle(
                    fontFamily = UiFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = CourtsideColors.TextPrimary,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { focused = it.isFocused },
            )
        }
    }
}

@Composable
fun CourtsideTag(
    text: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(6.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(color.copy(alpha = 0.16f))
            .border(1.dp, color.copy(alpha = 0.55f), shape)
            .padding(horizontal = 7.dp, vertical = 2.dp),
    ) {
        Text(
            text = text.uppercase(),
            fontFamily = DisplayFont,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            letterSpacing = 0.8.sp,
            color = color,
            maxLines = 1,
        )
    }
}

@Composable
fun CourtsideDialog(
    title: String,
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        CourtsidePanel(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            accentBorder = CourtsideColors.BlazeOrange.copy(alpha = 0.55f),
            backgroundColor = CourtsideColors.SlateCard,
            cornerRadius = 16.dp,
            contentPadding = PaddingValues(18.dp),
        ) {
            Text(
                text = title.uppercase(),
                fontFamily = DisplayFont,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 22.sp,
                letterSpacing = 0.6.sp,
                color = CourtsideColors.TextPrimary,
            )
            Spacer(Modifier.height(14.dp))
            content()
        }
    }
}

data class NavTabItem(val id: String, val label: String, val icon: ImageVector)

@Composable
fun CourtsideNavBar(
    tabs: List<NavTabItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val dockShape = RoundedCornerShape(18.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .clip(dockShape)
            .background(Color(0xFF101726))
            .border(1.dp, CourtsideColors.ChalkBorder, dockShape)
            .padding(6.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        tabs.forEachIndexed { idx, tab ->
            val selected = idx == selectedIndex
            val pillShape = RoundedCornerShape(12.dp)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(pillShape)
                    .background(if (selected) CourtsideColors.BlazeOrange.copy(alpha = 0.18f) else Color.Transparent)
                    .border(
                        width = if (selected) 1.dp else 0.dp,
                        color = if (selected) CourtsideColors.BlazeOrange.copy(alpha = 0.65f) else Color.Transparent,
                        shape = pillShape,
                    )
                    .clickable { onSelect(idx) }
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Icon(
                    imageVector = tab.icon,
                    contentDescription = tab.label,
                    tint = if (selected) CourtsideColors.BlazeOrange else CourtsideColors.TextMuted,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = tab.label,
                    fontFamily = UiFont,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 11.sp,
                    color = if (selected) CourtsideColors.TextPrimary else CourtsideColors.TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
