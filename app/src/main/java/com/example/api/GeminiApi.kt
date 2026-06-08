package com.example.api

import com.example.BuildConfig
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@JsonClass(generateAdapter = true)
data class GeminiPart(
    val text: String
)

@JsonClass(generateAdapter = true)
data class GeminiContent(
    val parts: List<GeminiPart>
)

@JsonClass(generateAdapter = true)
data class GeminiRequest(
    val contents: List<GeminiContent>,
    val systemInstruction: GeminiContent? = null
)

@JsonClass(generateAdapter = true)
data class GeminiCandidate(
    val content: GeminiContent
)

@JsonClass(generateAdapter = true)
data class GeminiResponse(
    val candidates: List<GeminiCandidate>?
)

interface GeminiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}

object GeminiApiClient {
    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl("https://generativelanguage.googleapis.com/")
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    val service: GeminiService = retrofit.create(GeminiService::class.java)

    suspend fun generateAssistantResponse(prompt: String, systemInstruction: String): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            // Emulate response locally based on key religious themes if API Key is not set up
            return@withContext getLocalBiblicalResponse(prompt)
        }

        val request = GeminiRequest(
            contents = listOf(GeminiContent(parts = listOf(GeminiPart(prompt)))),
            systemInstruction = GeminiContent(parts = listOf(GeminiPart(systemInstruction)))
        )

        try {
            val response = service.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: "Nenhuma resposta gerada."
        } catch (e: Exception) {
            "Desculpe, ocorreu um erro de conexão. Mas saiba que Deus está com você! Erro: ${e.localizedMessage}"
        }
    }

    private fun getLocalBiblicalResponse(prompt: String): String {
        val lower = prompt.lowercase()
        return when {
            lower.contains("ansie") || lower.contains("ansioso") || lower.contains("ansiosa") -> {
                "\"Não andeis ansiosos de coisa alguma; em tudo, porém, sejam conhecidas diante de Deus as vossas petições, pela oração e pela súplica, com ações de graças. E a paz de Deus, que excede todo o entendimento, guardará o vosso coração e a vossa mente em Cristo Jesus.\" (Filipenses 4:6-7)\n\nDeus entende sua ansiedade e convida você a entregar suas preocupações a Ele hoje. Respire fundo, ore e descanse sob Suas asas."
            }
            lower.contains("cansad") || lower.contains("desanim") || lower.contains("força") -> {
                "\"Vinde a mim, todos os que estais cansados e sobrecarregados, e eu vos aliviarei.\" (Mateus 11:28)\n\nO cansaço físico ou espiritual é real, mas o Senhor renova as vossas forças como as da águia. Tire um tempo para repousar na presença de Deus hoje."
            }
            lower.contains("direç") || lower.contains("caminh") || lower.contains("duvida") -> {
                "\"Confia no Senhor de todo o teu coração e não te estribes no teu próprio entendimento. Reconhece-o em todos os teus caminhos, e ele endireitará as tuas veredas.\" (Provérbios 3:5-6)\n\nSe você se sente sem direção, saiba que a palavra de Deus é lâmpada para os seus pés e luz para o seu caminho. Dê o próximo passo com fé."
            }
            lower.contains("paz") || lower.contains("tranquil") -> {
                "\"Deixo-vos a paz, a minha paz vos dou; não vo-la dou como o mundo a dá. Não se turbe o vosso coração, nem se atemorize.\" (João 14:27)\n\nA verdadeira paz não é a ausência de problemas, mas a presença constante de Jesus no seu barco. Continue guardando o seu coração Nele."
            }
            lower.contains("grat") || lower.contains("obrigad") || lower.contains("agradece") -> {
                "\"Em tudo, dai graças, porque esta é a vontade de Deus em Cristo Jesus para convosco.\" (1 Tessalonicenses 5:18)\n\nA gratidão abre nossos olhos para ver a bondade de Deus nos pequenos detalhes. Que o seu coração transborde de gratidão hoje!"
            }
            else -> {
                "\"Clama a mim, e responder-te-ei, e anunciar-te-ei coisas grandes e firmes que não sabes.\" (Jeremias 33:3)\n\nDeus quer ouvir a tua voz. Converse com Ele sobre suas angústias, sonhos e sentimentos. Ele está pronto para te acolher com infinito amor e graça."
            }
        }
    }
}
