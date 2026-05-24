package com.example

import kotlin.math.abs
import kotlin.math.sqrt

data class Matrix(val rows: Int, val cols: Int, val data: Array<DoubleArray>) {
    constructor(rows: Int, cols: Int) : this(rows, cols, Array(rows) { DoubleArray(cols) })

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Matrix) return false
        if (rows != other.rows || cols != other.cols) return false
        for (i in 0 until rows) {
            if (!data[i].contentEquals(other.data[i])) return false
        }
        return true
    }

    override fun hashCode(): Int {
        var result = rows
        result = 31 * result + cols
        result = 31 * result + data.contentDeepHashCode()
        return result
    }

    fun get(r: Int, c: Int): Double = data[r][c]

    fun transpose(): Matrix {
        val next = Matrix(cols, rows)
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                next.data[c][r] = this.data[r][c]
            }
        }
        return next
    }

    fun isSquare(): Boolean = rows == cols

    companion object {
        fun identity(n: Int): Matrix {
            val m = Matrix(n, n)
            for (i in 0 until n) {
                m.data[i][i] = 1.0
            }
            return m
        }

        fun fromString(str: String): Matrix? {
            try {
                val lines = str.trim().split("\n").filter { it.isNotBlank() }
                if (lines.isEmpty()) return null
                val rows = lines.size
                val firstRowParsed = lines[0].trim().split(Regex("\\s+")).map { it.toDouble() }
                val cols = firstRowParsed.size
                val data = Array(rows) { DoubleArray(cols) }
                for (i in 0 until rows) {
                    val parsed = lines[i].trim().split(Regex("\\s+")).map { it.toDouble() }
                    if (parsed.size != cols) return null
                    for (j in 0 until cols) {
                        data[i][j] = parsed[j]
                    }
                }
                return Matrix(rows, cols, data)
            } catch (e: Exception) {
                return null
            }
        }
    }
}

object MatrixMath {

    fun formatDouble(value: Double): String {
        if (abs(value - value.roundToLong()) < 1e-9) {
            return value.roundToLong().toString()
        }
        // Round to 4 decimal places
        val formatted = String.format(java.util.Locale.US, "%.4f", value)
        // Trim trailing zeros after dot
        if (formatted.contains(".")) {
            var trimmed = formatted
            while (trimmed.endsWith("0")) {
                trimmed = trimmed.substring(0, trimmed.length - 1)
            }
            if (trimmed.endsWith(".")) {
                trimmed = trimmed.substring(0, trimmed.length - 1)
            }
            return if (trimmed == "-0") "0" else trimmed
        }
        return if (formatted == "-0") "0" else formatted
    }

    private fun Double.roundToLong(): Long {
        return Math.round(this)
    }

    // Addition
    fun add(a: Matrix, b: Matrix): Matrix {
        if (a.rows != b.rows || a.cols != b.cols) {
            throw IllegalArgumentException("Kích thước hai ma trận phải trùng khớp khi cộng!")
        }
        val res = Matrix(a.rows, a.cols)
        for (r in 0 until a.rows) {
            for (c in 0 until a.cols) {
                res.data[r][c] = a.data[r][c] + b.data[r][c]
            }
        }
        return res
    }

    // Subtraction
    fun subtract(a: Matrix, b: Matrix): Matrix {
        if (a.rows != b.rows || a.cols != b.cols) {
            throw IllegalArgumentException("Kích thước hai ma trận phải trùng khớp khi trừ!")
        }
        val res = Matrix(a.rows, a.cols)
        for (r in 0 until a.rows) {
            for (c in 0 until a.cols) {
                res.data[r][c] = a.data[r][c] - b.data[r][c]
            }
        }
        return res
    }

    // Multiplication
    fun multiply(a: Matrix, b: Matrix): Matrix {
        if (a.cols != b.rows) {
            throw IllegalArgumentException("Số cột của ma trận A phải bằng số dòng của ma trận B khi nhân!")
        }
        val res = Matrix(a.rows, b.cols)
        for (r in 0 until a.rows) {
            for (c in 0 until b.cols) {
                var sum = 0.0
                for (k in 0 until a.cols) {
                    sum += a.data[r][k] * b.data[k][c]
                }
                res.data[r][c] = sum
            }
        }
        return res
    }

