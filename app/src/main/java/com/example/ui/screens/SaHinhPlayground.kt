package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

data class SaHinhScenario(
    val title: String,
    val description: String,
    val rules: List<String>,
    val explanationSteps: List<String>
)

object SaHinhData {
    val scenarios = listOf(
        SaHinhScenario(
            title = "1. Quy Tắc Vòng Xuyến (Nhường Trái)",
            description = "Tại giao lộ có vòng xuyến, các phương tiện bắt buộc phải nhường đường cho xe đi từ bên trái (xe đã vào trong vòng xuyến).",
            rules = listOf(
                "Nhất chớm: Không có xe nào chớm vượt.",
                "Nhì ưu: Không có xe ưu tiên đặc chủng.",
                "Tam đường: Không phân biệt đường ưu tiên.",
                "Tứ hướng (Vòng xuyến): Nhường đường cho xe đi từ bên Trái."
            ),
            explanationSteps = listOf(
                "Bước 1: Xe TẢI XANH đã di chuyển vào vòng xuyến nằm bên trái, nên được quyền đi trước giải phóng giao lộ.",
                "Bước 2: Xe CON ĐỎ đang tiếp cận vòng xuyến phải nhường đường cho xe bên trái, di chuyển sau khi xe tải đi qua."
            )
        ),
        SaHinhScenario(
            title = "2. Ưu Tiên Xe Đặc Chủng (Nhì Ưu)",
            description = "Khi có nhiều xe ưu tiên cùng tiếp cận giao lộ, áp dụng thứ tự pháp luật: Hỏa (Chữa cháy) -> Sự (Quân sự) -> Công (Công an) -> Y (Cứu thương).",
            rules = listOf(
                "Nhất chớm: Không xe nào chớm vượt.",
                "Nhì ưu: Áp dụng Hỏa > Sự > Công > Y.",
                "Xe Chữa cháy được quyền ưu tiên tối thượng đi trước xe Công an và xe Cứu thương."
            ),
            explanationSteps = listOf(
                "Bước 1: XE CHỮA CHÁY (Hỏa) đi đầu tiên vì là phương tiện ưu tiên cao nhất theo quy định.",
                "Bước 2: XE CÔNG AN (Công) đi tiếp theo vì thuộc nhóm ưu tiên số 3 (sau Quân sự).",
                "Bước 3: XE CỨU THƯƠNG (Y) di chuyển cuối cùng trong nhóm xe đặc dụng ưu tiên."
            )
        ),
        SaHinhScenario(
            title = "3. Đường Ưu Tiên (Tam Đường)",
            description = "Xe chạy trên đường ưu tiên (có biển báo hình thoi màu vàng giao cắt nhánh đường phụ) được quyền đi đầu tiên qua giao lộ.",
            rules = listOf(
                "Nhất chớm: Không xe chớm quá vạch.",
                "Nhì ưu: Không có xe ưu tiên đặc chủng.",
                "Tam đường: Xe chạy trên trục đường chính mang biển ưu tiên được rẽ hoặc đi thẳng trước."
            ),
            explanationSteps = listOf(
                "Bước 1: XE CON ĐỎ đang nằm trên trục đường có biển báo ĐƯỜNG ƯU TIÊN nên phóng thẳng đi qua giao lộ trước.",
                "Bước 2: XE KHÁCH VÀNG nằm trên đường nhánh phụ (có biển tam giác lộn ngược - Giao nhau với đường ưu tiên) phải nhường cho xe con đỏ đi hết mới được lăn bánh."
            )
        ),
        SaHinhScenario(
            title = "4. Bên Phải Trống (Tứ Hướng)",
            description = "Tại ngã tư đồng cấp (không biển báo, không xe ưu tiên), xe nào có ngã rẽ bên tay phải trống không có phương tiện cản trở được đi trước.",
            rules = listOf(
                "Nhất chớm: Không xe chớm vượt.",
                "Nhì ưu: Không xe đặc chủng.",
                "Tam đường: Đường đồng cấp ngang nhau.",
                "Tứ hướng: Nhường cho xe có phía bên phải trống."
            ),
            explanationSteps = listOf(
                "Bước 1: XE TẢI XANH có phía bên phải trống (không có xe nào từ hướng Đông tới), nên được đi trước.",
                "Bước 2: Sau khi xe tải đi qua, phía bên phải của XE CON ĐỎ đã trống, xe con đỏ tiến bước đi thẳng.",
                "Bước 3: XE KHÁCH VÀNG rẽ trái đi cuối cùng vì phải nhường đường cho xe đi thẳng và xe rẽ phải."
            )
        )
    )
}

