package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainAppScreen()
            }
        }
    }
}

@Composable
fun MainAppScreen() {
    val viewModel: MatrixViewModel = viewModel()
    val configuration = LocalConfiguration.current
    val isTablet = configuration.screenWidthDp >= 600

    // Tab state: 0 = Matrix Operations, 1 = System of Equations, 2 = Vector Spaces, 3 = AI Chat, 4 = Saved & History
    var activeTab by remember { mutableStateOf(0) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (!isTablet) {
                BottomNavBar(activeTab = activeTab, onTabSelected = { activeTab = it })
            }
        }
    ) { innerPadding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (isTablet) {
                SideNavRail(activeTab = activeTab, onTabSelected = { activeTab = it })
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
                    .background(MaterialTheme.colorScheme.background)
            ) {
                AnimatedContent(
                    targetState = activeTab,
                    transitionSpec = {
                        fadeIn() togetherWith fadeOut()
                    },
                    label = "TabContentAnimation"
                ) { state ->
                    when (state) {
                        0 -> MatrixOpsScreen(viewModel)
                        1 -> SystemSolverScreen(viewModel)
                        2 -> VectorSpacesScreen(viewModel)
                        3 -> AiTutorChatScreen(viewModel)
                        4 -> SavedHistoryScreen(viewModel)
                    }
                }
            }
        }
    }
}

// --- Navigation Layouts ---

@Composable
fun BottomNavBar(activeTab: Int, onTabSelected: (Int) -> Unit) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp
    ) {
        val items = listOf("Ma trận", "Hệ PT", "Vectơ", "Hỏi AI", "Thư viện")
        val icons = listOf(
            Icons.Default.GridOn,
            Icons.Default.Functions,
            Icons.Default.TrendingUp, // Vector indicator
            Icons.Default.School,
            Icons.Default.History
        )

        items.forEachIndexed { index, title ->
            NavigationBarItem(
                selected = activeTab == index,
                onClick = { onTabSelected(index) },
                icon = {
                    Icon(
                        imageVector = getTabIcon(index),
                        contentDescription = title,
                        modifier = Modifier.size(24.dp)
                    )
                },
                label = { Text(title, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                modifier = Modifier.testTag("nav_tab_$index")
            )
        }
    }
}

@Composable
fun SideNavRail(activeTab: Int, onTabSelected: (Int) -> Unit) {
    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surface,
        header = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(vertical = 16.dp)
            ) {
                Icon(
                    Icons.Default.AutoAwesome,
                    contentDescription = "Logo",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp)
                )
                Text(
                    "MatrixPro",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    ) {
        val items = listOf("Ma trận", "Hệ PT", "Vectơ", "Hỏi AI", "Thư viện")
        items.forEachIndexed { index, title ->
            NavigationRailItem(
                selected = activeTab == index,
                onClick = { onTabSelected(index) },
                icon = {
                    Icon(
                        imageVector = getTabIcon(index),
                        contentDescription = title,
                        modifier = Modifier.size(24.dp)
                    )
                },
                label = { Text(title, fontSize = 11.sp) },
                modifier = Modifier.testTag("nav_rail_$index")
            )
        }
    }
}

fun getTabIcon(index: Int): ImageVector {
    return when (index) {
        0 -> Icons.Default.GridOn
        1 -> Icons.Default.Functions
        2 -> Icons.Default.TrendingUp
        3 -> Icons.Default.School
        else -> Icons.Default.History
    }
}

// --- TAB 1: Ma Trận - Screen ---

