package com.solosoft.hooppulse.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.solosoft.hooppulse.data.CourtGeometry
import com.solosoft.hooppulse.data.PlayEvent
import com.solosoft.hooppulse.ui.theme.CourtsideColors

@Composable
fun HalfCourtCanvas(
    shots: List<PlayEvent>,
    modifier: Modifier = Modifier,
    interactive: Boolean = false,
    onCourtTap: ((Float, Float) -> Unit)? = null,
) {
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(CourtGeometry.ASPECT_RATIO)
            .clip(shape)
            .border(1.5.dp, CourtsideColors.ChalkBorder, shape),
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (interactive && onCourtTap != null) {
                        Modifier.pointerInput(Unit) {
                            detectTapGestures { offset ->
                                val nx = (offset.x / size.width).coerceIn(0.02f, 0.98f)
                                val ny = (offset.y / size.height).coerceIn(0.04f, 0.96f)
                                onCourtTap(nx, ny)
                            }
                        }
                    } else Modifier
                ),
        ) {
            val w = size.width
            val h = size.height

            // Dark-styled arena hardwood planks (rich, readable against dark UI)
            val plankCount = 12
            val plankW = w / plankCount
            for (i in 0 until plankCount) {
                val baseColor = if (i % 2 == 0) Color(0xFF2B221B) else Color(0xFF251D17)
                drawRect(
                    color = baseColor,
                    topLeft = Offset(i * plankW, 0f),
                    size = Size(plankW + 1f, h),
                )
            }

            val lineCol = Color(0xFFE2C9A8).copy(alpha = 0.72f)
            val strokeThin = Stroke(width = 2.2.dp.toPx())
            val strokeMed = Stroke(width = 2.8.dp.toPx())

            // Painted Key / Lane
            val keyLeft = w * CourtGeometry.PAINT_LEFT
            val keyRight = w * CourtGeometry.PAINT_RIGHT
            val keyBottom = h * CourtGeometry.PAINT_BOTTOM
            drawRect(
                color = CourtsideColors.HardwoodPaint.copy(alpha = 0.36f),
                topLeft = Offset(keyLeft, 0f),
                size = Size(keyRight - keyLeft, keyBottom),
            )
            drawRect(
                color = lineCol,
                topLeft = Offset(keyLeft, 0f),
                size = Size(keyRight - keyLeft, keyBottom),
                style = strokeMed,
            )

            // Free-throw circle
            val ftRadius = (keyRight - keyLeft) / 2f
            drawArc(
                color = lineCol,
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(keyLeft, keyBottom - ftRadius),
                size = Size(ftRadius * 2f, ftRadius * 2f),
                style = strokeThin,
            )
            drawArc(
                color = lineCol.copy(alpha = 0.35f),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(keyLeft, keyBottom - ftRadius),
                size = Size(ftRadius * 2f, ftRadius * 2f),
                style = strokeThin,
            )

            // 3-Point corner straight lines + mathematically exact seamless arc
            val cLeft = w * CourtGeometry.CORNER_LEFT_X
            val cRight = w * CourtGeometry.CORNER_RIGHT_X
            val rimCenter = Offset(w * CourtGeometry.RIM_X, h * CourtGeometry.RIM_Y)
            // Circular arc in pixel space matching CourtGeometry.THREE_ARC_RADIUS
            val arcRadiusPx = h * CourtGeometry.THREE_ARC_RADIUS
            val halfSpanX = ((cRight - cLeft) / 2f).coerceAtMost(arcRadiusPx * 0.96f)
            val cosTheta = (halfSpanX / arcRadiusPx).coerceIn(0f, 1f)
            val joinRad = kotlin.math.acos(cosTheta.toDouble())
            val joinAngleDeg = Math.toDegrees(joinRad).toFloat()
            val arcJoinY = rimCenter.y + (arcRadiusPx * kotlin.math.sin(joinRad)).toFloat()
            val leftLineX = rimCenter.x - halfSpanX
            val rightLineX = rimCenter.x + halfSpanX

            drawLine(lineCol, Offset(leftLineX, 0f), Offset(leftLineX, arcJoinY), strokeWidth = 2.8.dp.toPx())
            drawLine(lineCol, Offset(rightLineX, 0f), Offset(rightLineX, arcJoinY), strokeWidth = 2.8.dp.toPx())
            drawArc(
                color = lineCol,
                startAngle = joinAngleDeg,
                sweepAngle = 180f - (joinAngleDeg * 2f),
                useCenter = false,
                topLeft = Offset(rimCenter.x - arcRadiusPx, rimCenter.y - arcRadiusPx),
                size = Size(arcRadiusPx * 2f, arcRadiusPx * 2f),
                style = strokeMed,
            )

            // Restricted area arc
            val raRadius = w * 0.085f
            drawArc(
                color = lineCol,
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(rimCenter.x - raRadius, rimCenter.y - raRadius * 0.4f),
                size = Size(raRadius * 2f, raRadius * 2f),
                style = strokeThin,
            )

            // Backboard & Orange Rim
            drawLine(
                color = Color.White,
                start = Offset(rimCenter.x - w * 0.07f, h * 0.08f),
                end = Offset(rimCenter.x + w * 0.07f, h * 0.08f),
                strokeWidth = 3.5.dp.toPx(),
                cap = StrokeCap.Round,
            )
            drawCircle(
                color = CourtsideColors.BlazeOrange,
                radius = 7.dp.toPx(),
                center = rimCenter,
                style = Stroke(width = 2.8.dp.toPx()),
            )

            // Half-court center circle arc at bottom
            val midRadius = w * 0.14f
            drawArc(
                color = lineCol.copy(alpha = 0.5f),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(w / 2f - midRadius, h - midRadius),
                size = Size(midRadius * 2f, midRadius * 2f),
                style = strokeThin,
            )

            // Plot shots
            for (shot in shots) {
                val sx = (shot.courtX ?: continue) * w
                val sy = (shot.courtY ?: continue) * h
                if (shot.type.isMade) {
                    drawCircle(
                        color = CourtsideColors.SwishEmerald.copy(alpha = 0.28f),
                        radius = 11.dp.toPx(),
                        center = Offset(sx, sy),
                    )
                    drawCircle(
                        color = CourtsideColors.SwishEmerald,
                        radius = 6.dp.toPx(),
                        center = Offset(sx, sy),
                    )
                    drawCircle(
                        color = Color.White,
                        radius = 6.dp.toPx(),
                        center = Offset(sx, sy),
                        style = Stroke(width = 1.4.dp.toPx()),
                    )
                } else {
                    val arm = 5.5.dp.toPx()
                    val xStroke = 2.5.dp.toPx()
                    drawLine(CourtsideColors.RimCrimson, Offset(sx - arm, sy - arm), Offset(sx + arm, sy + arm), strokeWidth = xStroke, cap = StrokeCap.Round)
                    drawLine(CourtsideColors.RimCrimson, Offset(sx + arm, sy - arm), Offset(sx - arm, sy + arm), strokeWidth = xStroke, cap = StrokeCap.Round)
                }
            }
        }
    }
}
