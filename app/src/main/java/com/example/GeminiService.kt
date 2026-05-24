package com.example

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GeminiHelper {
    private const val TAG = "GeminiHelper"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent"

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    suspend fun getExplanation(prompt: String): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext "Chưa cấu hình API Key cho Gemini. Vui lòng thêm GEMINI_API_KEY vào Secrets panel của AI Studio. Bạn vẫn có thể thực hiện tất cả các tính toán ma trận ngoại tuyến offline!"
        }

        try {
            // Build the systemInstruction Content
            val systemInstructionJson = JSONObject().apply {
                put("parts", JSONArray().apply {
                    put(JSONObject().apply {
                        put("text", "Bạn là Giáo Sư Đại Số Tuyến Tính xuất sắc. " +
                                "Hãy giải thích chi tiết, chính xác bằng tiếng Việt, phân tích từng bước chặt chẽ, " +
                                "tuyệt đối không bỏ qua bước trung gian. " +
                                "Định dạng bài viết đẹp đẽ bằng markdown. Trình bày ma trận, hệ phương trình, " +
                                "phép nhân cộng ma trận bằng ký hiệu LaTeX như \\begin{pmatrix} ... \\end{pmatrix} rõ ràng để người học dễ hiểu nhất. " +
                                "Nếu có yêu cầu tính toán tham số m, hãy làm rõ từng điều kiện và từng bước lập luận toán học khoa học định dạng trực quan.")
                    })
                })
            }

            // Build content list
            val contentListJson = JSONArray().apply {
                put(JSONObject().apply {
                    put("parts", JSONArray().apply {
                        put(JSONObject().apply {
                            put("text", prompt)
                        })
                    })
                })
            }

            // Build root body
            val rootJson = JSONObject().apply {
                put("contents", contentListJson)
                put("systemInstruction", systemInstructionJson)
                put("generationConfig", JSONObject().apply {
                    put("temperature", 0.2)
                })
            }

            val requestBodyString = rootJson.toString()
            val mediaType = "application/json; charset=utf-8".toMediaType()
            val requestBody = requestBodyString.toRequestBody(mediaType)

            val url = "$BASE_URL?key=$apiKey"
            val request = Request.Builder()
                .url(url)
                .post(requestBody)
                .build()

            okHttpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val errBody = response.body?.string() ?: ""
                    Log.e(TAG, "API Response Error: Code ${response.code}, Body: $errBody")
                    return@withContext "Lỗi kết nối API Gemini (Mã: ${response.code}). Vui lòng kiểm tra lại cấu hình key."
                }

                val responseString = response.body?.string() ?: return@withContext "Không nhận được phản hồi từ AI."
                val responseJson = JSONObject(responseString)
                val candidates = responseJson.optJSONArray("candidates")
                if (candidates != null && candidates.length() > 0) {
                    val candidate = candidates.getJSONObject(0)
                    val content = candidate.optJSONObject("content")
                    if (content != null) {
                        val parts = content.optJSONArray("parts")
                        if (parts != null && parts.length() > 0) {
                            return@withContext parts.getJSONObject(0).optString("text", "Không tìm thấy nội dung phản hồi.")
                        }
                    }
                }
                "Không phân tích được phản hồi từ Gemini API."
            }
        } catch (e: Exception) {
            Log.e(TAG, "Lỗi xảy ra khi gọi Gemini API", e)
            "Lỗi kết nối ngoại tuyến hoặc lỗi hệ thống: ${e.message}"
        }
    }

    // Helper to generate a pre-formatted prompt for matrix operations explanation
    fun makeMatrixOpPrompt(opName: String, matrixA: String, matrixB: String?, result: String): String {
        val bPart = if (matrixB != null) "\nMa trận B:\n$matrixB\n" else ""
        return """
            Hãy tự cấu trúc trình bày lời giải chi tiết từng bước cho bài toán sau:
            Phép tính: $opName
            Ma trận A:
            $matrixA
            $bPart
            Kết quả tính toán của hệ thống:
            $result
            
            Hãy trình bày tỉ mỉ các tích riêng phần, tổng, hiệu hoặc phép biến đổi hàng sơ cấp tương ứng để chỉ ra cách sinh ra kết quả chính xác này. Hãy dùng LaTeX và Markdown để hiển thị chuyên nghiệp.
        """.trimIndent()
    }

    // Helper to generate a parametric system solver question prompt
    fun makeParametricPrompt(systemEquations: String): String {
        return """
            Hãy giải và biện luận hệ phương trình tuyến tính phụ thuộc vào tham số m sau đây:
            $systemEquations
            
            Yêu cầu:
            1. Tìm điều kiện của m để hệ có nghiệm duy nhất, vô số nghiệm hoặc vô nghiệm.
            2. Trình bày chi tiết cách biến đổi ma trận bổ sung [A|b] bằng các phép biến đổi hàng sơ cấp (như khử Gauss-Jordan).
            3. Với từng khoảng giá trị/điều kiện m, hãy chỉ ra nghiệm cụ thể (hoặc biểu diễn nghiệm theo m và ẩn tự do nếu vô số nghiệm).
            4. Viết lời giải khoa học, dễ học, chi tiết từng bước, sử dụng LaTeX định dạng ma trận và biểu thức toán.
        """.trimIndent()
    }

    // Helper to generate prompt for matrix invertibility under m
    fun makeInvertiblePrompt(matrixText: String): String {
        return """
            Hãy tìm điều kiện của tham số m để ma trận sau đây khả nghịch (det(A) ≠ 0) hoặc không khả nghịch (suy biến, det(A) = 0):
            $matrixText
            
            Yêu cầu:
            1. Trình bày chi tiết từng bước tính định thức det(A) (hoặc phương pháp biến đổi hàng sơ cấp) kèm theo tham số m.
            2. Giải bất phương trình det(A) ≠ 0 để tìm điều kiện m để ma trận khả nghịch.
            3. Xác định điều kiện m để ma trận suy biến (det(A) = 0).
            4. Viết lời giải chi tiết, rõ ràng từng bước sử dụng LaTeX định dạng ma trận và biểu thức toán.
        """.trimIndent()
    }

    // Helper to generate prompt for matrix rank under m
    fun makeRankPrompt(matrixText: String, targetRank: String?): String {
        val rankCondition = if (targetRank.isNullOrEmpty()) "biện luận tất cả các trường hợp của hạng r(A)" else "tìm điều kiện để hạng r(A) = $targetRank"
        return """
            Hãy biện luận hạng của ma trận chứa tham số m sau đây theo điều kiện m ($rankCondition):
            $matrixText
            
            Yêu cầu:
            1. Thực hiện các phép biến đổi hàng sơ cấp đưa ma trận chứa tham số m về dạng bậc thang.
            2. Phân tích rõ ràng các trường hợp của m ảnh hưởng tới cấu trúc dòng bằng 0 hoặc các phần tử dẫn đầu cơ sở để xác định hạng r(A).
            3. Đưa ra kết luận chi tiết hạng r(A) với từng khoảng hoặc giá trị cụ thể của m.
            4. Sử dụng LaTeX định dạng ma trận và biểu thức toán học rõ ràng từng bước.
        """.trimIndent()
    }

    // Helper to generate prompt for system of equations solution types under m
    fun makeSystemSolutionsPrompt(systemText: String): String {
        return """
            Hãy tìm số nghiệm của hệ phương trình tuyến tính chứa tham số m sau đây theo m (vô nghiệm, nghiệm duy nhất, vô số nghiệm):
            $systemText
            
            Yêu cầu:
            1. Trình bày chi tiết cách biến đổi ma trận hệ số bổ sung [A | b] sang dạng bậc thang có chứa tham số m.
            2. So sánh danh giá r(A) và r(A|b) theo định lý Kronecker-Capelli để biện luận số nghiệm.
            3. Chỉ rõ các điều kiện cụ thể của m và hiển thị lời giải khoa học chi tiết từng bước dùng LaTeX.
        """.trimIndent()
    }

    // Helper to request vector space explanation
    fun makeVectorSpacePrompt(vectorsList: List<String>, isIndependent: Boolean, rank: Int, basis: List<String>): String {
        return """
            Hãy giải thích chi tiết tính độc lập tuyến tính, cơ sở và số chiều của họ vectơ sau:
            Các vectơ:
            ${vectorsList.joinToString("\n")}
            
            Hệ thống đã tính toán:
            - Họ vectơ có độc lập tuyến tính không? => ${if (isIndependent) "Có" else "Không"}
            - Hạng của họ vectơ => $rank
            - Một cơ sở tìm được => ${basis.joinToString("; ")}
            - Số chiều không gian sinh bởi họ vectơ => $rank
            
            Hãy minh họa các bước lập ma trận (trong đó tọa độ các vectơ là các cột hoặc các dòng), biến đổi nó về dạng bậc thang sơ cấp để chứng minh kết quả này một cách rõ ràng và khoa học bằng ngôn ngữ sư phạm dễ hiểu.
        """.trimIndent()
    }
}