@Composable
fun MatrixOpsScreen(viewModel: MatrixViewModel) {
    var matrixASaveName by remember { mutableStateOf("") }
    val showSaveDialog = remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // App Title Banner
        item {
            ScreenHeader(
                title = "Phép Tính Ma Trận",
                subtitle = "Thực hiện cộng, trừ, nhân, chia, định thức, nghịch đảo, hạng và trị riêng."
            )
        }

        // Matrix A setup
        item {
            CardContainer(title = "Ma trận A") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        DimensionSelector(
                            label = "Số dòng (Rows)",
                            value = viewModel.rowsA,
                            onValueChange = { viewModel.rowsA = it }
                        )
                        DimensionSelector(
                            label = "Số cột (Cols)",
                            value = viewModel.colsA,
                            onValueChange = { viewModel.colsA = it }
                        )
                    }

                    MatrixGridInput(
                        rows = viewModel.rowsA,
                        cols = viewModel.colsA,
                        gridData = viewModel.matrixAData,
                        updateTrigger = viewModel.matrixUpdateTrigger
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { showSaveDialog.value = true },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .testTag("save_matrix_a_btn")
                        ) {
                            Icon(Icons.Default.Save, contentDescription = "S")
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Lưu Ma Trận", fontSize = 12.sp)
                        }

                        Button(
                            onClick = {
                                for(r in 0..4) {
                                    for(c in 0..4) {
                                        viewModel.matrixAData[r][c] = "0"
                                    }
                                }
                                viewModel.matrixUpdateTrigger++
                            },
                            colors = ButtonDefaults.outlinedButtonColors(),
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = "R")
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Đặt lại", fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // Quick ops grid
        item {
            CardContainer(title = "Phép tính hai ma trận (A & B)") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        DimensionSelector(
                            label = "B: Số dòng",
                            value = viewModel.rowsB,
                            onValueChange = { viewModel.rowsB = it }
                        )
                        DimensionSelector(
                            label = "B: Số cột",
                            value = viewModel.colsB,
                            onValueChange = { viewModel.colsB = it }
                        )
                    }

                    MatrixGridInput(
                        rows = viewModel.rowsB,
                        cols = viewModel.colsB,
                        gridData = viewModel.matrixBData,
                        updateTrigger = viewModel.matrixUpdateTrigger
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text("Chọn phép tính hai ngôi:", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MathOpButton("+", modifier = Modifier.weight(1f)) { viewModel.performAdd() }
                        MathOpButton("-", modifier = Modifier.weight(1f)) { viewModel.performSubtract() }
                        MathOpButton("×", modifier = Modifier.weight(1f)) { viewModel.performMultiply() }
                        MathOpButton("÷ (B⁻¹)", modifier = Modifier.weight(1.2f)) { viewModel.performDivide() }
                    }
                }
            }
        }

        // Matrix A uniary options
        item {
            CardContainer(title = "Các Phép Toán Trên Ma Trận A") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ActionBtn("Định Thức (det)", Modifier.weight(1f)) { viewModel.calculateDetA() }
                        ActionBtn("Nghịch Đảo A⁻¹", Modifier.weight(1f)) { viewModel.calculateInverseA() }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ActionBtn("Tìm Hạng (rank)", Modifier.weight(1f)) { viewModel.calculateRankA() }
                        ActionBtn("Trị/Vectơ riêng", Modifier.weight(1f)) { viewModel.calculateEigenA() }
                    }
                }
            }
        }

        // Output Terminal Console
        item {
            ConsolePanel(title = "Màn hình kết quả tính toán", content = viewModel.consoleOutput)
        }

        // AI Tutor breakdown
        item {
            AiExplanationPanel(
                viewModel = viewModel,
                isAiLoading = viewModel.isAiLoading,
                explanationText = viewModel.explanationText,
                onExplainClick = { viewModel.explainMatrixCalculationAI("ADD") }, // Default
                onCustomExplain = { type -> viewModel.explainMatrixCalculationAI(type) }
            )
        }
    }

    if (showSaveDialog.value) {
        AlertDialog(
            onDismissRequest = { showSaveDialog.value = false },
            title = { Text("Lưu ma trận A") },
            text = {
                Column {
                    Text("Nhập tên ký hiệu gợi nhớ (E.g., A, C, ALPHA, M1...)")
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = matrixASaveName,
                        onValueChange = { matrixASaveName = it },
                        placeholder = { Text("E.g., M1") },
                        modifier = Modifier.testTag("save_matrix_input_name")
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (matrixASaveName.isNotBlank()) {
                        viewModel.saveCurrentAAsMatrix(matrixASaveName)
                        showSaveDialog.value = false
                        matrixASaveName = ""
                    }
                }) {
                    Text("Lưu lại")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog.value = false }) { Text("Hủy") }
            }
        )
    }
}

