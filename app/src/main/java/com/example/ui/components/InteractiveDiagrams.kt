package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.JetBrainsMonoFamily
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.tan

private data class ResistorBandSpec(
    val name: String,
    val digit: Int,
    val multiplier: Double,
    val color: Color
)

private val RESISTOR_BANDS = listOf(
    ResistorBandSpec("Black", 0, 1.0, Color(0xFF1E293B)),
    ResistorBandSpec("Brown", 1, 10.0, Color(0xFF78350F)),
    ResistorBandSpec("Red", 2, 100.0, Color(0xFFDC2626)),
    ResistorBandSpec("Orange", 3, 1_000.0, Color(0xFFEA580C)),
    ResistorBandSpec("Yellow", 4, 10_000.0, Color(0xFFEAB308)),
    ResistorBandSpec("Green", 5, 100_000.0, Color(0xFF16A34A)),
    ResistorBandSpec("Blue", 6, 1_000_000.0, Color(0xFF2563EB)),
    ResistorBandSpec("Violet", 7, 10_000_000.0, Color(0xFF7C3AED)),
    ResistorBandSpec("Grey", 8, 100_000_000.0, Color(0xFF64748B)),
    ResistorBandSpec("White", 9, 1_000_000_000.0, Color(0xFFF8FAFC))
)

fun formatResistanceOhms(ohms: Double): String = when {
    ohms >= 1_000_000.0 -> "${"%.2f".format(ohms / 1_000_000.0).trimEnd('0').trimEnd('.')} MOhm"
    ohms >= 1_000.0 -> "${"%.2f".format(ohms / 1_000.0).trimEnd('0').trimEnd('.')} kOhm"
    else -> "${ohms.toInt()} Ohm"
}

@Composable
fun EngineeringDiagramDispatcher(diagramKey: String, modifier: Modifier = Modifier) {
    when (diagramKey) {
        "RESISTOR_CALC" -> ResistorColorCodeInteractive(modifier)
        "DIODE_RECTIFIER" -> DiodeAndRectifierInteractive(modifier)
        "BJT_CE_CURVE" -> BjtCeCurveCanvas(modifier)
        "ASTC_CIRCLE" -> AstcTrigInteractive(modifier)
        "DOUBLE_INTERCEPT" -> DoubleInterceptInteractive(modifier)
        "MAX_MIN_AREA" -> MaxMinAreaCanvas(modifier)
        "STRESS_STRAIN" -> StressStrainCanvas(modifier)
        "LASER_XRAY" -> LaserAndXrayCanvas(modifier)
        "ELECTROCHEM" -> ElectrochemCanvas(modifier)
        "MATH_WEIGHTAGE" -> MathWeightageCanvas(modifier)
        else -> Unit
    }
}

