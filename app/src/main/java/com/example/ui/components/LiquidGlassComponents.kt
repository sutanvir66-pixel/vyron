package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalVyronGlass
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusBlue
import com.example.ui.theme.StatusCrimson
import com.example.ui.theme.StatusEmerald
import com.example.ui.theme.StatusPurple
import com.example.ui.theme.StatusSlate
import com.example.ui.theme.VyronGold
import com.example.ui.theme.VyronMagenta
import com.example.ui.theme.VyronMagentaBright
import com.example.ui.theme.VyronMagentaDeep

@Composable
fun VyronSilkBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val glass = LocalVyronGlass.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(glass.bgTop, glass.bgMid, glass.bgBottom)
                )
            )
            .drawBehind {
                val w = size.width
                val h = size.height
                // Soft ambient liquid-glass orbs
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            glass.accentMagenta.copy(alpha = if (glass.isDark) 0.22f else 0.14f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.85f, h * 0.14f),
                        radius = w * 0.72f
                    ),
                    center = Offset(w * 0.85f, h * 0.14f),
                    radius = w * 0.72f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (glass.isDark) 0.05f else 0.55f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.22f, h * 0.36f),
                        radius = w * 0.60f
                    ),
                    center = Offset(w * 0.22f, h * 0.36f),
                    radius = w * 0.60f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            VyronMagentaBright.copy(alpha = if (glass.isDark) 0.14f else 0.11f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.14f, h * 0.78f),
                        radius = w * 0.62f
                    ),
                    center = Offset(w * 0.14f, h * 0.78f),
                    radius = w * 0.62f
                )

                // Flowing satin silk wave ribbons matching reference backdrop
                val ribbon1 = androidx.compose.ui.graphics.Path().apply {
                    moveTo(-w * 0.1f, h * 0.34f)
                    cubicTo(w * 0.25f, h * 0.22f, w * 0.68f, h * 0.44f, w * 1.1f, h * 0.28f)
                    lineTo(w * 1.1f, h * 0.52f)
                    cubicTo(w * 0.68f, h * 0.66f, w * 0.28f, h * 0.42f, -w * 0.1f, h * 0.56f)
                    close()
                }
                drawPath(
                    path = ribbon1,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (glass.isDark) 0.04f else 0.38f),
                            glass.accentMagenta.copy(alpha = if (glass.isDark) 0.08f else 0.09f)
                        )
                    )
                )

                val ribbon2 = androidx.compose.ui.graphics.Path().apply {
                    moveTo(-w * 0.1f, h * 0.68f)
                    cubicTo(w * 0.32f, h * 0.56f, w * 0.64f, h * 0.80f, w * 1.1f, h * 0.64f)
                    lineTo(w * 1.1f, h * 0.88f)
                    cubicTo(w * 0.65f, h * 0.98f, w * 0.30f, h * 0.78f, -w * 0.1f, h * 0.90f)
                    close()
                }
                drawPath(
                    path = ribbon2,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            glass.accentMagenta.copy(alpha = if (glass.isDark) 0.06f else 0.07f),
                            Color.White.copy(alpha = if (glass.isDark) 0.04f else 0.34f)
                        )
                    )
                )
            },
        content = content
    )
}

@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    elevated: Boolean = false,
    padding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val glass = LocalVyronGlass.current
    val shape = RoundedCornerShape(cornerRadius)
    val fill = if (elevated) glass.glassFillElevated else glass.glassFill
    val clickableMod = if (onClick != null) {
        Modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
    } else {
        Modifier
    }

    Surface(
        modifier = modifier
            .shadow(
                elevation = if (elevated) 14.dp else 8.dp,
                shape = shape,
                ambientColor = glass.shadowColor,
                spotColor = glass.shadowColor
            )
            .clip(shape)
            .then(clickableMod),
        shape = shape,
        color = fill,
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.verticalGradient(
                listOf(glass.glassBorder, glass.glassBorder.copy(alpha = 0.25f))
            )
        )
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        listOf(glass.glassSpecular.copy(alpha = 0.32f), Color.Transparent)
                    )
                )
                .padding(padding),
            content = content
        )
    }
}

@Composable
fun GlossyCapsuleButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    loading: Boolean = false,
    tag: String = ""
) {
    val shape = RoundedCornerShape(50)
    val bgBrush = if (enabled) {
        Brush.verticalGradient(
            listOf(Color(0xFFF43F8E), VyronMagenta, VyronMagentaDeep)
        )
    } else {
        Brush.horizontalGradient(listOf(StatusSlate.copy(alpha = 0.45f), StatusSlate.copy(alpha = 0.45f)))
    }
    Box(
        modifier = modifier
            .then(if (tag.isNotEmpty()) Modifier.testTag(tag) else Modifier)
            .minimumInteractiveComponentSize()
            .shadow(
                elevation = if (enabled) 12.dp else 0.dp,
                shape = shape,
                ambientColor = VyronMagenta.copy(alpha = 0.40f),
                spotColor = VyronMagenta.copy(alpha = 0.40f)
            )
            .clip(shape)
            .background(bgBrush)
            .drawBehind {
                if (enabled) {
                    drawRect(
                        brush = Brush.verticalGradient(
                            0f to Color.White.copy(alpha = 0.36f),
                            0.45f to Color.White.copy(alpha = 0.06f),
                            0.5f to Color.Transparent
                        )
                    )
                }
            }
            .border(1.dp, Color.White.copy(alpha = 0.50f), shape)
            .clickable(enabled = enabled && !loading, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 13.dp),
        contentAlignment = Alignment.Center
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = Color.White,
                strokeWidth = 2.dp
            )
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    text = text,
                    color = Color.White,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun StatusBadge(
    status: String,
    modifier: Modifier = Modifier
) {
    val (bg, fg) = when (status.uppercase()) {
        "ACTIVE", "VERIFIED", "COMPLETED", "PAID", "AVAILABLE", "CREDITED" ->
            StatusEmerald.copy(alpha = 0.16f) to StatusEmerald
        "APPROVED" ->
            StatusBlue.copy(alpha = 0.16f) to StatusBlue
        "PENDING", "PENDING_VERIFICATION", "PROCESSING" ->
            StatusAmber.copy(alpha = 0.18f) to Color(0xFFD97706)
        "UNDER_REVIEW", "BUSINESS_MEMBER" ->
            StatusPurple.copy(alpha = 0.16f) to StatusPurple
        "REJECTED", "FAILED", "SUSPENDED", "REVERSED", "CANCELLED", "EXPIRED" ->
            StatusCrimson.copy(alpha = 0.16f) to StatusCrimson
        else ->
            StatusSlate.copy(alpha = 0.16f) to StatusSlate
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = bg,
        border = BorderStroke(1.dp, fg.copy(alpha = 0.35f))
    ) {
        Text(
            text = status.replace('_', ' '),
            color = fg,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            maxLines = 1
        )
    }
}

@Composable
fun MetricGlassTile(
    label: String,
    value: String,
    icon: ImageVector,
    tint: Color = VyronMagenta,
    modifier: Modifier = Modifier
) {
    LiquidGlassCard(
        modifier = modifier,
        cornerRadius = 20.dp,
        padding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(tint.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = LocalVyronGlass.current.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = LocalVyronGlass.current.textSecondary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}
