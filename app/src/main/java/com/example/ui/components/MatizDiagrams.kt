package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DiagramType
import com.example.ui.theme.MonoFontFamily

@Composable
fun MatizDiagramView(diagramType: DiagramType, modifier: Modifier = Modifier) {
    if (diagramType == DiagramType.NONE) return

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            when (diagramType) {
                DiagramType.FUSES -> FuseBoxDiagram()
                DiagramType.BULBS -> BulbsDiagram()
                DiagramType.WHEEL -> WheelDiagram()
                DiagramType.IGNITION -> IgnitionDiagram()
                DiagramType.NONE -> Unit
            }
        }
    }
}

private data class FuseItem(val label: String, val bg: Color, val border: Color)

@Composable
private fun FuseBoxDiagram() {
    val items = listOf(
        FuseItem("Ef1 50A (ABS)", Color(0xFFFFEBEE), Color(0xFFE53935)),
        FuseItem("Ef2 40A (Kabina)", Color(0xFFFFF3E0), Color(0xFFFB8C00)),
        FuseItem("Ef3 10A (Pumpa)", Color(0xFFFFEBEE), Color(0xFFE53935)),
        FuseItem("Ef4 10A (Injektori)", Color(0xFFFFEBEE), Color(0xFFE53935)),
        FuseItem("Ef8-11 10A (Svjetla)", Color(0xFFE3F2FD), Color(0xFF1E88E5)),
        FuseItem("Ef14 10A (Klima)", Color(0xFFE0F7FA), Color(0xFF00ACC1)),
        FuseItem("Ef15 30A (Ventilator)", Color(0xFFE8F5E9), Color(0xFF43A047)),
        FuseItem("Ef19 15A (ECM)", Color(0xFFE0F2F1), Color(0xFF00897B))
    )

    Text(
        text = "Shema kutije osigurača u motoru (Ef1–Ef20)",
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface
    )
    Spacer(modifier = Modifier.height(8.dp))

    items.chunked(2).forEach { rowItems ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            rowItems.forEach { item ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(item.bg, RoundedCornerShape(8.dp))
                        .border(1.5.dp, item.border, RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = item.label,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.5.sp,
                        color = Color(0xFF1A1C1E)
                    )
                }
            }
        }
    }
}

@Composable
private fun BulbsDiagram() {
    val items = listOf(
        "Farovi (kratko/dugo)" to "H4 60/55W",
        "Pozicija + Tablica" to "W5W 5W",
        "Stop + Str. pozicija" to "P21/5W",
        "Žmigavci / Rikverc" to "PY21W / P21W"
    )

    Text(
        text = "Brzi pregled žarulja",
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface
    )
    Spacer(modifier = Modifier.height(8.dp))

    items.chunked(2).forEach { rowItems ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            rowItems.forEach { (title, spec) ->
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .background(Color(0xFFFFF8E1), RoundedCornerShape(8.dp))
                        .border(1.5.dp, Color(0xFFFFB300), RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF3E2723)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = spec,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = Color(0xFFE65100)
                    )
                }
            }
        }
    }
}

@Composable
private fun WheelDiagram() {
    val primaryColor = MaterialTheme.colorScheme.primary
    val rimColor = Color(0xFF37474F)
    val boreColor = Color(0xFF607D8B)
    val lugColor = Color(0xFFD32F2F)

    Text(
        text = "Shema felge: PCD 4 x 114,3 mm | CB 69,1 mm",
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface
    )
    Spacer(modifier = Modifier.height(8.dp))

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(145.dp)
        ) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val outerR = minOf(size.width, size.height) * 0.42f
            val pcdR = outerR * 0.56f
            val boreR = outerR * 0.28f
            val lugR = outerR * 0.11f

            // Outer rim circle
            drawCircle(
                color = rimColor,
                radius = outerR,
                center = Offset(cx, cy),
                style = Stroke(width = 14f)
            )
            // PCD dashed circle
            drawCircle(
                color = primaryColor.copy(alpha = 0.45f),
                radius = pcdR,
                center = Offset(cx, cy),
                style = Stroke(
                    width = 3f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                )
            )
            // Center bore
            drawCircle(
                color = boreColor,
                radius = boreR,
                center = Offset(cx, cy),
                style = Stroke(width = 6f)
            )

            // 4 lug holes at 45-degree diagonals
            val diag = pcdR * 0.7071f
            val lugs = listOf(
                Offset(cx - diag, cy - diag),
                Offset(cx + diag, cy - diag),
                Offset(cx - diag, cy + diag),
                Offset(cx + diag, cy + diag)
            )
            // Diagonal PCD line
            drawLine(
                color = lugColor,
                start = lugs[0],
                end = lugs[3],
                strokeWidth = 3.5f
            )
            lugs.forEach { pt ->
                drawCircle(color = lugColor, radius = lugR, center = pt)
                drawCircle(
                    color = Color.White,
                    radius = lugR * 0.42f,
                    center = pt
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(4.dp))
    Text(
        text = "Navoj matica: M12x1.25 | Guma: 145/70 R13 ili 155/65 R13",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun IgnitionDiagram() {
    val textMeasurer: TextMeasurer = rememberTextMeasurer()
    val blockColor = MaterialTheme.colorScheme.onSurfaceVariant
    val cylColor = MaterialTheme.colorScheme.primary
    val textColor = MaterialTheme.colorScheme.onSurface

    Text(
        text = "Raspored cilindara i paljenja (1 - 3 - 2)",
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface
    )
    Spacer(modifier = Modifier.height(8.dp))

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(92.dp)
    ) {
        val marginX = 24.dp.toPx()
        val rectW = (size.width - marginX * 2).coerceAtLeast(120f)
        val rectH = size.height * 0.78f
        val topY = (size.height - rectH) / 2f

        drawRoundRect(
            color = blockColor,
            topLeft = Offset(marginX, topY),
            size = Size(rectW, rectH),
            cornerRadius = CornerRadius(18f, 18f),
            style = Stroke(width = 5f)
        )

        val centersX = listOf(
            marginX + rectW * 0.2f,
            marginX + rectW * 0.5f,
            marginX + rectW * 0.8f
        )
        val cy = size.height / 2f
        val cylR = (rectH * 0.34f).coerceAtMost(rectW * 0.12f)

        centersX.forEachIndexed { idx, cx ->
            drawCircle(
                color = cylColor.copy(alpha = 0.12f),
                radius = cylR,
                center = Offset(cx, cy)
            )
            drawCircle(
                color = cylColor,
                radius = cylR,
                center = Offset(cx, cy),
                style = Stroke(width = 5f)
            )
            val label = "${idx + 1}"
            val measured = textMeasurer.measure(
                text = label,
                style = TextStyle(
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = textColor
                )
            )
            drawText(
                textLayoutResult = measured,
                topLeft = Offset(
                    cx - measured.size.width / 2f,
                    cy - measured.size.height / 2f
                )
            )
        }
    }

    Spacer(modifier = Modifier.height(4.dp))
    Text(
        text = "Cilindar 1 uz remen  •  Cilindar 2 sredina  •  Cilindar 3 uz mjenjač",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}
