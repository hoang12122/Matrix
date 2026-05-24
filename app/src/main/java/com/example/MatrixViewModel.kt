package com.example

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MatrixViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    private val repository = MatrixRepository(database.matrixDao())

    val savedMatrices: StateFlow<List<SavedMatrix>> = repository.allSavedMatrices
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val calcHistory: StateFlow<List<CalcHistory>> = repository.calcHistory
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Matrix A inputs
    var rowsA by mutableStateOf(3)
    var colsA by mutableStateOf(3)
    var matrixAData = Array(5) { Array(5) { "" } } // Maximum size 5x5 for inputting

    // Matrix B inputs
    var rowsB by mutableStateOf(3)
    var colsB by mutableStateOf(3)
    var matrixBData = Array(5) { Array(5) { "" } } // Maximum size 5x5

    // System of Equations inputs
    var systemSize by mutableStateOf(3)
    var systemCoeffs = Array(5) { Array(5) { "" } }
    var systemConstants = Array(5) { "" }
    var parametricSystemText by mutableStateOf(
        "x + m*y + z = 1\n" +
        "x + y + m*z = m\n" +
        "m*x + y + z = 1"
    )

    // Vector Space inputs
    var vectorCount by mutableStateOf(3)
    var vectorDim by mutableStateOf(3)
    var vectorData = Array(5) { Array(5) { "" } }

    var matrixUpdateTrigger by mutableStateOf(0)

    // AI Explanations and states
    var isAiLoading by mutableStateOf(false)
    var explanationText by mutableStateOf("")
    var consoleOutput by mutableStateOf("")

    init {
        // Populate standard defaults
        matrixAData[0][0] = "1"; matrixAData[0][1] = "2"; matrixAData[0][2] = "-1"
        matrixAData[1][0] = "2"; matrixAData[1][1] = "0"; matrixAData[1][2] = "1"
        matrixAData[2][0] = "1"; matrixAData[2][1] = "-1"; matrixAData[2][2] = "1"

        matrixBData[0][0] = "2"; matrixBData[0][1] = "1"; matrixBData[0][2] = "0"
        matrixBData[1][0] = "0"; matrixBData[1][1] = "1"; matrixBData[1][2] = "-1"
        matrixBData[2][0] = "1"; matrixBData[2][1] = "1"; matrixBData[2][2] = "2"

        // System matrix defaults
        systemCoeffs[0][0] = "1"; systemCoeffs[0][1] = "1"; systemCoeffs[0][2] = "-1"; systemConstants[0] = "1"
        systemCoeffs[1][0] = "2"; systemCoeffs[1][1] = "-1"; systemCoeffs[1][2] = "1"; systemConstants[1] = "3"
        systemCoeffs[2][0] = "1"; systemCoeffs[2][1] = "0"; systemCoeffs[2][2] = "1"; systemConstants[2] = "2"

        // Vector space defaults
        vectorData[0][0] = "1"; vectorData[0][1] = "2"; vectorData[0][2] = "1"
        vectorData[1][0] = "-1"; vectorData[1][1] = "0"; vectorData[1][2] = "2"
        vectorData[2][0] = "0"; vectorData[2][1] = "2"; vectorData[2][2] = "3"
    }

    // Helper to get active Matrix elements
    private fun getMatrixA(): Matrix {
        val mat = Matrix(rowsA, colsA)
        for (r in 0 until rowsA) {
            for (c in 0 until colsA) {
                mat.data[r][c] = matrixAData[r][c].toDoubleOrNull() ?: 0.0
            }
        }
        return mat
    }

    private fun getMatrixB(): Matrix {
        val mat = Matrix(rowsB, colsB)
        for (r in 0 until rowsB) {
            for (c in 0 until colsB) {
                mat.data[r][c] = matrixBData[r][c].toDoubleOrNull() ?: 0.0
            }
        }
        return mat
    }

    private fun formatMatrixToString(matrix: Matrix): String {
        val sb = StringBuilder()
        for (r in 0 until matrix.rows) {
            for (c in 0 until matrix.cols) {
                sb.append(MatrixMath.formatDouble(matrix.get(r, c))).append("\t")
            }
            sb.append("\n")
        }
        return sb.toString().trim()
    }

    // --- Action methods ---

    fun performAdd() {
        try {
            val a = getMatrixA()
            val b = getMatrixB()
            val res = MatrixMath.add(a, b)
            val resultStr = formatMatrixToString(res)
            consoleOutput = "KẾT QUẢ CỘNG MA TRẬN A + B:\n$resultStr"

            saveHistoryToDb("Cộng A + B", "A +\n${formatMatrixToString(a)}\n\nB:\n${formatMatrixToString(b)}", resultStr)
        } catch (e: Exception) {
            consoleOutput = "LỖI: ${e.message}"
        }
    }

    fun performSubtract() {
        try {
            val a = getMatrixA()
            val b = getMatrixB()
            val res = MatrixMath.subtract(a, b)
            val resultStr = formatMatrixToString(res)
            consoleOutput = "KẾT QUẢ TRỪ MA TRẬN A - B:\n$resultStr"

            saveHistoryToDb("Trừ A - B", "A -\n${formatMatrixToString(a)}\n\nB:\n${formatMatrixToString(b)}", resultStr)
        } catch (e: Exception) {
            consoleOutput = "LỖI: ${e.message}"
        }
    }

    fun performMultiply() {
        try {
            val a = getMatrixA()
            val b = getMatrixB()
            val res = MatrixMath.multiply(a, b)
            val resultStr = formatMatrixToString(res)
            consoleOutput = "KẾT QUẢ NHÂN MA TRẬN A x B:\n$resultStr"

            saveHistoryToDb("Nhân A x B", "A * B", resultStr)
        } catch (e: Exception) {
            consoleOutput = "LỖI: ${e.message}"
        }
    }

    fun performDivide() {
        // Matrix division: A * B^-1
        try {
            val a = getMatrixA()
            val b = getMatrixB()
            val invB = MatrixMath.inverse(b)
            if (invB == null) {
                consoleOutput = "LỖI: Ma trận B không khả nghịch (định thức bằng 0), không thể thực hiện phép chia A * B⁻¹!"
                return
            }
            val res = MatrixMath.multiply(a, invB)
            val resultStr = formatMatrixToString(res)
            consoleOutput = "KẾT QUẢ CHIA MA TRẬN A x B⁻¹:\n$resultStr"

            saveHistoryToDb("Chia A / B", "A * B^-1", resultStr)
        } catch (e: Exception) {
            consoleOutput = "LỖI: ${e.message}"
        }
    }

    fun calculateDetA() {
        try {
            val a = getMatrixA()
            val det = MatrixMath.determinant(a)
            val formatted = MatrixMath.formatDouble(det)
            consoleOutput = "ĐỊNH THỨC MA TRẬN A (det A):\n$formatted"

            saveHistoryToDb("Tính det(A)", "Định thức của A", formatted)
        } catch (e: Exception) {
            consoleOutput = "LỖI: ${e.message}"
        }
    }

    fun calculateInverseA() {
        try {
            val a = getMatrixA()
            val inv = MatrixMath.inverse(a)
            if (inv == null) {
                consoleOutput = "MA TRẬN A KHÔNG KHẢ NGHỊCH\n(det(A) = 0 hoặc ma trận không phải cấu trúc vuông)"
            } else {
                val resultStr = formatMatrixToString(inv)
                consoleOutput = "MA TRẬN NGHỊCH ĐẢO A⁻¹:\n$resultStr"
                saveHistoryToDb("Nghịch đảo A⁻¹", "A ^ -1", resultStr)
            }
        } catch (e: Exception) {
            consoleOutput = "LỖI: ${e.message}"
        }
    }

    fun calculateRankA() {
        try {
            val a = getMatrixA()
            val rank = MatrixMath.rank(a)
            consoleOutput = "HẠNG CỦA MA TRẬN A (rank A):\n$rank"
            saveHistoryToDb("Tính hạng rank(A)", "Hạng của A", rank.toString())
        } catch (e: java.lang.Exception) {
            consoleOutput = "LỖI: ${e.message}"
        }
    }

    fun calculateEigenA() {
        try {
            val a = getMatrixA()
            if (a.rows != 2 && a.rows != 3) {
                consoleOutput = "HỆ THỐNG HỖ TRỢ TỰ ĐỘNG TÍNH TRỊ RIÊNG CHO MA TRẬN 2x2 VÀ 3x3.\n" +
                        "Hãy nhấn nút 'Giải Thích Chi Tiết (AI)' ở dưới để được Gemini hướng dẫn giải bậc cao!"
                return
            }
            val res = MatrixMath.calculateEigen(a)
            if (res == null || res.eigenvalues.isEmpty()) {
                consoleOutput = "MA TRẬN CÓ TRỊ RIÊNG PHỨC HOẶC KHÔNG TÌM ĐƯỢC NGHIỆM THỰC.\n" +
                        "Vui lòng nhấn 'Giải Thích Chi Tiết (AI)' để nhận lời giải số phức hoàn chỉnh."
            } else {
                val sb = java.lang.StringBuilder()
                sb.append("CÁC TRỊ RIÊNG (λ):\n")
                res.eigenvalues.distinct().forEachIndexed { index, lambda ->
                    sb.append("λ_${index + 1} = ${MatrixMath.formatDouble(lambda)}\n")
                }
                sb.append("\nVECTƠ RIÊNG TƯƠNG ỨNG:\n")
                res.eigenvectors.forEachIndexed { index, vec ->
                    val vecStr = vec.joinToString(", ") { MatrixMath.formatDouble(it) }
                    sb.append("v_${index + 1} = ($vecStr)\n")
                }
                consoleOutput = sb.toString()
                saveHistoryToDb("Trị riêng & Vectơ riêng", "Trị riêng của A", consoleOutput)
            }
        } catch (e: Exception) {
            consoleOutput = "LỖI TÍNH TRỊ RIÊNG: ${e.message}"
        }
    }

    // --- Systems of Equations Solver ---

    fun solveLinearSystem() {
        try {
            val coeff = Matrix(systemSize, systemSize)
            val constants = DoubleArray(systemSize)
            for (r in 0 until systemSize) {
                for (c in 0 until systemSize) {
                    coeff.data[r][c] = systemCoeffs[r][c].toDoubleOrNull() ?: 0.0
                }
                constants[r] = systemConstants[r].toDoubleOrNull() ?: 0.0
            }

            val result = MatrixMath.solveSystem(coeff, constants)
            val sb = java.lang.StringBuilder()
            when (result.type) {
                MatrixMath.SystemResult.SolutionType.UNIQUE -> {
                    sb.append("HỆ PHƯƠNG TRÌNH CÓ NGHIỆM DUY NHẤT:\n")
                    val names = listOf("x", "y", "z", "t", "u")
                    for (i in 0 until systemSize) {
                        val name = if (i < names.size) names[i] else "x_$i"
                        sb.append("$name = ${MatrixMath.formatDouble(result.solution[i])}\n")
                    }
                }
                MatrixMath.SystemResult.SolutionType.INFINITE -> {
                    sb.append("HỆ PHƯƠNG TRÌNH CÓ VÔ SỐ NGHIỆM! (Phụ thuộc tham số tự do)\n")
                    sb.append("Các phần tử dẫn đầu tương đối:\n")
                    val names = listOf("x", "y", "z", "t", "u")
                    for (i in 0 until systemSize) {
                        val name = if (i < names.size) names[i] else "x_$i"
                        if (result.freeVariables.contains(i)) {
                            sb.append("$name = tự do (tự chọn ∈ ℝ)\n")
                        } else {
                            sb.append("$name = ${MatrixMath.formatDouble(result.solution[i])} (ở trạng thái cơ sở)\n")
                        }
                    }
                }
                MatrixMath.SystemResult.SolutionType.NO_SOLUTION -> {
                    sb.append("HỆ PHƯƠNG TRÌNH VÔ NGHIỆM!\n")
                    sb.append("Ma trận bổ sung sau khi biến đổi bậc thang có dòng mâu thuẫn [0 0 ... 0 | d] với d ≠ 0.")
                }
            }
            consoleOutput = sb.toString()
            saveHistoryToDb("Giải hệ phương trình", "$systemSize ẩn", consoleOutput)
        } catch (e: Exception) {
            consoleOutput = "LỖI GIẢI HỆ PHƯƠNG TRÌNH: ${e.message}"
        }
    }

    // --- Vector space analyzer ---

    fun analyzeActiveVectors() {
        try {
            val list = mutableListOf<DoubleArray>()
            for (col in 0 until vectorCount) {
                val array = DoubleArray(vectorDim)
                for (row in 0 until vectorDim) {
                    array[row] = vectorData[col][row].toDoubleOrNull() ?: 0.0
                }
                list.add(array)
            }

            val result = MatrixMath.analyzeVectors(list)
            val sb = java.lang.StringBuilder()
            sb.append("KẾT QUẢ PHÂN TÍCH HỌ VECTƠ:\n")
            sb.append("- Độc lập tuyến tính: ${if (result.isLinearlyIndependent) "CÓ ĐỘC LẬP" else "KHÔNG (Phụ thuộc tuyến tính)"}\n")
            sb.append("- Hạng hệ vectơ: ${result.rank}\n")
            sb.append("- Số chiều của không gian vectơ sinh ra (Dim): ${result.dimensionOfSpan}\n")
            sb.append("- Hệ cơ sở tìm được (gồm ${result.basisVectors.size} vectơ độc lập tối đại):\n")
            result.basisVectors.forEachIndexed { index, vec ->
                sb.append("  e_${index + 1} = (${vec.joinToString(", ") { MatrixMath.formatDouble(it) }})\n")
            }

            consoleOutput = sb.toString()
            saveHistoryToDb("Phân tích hệ vectơ", "$vectorCount vectơ", consoleOutput)
        } catch (e: Exception) {
            consoleOutput = "LỖI PHÂN TÍCH: ${e.message}"
        }
    }

    // --- AI Explanations via Gemini ---

    fun explainMatrixCalculationAI(type: String) {
        viewModelScope.launch {
            isAiLoading = true
            explanationText = "Đang kết nối Giáo sư AI Đại Số Tuyến Tính..."
            val prompt = when(type) {
                "ADD" -> GeminiHelper.makeMatrixOpPrompt("Cộng ma trận A + B", formatMatrixToString(getMatrixA()), formatMatrixToString(getMatrixB()), consoleOutput)
                "SUB" -> GeminiHelper.makeMatrixOpPrompt("Trừ ma trận A - B", formatMatrixToString(getMatrixA()), formatMatrixToString(getMatrixB()), consoleOutput)
                "MUL" -> GeminiHelper.makeMatrixOpPrompt("Nhân ma trận A x B", formatMatrixToString(getMatrixA()), formatMatrixToString(getMatrixB()), consoleOutput)
                "DIV" -> GeminiHelper.makeMatrixOpPrompt("Chia ma trận A / B (Nhân nghịch đảo)", formatMatrixToString(getMatrixA()), formatMatrixToString(getMatrixB()), consoleOutput)
                "DET" -> GeminiHelper.makeMatrixOpPrompt("Định thức Det(A)", formatMatrixToString(getMatrixA()), null, consoleOutput)
                "INV" -> GeminiHelper.makeMatrixOpPrompt("Ma trận nghịch đảo A⁻¹", formatMatrixToString(getMatrixA()), null, consoleOutput)
                "RANK" -> GeminiHelper.makeMatrixOpPrompt("Tính Hạng Ma Trận Rank(A)", formatMatrixToString(getMatrixA()), null, consoleOutput)
                "EIGEN" -> GeminiHelper.makeMatrixOpPrompt("Tìm trị riêng & vectơ riêng", formatMatrixToString(getMatrixA()), null, consoleOutput)
                else -> "Hãy giải thích thêm về đại số ma trận."
            }
            explanationText = GeminiHelper.getExplanation(prompt)
            isAiLoading = false
        }
    }

    fun explainParametricmAI(mode: String = "SYSTEM") {
        viewModelScope.launch {
            isAiLoading = true
            explanationText = when(mode) {
                "INVERTIBLE" -> {
                    explanationText = "Giáo sư AI đang phân tích điều kiện khả nghịch của ma trận chứa tham số m..."
                    val prompt = GeminiHelper.makeInvertiblePrompt(parametricSystemText)
                    GeminiHelper.getExplanation(prompt)
                }
                "RANK" -> {
                    explanationText = "Giáo sư AI đang phân tích sơ cấp và biện luận hạng r(A) theo m..."
                    val prompt = GeminiHelper.makeRankPrompt(parametricSystemText, null)
                    GeminiHelper.getExplanation(prompt)
                }
                "SYSTEM_SOLUTIONS" -> {
                    explanationText = "Giáo sư AI đang biện luận số lượng nghiệm của hệ phương trình tuyến tính..."
                    val prompt = GeminiHelper.makeSystemSolutionsPrompt(parametricSystemText)
                    GeminiHelper.getExplanation(prompt)
                }
                else -> {
                    explanationText = "Giáo sư AI đang giải và biện luận nghiệm hệ phương trình chứa m..."
                    val prompt = GeminiHelper.makeParametricPrompt(parametricSystemText)
                    GeminiHelper.getExplanation(prompt)
                }
            }
            isAiLoading = false
        }
    }

    fun explainVectorSpaceAI() {
        viewModelScope.launch {
            isAiLoading = true
            explanationText = "Giáo sư AI đang lập luận cơ sở và chứng minh tính độc lập..."
            val list = mutableListOf<DoubleArray>()
            val strList = mutableListOf<String>()
            for (col in 0 until vectorCount) {
                val array = DoubleArray(vectorDim)
                for (row in 0 until vectorDim) {
                    array[row] = vectorData[col][row].toDoubleOrNull() ?: 0.0
                }
                list.add(array)
                strList.add("V_${col + 1} = (${array.joinToString(", ")})")
            }

            val result = MatrixMath.analyzeVectors(list)
            val basisStrs = result.basisVectors.map { "(${it.joinToString(", ")})" }
            val prompt = GeminiHelper.makeVectorSpacePrompt(strList, result.isLinearlyIndependent, result.rank, basisStrs)

            explanationText = GeminiHelper.getExplanation(prompt)
            isAiLoading = false
        }
    }

    fun askChatBot(question: String) {
        if (question.isBlank()) return
        viewModelScope.launch {
            isAiLoading = true
            explanationText = "Đang soạn câu trả lời..."
            val prompt = "Câu hỏi từ sinh viên học Đại Số Tuyến Tính:\n$question\nHãy cung cấp câu trả lời giải thích chi tiết, chính xác toán học, sử dụng LaTeX định dạng ma trận và biểu diễn khoa học."
            explanationText = GeminiHelper.getExplanation(prompt)
            isAiLoading = false
        }
    }

    // Matrix persistence helpers

    fun loadMatrixIntoA(matrix: SavedMatrix) {
        rowsA = minOf(matrix.rows, 5)
        colsA = minOf(matrix.cols, 5)
        val lines = matrix.dataString.trim().split("\n")
        for (r in 0 until rowsA) {
            if (r < lines.size) {
                val vals = lines[r].trim().split(" ")
                for (c in 0 until colsA) {
                    if (c < vals.size) {
                        matrixAData[r][c] = vals[c]
                    }
                }
            }
        }
        matrixUpdateTrigger++
        consoleOutput = "ĐÃ TẢI MA TRẬN ${matrix.name} VÀO GIAO DIỆN 'MA TRẬN A'!"
    }

    fun loadMatrixIntoB(matrix: SavedMatrix) {
        rowsB = minOf(matrix.rows, 5)
        colsB = minOf(matrix.cols, 5)
        val lines = matrix.dataString.trim().split("\n")
        for (r in 0 until rowsB) {
            if (r < lines.size) {
                val vals = lines[r].trim().split(" ")
                for (c in 0 until colsB) {
                    if (c < vals.size) {
                        matrixBData[r][c] = vals[c]
                    }
                }
            }
        }
        matrixUpdateTrigger++
        consoleOutput = "ĐÃ TẢI MA TRẬN ${matrix.name} VÀO GIAO DIỆN 'MA TRẬN B'!"
    }

    fun saveCurrentAAsMatrix(name: String) {
        val formattedName = name.trim().uppercase()
        if (formattedName.isEmpty()) return
        viewModelScope.launch {
            val a = getMatrixA()
            val dataStr = StringBuilder()
            for (r in 0 until a.rows) {
                val vals = mutableListOf<String>()
                for (c in 0 until a.cols) {
                    vals.add(MatrixMath.formatDouble(a.get(r, c)))
                }
                dataStr.append(vals.joinToString(" ")).append("\n")
            }
            val entity = SavedMatrix(formattedName, a.rows, a.cols, dataStr.toString().trim())
            repository.saveMatrix(entity)
            consoleOutput = "ĐÃ LƯU MA TRẬN THÀNH CÔNG VỚI TÊN: '$formattedName'!"
        }
    }

    fun deleteMatrix(name: String) {
        viewModelScope.launch {
            repository.deleteMatrix(name)
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }

    private fun saveHistoryToDb(title: String, expression: String, result: String) {
        viewModelScope.launch {
            repository.saveHistory(CalcHistory(title = title, expression = expression, result = result))
        }
    }
}