// --- TAB 2: Hệ Phương Trình - Screen ---

@Composable
fun SystemSolverScreen(viewModel: MatrixViewModel) {
    var isParametricMode by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            ScreenHeader(
                title = "Hệ Phương Trình Tuyến Tính",
                subtitle = "Giải hệ phương trình tuyến tính chính xác và giải biện luận chứa tham số m tự động."
            )
        }

        // Selector mode
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.08f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(4.dp)
            ) {
                TabModeButton(
                    text = "Hệ Số Số Học",
                    selected = !isParametricMode,
                    modifier = Modifier.weight(1f),
                    onClick = { isParametricMode = false }
                )
                TabModeButton(
                    text = "Biện Luận Tham Số m (AI)",
                    selected = isParametricMode,
                    modifier = Modifier.weight(1f),
                    onClick = { isParametricMode = true }
                )
            }
        }

        if (!isParametricMode) {
            // Numeric Mode
            item {
                CardContainer(title = "Thiết lập hệ Ax = b") {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        DimensionSelector(
                            label = "Số ẩn / Số phương trình",
                            value = viewModel.systemSize,
                            onValueChange = { viewModel.systemSize = it }
                        )

                        Text("Nhập hệ số bổ sung [ A | b ]:", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)

                        for (r in 0 until viewModel.systemSize) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("${r + 1}.", style = MaterialTheme.typography.bodySmall, modifier = Modifier.width(16.dp))
                                for (c in 0 until viewModel.systemSize) {
                                    StateCell(
                                        initialValue = viewModel.systemCoeffs[r][c],
                                        onValueChange = { viewModel.systemCoeffs[r][c] = it },
                                        modifier = Modifier.weight(1f),
                                        key1 = r,
                                        key2 = c,
                                        key3 = viewModel.matrixUpdateTrigger
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .width(1.dp)
                                        .height(32.dp)
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                                )
                                StateCell(
                                    initialValue = viewModel.systemConstants[r],
                                    onValueChange = { viewModel.systemConstants[r] = it },
                                    modifier = Modifier.weight(1.1f),
                                    accentBorder = true,
                                    key1 = r,
                                    key2 = viewModel.matrixUpdateTrigger
                                )
                            }
                        }

                        Button(
                            onClick = { viewModel.solveLinearSystem() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("solve_system_btn")
                        ) {
                            Icon(Icons.Default.Functions, contentDescription = "S")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Giải Hệ Bằng Gauss-Jordan", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Console output
            item {
                ConsolePanel(title = "Nghiệm của hệ thống", content = viewModel.consoleOutput)
            }
        } else {
            // Parametric m Mode (AI Driven)
            item {
                CardContainer(title = "Biện Luận Tham Số m Nâng Cao (AI)") {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            "Nhập hệ phương trình hoặc ma trận chứa tham số m tự do của bạn:",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )

                        // Easy Template Selector Row
                        @OptIn(ExperimentalLayoutApi::class)
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            SuggestionChip2(
                                text = "Mẫu: Hệ PT chứa m",
                                onClick = {
                                    viewModel.parametricSystemText = "x + m*y + z = 1\n2*x - y + m*z = 2\nx + y + z = m"
                                }
                            )
                            SuggestionChip2(
                                text = "Mẫu: Ma trận vuông A(m)",
                                onClick = {
                                    viewModel.parametricSystemText = "Ma trận vuông A(m) cấp 3x3:\n[1   2   m]\n[2   m   1]\n[m   1   1]"
                                }
                            )
                        }

                        OutlinedTextField(
                            value = viewModel.parametricSystemText,
                            onValueChange = { viewModel.parametricSystemText = it },
                            placeholder = {
                                Text(
                                    "E.g.:\nx + m*y + z = 1\n" +
                                            "2*x - y + m*z = 2\n" +
                                            "x + y + z = m"
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp)
                                .testTag("parametric_text_input"),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
                        )

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Chọn yêu cầu bạn cần học / giải quyết với m:",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.primary
                        )

                        // 2x2 Button Grid for actions
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { viewModel.explainParametricmAI("SYSTEM") },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                        .testTag("solve_parametric_btn_sys"),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                                ) {
                                    Icon(Icons.Default.Functions, contentDescription = "S", modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Biện luận hệ m", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }

                                Button(
                                    onClick = { viewModel.explainParametricmAI("INVERTIBLE") },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                        .testTag("solve_parametric_btn_inv"),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                                ) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = "C", modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("m để Khả nghịch", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { viewModel.explainParametricmAI("RANK") },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                        .testTag("solve_parametric_btn_rank"),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
                                ) {
                                    Icon(Icons.Default.TrendingUp, contentDescription = "R", modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Biện luận hạng r(A)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }

                                Button(
                                    onClick = { viewModel.explainParametricmAI("SYSTEM_SOLUTIONS") },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                        .testTag("solve_parametric_btn_sol"),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                                ) {
                                    Icon(Icons.Default.FilterList, contentDescription = "L", modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("m để có n nghiệm", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Live AI Workspace report
        if (isParametricMode || viewModel.explanationText.isNotBlank()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Default.AutoAwesome,
                                contentDescription = "AI",
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                "Phân tích Biện luận & Trình bày từ Giáo Sư AI",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        if (viewModel.isAiLoading) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                CircularProgressIndicator()
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    "Giáo sư AI đang biên soạn giáo trình biệt luận m...",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        } else {
                            if (viewModel.explanationText.isNotBlank()) {
                                MarkdownViewer(text = viewModel.explanationText)
                            } else {
                                Text(
                                    "Lời giải và phân tích các bài toán hệ m sẽ hiển thị chi tiết tại đây sau khi bạn nhấn nút 'Giải & Biện Luận...'",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- TAB 3: Không Gian Vectơ - Screen ---

@Composable
fun VectorSpacesScreen(viewModel: MatrixViewModel) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            ScreenHeader(
                title = "Độc Lập Tuyến Tính & Không Gian Vectơ",
                subtitle = "Chứng minh tính độc lập tuyến tính, tìm cơ sở và số chiều của hệ vectơ tự động."
            )
        }

        item {
            CardContainer(title = "Thiết lập hệ tọa độ các vectơ") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        DimensionSelector(
                            label = "Số lượng vectơ",
                            value = viewModel.vectorCount,
                            onValueChange = { viewModel.vectorCount = it }
                        )
                        DimensionSelector(
                            label = "Số chiều vectơ",
                            value = viewModel.vectorDim,
                            onValueChange = { viewModel.vectorDim = it }
                        )
                    }

                    Text("Nhập toạ độ vectơ (Cột tương ứng với vectơ v_i):", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)

                    for (r in 0 until viewModel.vectorDim) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Tọa độ ${r + 1}:", style = MaterialTheme.typography.bodySmall, modifier = Modifier.width(60.dp))
                            for (c in 0 until viewModel.vectorCount) {
                                StateCell(
                                    initialValue = viewModel.vectorData[c][r],
                                    onValueChange = { viewModel.vectorData[c][r] = it },
                                    modifier = Modifier.weight(1f),
                                    key1 = c,
                                    key2 = r,
                                    key3 = viewModel.matrixUpdateTrigger
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { viewModel.analyzeActiveVectors() },
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .testTag("analyze_vectors_btn")
                        ) {
                            Icon(Icons.Default.TrendingUp, contentDescription = "A")
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Tự Động Tính Toán", fontSize = 12.sp)
                        }

                        Button(
                            onClick = { viewModel.explainVectorSpaceAI() },
                            colors = ButtonDefaults.outlinedButtonColors(),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .testTag("explain_vectors_ai_btn")
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = "AI")
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Chứng Minh Toàn Diện (AI)", fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        item {
            ConsolePanel(title = "Màn hình phân tích hệ Vectơ", content = viewModel.consoleOutput)
        }

        if (viewModel.explanationText.isNotBlank() || viewModel.isAiLoading) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.School, contentDescription = "T", tint = MaterialTheme.colorScheme.primary)
                            Text("Giảng Trình Chứng Minh Logic từ AI", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        if (viewModel.isAiLoading) {
                            Box(modifier = Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator()
                            }
                        } else {
                            MarkdownViewer(text = viewModel.explanationText)
                        }
                    }
                }
            }
        }
    }
}

// --- TAB 4: Trợ lý AI - Screen ---

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiTutorChatScreen(viewModel: MatrixViewModel) {
    var userQuestion by remember { mutableStateOf("") }
    val presetQuestions = listOf(
        "Chứng minh cơ sở của không gian vectơ",
        "Tìm cơ sở ảnh (Im f) và hạt nhân (Ker f)",
        "Chéo hóa ma trận đối xứng",
        "Biến đổi trực giao Gramm-Schmidt là gì?"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            ScreenHeader(
                title = "Gia Sư Đại Số AI 24/7",
                subtitle = "Đặt bất kỳ câu hỏi lý thuyết, bài tập hoặc chứng minh để Giáo sư AI giảng giải cực kì chi tiết."
            )
        }

        item {
            CardContainer(title = "Hỏi Giáo sư đại số AI của bạn") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = userQuestion,
                        onValueChange = { userQuestion = it },
                        placeholder = { Text("E.g.: Ma trận chuyển cơ sở từ B sang B' được lập thế nào?") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .testTag("ai_chat_input"),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
                    )

                    Button(
                        onClick = {
                            if (userQuestion.isNotBlank()) {
                                viewModel.askChatBot(userQuestion)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("ai_chat_send_btn")
                    ) {
                        Icon(Icons.Default.Send, contentDescription = "S")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Gửi Câu Hỏi Điện Tử", fontWeight = FontWeight.Bold)
                    }

                    Text("Các câu hỏi ôn tập gợi ý:", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        presetQuestions.forEach { question ->
                            SuggestionChip2(text = question, onClick = {
                                userQuestion = question
                                viewModel.askChatBot(question)
                            })
                        }
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Default.AutoAwesome,
                            contentDescription = "AI",
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            "Phép giảng chi tiết toán học",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (viewModel.isAiLoading) {
                        Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator()
                                Spacer(modifier = Modifier.height(10.dp))
                                Text("Đang lập luận lý trí và trình soạn chi tiết...", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    } else {
                        if (viewModel.explanationText.isNotBlank()) {
                            MarkdownViewer(text = viewModel.explanationText)
                        } else {
                            Text(
                                "Tôi sẽ phân tích bài giải của bạn lý tính và giải thích dưới quy chuẩn giáo dục đại học chuẩn mực tại đây.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }
                    }
                }
            }
        }
    }
}

// --- TAB 5: Lịch Sử & Thư Viện - Screen ---

@Composable
fun SavedHistoryScreen(viewModel: MatrixViewModel) {
    val savedMatrices by viewModel.savedMatrices.collectAsState()
    val calcHistory by viewModel.calcHistory.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            ScreenHeader(
                title = "Kho Lưu Trữ & Lịch Sử",
                subtitle = "Quản lý các ma trận đã lưu động và lịch sử các phép tính đã thực hiện trước đó."
            )
        }

        // Saved Matrices List
        item {
            CardContainer(title = "Các ma trận đã lưu") {
                if (savedMatrices.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "Chưa có ma trận nào được lưu. Bạn có thể lưu ma trận A từ màn hình Phép tính ma trận.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        savedMatrices.forEach { matrix ->
                            SavedMatrixItem(
                                matrix = matrix,
                                onPasteToA = { viewModel.loadMatrixIntoA(matrix) },
                                onPasteToB = { viewModel.loadMatrixIntoB(matrix) },
                                onDelete = { viewModel.deleteMatrix(matrix.name) }
                            )
                        }
                    }
                }
            }
        }

        // Calculation History List
        item {
            CardContainer(title = "Lịch sử tính gần đây") {
                if (calcHistory.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "Bộ lịch sử hiện đang trống.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            TextButton(onClick = { viewModel.clearHistory() }) {
                                Icon(Icons.Default.DeleteSweep, "C")
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Xóa toàn bộ")
                            }
                        }
                        calcHistory.take(15).forEach { history ->
                            HistoryItem(history = history)
                        }
                    }
                }
            }
        }
    }
}

// --- Reusable UI Elements & Components ---

@Composable
fun ScreenHeader(title: String, subtitle: String) {
    val gradient = Brush.horizontalGradient(
        colors = listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)
    )

    Column(modifier = Modifier.padding(bottom = 4.dp)) {
        Text(
            text = title,
            fontSize = 24.sp,
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .width(44.dp)
                .height(4.dp)
                .background(gradient, shape = RoundedCornerShape(2.dp))
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = subtitle,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            lineHeight = 18.sp
        )
    }
}