fun calculateFourBandOhms(band1Digit: Int, band2Digit: Int, multiplierIdx: Int): Double {
    val safe1 = band1Digit.coerceIn(0, 9)
    val safe2 = band2Digit.coerceIn(0, 9)
    val mult = RESISTOR_BANDS[multiplierIdx.coerceIn(0, RESISTOR_BANDS.lastIndex)].multiplier
    return (safe1 * 10 + safe2) * mult
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ResistorColorCodeInteractive(modifier: Modifier = Modifier) {
    // Default Book p.31 example: Red(2), Violet(7), Orange(x1k), Gold(+/-5%) = 27 kOhm +/-5%
    var band1Idx by remember { mutableIntStateOf(2) }
    var band2Idx by remember { mutableIntStateOf(7) }
    var multIdx by remember { mutableIntStateOf(3) }
    var toleranceIdx by remember { mutableIntStateOf(0) } // 0 = Gold +/-5%, 1 = Silver +/-10%, 2 = No Band +/-20%

    val ohms = calculateFourBandOhms(RESISTOR_BANDS[band1Idx].digit, RESISTOR_BANDS[band2Idx].digit, multIdx)
    val tolText = when (toleranceIdx) {
        0 -> "+/-5% (Gold)"
        1 -> "+/-10% (Silver)"
        else -> "+/-20% (No Band)"
    }

    Card(
        modifier = modifier.fillMaxWidth().testTag("resistor_calculator_card"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Interactive 4-Band Resistor Calculator (Book p.31)",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            Canvas(modifier = Modifier.fillMaxWidth().height(72.dp)) {
                val midY = size.height / 2f
                drawLine(Color.Gray, Offset(0f, midY), Offset(size.width, midY), strokeWidth = 8f)
                val bodyLeft = size.width * 0.18f
                val bodyWidth = size.width * 0.64f
                val bodyHeight = 46.dp.toPx()
                drawRoundRect(
                    color = Color(0xFFE7D3B0),
                    topLeft = Offset(bodyLeft, midY - bodyHeight / 2f),
                    size = Size(bodyWidth, bodyHeight),
                    cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx())
                )
                val bandW = bodyWidth * 0.08f
                val positions = listOf(0.16f, 0.34f, 0.52f)
                val colors = listOf(
                    RESISTOR_BANDS[band1Idx].color,
                    RESISTOR_BANDS[band2Idx].color,
                    RESISTOR_BANDS[multIdx].color
                )
                positions.zip(colors).forEach { (relX, col) ->
                    drawRect(
                        color = col,
                        topLeft = Offset(bodyLeft + bodyWidth * relX, midY - bodyHeight / 2f),
                        size = Size(bandW, bodyHeight)
                    )
                }
                if (toleranceIdx != 2) {
                    val tolColor = if (toleranceIdx == 0) Color(0xFFD4AF37) else Color(0xFFC0C0C0)
                    drawRect(
                        color = tolColor,
                        topLeft = Offset(bodyLeft + bodyWidth * 0.78f, midY - bodyHeight / 2f),
                        size = Size(bandW, bodyHeight)
                    )
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "${formatResistanceOhms(ohms)}  $tolText  •  ${RESISTOR_BANDS[band1Idx].name}-${RESISTOR_BANDS[band2Idx].name}-${RESISTOR_BANDS[multIdx].name}",
                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily),
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(10.dp)
                )
            }

            BandPickerRow("Band 1", band1Idx) { band1Idx = it }
            BandPickerRow("Band 2", band2Idx) { band2Idx = it }
            BandPickerRow("Mult  ", multIdx) { multIdx = it }

            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                FilterChip(selected = toleranceIdx == 0, onClick = { toleranceIdx = 0 }, label = { Text("Gold (+/-5%)") })
                FilterChip(selected = toleranceIdx == 1, onClick = { toleranceIdx = 1 }, label = { Text("Silver (+/-10%)") })
                FilterChip(selected = toleranceIdx == 2, onClick = { toleranceIdx = 2 }, label = { Text("No Band (+/-20%)") })
            }
        }
    }
}