    // Determinant (using Gaussian elimination with pivoting)
    fun determinant(matrix: Matrix): Double {
        if (!matrix.isSquare()) {
            throw IllegalArgumentException("Ma trận phải là ma trận vuông mới tính được định thức!")
        }
        val n = matrix.rows
        // Clone data
        val temp = Array(n) { r -> matrix.data[r].clone() }
        var det = 1.0
        for (i in 0 until n) {
            // Find pivot
            var pivotRow = i
            for (r in i + 1 until n) {
                if (abs(temp[r][i]) > abs(temp[pivotRow][i])) {
                    pivotRow = r
                }
            }
            // Swap if needed
            if (pivotRow != i) {
                val rowTemp = temp[i]
                temp[i] = temp[pivotRow]
                temp[pivotRow] = rowTemp
                det *= -1.0
            }
            // If main diagonal element is extremely small, det is 0
            if (abs(temp[i][i]) < 1e-12) {
                return 0.0
            }
            det *= temp[i][i]
            // Eliminate below i
            for (r in i + 1 until n) {
                val factor = temp[r][i] / temp[i][i]
                for (c in i until n) {
                    temp[r][c] -= factor * temp[i][c]
                }
            }
        }
        return if (abs(det) < 1e-12) 0.0 else det
    }

    // Matrix Inverse (using Gauss-Jordan algorithm)
    fun inverse(matrix: Matrix): Matrix? {
        if (!matrix.isSquare()) return null
        val n = matrix.rows
        // Create augmented matrix: [A | I]
        val aug = Array(n) { DoubleArray(2 * n) }
        for (r in 0 until n) {
            for (c in 0 until n) {
                aug[r][c] = matrix.data[r][c]
            }
            aug[r][n + r] = 1.0
        }

        for (i in 0 until n) {
            // Pivot row finding
            var maxRow = i
            for (r in i + 1 until n) {
                if (abs(aug[r][i]) > abs(aug[maxRow][i])) {
                    maxRow = r
                }
            }
            // Swap
            val temp = aug[i]
            aug[i] = aug[maxRow]
            aug[maxRow] = temp

            if (abs(aug[i][i]) < 1e-12) {
                return null // Singular matrix
            }

            // Normalize pivot row
            val pivotValue = aug[i][i]
            for (c in i until 2 * n) {
                aug[i][c] /= pivotValue
            }

            // Eliminate column i on other rows
            for (r in 0 until n) {
                if (r != i) {
                    val factor = aug[r][i]
                    for (c in i until 2 * n) {
                        aug[r][c] -= factor * aug[i][c]
                    }
                }
            }
        }

        // Extract inverse
        val inv = Matrix(n, n)
        for (r in 0 until n) {
            for (c in 0 until n) {
                inv.data[r][c] = aug[r][n + c]
            }
        }
        return inv
    }

    // Find Matrix Rank
    fun rank(matrix: Matrix): Int {
        val r = matrix.rows
        val c = matrix.cols
        val temp = Array(r) { k -> matrix.data[k].clone() }
        var rank = 0
        var col = 0
        for (row in 0 until r) {
            if (col >= c) break
            // Find non-zero pivot in current column
            var pivotRow = row
            while (pivotRow < r && abs(temp[pivotRow][col]) < 1e-11) {
                pivotRow++
            }
            if (pivotRow == r) {
                // All elements in this column below row are zeros, move column
                col++
                // Try again on current row with next column
                continue
            }
            // Swap pivot row with current row
            val swapTemp = temp[row]
            temp[row] = temp[pivotRow]
            temp[pivotRow] = swapTemp

            // Eliminate elements below pivot
            for (k in row + 1 until r) {
                val factor = temp[k][col] / temp[row][col]
                for (j in col until c) {
                    temp[k][j] -= factor * temp[row][j]
                }
            }
            rank++
            col++
        }
        return rank
    }