@Composable
fun CardContainer(title: String, content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title.uppercase(),
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
fun DimensionSelector(label: String, value: Int, onValueChange: (Int) -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.width(4.dp))
        IconButton(
            onClick = { if (value > 1) onValueChange(value - 1) },
            modifier = Modifier
                .size(32.dp)
                .background(
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                    shape = RoundedCornerShape(8.dp)
                )
        ) {
            Text("-", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        Text(
            text = "$value",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.width(18.dp),
            textAlign = TextAlign.Center
        )
        IconButton(
            onClick = { if (value < 5) onValueChange(value + 1) },
            modifier = Modifier
                .size(32.dp)
                .background(
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                    shape = RoundedCornerShape(8.dp)
                )
        ) {
            Text("+", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun StateCell(
    initialValue: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    accentBorder: Boolean = false,
    key1: Any? = null,
    key2: Any? = null,
    key3: Any? = null
) {
    // We remember cellValue using the spatial and update-trigger keys.
    // When any of these keys change (for example, rows size or external reset/load triggers),
    // the remember block is synchronously re-evaluated, keeping everything perfectly in-sync.
    var cellValue by remember(key1, key2, key3) { mutableStateOf(initialValue) }
    
    OutlinedTextInputCell(
        value = cellValue,
        onValueChange = { newValue ->
            cellValue = newValue
            onValueChange(newValue)
        },
        modifier = modifier,
        accentBorder = accentBorder
    )
}

@Composable
fun MatrixGridInput(rows: Int, cols: Int, gridData: Array<Array<String>>, updateTrigger: Int = 0) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        for (r in 0 until rows) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (c in 0 until cols) {
                    StateCell(
                        initialValue = gridData[r][c],
                        onValueChange = { gridData[r][c] = it },
                        modifier = Modifier.weight(1f),
                        key1 = r,
                        key2 = c,
                        key3 = updateTrigger
                    )
                }
            }
        }
    }
}

@Composable
fun OutlinedTextInputCell(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    accentBorder: Boolean = false
) {
    val borderColor = if (accentBorder) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyMedium.copy(
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        ),
        modifier = modifier
            .height(42.dp)
            .border(
                width = 1.5.dp,
                color = borderColor,
                shape = RoundedCornerShape(8.dp)
            )
            .background(
                color = if (accentBorder) MaterialTheme.colorScheme.tertiary.copy(alpha = 0.03f) else Color.Transparent,
                shape = RoundedCornerShape(8.dp)
            )
            .wrapContentHeight(Alignment.CenterVertically),
        decorationBox = { innerTextField ->
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                if (value.isEmpty()) {
                    Text(
                        "0",
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.25f),
                        fontSize = 14.sp
                    )
                }
                innerTextField()
            }
        }
    )
}