@Composable
private fun BandPickerRow(label: String, selectedIdx: Int, onSelect: (Int) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.width(50.dp),
            fontWeight = FontWeight.Bold
        )
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            RESISTOR_BANDS.forEachIndexed { idx, spec ->
                Surface(
                    color = if (idx == selectedIdx) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.clickable { onSelect(idx) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .background(spec.color, MaterialTheme.shapes.extraSmall)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${spec.digit}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (idx == selectedIdx) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DiodeAndRectifierInteractive(modifier: Modifier = Modifier) {
    var capFilterLevel by remember { mutableFloatStateOf(0.75f) }
    var siliconMode by remember { mutableStateOf(true) }
    val cutIn = if (siliconMode) "0.7 V (Si)" else "0.3 V (Ge)"
    val rippleText = if (capFilterLevel < 0.1f) "Unfiltered (gamma = 0.48)" else "C-Filter Active (Ripple reduced ${ (capFilterLevel * 85).toInt() }%)"

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Fig 7.1 Interactive Diode V-I & Bridge Rectifier C-Filter", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = siliconMode, onClick = { siliconMode = true }, label = { Text("Silicon 0.7V") })
                FilterChip(selected = !siliconMode, onClick = { siliconMode = false }, label = { Text("Germanium 0.3V") })
            }
            Canvas(modifier = Modifier.fillMaxWidth().height(150.dp)) {
                val halfW = size.width * 0.46f
                val h = size.height
                // Left: PN V-I Axes
                val ox = halfW * 0.45f
                val oy = h * 0.55f
                drawLine(Color.Gray, Offset(8f, oy), Offset(halfW - 8f, oy), 2f)
                drawLine(Color.Gray, Offset(ox, 10f), Offset(ox, h - 10f), 2f)
                val kneeOffset = if (siliconMode) 28f else 14f
                val pathVi = Path().apply {
                    moveTo(ox - 55f, oy + 42f) // Zener breakdown
                    lineTo(ox - 45f, oy + 4f)
                    lineTo(ox, oy)
                    lineTo(ox + kneeOffset, oy - 3f)
                    quadraticTo(ox + kneeOffset + 12f, oy - 16f, ox + kneeOffset + 28f, 16f)
                }
                drawPath(pathVi, color = Color(0xFF0D9488), style = Stroke(width = 4f))

                // Right: Full-Wave Bridge + Capacitor Filter Output
                val rxStart = size.width * 0.54f
                val rw = size.width * 0.42f
                val baseLine = h * 0.8f
                drawLine(Color.Gray, Offset(rxStart, baseLine), Offset(rxStart + rw, baseLine), 2f)
                val wavePath = Path()
                val peakY = h * 0.2f
                val steps = 80
                for (i in 0..steps) {
                    val x = rxStart + rw * (i.toFloat() / steps)
                    val phase = (i.toFloat() / steps) * 2f * PI.toFloat()
                    val fullWave = abs(sin(phase))
                    val filteredFloor = capFilterLevel * 0.85f
                    val valNorm = maxOf(fullWave, filteredFloor + (1f - filteredFloor) * (1f - (phase % (PI.toFloat() / 2f)) * 0.25f) * 0.2f)
                    val y = baseLine - valNorm * (baseLine - peakY)
                    if (i == 0) wavePath.moveTo(x, y) else wavePath.lineTo(x, y)
                }
                drawPath(wavePath, color = Color(0xFF4F46E5), style = Stroke(width = 4f))
            }
            Text("Cut-in: $cutIn  •  $rippleText", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            Slider(
                value = capFilterLevel,
                onValueChange = { capFilterLevel = it },
                valueRange = 0f..1f
            )
        }
    }
}

@Composable
fun BjtCeCurveCanvas(modifier: Modifier = Modifier) {
    var ibMicroAmp by remember { mutableIntStateOf(40) }
    val beta = 100
    val icMa = (beta * ibMicroAmp) / 1000.0
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Fig 7.2 BJT CE Output Characteristics (Ic vs Vce)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Canvas(modifier = Modifier.fillMaxWidth().height(130.dp)) {
                val ox = 36f
                val oy = size.height - 22f
                // Saturation shading
                drawRect(Color(0xFFEA580C).copy(alpha = 0.14f), Offset(ox, 14f), Size(38f, oy - 14f))
                // Cutoff shading
                drawRect(Color(0xFFDC2626).copy(alpha = 0.12f), Offset(ox, oy - 14f), Size(size.width - ox - 12f, 14f))
                drawLine(Color.Gray, Offset(ox, 14f), Offset(ox, oy), 3f)
                drawLine(Color.Gray, Offset(ox, oy), Offset(size.width - 12f, oy), 3f)

                listOf(20, 40, 60).forEach { stepIb ->
                    val yTarget = oy - (stepIb / 70f) * (oy - 20f)
                    val isSelected = stepIb == ibMicroAmp
                    val path = Path().apply {
                        moveTo(ox, oy)
                        quadraticTo(ox + 26f, yTarget, ox + 44f, yTarget)
                        lineTo(size.width - 16f, yTarget - 6f)
                    }
                    drawPath(
                        path = path,
                        color = if (isSelected) Color(0xFF0D9488) else Color(0xFF64748B).copy(alpha = 0.55f),
                        style = Stroke(width = if (isSelected) 5f else 2.5f)
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(20, 40, 60).forEach { ib ->
                    FilterChip(selected = ibMicroAmp == ib, onClick = { ibMicroAmp = ib }, label = { Text("Ib = $ib uA") })
                }
            }
            Text(
                text = "Active Region (beta=100): Ic = $icMa mA • Orange=Saturation, Red=Cutoff",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary
            )
        }
    }
}

@Composable
fun AstcTrigInteractive(modifier: Modifier = Modifier) {
    var angleDeg by remember { mutableFloatStateOf(135f) }
    val rad = angleDeg * PI / 180.0
    val degInt = angleDeg.toInt()
    val qLabel = when {
        degInt == 0 -> "Boundary +X Axis (0 deg)"
        degInt == 90 -> "Boundary +Y Axis (90 deg)"
        degInt == 180 -> "Boundary -X Axis (180 deg)"
        degInt == 270 -> "Boundary -Y Axis (270 deg)"
        angleDeg < 90f -> "Q1: ALL + (Add)"
        angleDeg < 180f -> "Q2: SIN/CSC + (Sugar)"
        angleDeg < 270f -> "Q3: TAN/COT + (To)"
        else -> "Q4: COS/SEC + (Coffee)"
    }
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Fig 2.1 Interactive ASTC Quadrant Circle", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Canvas(modifier = Modifier.fillMaxWidth().height(135.dp)) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val r = minOf(cx, cy) - 14f
                drawCircle(Color(0xFF7C3AED).copy(alpha = 0.25f), r, Offset(cx, cy), style = Stroke(3f))
                drawLine(Color.Gray, Offset(cx - r - 12f, cy), Offset(cx + r + 12f, cy), 2f)
                drawLine(Color.Gray, Offset(cx, cy - r - 12f), Offset(cx, cy + r + 12f), 2f)
                val px = cx + (r * cos(rad)).toFloat()
                val py = cy - (r * sin(rad)).toFloat()
                drawLine(Color(0xFF4F46E5), Offset(cx, cy), Offset(px, py), 5f)
                drawCircle(Color(0xFF0D9488), 8f, Offset(px, py))
            }
            Text(
                text = "${angleDeg.toInt()} deg (${"%.2f".format(rad)} rad) -> $qLabel\nsin=${"%.2f".format(sin(rad))}, cos=${"%.2f".format(cos(rad))}, tan=${if (abs(cos(rad)) < 0.02) "inf" else "%.2f".format(tan(rad))}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Slider(value = angleDeg, onValueChange = { angleDeg = it }, valueRange = 0f..359f)
        }
    }
}

