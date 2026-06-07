package com.example.data

import com.squareup.moshi.Json
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit
import com.example.BuildConfig

// --- data structures matching Gemini schema ---
data class Part(
    @Json(name = "text") val text: String? = null
)

data class Content(
    @Json(name = "parts") val parts: List<Part>
)

data class GenerateContentRequest(
    @Json(name = "contents") val contents: List<Content>,
    @Json(name = "systemInstruction") val systemInstruction: Content? = null
)

data class Candidate(
    @Json(name = "content") val content: Content? = null
)

data class GenerateContentResponse(
    @Json(name = "candidates") val candidates: List<Candidate>? = null
)

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GenerateContentRequest
    ): GenerateContentResponse
}

object RetrofitClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    val service: GeminiApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(GeminiApiService::class.java)
    }
}

class GeminiRepository {
    suspend fun explainQuestion(questionContent: String, chosenAnswer: String, isCorrect: Boolean): String {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return "Vui lòng cấu hình GEMINI_API_KEY trong cấu hình Bảo mật của AI Studio để sử dụng giải thích AI trực tiếp."
        }

        val prompt = """
            Giải thích chi tiết câu hỏi luật giao thông đường bộ Việt Nam sau:
            Câu hỏi: "$questionContent"
            Người học đã chọn: "$chosenAnswer" (Kết quả: ${if (isCorrect) "ĐÚNG" else "SAI"}).
            
            Hãy giải thích ngắn gọn, xúc tích, dễ thương theo giọng một giáo viên dạy lái xe lâu năm, nhấn mạnh luật giao thông Việt Nam áp dụng, lý do đúng sai và mẹo nhớ nhanh cho câu hỏi này.
        """.trimIndent()

        val systemInstruction = "Bạn là một giáo viên dạy lái xe ô tô cực kỳ kinh nghiệm, hài hước và thân thiện tại Việt Nam. Bạn luôn giải thích luật chính xác và đưa ra các mẹo ghi nhớ cực kỳ dễ hiểu."

        val request = GenerateContentRequest(
            contents = listOf(Content(parts = listOf(Part(text = prompt)))),
            systemInstruction = Content(parts = listOf(Part(text = systemInstruction)))
        )

        return try {
            val response = RetrofitClient.service.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: "Không nhận được phản hồi từ Giáo viên AI."
        } catch (e: Exception) {
            "Lỗi kết nối với Giáo viên AI: ${e.message}"
        }
    }

    suspend fun askFreeForm(question: String): String {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return "Vui lòng cấu hình GEMINI_API_KEY trong bảng điều khiển AI Studio."
        }

        val prompt = "Giải đáp thắc mắc sau về luật giao thông đường bộ Việt Nam hoặc kỹ năng lái xe an toàn:\n$question"
        val systemInstruction = "Bạn là Giáo viên Lái xe AI Việt Nam. Hãy giải thích chi tiết, chuyên nghiệp, đưa ra các điều khoản cụ thể nếu có (như Nghị định 100/2019/NĐ-CP hoặc Luật Giao thông Đường bộ)."

        val request = GenerateContentRequest(
            contents = listOf(Content(parts = listOf(Part(text = prompt)))),
            systemInstruction = Content(parts = listOf(Part(text = systemInstruction)))
        )

        return try {
            val response = RetrofitClient.service.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: "Không có phản hồi từ Giáo viên AI."
        } catch (e: Exception) {
            "Lỗi kết nối với Giáo viên AI: ${e.message}"
        }
    }
}