@Composable
fun MathOpButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
        contentPadding = PaddingValues(0.dp),
        modifier = modifier
            .height(44.dp)
            .minimumInteractiveComponentSize()
    ) {
        Text(text = text, fontSize = 16.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun ActionBtn(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        contentPadding = PaddingValues(0.dp),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)),
        modifier = modifier
            .height(40.dp)
            .minimumInteractiveComponentSize()
    ) {
        Text(text = text, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
fun TabModeButton(text: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(
                color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent
            )
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp
        )
    }
}

@Composable
fun ConsolePanel(title: String, content: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F182A)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(modifier = Modifier.size(8.dp).background(Color(0xFF22C55E), RoundedCornerShape(4.dp)))
                Text(
                    text = title.uppercase(),
                    color = Color(0xFF38BDF8),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 1.sp
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF020617))
                    .border(0.5.dp, Color(0xFF1E293B))
                    .padding(12.dp)
            ) {
                ScrollableText(
                    text = if (content.isBlank()) "> Đang chờ nhập ma trận và lệnh thực thi..." else content,
                    color = if (content.startsWith("LỖI")) Color(0xFFEF4444) else Color(0xFF34D399)
                )
            }
        }
    }
}

@Composable
fun ScrollableText(text: String, color: Color) {
    val scroll = rememberScrollState()
    Text(
        text = text,
        fontFamily = FontFamily.Monospace,
        fontSize = 13.sp,
        color = color,
        lineHeight = 18.sp,
        modifier = Modifier
            .horizontalScroll(scroll)
            .fillMaxWidth()
    )
}

