package io.github.colonelpanic8.freefall.auth

import android.content.Context
import io.github.colonelpanic8.freefall.t
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.put
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Request

data class CustomProvider(
    val name: String,
    val baseUrl: String,
    val apiKey: String,
    val model: String,
) {
    val displayName: String get() = name.ifBlank { model }

    val description: String
        get() =
            listOfNotNull(
                name.takeIf { it.isNotBlank() },
                model,
                baseUrl.toHttpUrlOrNull()?.host,
            ).distinct().joinToString(" · ")

    val endpointUrl: String
        get() {
            val base = baseUrl.trimEnd('/')
            return if (base.endsWith("/realtime/sd")) base else "$base/realtime/sd"
        }
}

data class CustomProviderAccount(
    val provider: CustomProvider,
) : Account {
    override val description: String get() = provider.description

    override val label: String get() = provider.displayName
}

fun parseCustomProvider(
    name: String,
    baseUrl: String,
    apiKey: String,
    model: String,
): Result<CustomProvider> {
    val url =
        baseUrl.trim().toHttpUrlOrNull()
            ?: return Result.failure(IllegalArgumentException(t("Enter a valid http(s) base URL.")))
    if (url.query != null || url.fragment != null) {
        return Result.failure(IllegalArgumentException(t("Enter a valid http(s) base URL.")))
    }
    if (url.scheme != "https" && url.host != "127.0.0.1" && url.host != "localhost") {
        return Result.failure(IllegalArgumentException(t("Enter a valid https base URL.")))
    }
    val key = apiKey.trim()
    if (key.isEmpty()) return Result.failure(IllegalArgumentException(t("Enter an API key.")))
    val modelName = model.trim()
    if (modelName.isEmpty()) return Result.failure(IllegalArgumentException(t("Enter a model name.")))
    return Result.success(
        CustomProvider(
            name = name.trim(),
            baseUrl = url.toString().trimEnd('/'),
            apiKey = key,
            model = modelName,
        ),
    )
}

class CustomProviderStore(
    private val secrets: SecretStore,
) {
    constructor(context: Context) : this(SecretStore(context))

    private val mutable = MutableStateFlow(stored())
    val provider: StateFlow<CustomProvider?> = mutable.asStateFlow()

    val signedIn: Boolean get() = mutable.value != null

    @Synchronized
    fun save(provider: CustomProvider) {
        secrets.write(PROVIDER, provider.toJson().toString())
        mutable.value = provider
    }

    @Synchronized
    fun clear() {
        secrets.clear(PROVIDER)
        mutable.value = null
    }

    private fun stored(): CustomProvider? {
        val raw = secrets.read(PROVIDER) ?: return null
        return runCatching { Json.parseToJsonElement(raw).jsonObject.toProvider() }.getOrNull()
    }

    private companion object {
        const val PROVIDER = "custom.provider"
    }
}

class CustomProviderAccess(
    private val provider: () -> CustomProvider?,
) : RequestAuthorizer {
    override suspend fun authorize(builder: Request.Builder): Request.Builder {
        val current = provider() ?: error(t("Sign in to a provider to use Freefall."))
        builder.header("Authorization", "Bearer ${current.apiKey}")
        builder.header("originator", ChatGpt.ORIGINATOR)
        return builder
    }
}

private fun CustomProvider.toJson(): JsonObject =
    buildJsonObject {
        put("name", name)
        put("base_url", baseUrl)
        put("api_key", apiKey)
        put("model", model)
    }

private fun JsonObject.toProvider(): CustomProvider? {
    val baseUrl = str("base_url") ?: return null
    val apiKey = str("api_key") ?: return null
    val model = str("model") ?: return null
    return parseCustomProvider(str("name").orEmpty(), baseUrl, apiKey, model).getOrNull()
}
