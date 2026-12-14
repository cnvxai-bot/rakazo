package com.example.data.network

import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.request.get
import io.ktor.client.statement.HttpResponse
import io.ktor.http.isSuccess
import java.net.URI

sealed class ServerProbeResult {
    data class Reachable(val normalizedUrl: String, val serverBuild: String?) : ServerProbeResult()
    data class Unreachable(val reason: String) : ServerProbeResult()
}

/**
 * Validates Rakazo server URLs according to Rakazo's transport policy:
 * public instances must use HTTPS; HTTP is allowed only for loopback and private LAN addresses.
 */
object RakazoApiClient {
    private val client = HttpClient(OkHttp) {
        install(HttpTimeout) {
            requestTimeoutMillis = 5000
            connectTimeoutMillis = 4000
        }
    }

    fun validateServerAddress(rawUrl: String): Result<String> {
        val trimmed = rawUrl.trim().trimEnd('/')
        if (trimmed.isEmpty()) return Result.failure(IllegalArgumentException("Enter a server URL."))
        val withScheme = if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            trimmed
        } else {
            "https://$trimmed"
        }
        val uri = runCatching { URI(withScheme) }.getOrNull()
            ?: return Result.failure(IllegalArgumentException("Invalid server URL."))
        val host = uri.host?.lowercase()
            ?: return Result.failure(IllegalArgumentException("Server URL needs a host name."))
        if (uri.scheme == "http" && !isLoopbackOrPrivateLan(host)) {
            return Result.failure(
                IllegalArgumentException("Public Rakazo servers require HTTPS; HTTP is only allowed for loopback or local LAN.")
            )
        }
        return Result.success(withScheme)
    }

    private fun isLoopbackOrPrivateLan(host: String): Boolean {
        if (host == "localhost" || host == "127.0.0.1" || host == "10.0.2.2" || host == "::1") return true
        if (host.startsWith("10.") || host.startsWith("192.168.") || host.endsWith(".local") || host.endsWith(".ts.net")) return true
        if (host.startsWith("172.")) {
            val second = host.removePrefix("172.").substringBefore('.').toIntOrNull()
            if (second != null && second in 16..31) return true
        }
        return false
    }

    suspend fun probeHealth(serverUrl: String): ServerProbeResult {
        val valid = validateServerAddress(serverUrl).getOrElse {
            return ServerProbeResult.Unreachable(it.message ?: "Invalid URL")
        }
        return try {
            val response: HttpResponse = client.get("$valid/api/health")
            if (response.status.isSuccess()) {
                ServerProbeResult.Reachable(
                    normalizedUrl = valid,
                    serverBuild = response.headers["x-rakazo-build"]
                )
            } else {
                ServerProbeResult.Unreachable("Server responded with ${response.status.value}")
            }
        } catch (t: Throwable) {
            ServerProbeResult.Unreachable(t.message ?: "Could not reach server")
        }
    }
}
