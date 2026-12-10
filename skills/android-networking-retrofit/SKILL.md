---
name: android-networking-retrofit
description: "Use when building or fixing the HTTP/REST layer of an Android app with Retrofit, OkHttp, and kotlinx.serialization, including auth headers, token refresh, timeouts, error mapping, and logging."
category: integrations
risk: low
source: community
date_added: "2026-12-07"
metadata:
  triggers:
    - "@networking-retrofit"
    - "retrofit"
    - "okhttp"
    - "api-service"
    - "kotlinx-serialization-converter"
---

# Android Networking (Retrofit + OkHttp) Excellence 🌐

Patterns for a production REST client on Android: one shared `OkHttpClient`, one `Retrofit` instance, suspend API interfaces, typed error mapping, and no secrets in logs.

## ⚡ When to Use

- **New API client**: Adding a Retrofit service for a REST backend.
- **Auth**: Attaching bearer tokens and refreshing them on `401`.
- **Serialization**: Choosing or configuring the JSON converter.
- **Error handling**: Turning `IOException` and `HttpException` into domain errors.
- **Testing**: Verifying requests and responses without a real server.

## 🏗️ Core Rules / Pillars

### 1. One Client, One Retrofit

- **Pattern**: Create a single `OkHttpClient` and a single `Retrofit` per base URL. Provide them through DI (Hilt, Koin, or manual) as singletons.
- **Anti-Pattern**: NEVER build a `Retrofit` or `OkHttpClient` inside a repository method or per request. Each instance owns its own connection pool and thread pool.
- **Implementation**:
  ```kotlin
  val json = Json { ignoreUnknownKeys = true; explicitNulls = false }

  val okHttp = OkHttpClient.Builder()
      .connectTimeout(15, TimeUnit.SECONDS)
      .readTimeout(30, TimeUnit.SECONDS)
      .addInterceptor(AuthInterceptor(tokenStore))
      .apply { if (BuildConfig.DEBUG) addInterceptor(loggingInterceptor) }
      .build()

  val retrofit = Retrofit.Builder()
      .baseUrl(BuildConfig.API_BASE_URL) // must end with "/"
      .client(okHttp)
      .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
      .build()

  val api: ItemApi = retrofit.create(ItemApi::class.java)
  ```

### 2. Suspend API Interfaces

- **Pattern**: Declare endpoints as `suspend` functions. Return a DTO for success-only calls, or `Response<T>` when the caller needs the status code or headers.
- **Anti-Pattern**: NEVER return `Call<T>` and call `execute()` on the main thread. NEVER wrap suspend calls in `runBlocking` in coroutine code. The one exception is the OkHttp `Authenticator` (see section 4), which is a non-suspend callback.
- **Implementation**:
  ```kotlin
  interface ItemApi {
      @GET("v1/items/{id}")
      suspend fun getItem(@Path("id") id: String): ItemDto

      @POST("v1/items")
      suspend fun createItem(@Body body: CreateItemDto): Response<ItemDto>
  }
  ```
- **Guiderail**: Use `@Body` only with `POST`, `PUT`, `PATCH`, or `DELETE`. GET requests take `@Query` parameters.

### 3. Serialization

- **Dependency**: `com.jakewharton.retrofit:retrofit2-kotlinx-serialization-converter` plus `org.jetbrains.kotlinx:kotlinx-serialization-json`. Check versions against your version catalog.
- **Pattern**: Annotate DTOs with `@Serializable` and `@SerialName` where server field names are not valid Kotlin names.
- **Anti-Pattern**: Do not mix Gson and kotlinx converters in one `Retrofit` instance. Do not hand-parse JSON with `JSONObject` in new code.
- **Guiderail**: Keep `ignoreUnknownKeys = true` so a new server field does not crash older app versions.

### 4. Auth Headers and Token Refresh

