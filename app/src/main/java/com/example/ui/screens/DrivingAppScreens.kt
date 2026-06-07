package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ExamHistory
import com.example.data.Question
import com.example.ui.ChatMessage
import com.example.ui.DrivingViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun MainAppContent(
    viewModel: DrivingViewModel,
    modifier: Modifier = Modifier
) {
    val activeTab by viewModel.activeTab.collectAsState()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = activeTab == "dashboard",
                    onClick = { viewModel.activeTab.value = "dashboard" },
                    icon = { Icon(Icons.Filled.Home, contentDescription = "Trang chủ") },
                    label = { Text("Trang chủ", fontSize = 11.sp) }
                )
                NavigationBarItem(
                    selected = activeTab == "practice",
                    onClick = { viewModel.activeTab.value = "practice" },
                    icon = { Icon(Icons.Filled.Book, contentDescription = "Luyện tập") },
                    label = { Text("Luyện tập", fontSize = 11.sp) }
                )
                NavigationBarItem(
                    selected = activeTab == "test",
                    onClick = { viewModel.activeTab.value = "test" },
                    icon = { Icon(Icons.Filled.Assignment, contentDescription = "Thi thử") },
                    label = { Text("Thi thử", fontSize = 11.sp) }
                )
                NavigationBarItem(
                    selected = activeTab == "sahinh",
                    onClick = { viewModel.activeTab.value = "sahinh" },
                    icon = { Icon(Icons.Filled.DirectionsCar, contentDescription = "Sa hình") },
                    label = { Text("Sa hình", fontSize = 11.sp) }
                )
                NavigationBarItem(
                    selected = activeTab == "ai_tutor",
                    onClick = { viewModel.activeTab.value = "ai_tutor" },
                    icon = { Icon(Icons.Filled.Psychology, contentDescription = "Hỏi AI") },
                    label = { Text("Hỏi AI", fontSize = 11.sp) }
                )
            }
        }
    ) { innerPadding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            color = MaterialTheme.colorScheme.background
        ) {
            when (activeTab) {
                "dashboard" -> DashboardScreen(viewModel)
                "practice" -> PracticeScreen(viewModel)
                "test" -> TestScreen(viewModel)
                "sahinh" -> InteractiveSaHinhScreen(viewModel)
                "ai_tutor" -> AiTutorScreen(viewModel)
            }
        }
    }
}