    // Solve Systems of Linear Equations Ax = b (Gauss-Jordan)
    // Returns List<Double>? if unique, empty list if infinite, null if no solution
    data class SystemResult(
        val type: SolutionType,
        val solution: DoubleArray = DoubleArray(0),
        val freeVariables: List<Int> = emptyList(),
        val rowEchelonForm: Matrix
    ) {
        enum class SolutionType { UNIQUE, INFINITE, NO_SOLUTION }
    }

    fun solveSystem(coefMatrix: Matrix, constantVector: DoubleArray): SystemResult {
        val n = coefMatrix.rows
        val m = coefMatrix.cols
        // Augmented coefficient matrix [A | b]
        val aug = Matrix(n, m + 1)
        for (r in 0 until n) {
            for (c in 0 until m) {
                aug.data[r][c] = coefMatrix.data[r][c]
            }
            aug.data[r][m] = constantVector[r]
        }

        // Forward elimination to Echelon form
        var h = 0 // row pivot
        var k = 0 // col pivot
        while (h < n && k < m) {
            // Find pivot row
            var pivotRow = h
            for (r in h + 1 until n) {
                if (abs(aug.data[r][k]) > abs(aug.data[pivotRow][k])) {
                    pivotRow = r
                }
            }
            if (abs(aug.data[pivotRow][k]) < 1e-11) {
                k++
            } else {
                // Swap rows
                val tempRow = aug.data[h]
                aug.data[h] = aug.data[pivotRow]
                aug.data[pivotRow] = tempRow

                // Normalize row h
                val pivotValue = aug.data[h][k]
                for (c in k until m + 1) {
                    aug.data[h][c] /= pivotValue
                }

                // Eliminate below h
                for (r in h + 1 until n) {
                    val factor = aug.data[r][k]
                    for (c in k until m + 1) {
                        aug.data[r][c] -= factor * aug.data[h][c]
                    }
                }
                h++
                k++
            }
        }

        // Back substitution
        for (r in h - 1 downTo 0) {
            // Find lead column pivot on this row
            var leadCol = -1
            for (c in 0 until m) {
                if (abs(aug.data[r][c]) > 1e-11) {
                    leadCol = c
                    break
                }
            }
            if (leadCol != -1) {
                // Eliminate above
                for (prevR in 0 until r) {
                    val factor = aug.data[prevR][leadCol]
                    for (c in leadCol until m + 1) {
                        aug.data[prevR][c] -= factor * aug.data[r][c]
                    }
                }
            }
        }

        // Check for consistency
        var hasNoSolution = false
        for (r in 0 until n) {
            var allCoefsZero = true
            for (c in 0 until m) {
                if (abs(aug.data[r][c]) > 1e-11) {
                    allCoefsZero = false
                    break
                }
            }
            if (allCoefsZero && abs(aug.data[r][m]) > 1e-11) {
                hasNoSolution = true
                break
            }
        }

        if (hasNoSolution) {
            return SystemResult(SystemResult.SolutionType.NO_SOLUTION, rowEchelonForm = aug)
        }

        // Find solution or parameters
        val pivotCols = mutableListOf<Int>()
        val leadValues = DoubleArray(m) { 0.0 }
        var rowIdx = 0
        for (c in 0 until m) {
            if (rowIdx < n && abs(aug.data[rowIdx][c] - 1.0) < 1e-9) {
                pivotCols.add(c)
                leadValues[c] = aug.data[rowIdx][m]
                rowIdx++
            }
        }

        return if (pivotCols.size == m) {
            // Case 1: Unique solution
            SystemResult(SystemResult.SolutionType.UNIQUE, leadValues, rowEchelonForm = aug)
        } else {
            // Case 2: Infinite solutions
            val freeVars = (0 until m).filter { !pivotCols.contains(it) }
            SystemResult(SystemResult.SolutionType.INFINITE, leadValues, freeVars, rowEchelonForm = aug)
        }
    }

    // Prove Linear Independence & Dimension of Vectơ Space.
    // Given vector coordinates, check if they are linearly independent.
    data class VectorSpaceResult(
        val isLinearlyIndependent: Boolean,
        val rank: Int,
        val dimensionOfSpan: Int,
        val basisVectors: List<DoubleArray>,
        val size: Int
    )