@Composable
fun DoubleInterceptInteractive(modifier: Modifier = Modifier) {
    var aVal by remember { mutableFloatStateOf(4f) }
    var bVal by remember { mutableFloatStateOf(3f) }
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Fig 2.1 Double-Intercept Line (x/a + y/b = 1)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Canvas(modifier = Modifier.fillMaxWidth().height(120.dp)) {
                val ox = size.width * 0.2f
                val oy = size.height * 0.8f
                drawLine(Color.Gray, Offset(12f, oy), Offset(size.width - 12f, oy), 2f)
                drawLine(Color.Gray, Offset(ox, 10f), Offset(ox, size.height - 8f), 2f)
                val xPt = ox + (aVal / 6f) * (size.width * 0.65f)
                val yPt = oy - (bVal / 6f) * (size.height * 0.65f)
                drawLine(Color(0xFF7C3AED), Offset(xPt, oy), Offset(ox, yPt), 5f)
                drawCircle(Color(0xFF0D9488), 7f, Offset(xPt, oy))
                drawCircle(Color(0xFF0D9488), 7f, Offset(ox, yPt))
            }
            Text("x/${aVal.toInt()} + y/${bVal.toInt()} = 1  •  Slope m = -b/a = ${"%.2f".format(-bVal / aVal)}", style = MaterialTheme.typography.labelMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(Modifier.weight(1f)) {
                    Text("a = ${aVal.toInt()}", style = MaterialTheme.typography.labelSmall)
                    Slider(value = aVal, onValueChange = { aVal = it }, valueRange = 1f..6f, steps = 4)
                }
                Column(Modifier.weight(1f)) {
                    Text("b = ${bVal.toInt()}", style = MaterialTheme.typography.labelSmall)
                    Slider(value = bVal, onValueChange = { bVal = it }, valueRange = 1f..6f, steps = 4)
                }
            }
        }
    }
}