@Composable
fun SavedMatrixItem(
    matrix: SavedMatrix,
    onPasteToA: () -> Unit,
    onPasteToB: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier
                            .background(
                                MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f),
                                RoundedCornerShape(6.dp)
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(matrix.name, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.secondary)
                    }
                    Text("Cỡ: ${matrix.rows}x${matrix.cols}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    matrix.dataString.replace("\n", " | "),
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = onPasteToA) { Text("Dán A", fontSize = 12.sp) }
                TextButton(onClick = onPasteToB) { Text("Dán B", fontSize = 12.sp) }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "D", tint = Color(0xFFEF4444))
                }
            }
        }
    }
}

@Composable
fun HistoryItem(history: CalcHistory) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.04f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(history.title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                Text(
                    java.text.SimpleDateFormat("HH:mm:ss dd/MM", java.util.Locale.getDefault()).format(java.util.Date(history.timestamp)),
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                )
            }
            if (history.expression.isNotBlank()) {
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    history.expression,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 2,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.03f))
                    .padding(8.dp)
            ) {
                Text(
                    history.result,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SuggestionChip2(text: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        Text(text, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
    }
}

// --- TAB 1 Specific AI Assist Explanantion Trigger ---

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiExplanationPanel(
    viewModel: MatrixViewModel,
    isAiLoading: Boolean,
    explanationText: String,
    onExplainClick: () -> Unit,
    onCustomExplain: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    Icons.Default.AutoAwesome,
                    contentDescription = "AI Assistant",
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    "Trợ Lý Học Tập Đại Số Tuyến Tính AI",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                "Bạn muốn biết cách giải từng bước cho kết quả tính của ma trận trên? Chọn phép tính cần giải thích:",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )

            Spacer(modifier = Modifier.height(8.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SuggestionChip2("Cộng A+B") { onCustomExplain("ADD") }
                SuggestionChip2("Trừ A-B") { onCustomExplain("SUB") }
                SuggestionChip2("Nhân A*B") { onCustomExplain("MUL") }
                SuggestionChip2("Tính det(A)") { onCustomExplain("DET") }
                SuggestionChip2("Tìm Nghịch đảo A⁻¹") { onCustomExplain("INV") }
                SuggestionChip2("Tính Hạng rank(A)") { onCustomExplain("RANK") }
                SuggestionChip2("Giải Trị riêng A") { onCustomExplain("EIGEN") }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (isAiLoading) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Giáo Sư AI đang soạn toán giảng trình chi tiết...",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            } else {
                if (explanationText.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.02f))
                            .padding(12.dp)
                    ) {
                        MarkdownViewer(text = explanationText)
                    }
                } else {
                    Text(
                        "Hãy bấm một phép toán ở trên để Giáo Sư AI phân tích lời giải chi tiết theo chuẩn mực sách giáo khoa đại số tuyến tính.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

// --- Extremely Lightweight Custom Markdown Engine ---

@Composable
fun MarkdownViewer(text: String, modifier: Modifier = Modifier) {
    val lines = text.split("\n")
    Column(modifier = modifier.padding(vertical = 4.dp)) {
        for (line in lines) {
            val trimmed = line.trim()
            if (trimmed.startsWith("###")) {
                Text(
                    text = trimmed.removePrefix("###").trim(),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier.padding(top = 10.dp, bottom = 4.dp)
                )
            } else if (trimmed.startsWith("##")) {
                Text(
                    text = trimmed.removePrefix("##").trim(),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.secondary
                    ),
                    modifier = Modifier.padding(top = 14.dp, bottom = 6.dp)
                )
            } else if (trimmed.startsWith("#")) {
                Text(
                    text = trimmed.removePrefix("#").trim(),
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.secondary
                    ),
                    modifier = Modifier.padding(top = 18.dp, bottom = 8.dp)
                )
            } else if (trimmed.startsWith("-") || trimmed.startsWith("*")) {
                Row(modifier = Modifier.padding(start = 8.dp).padding(vertical = 2.dp)) {
                    Text(
                        "•  ",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = processBoldText(trimmed.substring(1).trim()),
                        style = MaterialTheme.typography.bodyMedium,
                        lineHeight = 20.sp
                    )
                }
            } else if (trimmed.startsWith("$$") || trimmed.contains("\\begin{pmatrix}")) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .background(
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.06f),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .border(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(12.dp)
                ) {
                    Text(
                        text = cleanLatex(trimmed),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        ),
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            } else if (trimmed.isNotBlank()) {
                Text(
                    text = processBoldText(trimmed),
                    style = MaterialTheme.typography.bodyMedium,
                    lineHeight = 22.sp,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }
        }
    }
}

fun processBoldText(input: String): AnnotatedString {
    val builder = AnnotatedString.Builder()
    val parts = input.split("**")
    for (i in parts.indices) {
        if (i % 2 == 1) {
            builder.pushStyle(SpanStyle(fontWeight = FontWeight.Bold))
            builder.append(parts[i])
            builder.pop()
        } else {
            builder.append(parts[i])
        }
    }
    return builder.toAnnotatedString()
}

fun cleanLatex(input: String): String {
    return input
        .replace("\\begin{pmatrix}", "\n[ ")
        .replace("\\end{pmatrix}", " ]\n")
        .replace("\\\\", " |\n  ")
        .replace("&", "   ")
        .replace("$$", "")
        .replace("\$", "")
        .replace("\\lambda", "λ")
        .replace("\\in", "∈")
        .replace("\\mathbb{R}", "ℝ")
        .trim()
}