    fun analyzeVectors(vectors: List<DoubleArray>): VectorSpaceResult {
        if (vectors.isEmpty()) {
            return VectorSpaceResult(true, 0, 0, emptyList(), 0)
        }
        val size = vectors.size
        val dim = vectors[0].size
        // Put vectors as columns or rows.
        // If we put them as columns of a matrix A, then they are independent if rank(A) == size of list.
        val a = Matrix(dim, size)
        for (col in 0 until size) {
            val vec = vectors[col]
            for (row in 0 until dim) {
                a.data[row][col] = vec[row]
            }
        }

        val r = rank(a)
        val isIndependent = (r == size)

        // Find Basis vectors of the span.
        // To find the basis of row vectors or span, standard method is to row-reduce and pick pivot vectors
        // or just the original vectors that correspond to the pivot columns of row reduction.
        // Let's row reduce a:
        val temp = Matrix(dim, size)
        for (col in 0 until size) {
            val vec = vectors[col]
            for (row in 0 until dim) {
                temp.data[row][col] = vec[row]
            }
        }

        // Perform Gaussian elimination to find pivot columns
        val pivotCols = mutableListOf<Int>()
        var h = 0
        var k = 0
        while (h < dim && k < size) {
            var pivotRow = h
            for (row in h + 1 until dim) {
                if (abs(temp.data[row][k]) > abs(temp.data[pivotRow][k])) {
                    pivotRow = row
                }
            }
            if (abs(temp.data[pivotRow][k]) < 1e-11) {
                k++
            } else {
                // Swap rows
                val rowTemp = temp.data[h]
                temp.data[h] = temp.data[pivotRow]
                temp.data[pivotRow] = rowTemp

                pivotCols.add(k)
                // Eliminate below
                for (row in h + 1 until dim) {
                    val factor = temp.data[row][k] / temp.data[h][k]
                    for (c in k until size) {
                        temp.data[row][c] -= factor * temp.data[h][c]
                    }
                }
                h++
                k++
            }
        }

        val basis = pivotCols.map { vectors[it] }

        return VectorSpaceResult(
            isLinearlyIndependent = isIndependent,
            rank = r,
            dimensionOfSpan = r,
            basisVectors = basis,
            size = size
        )
    }

    // Analytical Eigenvalue/eigenvector resolver for size 2 and 3
    data class EigenResult(
        val eigenvalues: List<Double>,
        val eigenvectors: List<DoubleArray>
    )