@Composable
fun MaxMinAreaCanvas(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text("Fig 3.1 Turning Points (Max/Min) & Parabolic Area", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Canvas(modifier = Modifier.fillMaxWidth().height(110.dp)) {
                val ox = 20f
                val oy = size.height - 16f
                drawLine(Color.Gray, Offset(ox, oy), Offset(size.width - 12f, oy), 2f)
                val path = Path().apply {
                    moveTo(ox + 10f, oy - 12f)
                    cubicTo(size.width * 0.35f, 12f, size.width * 0.6f, oy + 6f, size.width - 20f, 18f)
                }
                drawPath(path, Color(0xFF7C3AED), style = Stroke(4f))
                drawCircle(Color(0xFF059669), 7f, Offset(size.width * 0.33f, 34f))
                drawCircle(Color(0xFFEA580C), 7f, Offset(size.width * 0.62f, oy - 24f))
            }
            Text("f'(x)=0: Green = Local Max (f''<0), Orange = Local Min (f''>0) • Area(y^2=4ax) = 8a^2/3", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun StressStrainCanvas(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text("Fig 5.1 Ductile Metal Stress-Strain Curve", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Canvas(modifier = Modifier.fillMaxWidth().height(110.dp)) {
                val ox = 28f
                val oy = size.height - 18f
                drawLine(Color.Gray, Offset(ox, 10f), Offset(ox, oy), 2f)
                drawLine(Color.Gray, Offset(ox, oy), Offset(size.width - 14f, oy), 2f)
                val p = Path().apply {
                    moveTo(ox, oy)
                    lineTo(ox + 60f, oy - 48f) // Proportional + Elastic
                    lineTo(ox + 85f, oy - 45f) // Yield
                    quadraticTo(size.width * 0.65f, 12f, size.width * 0.78f, 22f) // UTS
                    lineTo(size.width * 0.9f, 44f) // Fracture
                }
                drawPath(p, Color(0xFF0284C7), style = Stroke(4f))
            }
            Text("Proportional Limit -> Elastic Limit -> Yield Point -> UTS Peak -> Fracture", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun LaserAndXrayCanvas(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text("Fig 5.2 He-Ne LASER Cavity (632.8 nm)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Canvas(modifier = Modifier.fillMaxWidth().height(90.dp)) {
                val cy = size.height / 2f
                drawRect(Color(0xFF0284C7).copy(alpha = 0.25f), Offset(40f, cy - 18f), Size(size.width - 120f, 36f))
                drawLine(Color(0xFF1E1B4B), Offset(34f, cy - 26f), Offset(34f, cy + 26f), 6f) // 100% mirror
                drawLine(Color(0xFF4F46E5), Offset(size.width - 76f, cy - 26f), Offset(size.width - 76f, cy + 26f), 4f) // Partial mirror
                drawLine(Color(0xFFDC2626), Offset(40f, cy), Offset(size.width - 10f, cy), 4f) // 632.8nm red beam
            }
            Text("100% Mirror | He:Ne (10:1) Discharge Tube | Partial Mirror -> 632.8 nm Coherent Red Beam", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun ElectrochemCanvas(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text("Fig 6.1 CuSO4 Electrolysis & Lead-Acid Cell", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Canvas(modifier = Modifier.fillMaxWidth().height(90.dp)) {
                drawRect(Color(0xFF0284C7).copy(alpha = 0.16f), Offset(24f, 16f), Size(size.width - 48f, size.height - 24f))
                drawRect(Color(0xFFEA580C), Offset(60f, 8f), Size(20f, size.height - 26f))
                drawRect(Color(0xFF64748B), Offset(size.width - 80f, 8f), Size(20f, size.height - 26f))
                drawLine(Color(0xFF059669), Offset(86f, size.height / 2f), Offset(size.width - 86f, size.height / 2f), 3f)
            }
            Text("Anode (Cu / Pb) -> Cu2+ / SO4^2- Ions -> Cathode (W = E*I*t / 96500)", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun MathWeightageCanvas(modifier: Modifier = Modifier) {
    // Exact Fig 4.1 (PDF p.23 / Book p.17): BSC101 Marks Offered (incl. choices) 2024 vs 2025
    val units = listOf(
        Triple("U1 Mat", 18.0f, 21.5f),
        Triple("U2 Line", 21.5f, 21.5f),
        Triple("U3 Trig", 19.5f, 21.5f),
        Triple("U4 Diff", 21.5f, 19.5f),
        Triple("U5 Int", 19.5f, 19.5f)
    )
    Card(
        modifier = modifier.fillMaxWidth().testTag("math_weightage_card"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text("Fig 4.1 BSC101 Unit-wise Marks Offered (2024 vs 2025)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(Modifier.size(10.dp).background(Color(0xFF1E3A5F), MaterialTheme.shapes.extraSmall))
                    Text("2024 NEP", style = MaterialTheme.typography.labelSmall)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(Modifier.size(10.dp).background(Color(0xFF0D9488), MaterialTheme.shapes.extraSmall))
                    Text("2025 NEP", style = MaterialTheme.typography.labelSmall)
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.Bottom) {
                units.forEach { (lbl, m2024, m2025) ->
                    val s24 = if (m2024 % 1f == 0f) "${m2024.toInt()}" else "$m2024"
                    val s25 = if (m2025 % 1f == 0f) "${m2025.toInt()}" else "$m2025"
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("$s24/$s25", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.Bottom) {
                            Box(
                                modifier = Modifier
                                    .width(15.dp)
                                    .height((m2024 * 3.2f).dp)
                                    .background(Color(0xFF1E3A5F), MaterialTheme.shapes.extraSmall)
                            )
                            Box(
                                modifier = Modifier
                                    .width(15.dp)
                                    .height((m2025 * 3.2f).dp)
                                    .background(Color(0xFF0D9488), MaterialTheme.shapes.extraSmall)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(lbl, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}
