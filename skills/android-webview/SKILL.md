---
name: android-webview
description: "Use when embedding a WebView in an Android app, including Compose AndroidView wrappers, WebView security settings, Safe Browsing, URL allowlists, SSL error handling, serving local web content, and JavaScript bridges."
category: core-android
risk: low
source: community
date_added: "2026-12-07"
metadata:
  triggers:
    - "@webview"
    - "android-webview"
    - "web-view"
    - "add-javascript-interface"
    - "web-message-listener"
    - "webview-asset-loader"
    - "safe-browsing"
---

# Android WebView Security and Integration 🌐

A WebView runs web content inside your app, with your app's permissions and data within reach. Every setting you leave on is attack surface. This skill sets the defaults for a secure WebView, shows how to wrap it in Compose, and lists the APIs that look right but are not.

For the wider app-hardening checklist, see the [Security Hardened skill](../android-security-hardened/SKILL.md). For links that open the app from a web page, see the [Deep Links and App Links skill](../android-deep-links-app-links/SKILL.md).

## ⚡ When to Use

- **Embedding Web Content**: Showing a help page, a checkout, or a login flow in a WebView.
- **Compose Integration**: Hosting a `WebView` inside a Compose screen.
- **Local Content**: Serving HTML, CSS, or JavaScript bundled in the app.
- **JavaScript Bridge**: Sending messages between page JavaScript and native code.
- **Security Review**: Auditing an existing WebView for unsafe settings.

## 🏗️ Core Rules / Pillars

### 1. Dependencies

- **Dependency**: `androidx.webkit:webkit:1.18.0`. This version was checked for the APIs in this skill. Use the version your catalog pins if it is newer, and check the APIs against it.
- **Guiderail**: Guard each optional feature with `WebViewFeature.isFeatureSupported(...)`. The installed WebView implementation can be older or newer than your code expects, and devices update the WebView separately from the OS.

### 2. Lock Down the Settings

- **Pattern**: Start from the most restrictive settings, then turn on only what the page needs. Set every file and content access flag explicitly, instead of relying on defaults.
- **Anti-Pattern**: Do not enable JavaScript, file access, or content access "just in case". Each one widens what a loaded page can do.
- **Implementation**:
  ```kotlin
  @SuppressLint("SetJavaScriptEnabled")
  fun WebView.applySecureDefaults(allowJavaScript: Boolean) {
      settings.apply {
          javaScriptEnabled = allowJavaScript
          allowFileAccess = false
          allowContentAccess = false
          allowFileAccessFromFileURLs = false
          allowUniversalAccessFromFileURLs = false
          domStorageEnabled = allowJavaScript
      }
      if (WebViewFeature.isFeatureSupported(WebViewFeature.SAFE_BROWSING_ENABLE)) {
          WebSettingsCompat.setSafeBrowsingEnabled(settings, true)
      }
  }
  ```
- **Guiderail**: Only add `@SuppressLint("SetJavaScriptEnabled")` on the function that turns JavaScript on. Do not suppress the lint warning across the module.

### 3. Safe Browsing

- **Pattern**: Turn on Safe Browsing with `WebSettingsCompat.setSafeBrowsingEnabled(settings, true)`, after checking `WebViewFeature.SAFE_BROWSING_ENABLE`.
- **Guiderail**: If the app loads a domain that Safe Browsing blocks, do not bypass the block. Show an error screen instead. To allow a trusted domain, add it to the allowlist with `WebViewCompat.setSafeBrowsingAllowlist(domains, callback)`. Keep that list short.
- **Implementation**:
  ```kotlin
  if (WebViewFeature.isFeatureSupported(WebViewFeature.SAFE_BROWSING_ALLOWLIST)) {
    WebViewCompat.setSafeBrowsingAllowlist(setOf("help.example.com")) { success ->
      if (!success) Log.w("WebView", "Safe Browsing allowlist was not applied")
    }
  }
  ```

### 4. Control Navigation with an Allowlist