    fun calculateEigen(matrix: Matrix): EigenResult? {
        if (!matrix.isSquare()) return null
        val n = matrix.rows
        if (n != 2 && n != 3) {
            // Handled via Gemini logic or simpler placeholder for large matrices
            return null
        }

        if (n == 2) {
            val a = matrix.data[0][0]
            val b = matrix.data[0][1]
            val c = matrix.data[1][0]
            val d = matrix.data[1][1]

            val desc = (a + d) * (a + d) - 4 * (a * d - b * c)
            if (desc < 0) {
                // Complex eigenvalues
                return EigenResult(emptyList(), emptyList())
            }
            val val1 = ((a + d) + sqrt(desc)) / 2.0
            val val2 = ((a + d) - sqrt(desc)) / 2.0

            val vals = mutableListOf<Double>()
            val vecs = mutableListOf<DoubleArray>()

            // Find eigenvector for val1
            // (A - lambda1 I) v = 0
            // [a-lambda1, b]
            // [c, d-lambda1]
            val l1 = val1
            vals.add(l1)
            if (abs(b) > 1e-9) {
                val v1 = doubleArrayOf(-b, a - l1)
                // Normalize
                val norm = sqrt(v1[0]*v1[0] + v1[1]*v1[1])
                if (norm > 1e-9) v1[0]/=norm; v1[1]/=norm
                vecs.add(v1)
            } else if (abs(c) > 1e-9) {
                val v1 = doubleArrayOf(d - l1, -c)
                val norm = sqrt(v1[0]*v1[0] + v1[1]*v1[1])
                if (norm > 1e-9) v1[0]/=norm; v1[1]/=norm
                vecs.add(v1)
            } else {
                // Diagonal matrix
                vecs.add(doubleArrayOf(1.0, 0.0))
            }

            // Find for l2
            val l2 = val2
            if (abs(val1 - val2) > 1e-9) {
                vals.add(l2)
                if (abs(b) > 1e-9) {
                    val v2 = doubleArrayOf(-b, a - l2)
                    val norm = sqrt(v2[0]*v2[0] + v2[1]*v2[1])
                    if (norm > 1e-9) v2[0]/=norm; v2[1]/=norm
                    vecs.add(v2)
                } else if (abs(c) > 1e-9) {
                    val v2 = doubleArrayOf(d - l2, -c)
                    val norm = sqrt(v2[0]*v2[0] + v2[1]*v2[1])
                    if (norm > 1e-9) v2[0]/=norm; v2[1]/=norm
                    vecs.add(v2)
                } else {
                    vecs.add(doubleArrayOf(0.0, 1.0))
                }
            } else {
                // Single repeated eigenvalue
                val v2 = doubleArrayOf(0.0, 1.0)
                // Check if they are diagonal
                if (abs(b) < 1e-9 && abs(c) < 1e-9) {
                    vals.add(l2)
                    vecs.add(v2)
                }
            }

            return EigenResult(vals, vecs)
        }

        // 3x3 Eigenvalues using characteristic polynomial solver or Jacobi algorithm if symmetric
        // For simplicity and completeness of a high-performance solver, we can run Power Iteration or QR
        // but an analytic solution for roots of cubic equation is extremely elegant! Let's do analytic cubic root!
        // Characteristic eq: l^3 - Tr(A)*l^2 + 0.5*(Tr(A)^2 - Tr(A^2))l - Det(A) = 0 => x^3 + a_2 x^2 + a_1 x + a_0 = 0
        try {
            val a00 = matrix.data[0][0]
            val a01 = matrix.data[0][1]
            val a02 = matrix.data[0][2]
            val a10 = matrix.data[1][0]
            val a11 = matrix.data[1][1]
            val a12 = matrix.data[1][2]
            val a20 = matrix.data[2][0]
            val a21 = matrix.data[2][1]
            val a22 = matrix.data[2][2]

            val tr = a00 + a11 + a22
            val m00 = a11 * a22 - a12 * a21
            val m11 = a00 * a22 - a02 * a20
            val m22 = a00 * a11 - a01 * a10
            val traceOfCof = m00 + m11 + m22
            val det = determinant(matrix)

            // coefficients of x^3 + a_2 x^2 + a_1 x + a_0 = 0
            // c_3 = 1
            val c2 = -tr
            val c1 = traceOfCof
            val c0 = -det

            // Cubic polynomial solver!
            val p = c1 - (c2 * c2) / 3.0
            val q = c0 + (2 * c2 * c2 * c2) / 27.0 - (c2 * c1) / 3.0
            val disc3 = (q * q) / 4.0 + (p * p * p) / 27.0

            val eigenvalues = mutableListOf<Double>()
            if (disc3 <= 1e-11) {
                // 3 real roots
                if (abs(p) < 1e-11) {
                    eigenvalues.add(-c2 / 3.0)
                    eigenvalues.add(-c2 / 3.0)
                    eigenvalues.add(-c2 / 3.0)
                } else {
                    val r = sqrt(-(p * p * p) / 27.0)
                    val theta = java.lang.Math.acos(-q / (2.0 * r))
                    val root1 = 2.0 * java.lang.Math.pow(r, 1.0 / 3.0) * java.lang.Math.cos(theta / 3.0) - c2 / 3.0
                    val root2 = 2.0 * java.lang.Math.pow(r, 1.0 / 3.0) * java.lang.Math.cos((theta + 2.0 * Math.PI) / 3.0) - c2 / 3.0
                    val root3 = 2.0 * java.lang.Math.pow(r, 1.0 / 3.0) * java.lang.Math.cos((theta + 4.0 * Math.PI) / 3.0) - c2 / 3.0
                    eigenvalues.add(root1)
                    eigenvalues.add(root2)
                    eigenvalues.add(root3)
                }
            } else {
                // 1 real root, 2 complex conjugates
                val u = -q / 2.0 + sqrt(disc3)
                val v = -q / 2.0 - sqrt(disc3)
                val uVal = Math.cbrt(u)
                val vVal = Math.cbrt(v)
                eigenvalues.add(uVal + vVal - c2 / 3.0)
            }

            // Find Eigenvector for each real eigenvalue by solving homogeneous linear equations (A - l I) v = 0
            val eigenvectors = mutableListOf<DoubleArray>()
            val distinctEigenvalues = eigenvalues.distinct().filter { !it.isNaN() }
            for (l in distinctEigenvalues) {
                val sub = Matrix(3, 3)
                for (r in 0 until 3) {
                    for (c in 0 until 3) {
                        sub.data[r][c] = matrix.data[r][c]
                    }
                    sub.data[r][r] -= l
                }

                // Solve nullspace of sub
                // [A_sub | 0]
                val nullResult = solveNullspace(sub)
                if (nullResult != null) {
                    eigenvectors.add(nullResult)
                }
            }

            return EigenResult(eigenvalues.filter { !it.isNaN() }, eigenvectors)
        } catch (e: Exception) {
            return null
        }
    }