// --- 1. Dashboard / Trang chủ ---
@Composable
fun DashboardScreen(viewModel: DrivingViewModel) {
    val selectedLicense by viewModel.selectedLicense.collectAsState()
    val examLogs by viewModel.examLogs.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome Poster
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primary,
                                MaterialTheme.colorScheme.secondary
                            )
                        )
                    )
                    .padding(20.dp)
            ) {
                Column {
                    Text(
                        text = "LUYỆN THI GPLX OTO 600 CÂU",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            letterSpacing = 1.2.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Ôn tập hiệu quả cho các hạng B1, B2, và C. Nhớ mẹo nhanh và di chuyển sa hình 3D.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }
        }

        // License Selection
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "CHỌN HẠNG GIẤY PHÉP LÁI XE",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("B1", "B2", "C").forEach { license ->
                            val isSelected = selectedLicense == license
                            Button(
                                onClick = { viewModel.selectedLicense.value = license },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
                                ),
                                modifier = Modifier.weight(1f),
                                border = if (!isSelected) BorderStroke(1.dp, MaterialTheme.colorScheme.outline) else null,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = license,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = when (selectedLicense) {
                            "B1" -> "• B1 (Số tự động): 30 câu hỏi, thời gian 20 phút. Yêu cầu đạt 27/30 điểm, không sai câu hỏi điểm liệt."
                            "B2" -> "• B2 (Số sàn & tự động): 35 câu hỏi, thời gian 22 phút. Yêu cầu đạt 32/35 điểm, không sai câu hỏi điểm liệt."
                            "C" -> "• C (Xe tải nặng): 40 câu hỏi, thời gian 24 phút. Yêu cầu đạt 36/40 điểm, không sai câu hỏi điểm liệt."
                            else -> ""
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Statistics Overview
        item {
            val totalTests = examLogs.size
            val passedTests = examLogs.count { it.isPassed }
            val passRate = if (totalTests > 0) (passedTests.toFloat() / totalTests * 100).toInt() else 0

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "TIẾN TRÌNH THI THỬ (THỐNG KÊ)",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            Text(text = "$totalTests", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text(text = "Lượt thi thử", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            Text(text = "$passedTests", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                            Text(text = "Số lượt đỗ", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            Text(text = "$passRate%", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                            Text(text = "Tỷ lệ đỗ", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        // Select Learning Category Card
        item {
            Text(
                text = "ÔN TẬP PHÂN LOẠI THEO CHỦ ĐỀ",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }

        val categories = listOf(
            Triple("Khái niệm", "Trắc nghiệm khái niệm, luật giao thông cơ bản.", Icons.Filled.Rule),
            Triple("Văn hóa", "Đạo đức tài xế xe, văn hóa khi gặp ngã tư.", Icons.Filled.Face),
            Triple("Kỹ thuật", "Kỹ thuật kiểm soát phanh, cơ cấu máy ô tô.", Icons.Filled.Build),
            Triple("Biển báo", "Hiệu lệnh chỉ dẫn, nguy hiểm, vòng tròn cấm.", Icons.Filled.Warning),
            Triple("Sa hình", "Tình huống giải sa hình, thứ tự ưu tiên xe.", Icons.Filled.AltRoute),
            Triple("Điểm liệt", "Các câu điểm liệt bắt buộc phải trả lời đúng!", Icons.Filled.Report)
        )

        items(categories) { (category, details, icon) ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        viewModel.selectCategory(category)
                        viewModel.activeTab.value = "practice"
                    },
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (category == "Điểm liệt") Color(0xFFFFEBEE) else MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(1.dp, if (category == "Điểm liệt") Color(0xFFEF9A9A) else MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(
                                if (category == "Điểm liệt") Color(0xFFD32F2F) else MaterialTheme.colorScheme.primaryContainer,
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = category,
                            tint = if (category == "Điểm liệt") Color.White else MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = category,
                            fontWeight = FontWeight.Bold,
                            color = if (category == "Điểm liệt") Color(0xFFC62828) else MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = details,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Icon(Icons.Filled.KeyboardArrowRight, contentDescription = "Go to")
                }
            }
        }
    }
}

// --- 2. Practice Screen / Luyện tập ---
@Composable
fun PracticeScreen(viewModel: DrivingViewModel) {
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val questionIndex by viewModel.practiceQuestionIndex.collectAsState()
    val chosenOptionIndex by viewModel.chosenOptionIndex.collectAsState()
    val isRevealed by viewModel.isAnswerRevealed.collectAsState()
    val aiExplanation by viewModel.aiExplanation.collectAsState()
    val isAiLoading by viewModel.isAiLoading.collectAsState()
    val bookmarkedIds by viewModel.bookmarkedIds.collectAsState()

    val questions = viewModel.getFilteredPracticeQuestions()
    val activeQuestion = questions.getOrNull(questionIndex)
    val totalCount = questions.size

    val categories = listOf("Tất cả", "Khái niệm", "Văn hóa", "Kỹ thuật", "Biển báo", "Sa hình", "Điểm liệt", "Bookmarks")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Horizontal Slider of Categories
        ScrollableTabRow(
            selectedTabIndex = categories.indexOf(selectedCategory).coerceAtLeast(0),
            edgePadding = 0.dp,
            containerColor = Color.Transparent,
            divider = {}
        ) {
            categories.forEach { cat ->
                Tab(
                    selected = selectedCategory == cat,
                    onClick = { viewModel.selectCategory(cat) },
                    text = { Text(cat, fontSize = 12.sp) }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (activeQuestion == null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Filled.Inbox,
                        contentDescription = "Empty list",
                        modifier = Modifier.size(50.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (selectedCategory == "Bookmarks") "Chưa lưu câu hỏi yêu thích nào!" else "Không tìm thấy câu hỏi phù hợp.",
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        } else {
            // Slider index indicator
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Câu ${questionIndex + 1} / $totalCount",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.titleMedium
                )

                // Bookmark toggle button
                IconButton(onClick = { viewModel.toggleBookmark(activeQuestion.id) }) {
                    Icon(
                        imageVector = if (bookmarkedIds.contains(activeQuestion.id)) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = "Bookmark question",
                        tint = if (bookmarkedIds.contains(activeQuestion.id)) Color.Red else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    // Question Body Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            // Critical badge
                            if (activeQuestion.isCritical) {
                                Box(
                                    modifier = Modifier
                                        .background(Color(0xFFD32F2F), RoundedCornerShape(4.dp))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Filled.Report,
                                            contentDescription = "Critical",
                                            tint = Color.White,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "🚨 ĐIỂM LIỆT (BẮT BUỘC ĐÚNG)",
                                            color = Color.White,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                            }

                            // Dynamic visual drawing for Signs if it's "Biển báo"
                            if (activeQuestion.category == "Biển báo") {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    TrafficSignIndicator(questionId = activeQuestion.id)
                                }
                            }

                            Text(
                                text = activeQuestion.content,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    lineHeight = 22.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Options
                itemsIndexed(activeQuestion.options) { oIdx, option ->
                    val isSelected = chosenOptionIndex == oIdx
                    val isCorrect = oIdx == activeQuestion.correctOptionIndex

                    val cardColor by animateColorAsState(
                        targetValue = when {
                            isRevealed && isCorrect -> MaterialTheme.colorScheme.secondaryContainer // Harmonious Green mint Container for correct
                            isRevealed && isSelected && !isCorrect -> Color(0xFFFFCDD2) // Red for wrong
                            isSelected -> MaterialTheme.colorScheme.primaryContainer
                            else -> MaterialTheme.colorScheme.surface
                        },
                        label = "cardColor"
                    )

                    val cardBorder = if (isSelected && !isRevealed) {
                        BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                    } else if (isRevealed && isCorrect) {
                        BorderStroke(1.dp, MaterialTheme.colorScheme.secondary)
                    } else if (isRevealed && isSelected && !isCorrect) {
                        BorderStroke(1.dp, Color(0xFFD32F2F))
                    } else {
                        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (!isRevealed) {
                                    viewModel.submitPracticeAnswer(activeQuestion, oIdx)
                                }
                            },
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(containerColor = cardColor),
                        border = cardBorder
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = {
                                    if (!isRevealed) {
                                        viewModel.submitPracticeAnswer(activeQuestion, oIdx)
                                    }
                                },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = MaterialTheme.colorScheme.primary
                                )
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            Text(
                                text = option,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f)
                            )

                            if (isRevealed) {
                                Icon(
                                    imageVector = if (isCorrect) Icons.Filled.CheckCircle else if (isSelected) Icons.Filled.Cancel else Icons.Filled.ChevronRight,
                                    contentDescription = "Answer result",
                                    tint = if (isCorrect) MaterialTheme.colorScheme.secondary else if (isSelected) Color(0xFFD32F2F) else Color.Transparent
                                )
                            }
                        }
                    }
                }

                // Explanation Block (Revealed after choosing)
                if (isRevealed) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Filled.Lightbulb,
                                        contentDescription = "Explanation",
                                        tint = MaterialTheme.colorScheme.secondary
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "GIẢI THÍCH ĐÁP ÁN",
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }

                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = activeQuestion.explanation,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Spacer(modifier = Modifier.height(10.dp))
                                Divider(color = MaterialTheme.colorScheme.outline)
                                Spacer(modifier = Modifier.height(10.dp))

                                // AI Explains Button
                                if (aiExplanation == null && !isAiLoading) {
                                    Button(
                                        onClick = { viewModel.fetchAiExplanation(activeQuestion, chosenOptionIndex ?: 0) },
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Icon(Icons.Filled.Psychology, contentDescription = "AI")
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("💡 GIẢI THÍCH DƯỚI DẠNG AI GIÁO VIÊN")
                                    }
                                } else if (isAiLoading) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        CircularProgressIndicator(modifier = Modifier.size(24.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("AI Giáo Viên đang giải thích luật...", fontSize = 12.sp)
                                    }
                                } else {
                                    Text(
                                        text = "💡 Giải thích từ Giáo viên AI:",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = aiExplanation ?: "",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "(*Nội dung phản hồi trực tiếp dựa trên Generative AI)",
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Navigation Row: PREV and NEXT
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                OutlinedButton(
                    onClick = {
                        if (questionIndex > 0) {
                            viewModel.practiceQuestionIndex.value = questionIndex - 1
                            viewModel.resetPracticeAnswer()
                        }
                    },
                    enabled = questionIndex > 0
                ) {
                    Text("CÂU TRƯỚC")
                }

                Button(
                    onClick = {
                        if (questionIndex < totalCount - 1) {
                            viewModel.practiceQuestionIndex.value = questionIndex + 1
                            viewModel.resetPracticeAnswer()
                        }
                    }
                ) {
                    Text(if (questionIndex == totalCount - 1) "HOÀN THÀNH" else "CÂU TIẾP THEO")
                }
            }
        }
    }
}

// Custom Traffic signs visual sketches on canvas
@Composable
fun TrafficSignIndicator(questionId: Int) {
    Canvas(
        modifier = Modifier
            .size(100.dp)
            .background(Color.Transparent)
    ) {
        val sizeL = size.width
        val centerX = sizeL / 2
        val centerY = sizeL / 2

        when (questionId) {
            11 -> { // Biển cấm
                drawCircle(Color(0xFFD32F2F), radius = 45f, center = Offset(centerX, centerY))
                drawCircle(Color.White, radius = 35f, center = Offset(centerX, centerY))
                drawLine(
                    color = Color(0xFFD32F2F),
                    start = Offset(centerX - 25f, centerY - 25f),
                    end = Offset(centerX + 25f, centerY + 25f),
                    strokeWidth = 6f
                )
            }
            12 -> { // Biển nguy hiểm
                val path = androidx.compose.ui.graphics.Path().apply {
                    moveTo(centerX, centerY - 45f)
                    lineTo(centerX + 45f, centerY + 35f)
                    lineTo(centerX - 45f, centerY + 35f)
                    close()
                }
                drawPath(path, Color(0xFFD32F2F))

                val innerPath = androidx.compose.ui.graphics.Path().apply {
                    moveTo(centerX, centerY - 32f)
                    lineTo(centerX + 35f, centerY + 30f)
                    lineTo(centerX - 35f, centerY + 30f)
                    close()
                }
                drawPath(innerPath, Color(0xFFFFD54F))

                drawRect(Color.Black, Offset(centerX - 3f, centerY - 10f), Size(6f, 20f))
                drawCircle(Color.Black, 3.5f, Offset(centerX, centerY + 18f))
            }
            13 -> { // Biển hiệu lệnh
                drawCircle(Color(0xFF1976D2), radius = 45f, center = Offset(centerX, centerY))
                drawLine(
                    color = Color.White,
                    start = Offset(centerX, centerY + 25f),
                    end = Offset(centerX, centerY - 25f),
                    strokeWidth = 6f
                )
                val pathTip = androidx.compose.ui.graphics.Path().apply {
                    moveTo(centerX, centerY - 30f)
                    lineTo(centerX - 10f, centerY - 15f)
                    lineTo(centerX + 10f, centerY - 15f)
                    close()
                }
                drawPath(pathTip, Color.White)
            }
            else -> {
                drawCircle(Color(0xFFFFB74D), radius = 45f, center = Offset(centerX, centerY))
            }
        }
    }
}

// --- 3. Mock Exam / Thi thử ---
@Composable
fun TestScreen(viewModel: DrivingViewModel) {
    val selectedLicense by viewModel.selectedLicense.collectAsState()
    val isExamActive by viewModel.isExamActive.collectAsState()
    val examQuestions by viewModel.examQuestions.collectAsState()
    val examAnswers by viewModel.examAnswers.collectAsState()
    val timeSeconds by viewModel.examTimeSeconds.collectAsState()
    val examResult by viewModel.examResult.collectAsState()

    var activeQuestionIndex by remember { mutableStateOf(0) }

    if (!isExamActive && examResult == null) {
        // Welcome and explanation
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        Icons.Filled.AssignmentTurnedIn,
                        contentDescription = "Test ready",
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "KHỞI CHẠY THI THỬ HẠNG $selectedLicense",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Hệ thống tự động phát ngẫu nhiên đề thi mô tả đúng phân bổ quy chuẩn của Bộ Giao thông Vận tải Việt Nam.",
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val qCount = when (selectedLicense) {
                            "B1" -> 30; "B2" -> 35; "C" -> 40; else -> 35
                        }
                        val limitM = when (selectedLicense) {
                            "B1" -> 20; "B2" -> 22; "C" -> 24; else -> 22
                        }
                        val minPass = when (selectedLicense) {
                            "B1" -> 27; "B2" -> 32; "C" -> 36; else -> 32
                        }

                        DetailBulletRow("Tổng câu hỏi:", "$qCount câu")
                        DetailBulletRow("Thời gian làm bài:", "$limitM phút")
                        DetailBulletRow("Yêu cầu tối thiểu đạt:", "$minPass câu đúng")
                        DetailBulletRow("Điều kiện CỰC KỲ QUAN TRỌNG:", "Không trả lời sai bất kỳ CÂU HỎI ĐIỂM LIỆT nào (sai 1 câu điểm liệt sẽ Truột hoàn toàn đề thi!).")
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            activeQuestionIndex = 0
                            viewModel.startExam()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("BẮT ĐẦU LÀM BÀI", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    } else if (isExamActive) {
        // Exam running dynamic panel
        val activeQuestion = examQuestions.getOrNull(activeQuestionIndex)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Header timer and quick submit
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val mins = timeSeconds / 60
                val secs = timeSeconds % 60
                val timerColor = if (timeSeconds < 120) Color.Red else MaterialTheme.colorScheme.primary

                Card(
                    colors = CardDefaults.cardColors(containerColor = timerColor.copy(alpha = 0.1f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Filled.Timer,
                            contentDescription = "Countdown Timer",
                            tint = timerColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = String.format("%02d:%02d", mins, secs),
                            color = timerColor,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                }

                Button(
                    onClick = { viewModel.submitExam() },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                ) {
                    Text("NỘP BÀI", fontWeight = FontWeight.Bold, color = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text("Danh sách câu hỏi:", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))

            ScrollableTabRow(
                selectedTabIndex = activeQuestionIndex,
                edgePadding = 0.dp,
                containerColor = Color.Transparent,
                divider = {}
            ) {
                examQuestions.forEachIndexed { qIdx, question ->
                    val isAnswered = examAnswers.containsKey(question.id)
                    val activeColor = if (activeQuestionIndex == qIdx) {
                        MaterialTheme.colorScheme.primary
                    } else if (isAnswered) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    }

                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp, vertical = 4.dp)
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(activeColor)
                            .clickable { activeQuestionIndex = qIdx },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${qIdx + 1}",
                            color = if (activeQuestionIndex == qIdx) Color.White else MaterialTheme.colorScheme.onSurface,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Active question content
            if (activeQuestion != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxSize()
                    ) {
                        // Point list indicator
                        if (activeQuestion.isCritical) {
                            Box(
                                modifier = Modifier
                                    .background(Color(0xFFD32F2F), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text("🚨 CÂU HỎI ĐIỂM LIỆT", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }

                        if (activeQuestion.category == "Biển báo") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                TrafficSignIndicator(questionId = activeQuestion.id)
                            }
                        }

                        Text(
                            text = "Câu hỏi ${activeQuestionIndex + 1}: " + activeQuestion.content,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            lineHeight = 22.sp
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Custom scrollable answers column
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            itemsIndexed(activeQuestion.options) { oIdx, textOption ->
                                val selectedAnswerForQ = examAnswers[activeQuestion.id]
                                val userChoseThis = selectedAnswerForQ == oIdx

                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            viewModel.selectExamAnswer(activeQuestion.id, oIdx)
                                        },
                                    border = BorderStroke(
                                        width = if (userChoseThis) 2.dp else 1.dp,
                                        color = if (userChoseThis) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                                    ),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (userChoseThis) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RadioButton(
                                            selected = userChoseThis,
                                            onClick = { viewModel.selectExamAnswer(activeQuestion.id, oIdx) }
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(text = textOption, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Jump Buttons bottom bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                OutlinedButton(
                    onClick = {
                        if (activeQuestionIndex > 0) activeQuestionIndex -= 1
                    },
                    modifier = Modifier.weight(1f),
                    enabled = activeQuestionIndex > 0
                ) {
                    Text("CÂU TRƯỚC")
                }

                Spacer(modifier = Modifier.width(12.dp))

                Button(
                    onClick = {
                        if (activeQuestionIndex < examQuestions.size - 1) {
                            activeQuestionIndex += 1
                        } else {
                            viewModel.submitExam()
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (activeQuestionIndex == examQuestions.size - 1) "HOÀN THÀNH" else "CÂU TIẾP")
                }
            }
        }
    } else if (examResult != null) {
        // SUBMITTED RESULT VIEW PANEL
        val res = examResult!!

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (res.isPassed) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
                )
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = if (res.isPassed) Icons.Filled.VerifiedUser else Icons.Filled.Error,
                        contentDescription = "Result Status",
                        tint = if (res.isPassed) MaterialTheme.colorScheme.secondary else Color(0xFFD32F2F),
                        modifier = Modifier.size(72.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = if (res.isPassed) "BẠN ĐÃ THI ĐỖ!" else "BẠN KHÔNG ĐẠT",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleLarge,
                        color = if (res.isPassed) MaterialTheme.colorScheme.secondary else Color(0xFFC62828)
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Số câu đúng: ${res.correctAnswers} / ${res.totalQuestions}",
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.Black
                    )

                    if (res.hasCriticalError) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Lưu ý: Bạn bị đánh trượt do trả lời sai CÂU HỎI ĐIỂM LIỆT. Luật việt nam quy định học sinh sai 1 câu điểm liệt sẽ bị rớt kì thi sát hạch lý thuyết.",
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFC62828),
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = { viewModel.cancelExam() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (res.isPassed) MaterialTheme.colorScheme.secondary else Color(0xFFD32F2F)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("VỀ VÒNG THI THỬ", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun DetailBulletRow(label: String, valText: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(text = label, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodySmall)
        Text(
            text = valText,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f)
        )
    }
}

// --- 4. Sa hình Screen ---
@Composable
fun InteractiveSaHinhScreen(viewModel: DrivingViewModel) {
    val scenarioIndex by viewModel.sahinhScenario.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        SaHinhPlayground(
            modifier = Modifier.weight(1f),
            scenarioIndex = scenarioIndex,
            onScenarioChange = { viewModel.sahinhScenario.value = it }
        )
    }
}

// --- 5. AI Tutor Screen ---
@Composable
fun AiTutorScreen(viewModel: DrivingViewModel) {
    val chatQuery by viewModel.chatQuery.collectAsState()
    val chatHistory by viewModel.chatHistory.collectAsState()
    val isChatLoading by viewModel.isChatLoading.collectAsState()
    val focusManager = LocalFocusManager.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Poster intro AI Teacher
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(45.dp)
                        .background(MaterialTheme.colorScheme.primary, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Psychology, contentDescription = "AI Head", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "GIÁO VIÊN AI - HỖ TRỢ LUẬT LÁI XE",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "Hỏi bất cứ thắc mắc gì về luật đường bộ, mức phạt, mẹo giải sa hình khó.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Chats lists
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (chatHistory.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Filled.ChatBubbleOutline,
                                contentDescription = "No chats",
                                modifier = Modifier.size(48.dp),
                                tint = MaterialTheme.colorScheme.outline
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "Thầy giáo AI đã sẵn sàng trợ giúp bạn. Đặt câu hỏi bên dưới!",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(chatHistory) { message ->
                    ChatMessageRow(message = message)
                }
            }

            if (isChatLoading) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.Start,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("AI Giáo viên đang nhập...", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Bottom dialog input query
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = chatQuery,
                onValueChange = { viewModel.chatQuery.value = it },
                placeholder = { Text("Hỏi luật giao thông đường bộ...", fontSize = 13.sp) },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                ),
                maxLines = 2
            )

            Spacer(modifier = Modifier.width(8.dp))

            FloatingActionButton(
                onClick = {
                    focusManager.clearFocus()
                    viewModel.sendChatMessage()
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(Icons.Filled.Send, contentDescription = "Send", modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
fun ChatMessageRow(message: ChatMessage) {
    val containerColor = if (message.isUser) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }

    val textColor = if (message.isUser) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    val bubbleAlignment = if (message.isUser) Alignment.End else Alignment.Start

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = bubbleAlignment
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 280.dp)
                .clip(
                    RoundedCornerShape(
                        topStart = 12.dp,
                        topEnd = 12.dp,
                        bottomStart = if (message.isUser) 12.dp else 2.dp,
                        bottomEnd = if (message.isUser) 2.dp else 12.dp
                    )
                )
                .background(containerColor)
                .padding(12.dp)
        ) {
            Column {
                Text(
                    text = if (message.isUser) "Tôi" else "AI Giáo Viên",
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = if (message.isUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(bottom = 2.dp)
                )
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodySmall,
                    color = textColor,
                    lineHeight = 18.sp
                )
            }
        }
    }
}