- **Pattern**: Override `shouldOverrideUrlLoading` in a `WebViewClient`. Allow the URLs your app expects, and send everything else to the system browser or cancel it.
- **Anti-Pattern**: Do not load any URL the page asks for. A link in a page can send the user to a phishing site inside your app.
- **Implementation**:
  ```kotlin
  private val allowedHosts = setOf("app.example.com", "help.example.com")

  webView.webViewClient = object : WebViewClient() {
      override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
          val host = request.url.host
          if (host in allowedHosts) return false

          view.context.startActivity(Intent(Intent.ACTION_VIEW, request.url))
          return true
      }
  }
  ```
- **Guiderail**: Compare the parsed `request.url.host` value. Do not match on `url.contains("example.com")`, which accepts `example.com.evil.net`.

### 5. Never Proceed Past an SSL Error

- **Pattern**: In `onReceivedSslError`, call `handler.cancel()` to stop the load.
- **Anti-Pattern**: NEVER call `handler.proceed()`. It accepts a certificate the system rejected, and it lets an attacker read or change the traffic.
- **Implementation**:
  ```kotlin
  override fun onReceivedSslError(view: WebView, handler: SslErrorHandler, error: SslError) {
      handler.cancel()
  }
  ```

### 6. Serve Local Content with WebViewAssetLoader

- **Pattern**: Serve bundled files through `WebViewAssetLoader` over an `https://` URL. The page then runs with the origin rules of a normal web page.
- **Anti-Pattern**: Do not load bundled pages with `file://` URLs. Keep file access off, and load the content from an https origin instead.
- **Implementation**:
  ```kotlin
  val assetLoader = WebViewAssetLoader.Builder()
      .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(context))
      .build()

  webView.webViewClient = object : WebViewClient() {
      override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse? =
          assetLoader.shouldInterceptRequest(request.url)
  }

  webView.loadUrl("https://${WebViewAssetLoader.DEFAULT_DOMAIN}/assets/index.html")
  ```
- **Guiderail**: Leave `setHttpAllowed` at its default of `false`. Only turn it on if the page must load over plain `http://`, and say why in a comment.

### 7. JavaScript Bridge with WebMessageListener

- **Pattern**: Use `WebViewCompat.addWebMessageListener` to receive messages from the page. Pass a set of allowed origins, and check the `sourceOrigin` and `isMainFrame` values in the callback.
- **Anti-Pattern**: NEVER use `addJavascriptInterface`. Every page loaded in that WebView, including injected iframes, can call the methods you expose, and older WebView versions allow reflection-based escapes.
- **Implementation**:
  ```kotlin
  if (WebViewFeature.isFeatureSupported(WebViewFeature.WEB_MESSAGE_LISTENER)) {
      WebViewCompat.addWebMessageListener(
          webView,
          "androidBridge",
          setOf("https://app.example.com"),
      ) { view, message, sourceOrigin, isMainFrame, replyProxy ->
          if (!isMainFrame) return@addWebMessageListener
          val payload = message.data ?: return@addWebMessageListener
          replyProxy.postMessage("received: $payload")
      }
  }
  ```
- **Guiderail**: Treat `message.data` as untrusted input. Parse it, validate it, and never pass it to a shell, a file path, or a database query without checking it first.

### 8. Hosting WebView in Compose

- **Pattern**: Use `AndroidView` from `androidx.compose.ui.viewinterop`. Create the WebView in `factory`, and handle new URLs in `update`.
- **Guiderail**: Load a URL only when it changes. Put the check in `update` so that a recomposition does not reload the page.
- **Guiderail**: Call `destroy()` in `onRelease` when the composable leaves the composition.
- **Implementation**:
  ```kotlin
  @Composable
  fun SecureWebView(url: String, modifier: Modifier = Modifier) {
      AndroidView(
          modifier = modifier,
          factory = { context ->
              WebView(context).apply {
                  applySecureDefaults(allowJavaScript = true)
                  // allowedHosts and the allowlist check are defined in section 4
                  webViewClient = object : WebViewClient() {
                      override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                          if (request.url.host in allowedHosts) return false
                          view.context.startActivity(Intent(Intent.ACTION_VIEW, request.url))
                          return true
                      }
                  }
              }
          },
          update = { webView ->
              if (webView.url != url) webView.loadUrl(url)
          },
          onRelease = { webView -> webView.destroy() },
      )
  }
  ```