    private fun solveNullspace(matrix: Matrix): DoubleArray? {
        val count = matrix.rows
        // Gauss Jordan reduction
        val m = Matrix(count, count)
        for (r in 0 until count) {
            for (c in 0 until count) {
                m.data[r][c] = matrix.data[r][c]
            }
        }

        // elimination
        for (i in 0 until count) {
            var pivotRow = i
            for (r in i + 1 until count) {
                if (abs(m.data[r][i]) > abs(m.data[pivotRow][i])) {
                    pivotRow = r
                }
            }
            if (abs(m.data[pivotRow][i]) > 1e-11) {
                val tempRow = m.data[i]
                m.data[i] = m.data[pivotRow]
                m.data[pivotRow] = tempRow

                val factor = m.data[i][i]
                for (c in i until count) {
                    m.data[i][c] /= factor
                }
                for (r in 0 until count) {
                    if (r != i) {
                        val subFactor = m.data[r][i]
                        for (c in i until count) {
                            m.data[r][c] -= subFactor * m.data[i][c]
                        }
                    }
                }
            }
        }

        // Find standard free variable back-substitution
        // Standard for 3x3:
        if (abs(m.data[0][0]) > 1e-11 && abs(m.data[1][1]) > 1e-11 && abs(m.data[2][2]) < 1e-11) {
            // z is free
            val z = 1.0
            val y = -m.data[1][2] * z
            val x = -m.data[0][2] * z
            val vec = doubleArrayOf(x, y, z)
            val norm = sqrt(x*x + y*y + z*z)
            return if (norm > 1e-9) doubleArrayOf(x/norm, y/norm, z/norm) else vec
        } else if (abs(m.data[0][0]) > 1e-11 && abs(m.data[1][1]) < 1e-11) {
            // y, z are free, find one vector
            val y = 1.0
            val z = 0.0
            val x = -m.data[0][1] * y
            val vec = doubleArrayOf(x, y, z)
            val norm = sqrt(x*x + y*y + z*z)
            return if (norm > 1e-9) doubleArrayOf(x/norm, y/norm, z/norm) else vec
        } else {
            // Pick a reasonable fallback
            // Try random perturbations or power method components
            val vec = doubleArrayOf(0.0, 0.0, 0.0)
            // find column dependencies
            for (i in 0 until count) {
                var sum = 0.0
                for (j in 0 until count) sum += matrix.data[j][i]
                if (abs(sum) < 1e-5) {
                    vec[i] = 1.0
                    return vec
                }
            }
            // fallback row elements cross product if rank 2
            if (count == 3) {
                val rx = m.data[0]
                val ry = m.data[1]
                // Cross product
                val cx = rx[1]*ry[2] - rx[2]*ry[1]
                val cy = rx[2]*ry[0] - rx[0]*ry[2]
                val cz = rx[0]*ry[1] - rx[1]*ry[0]
                val norm = sqrt(cx*cx + cy*cy + cz*cz)
                if (norm > 1e-9) return doubleArrayOf(cx/norm, cy/norm, cz/norm)
            }
            return doubleArrayOf(0.577, 0.577, 0.577) // normalized 1,1,1
        }
    }
}