@Composable
fun SaHinhPlayground(
    modifier: Modifier = Modifier,
    scenarioIndex: Int,
    onScenarioChange: (Int) -> Unit
) {
    val scenario = SaHinhData.scenarios[scenarioIndex]
    val animationProgress = remember { Animatable(0f) }
    val coroutineScope = rememberCoroutineScope()
    var isSimulating by remember { mutableStateOf(false) }

    // Stepping indicator
    var currentExplanationStep by remember { mutableStateOf(0) }
    
    // Bind progress to composable scope so both Canvas and lists can read it
    val progress = animationProgress.value

    // Reset progress when scenario changed
    LaunchedEffect(scenarioIndex) {
        animationProgress.snapTo(0f)
        isSimulating = false
        currentExplanationStep = 0
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "SA HÌNH TƯƠNG TÁC DI CHUYỂN",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Quan sát phương tiện lăn bánh trực quan theo luật giao thông",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Tab selects
            ScrollableTabRow(
                selectedTabIndex = scenarioIndex,
                edgePadding = 8.dp,
                containerColor = Color.Transparent,
                divider = {}
            ) {
                SaHinhData.scenarios.forEachIndexed { idx, item ->
                    Tab(
                        selected = scenarioIndex == idx,
                        onClick = { onScenarioChange(idx) },
                        text = {
                            Text(
                                "Mẫu ${idx + 1}",
                                fontWeight = if (scenarioIndex == idx) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Rendering Box for Canvas simulation
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
                    .background(Color(0xFF3B5E32), RoundedCornerShape(12.dp)) // Green grass field background
                    .border(1.dp, Color(0xFF2E4627), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val width = size.width
                    val height = size.height
                    val centerX = width / 2
                    val centerY = height / 2
                    val roadWidth = 140f

                    // Draw Crossroad Asphalt
                    drawRect(
                        color = Color(0xFF2C2C2C),
                        topLeft = Offset(centerX - roadWidth, 0f),
                        size = Size(roadWidth * 2, height)
                    )
                    drawRect(
                        color = Color(0xFF2C2C2C),
                        topLeft = Offset(0f, centerY - roadWidth),
                        size = Size(width, roadWidth * 2)
                    )

                    // Draw Roundabout Island if scenario is 0
                    if (scenarioIndex == 0) {
                        drawCircle(
                            color = Color(0xFF3B5E32),
                            radius = 70f,
                            center = Offset(centerX, centerY)
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 70f,
                            center = Offset(centerX, centerY),
                            style = Stroke(width = 4f)
                        )
                        // Roundabout arrow markings
                        drawCircle(
                            color = Color(0xFF5A5A5A),
                            radius = 45f,
                            center = Offset(centerX, centerY)
                        )
                    }

                    // Draw Lane Dividers & Crosswalk Paint
                    if (scenarioIndex != 0) {
                        // Vertical yellow median line
                        drawLine(
                            color = Color(0xFFFFD54F),
                            start = Offset(centerX, 0f),
                            end = Offset(centerX, centerY - roadWidth),
                            strokeWidth = 4f
                        )
                        drawLine(
                            color = Color(0xFFFFD54F),
                            start = Offset(centerX, centerY + roadWidth),
                            end = Offset(centerX, height),
                            strokeWidth = 4f
                        )
                        // Horizontal median line
                        drawLine(
                            color = Color(0xFFFFD54F),
                            start = Offset(0f, centerY),
                            end = Offset(centerX - roadWidth, centerY),
                            strokeWidth = 4f
                        )
                        drawLine(
                            color = Color(0xFFFFD54F),
                            start = Offset(centerX + roadWidth, centerY),
                            end = Offset(width, centerY),
                            strokeWidth = 4f
                        )

                        // Draw zebra strips for pedestrians
                        for (i in 0 until 5) {
                            // North zebra
                            drawRect(Color.White, Offset(centerX - 40f, centerY - roadWidth - 25f), Size(80f, 6f))
                            // South zebra
                            drawRect(Color.White, Offset(centerX - 40f, centerY + roadWidth + 19f), Size(80f, 6f))
                            // West zebra
                            drawRect(Color.White, Offset(centerX - roadWidth - 25f, centerY - 40f), Size(6f, 80f))
                            // East zebra
                            drawRect(Color.White, Offset(centerX + roadWidth + 19f, centerY - 40f), Size(6f, 80f))
                        }
                    }

                    // Draw Traffic Signs in corners
                    if (scenarioIndex == 2) {
                        // Drawing Priority sign on North road
                        drawPrioritySign(this, centerX + roadWidth + 25f, centerY - roadWidth - 25f)
                        // Drawing Stop/Yield sign on West road
                        drawYieldSign(this, centerX - roadWidth - 25f, centerY + roadWidth + 25f)
                    }

                    // --- DRAW VEHICLES AND MOVEMENT PATHS ---
                    when (scenarioIndex) {
                        0 -> { // Roundabout Scenario
                            val blueProg = progress
                            val blueAngle = 180f + (blueProg * 120f)
                            val radius = 95f
                            val rad = Math.toRadians(blueAngle.toDouble())
                            val blueX = centerX + radius * Math.cos(rad)
                            val blueY = centerY + radius * Math.sin(rad)

                            drawVehicle(
                                drawScope = this,
                                x = blueX.toFloat(),
                                y = blueY.toFloat(),
                                color = Color(0xFF1E88E5),
                                label = "Xe Tải",
                                angle = (blueAngle + 90f).toFloat()
                            )

                            // Red car: approaches from South
                            val redX = centerX + 40f
                            val redY = if (progress < 0.4f) {
                                (height - 40f) - (progress / 0.4f) * 60f
                            } else {
                                val localProg = (progress - 0.4f) / 0.6f
                                (height - 100f) - localProg * 180f
                            }

                            drawVehicle(
                                drawScope = this,
                                x = redX,
                                y = redY,
                                color = Color(0xFFE53935),
                                label = "Xe Con",
                                angle = 270f
                            )
                        }

                        1 -> { // Nhì Ưu - Firetruck, Police, Ambulance
                            // Firetruck position
                            val hX = centerX + 30f
                            val hY = if (progress <= 0.5f) {
                                val p = progress / 0.5f
                                (height - 40f) - (p * (height + 40f))
                            } else {
                                -100f
                            }
                            if (hY > -80f) {
                                drawFiretruck(this, hX, hY)
                            }

                            // Police cruiser position
                            val pY = centerY - 30f
                            val pX = if (progress > 0.3f && progress <= 0.8f) {
                                val p = (progress - 0.3f) / 0.5f
                                -40f + (p * (width + 80f))
                            } else if (progress <= 0.3f) {
                                30f
                            } else {
                                width + 100f
                            }
                            drawVehicle(this, pX, pY, Color(0xFF263238), "Xe Công An", 90f)

                            // Ambulance position
                            val aX = centerX - 30f
                            val aY = if (progress > 0.6f) {
                                val p = (progress - 0.6f) / 0.4f
                                -40f + (p * (height + 80f))
                            } else {
                                30f
                            }
                            drawVehicle(this, aX, aY, Color(0xFFECEFF1), "Cứu Thương", 180f)
                        }

                        2 -> { // Tam Đường - Main road priority
                            // Red car
                            val rX = centerX + 30f
                            val rY = if (progress <= 0.6f) {
                                val p = progress / 0.6f
                                (height - 30f) - (p * (height + 60f))
                            } else {
                                -100f
                            }
                            drawVehicle(this, rX, rY, Color(0xFFE53935), "Xe Con", 270f)

                            // Yellow Bus
                            val bY = centerY - 30f
                            val bX = if (progress > 0.5f) {
                                val p = (progress - 0.5f) / 0.5f
                                30f + (p * (width + 60f))
                            } else {
                                30f
                            }
                            drawVehicle(this, bX, bY, Color(0xFFFFD54F), "Xe Khách", 90f)
                        }

                        3 -> { // Tứ Hướng - Side empty
                            // Blue car
                            val bY = centerY - 35f
                            val bX = if (progress <= 0.4f) {
                                val p = progress / 0.4f
                                -30f + (p * (width + 60f))
                            } else {
                                width + 100f
                            }
                            drawVehicle(this, bX, bY, Color(0xFF1E88E5), "Xe Tải", 90f)

                            // Red car
                            val rX = centerX + 35f
                            val rY = if (progress > 0.3f && progress <= 0.7f) {
                                val p = (progress - 0.3f) / 0.4f
                                (height - 30f) - (p * (height + 60f))
                            } else if (progress <= 0.3f) {
                                height - 40f
                            } else {
                                -100f
                            }
                            drawVehicle(this, rX, rY, Color(0xFFE53935), "Xe Con", 270f)

                            // Green car
                            val gPos = if (progress > 0.6f) {
                                val p = (progress - 0.6f) / 0.4f
                                if (p < 0.5f) {
                                    val localP = p / 0.5f
                                    Offset(centerX - 35f, -30f + (localP * (centerY - 10f + 30f)))
                                } else {
                                    val localP = (p - 0.5f) / 0.5f
                                    Offset(centerX - 35f + (localP * (width / 2 + 100f)), centerY - 10f)
                                }
                            } else {
                                Offset(centerX - 35f, 30f)
                            }
                            val angle = if (progress > 0.8f) 90f else 180f
                            drawVehicle(this, gPos.x, gPos.y, Color(0xFF43A047), "Xe Khách", angle)
                        }
                    }
                }

                // Play status sticker
                if (isSimulating) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .background(Color.Red.copy(alpha = 0.8f), CircleShape)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text("ĐANG CHẠY", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Control panel
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = {
                        if (!isSimulating) {
                            isSimulating = true
                            currentExplanationStep = 0
                            coroutineScope.launch {
                                animationProgress.snapTo(0f)
                                animationProgress.animateTo(
                                    targetValue = 1f,
                                    animationSpec = tween(durationMillis = 4000, easing = LinearEasing)
                                )
                                isSimulating = false
                                currentExplanationStep = scenario.explanationSteps.size - 1
                            }
                        }
                    },
                    enabled = !isSimulating,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = "Simulate")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("CHẠY MÔ PHỎNG", fontWeight = FontWeight.Bold)
                }

                FilledTonalButton(
                    onClick = {
                        coroutineScope.launch {
                            animationProgress.snapTo(0f)
                            isSimulating = false
                            currentExplanationStep = 0
                        }
                    },
                    enabled = !isSimulating
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = "Reset")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("LÀM LẠI")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Text Scenarios Explanatory block
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(8.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
                    .padding(12.dp)
            ) {
                Text(
                    text = scenario.title,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = scenario.description,
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.bodySmall
                )

                Spacer(modifier = Modifier.height(8.dp))
                Divider()
                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Áp dụng mẹo luật giao thông:",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
                scenario.rules.forEach { r ->
                    Row(
                        modifier = Modifier.padding(vertical = 2.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text("• ", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        Text(r, style = MaterialTheme.typography.bodySmall)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Giải thích di chuyển từng bước:",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )

                scenario.explanationSteps.forEachIndexed { sIdx, step ->
                    val isHighlighted = if (isSimulating) {
                        val progThresh = sIdx.toFloat() / scenario.explanationSteps.size
                        progress >= progThresh && progress < (sIdx + 1).toFloat() / scenario.explanationSteps.size
                    } else {
                        currentExplanationStep == sIdx
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable { currentExplanationStep = sIdx },
                        colors = CardDefaults.cardColors(
                            containerColor = if (isHighlighted) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent
                        ),
                        border = if (isHighlighted) BorderStroke(1.dp, MaterialTheme.colorScheme.secondary) else null
                    ) {
                        Row(
                            modifier = Modifier.padding(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Filled.Info,
                                contentDescription = "Step info",
                                tint = if (isHighlighted) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = step,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.Normal
                                ),
                                color = if (isHighlighted) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

// Draw a custom car box
private fun drawVehicle(
    drawScope: DrawScope,
    x: Float,
    y: Float,
    color: Color,
    label: String,
    angle: Float
) {
    drawScope.apply {
        val carW = 32f
        val carH = 50f

        rotate(degrees = angle, pivot = Offset(x, y)) {
            // Draw car chassis (rounded rect)
            drawRoundRect(
                color = color,
                topLeft = Offset(x - carW / 2, y - carH / 2),
                size = Size(carW, carH),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f)
            )

            // Wheels
            drawRect(Color.Black, Offset(x - carW / 2 - 3f, y - carH / 2 + 6f), Size(3f, 10f))
            drawRect(Color.Black, Offset(x + carW / 2, y - carH / 2 + 6f), Size(3f, 10f))
            drawRect(Color.Black, Offset(x - carW / 2 - 3f, y + carH / 2 - 16f), Size(3f, 10f))
            drawRect(Color.Black, Offset(x + carW / 2, y + carH / 2 - 16f), Size(3f, 10f))

            // Windshield (kính gió)
            drawRect(
                color = Color(0xAAFFFFFF),
                topLeft = Offset(x - carW / 2 + 4f, y - carH / 2 + 12f),
                size = Size(carW - 8f, 10f)
            )

            // Headlights (đèn xe)
            drawCircle(Color(0xFFFFEE58), 4f, Offset(x - carW / 4, y - carH / 2 + 2f))
            drawCircle(Color(0xFFFFEE58), 4f, Offset(x + carW / 4, y - carH / 2 + 2f))

            // Rear window
            drawRect(
                color = Color(0x88FFFFFF),
                topLeft = Offset(x - carW / 2 + 4f, y + carH / 2 - 14f),
                size = Size(carW - 8f, 6f)
            )
        }

        // Text tag on top (drawn unrotated so it's always readable)
        drawCircle(
            color = Color.Black.copy(alpha = 0.6f),
            radius = 12f,
            center = Offset(x, y - carH / 2 - 12f)
        )
        drawCircle(
            color = color,
            radius = 10f,
            center = Offset(x, y - carH / 2 - 12f)
        )
    }
}

// Special Firetruck chassis with flashing lights pattern
private fun drawFiretruck(
    drawScope: DrawScope,
    x: Float,
    y: Float
) {
    drawScope.apply {
        val carW = 38f
        val carH = 65f

        rotate(degrees = 270f, pivot = Offset(x, y)) {
            // Draw long red truck back
            drawRoundRect(
                color = Color(0xFFC62828),
                topLeft = Offset(x - carW / 2, y - carH / 2),
                size = Size(carW, carH),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f, 4f)
            )

            // White ladder pattern on back
            drawRect(
                color = Color(0xFFE0E0E0),
                topLeft = Offset(x - carW / 4, y + 2f),
                size = Size(carW / 2, carH / 2 - 6f)
            )
            for (i in 0..4) {
                drawLine(
                    color = Color.Black,
                    start = Offset(x - carW / 4, y + 6f + i * 6f),
                    end = Offset(x + carW / 4, y + 6f + i * 6f),
                    strokeWidth = 2f
                )
            }

            // Cabin windshield
            drawRect(
                color = Color(0xDDFFFFFF),
                topLeft = Offset(x - carW / 2 + 4f, y - carH / 2 + 10f),
                size = Size(carW - 8f, 12f)
            )

            // Sirens! Flashing cyan/red
            drawCircle(Color.Cyan, 5f, Offset(x - carW / 4, y - carH / 4))
            drawCircle(Color.Red, 5f, Offset(x + carW / 4, y - carH / 4))
        }
    }
}

// Traffic sign shapes drawing helpers
private fun drawPrioritySign(drawScope: DrawScope, x: Float, y: Float) {
    drawScope.apply {
        val sizeF = 20f
        
        rotate(degrees = 45f, pivot = Offset(x, y)) {
            drawRect(Color(0xFFFFD54F), Offset(x - sizeF / 2, y - sizeF / 2), Size(sizeF, sizeF))
            drawRect(
                Color.White,
                Offset(x - sizeF / 2, y - sizeF / 2),
                Size(sizeF, sizeF),
                style = Stroke(width = 3f)
            )
        }

        // Sign pole
        drawLine(Color(0xFF888888), Offset(x, y), Offset(x, y + 25f), strokeWidth = 3f)
    }
}

private fun drawYieldSign(drawScope: DrawScope, x: Float, y: Float) {
    drawScope.apply {
        // Sign pole
        drawLine(Color(0xFF888888), Offset(x, y), Offset(x, y + 25f), strokeWidth = 3f)

        val path = androidx.compose.ui.graphics.Path().apply {
            moveTo(x, y + 10f)
            lineTo(x - 12f, y - 10f)
            lineTo(x + 12f, y - 10f)
            close()
        }
        drawPath(path, Color(0xFFC62828))
        drawPath(path, Color.White, style = Stroke(width = 2f))
    }
}