- **Anti-Pattern**: Do not create the `WebView` inside the composable body with `remember { WebView(...) }`. That creates a view outside the Compose view lifecycle, and it can leak.

### 9. Debugging Flags

- **Pattern**: Turn on remote debugging only in debug builds.
- **Implementation**:
  ```kotlin
  if (BuildConfig.DEBUG) {
      WebView.setWebContentsDebuggingEnabled(true)
  }
  ```
- **Guiderail**: Remote debugging exposes the page's DOM and cookies to anyone with USB access. Do not ship it enabled.

## 🚧 Critical Anti-Hallucination Guards

- **Trap**: `WebSettingsCompat.setSafeBrowsingEnabled` takes a `WebSettings` object, not a `WebView`. Pass `webView.settings`.
- **Trap**: `WebViewCompat.addWebMessageListener` needs a set of allowed origins as its third argument. The `WebMessageListener` callback has five parameters: `(WebView, WebMessageCompat, Uri, Boolean, JavaScriptReplyProxy)`. Do not write a four-parameter version.
- **Trap**: `WebViewCompat.postWebMessage(...)` sends a message from native code to the page. It is not a replacement for `replyProxy.postMessage(...)`, which replies to one message inside the listener.
- **Trap**: `WebViewAssetLoader.Builder` has `setDomain`, `setHttpAllowed`, `addPathHandler`, and `build`. There is no `withAssetsDir(...)` method.
- **Trap**: `WebViewAssetLoader.AssetsPathHandler` takes a `Context`. The `InternalStoragePathHandler` takes a `Context` and a `File`.
- **Trap**: `webView.addJavascriptInterface(...)` is the old bridge. Do not generate it for new code. Use `WebViewCompat.addWebMessageListener`.
- **Trap**: `handler.proceed()` in `onReceivedSslError` accepts an invalid certificate. Always call `handler.cancel()`.
- **Trap**: `WebView` has no Compose composable. Wrap it with `AndroidView`. Do not invent a `WebView { }` composable.
- **Trap**: `setAllowFileAccessFromFileURLs` and `setAllowUniversalAccessFromFileURLs` are deprecated settings. Set them to `false`, but do not rely on them for security. Use `WebViewAssetLoader` for local content.
- **Trap**: Without a `WebViewFeature.isFeatureSupported(...)` check, a feature call can silently do nothing on a device whose WebView is older than the feature. Check first.

## 🧪 Verification

- **Dependency**: `androidx.webkit:webkit` is on the classpath at the pinned version.
- **Settings**: Load a page that calls `window.location`, `file:///etc/hosts`, and `content://` URLs. Confirm each one is blocked.
- **Navigation**: Tap a link to a host outside the allowlist. Confirm it opens in the system browser, not inside the WebView.
- **SSL**: Point the WebView at a host with an invalid certificate, for example a local proxy with its own CA. Confirm the page shows an error and does not load.
- **Bridge**: Load a page from an origin outside the allowlist. Confirm it cannot call the message listener.
- **Release Build**: Confirm `WebView.setWebContentsDebuggingEnabled` is not on in the release build. Run `./gradlew :app:assembleRelease` to check the build.

## 🔗 Related Resources

- [WebView developer guide](https://developer.android.com/develop/ui/views/layout/webapps/webview)
- [WebView security best practices](https://developer.android.com/develop/ui/views/layout/webapps/managing-webview)
- [androidx.webkit release notes](https://developer.android.com/jetpack/androidx/releases/webkit)
- [Security Hardened Skill](../android-security-hardened/SKILL.md)
- [Deep Links and App Links Skill](../android-deep-links-app-links/SKILL.md)
- [Jetpack Compose Skill](../android-jetpack-compose/SKILL.md)