- **Pattern**: Attach the access token in an application `Interceptor`. Handle `401` in an OkHttp `Authenticator`, which retries the request once after refreshing the token.
- **Anti-Pattern**: NEVER refresh tokens in a repository `try/catch` that retries by hand. NEVER let several concurrent requests each start a refresh.
- **Implementation**:
  ```kotlin
  class TokenAuthenticator(private val tokenStore: TokenStore) : Authenticator {
      override fun authenticate(route: Route?, response: Response): Request? {
          if (response.retryCount() >= 1) return null // give up after one retry
          val newToken = runBlocking { tokenStore.refreshOnce() } ?: return null
          return response.request.newBuilder()
              .header("Authorization", "Bearer $newToken")
              .build()
      }

      // each retry chains the earlier response as priorResponse
      private fun Response.retryCount(): Int = generateSequence(this) { it.priorResponse }.count() - 1
  }
  ```
- **Guiderail**: `Authenticator.authenticate` is a non-suspend callback, so `runBlocking` is the only synchronous option there. It blocks an OkHttp worker thread and holds that call's per-host dispatcher slot. Keep the refresh request off the shared client's dispatcher (for example, a separate OkHttpClient) so it cannot queue behind blocked calls. Keep the refresh call itself minimal and serialized behind a `Mutex` inside `tokenStore`.

### 5. Error Mapping

- **Pattern**: Map transport and HTTP failures to a small domain type at the repository boundary. Do not leak `HttpException` into the UI layer.
- **Anti-Pattern**: NEVER catch `Throwable` or `Exception` around suspend calls without rethrowing `CancellationException`. It breaks structured concurrency.
- **Implementation**:
  ```kotlin
  sealed interface NetworkResult<out T> {
      data class Success<T>(val data: T) : NetworkResult<T>
      data class HttpError(val code: Int) : NetworkResult<Nothing>
      data object NetworkError : NetworkResult<Nothing>
  }

  suspend fun <T> safeCall(block: suspend () -> T): NetworkResult<T> = try {
      NetworkResult.Success(block())
  } catch (e: CancellationException) {
      throw e
  } catch (e: HttpException) {
      NetworkResult.HttpError(e.code())
  } catch (e: IOException) {
      NetworkResult.NetworkError
  }
  ```

### 6. Logging and Secrets

- **Pattern**: Use `HttpLoggingInterceptor` at `BODY` level only in debug builds. Use `Level.NONE` in release.
- **Anti-Pattern**: NEVER log `Authorization` headers, refresh tokens, or PII bodies in release. Redact the header with `redactHeader("Authorization")` if logging is on.

## 🚧 Critical Anti-Hallucination Guards

- **Trap**: `Retrofit.Builder().baseUrl("https://api.example.com")` without a trailing slash throws at runtime. The base URL MUST end with `/`, and endpoint paths MUST NOT start with `/`.
- **Trap**: `suspend` functions in Retrofit throw `HttpException` for non-2xx responses only when the return type is the body. Returning `Response<T>` never throws for HTTP errors, so check `isSuccessful` yourself.
- **Trap**: `OkHttp` `Interceptor` and `Authenticator` are different APIs. Auth retries belong in `Authenticator`. Using an `Interceptor` to retry a `401` can loop forever.
- **Trap**: `Call.enqueue` and `Call.execute` are not needed with `suspend`. Do not mix them with coroutine-based calls in the same service.

## 🧪 Verification

- **MockWebServer**: Use `com.squareup.okhttp3:mockwebserver` to serve canned JSON and assert the request path, headers, and body.
- **Serialization**: Test DTO parsing with a JSON fixture that includes an unknown field.
- **Auth**: Test the `Authenticator` with a `401` followed by a successful retry, and with a refresh that fails.

## 🔗 Related Resources

- [Retrofit documentation](https://square.github.io/retrofit/)
- [OkHttp documentation](https://square.github.io/okhttp/)
- [Clean Architecture Skill](../android-clean-architecture/SKILL.md)
- [Offline-First Skill](../android-offline-first/SKILL.md)
