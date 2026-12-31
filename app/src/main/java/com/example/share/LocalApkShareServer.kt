package com.example.share

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.example.BuildConfig
import com.example.data.TncfContent
import fi.iki.elonen.NanoHTTPD
import java.io.File
import java.io.FileInputStream
import java.io.IOException
import java.net.Inet4Address
import java.net.NetworkInterface
import java.security.SecureRandom
import java.util.Locale

data class LocalApkShareSession(
    val pageUrl: String,
    val downloadUrl: String,
    val ipAddress: String,
    val port: Int,
    val apkSizeMb: String
)

/**
 * Ephemeral local Wi-Fi HTTP server (powered by NanoHTTPD) that serves ONLY this app's own APK
 * behind a random session token while the QR share screen is open.
 */
class LocalApkShareServer private constructor(
    private val apkFile: File,
    private val token: String,
    private val appVersion: String
) : NanoHTTPD(0) {

    @Volatile
    var downloadCount: Int = 0
        private set

    override fun serve(session: IHTTPSession): Response {
        val uri = session.uri?.trimEnd('/') ?: ""
        val pagePath = "/$token"
        val apkPath = "/$token/TNCF.apk"

        return when {
            uri == pagePath -> {
                val html = buildLandingHtml(downloadPath = apkPath)
                newFixedLengthResponse(Response.Status.OK, "text/html; charset=utf-8", html).apply {
                    addHeader("Cache-Control", "no-store")
                    addHeader("X-Content-Type-Options", "nosniff")
                }
            }

            uri == apkPath -> {
                if (!apkFile.exists() || !apkFile.canRead()) {
                    return newFixedLengthResponse(
                        Response.Status.NOT_FOUND,
                        MIME_PLAINTEXT,
                        "APK file unavailable."
                    )
                }
                if (session.method == Method.HEAD) {
                    return newFixedLengthResponse(
                        Response.Status.OK,
                        APK_MIME_TYPE,
                        ""
                    ).apply {
                        addHeader("Content-Length", apkFile.length().toString())
                        addHeader("Content-Disposition", "attachment; filename=\"TNCF.apk\"")
                        addHeader("Cache-Control", "no-store")
                    }
                }
                return try {
                    downloadCount += 1
                    val stream = FileInputStream(apkFile)
                    newFixedLengthResponse(
                        Response.Status.OK,
                        APK_MIME_TYPE,
                        stream,
                        apkFile.length()
                    ).apply {
                        addHeader("Content-Disposition", "attachment; filename=\"TNCF.apk\"")
                        addHeader("Cache-Control", "no-store")
                        addHeader("X-Content-Type-Options", "nosniff")
                    }
                } catch (_: IOException) {
                    newFixedLengthResponse(
                        Response.Status.INTERNAL_ERROR,
                        MIME_PLAINTEXT,
                        "Could not read APK file."
                    )
                }
            }

            else -> newFixedLengthResponse(
                Response.Status.NOT_FOUND,
                MIME_PLAINTEXT,
                "Not found."
            )
        }
    }

    private fun buildLandingHtml(downloadPath: String): String {
        val safeName = escapeHtml(TncfContent.FULL_NAME)
        val safeShort = escapeHtml(TncfContent.SHORT_NAME)
        val safeMotto = escapeHtml(TncfContent.MOTTO)
        val safeVersion = escapeHtml(appVersion)
        val sizeMb = formatSizeMb(apkFile.length())
        return """
            <!DOCTYPE html>
            <html lang="en">
            <head>
              <meta charset="utf-8" />
              <meta name="viewport" content="width=device-width, initial-scale=1" />
              <title>Download $safeShort</title>
              <style>
                body {
                  margin: 0;
                  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", sans-serif;
                  background: #0C1524;
                  color: #F5EFE6;
                  display: flex;
                  min-height: 100vh;
                  align-items: center;
                  justify-content: center;
                  padding: 20px;
                  box-sizing: border-box;
                }
                .card {
                  background: #122239;
                  border: 1.5px solid #E2B45A;
                  border-radius: 20px;
                  max-width: 380px;
                  width: 100%;
                  padding: 28px 24px;
                  text-align: center;
                  box-sizing: border-box;
                }
                h1 { margin: 0 0 6px; font-size: 28px; color: #F5EFE6; letter-spacing: 0.5px; }
                .sub { margin: 0 0 18px; font-size: 14px; color: #E2B45A; }
                .meta { font-size: 13px; color: #D4CEC4; margin-bottom: 22px; }
                a.btn {
                  display: block;
                  background: #E2B45A;
                  color: #122239;
                  text-decoration: none;
                  font-weight: 700;
                  font-size: 16px;
                  padding: 14px 18px;
                  border-radius: 12px;
                }
                .note { margin-top: 16px; font-size: 12px; color: #C5BFB5; line-height: 1.45; }
              </style>
            </head>
            <body>
              <div class="card">
                <h1>$safeShort</h1>
                <p class="sub">$safeName</p>
                <p class="meta">Version $safeVersion &middot; $sizeMb MB</p>
                <a class="btn" href="$downloadPath" download="TNCF.apk">Download TNCF App</a>
                <p class="note">After downloading, open <strong>TNCF.apk</strong> and allow your browser to install it if Android asks.<br/><br/><em>“$safeMotto”</em></p>
              </div>
            </body>
            </html>
        """.trimIndent()
    }

    companion object {
        private const val APK_MIME_TYPE = "application/vnd.android.package-archive"

        fun start(context: Context): Result<Pair<LocalApkShareServer, LocalApkShareSession>> = runCatching {
            val apkPath = context.applicationInfo.sourceDir
                ?: error("Unable to locate the installed TNCF app package.")
            val apkFile = File(apkPath)
            if (!apkFile.exists() || !apkFile.canRead()) {
                error("The app package cannot be read on this device.")
            }

            val ip = findLocalIpv4Address(context)
                ?: error("Connect to Wi-Fi or turn on your hotspot so nearby phones can scan and download.")

            val tokenBytes = ByteArray(4)
            SecureRandom().nextBytes(tokenBytes)
            val token = tokenBytes.joinToString("") { "%02x".format(it) }

            val server = LocalApkShareServer(
                apkFile = apkFile,
                token = token,
                appVersion = BuildConfig.VERSION_NAME
            )
            server.start(SOCKET_READ_TIMEOUT, true)
            val port = server.listeningPort
            val pageUrl = "http://$ip:$port/$token"
            val downloadUrl = "$pageUrl/TNCF.apk"
            val session = LocalApkShareSession(
                pageUrl = pageUrl,
                downloadUrl = downloadUrl,
                ipAddress = ip,
                port = port,
                apkSizeMb = formatSizeMb(apkFile.length())
            )
            server to session
        }

        private fun findLocalIpv4Address(context: Context): String? {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            val hasWifiOrLocal = cm?.activeNetwork?.let { network ->
                val caps = cm.getNetworkCapabilities(network)
                caps != null && (
                    caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                        caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
                    )
            } ?: false

            val candidates = mutableListOf<Pair<Int, String>>()
            val interfaces = NetworkInterface.getNetworkInterfaces() ?: return null
            for (iface in interfaces) {
                if (!iface.isUp || iface.isLoopback || iface.isVirtual) continue
                val name = iface.name.lowercase(Locale.US)
                val priority = when {
                    name.startsWith("wlan") -> 1
                    name.startsWith("ap") || name.startsWith("swlan") || name.startsWith("softap") -> 2
                    name.startsWith("eth") || name.startsWith("rndis") -> 3
                    else -> 4
                }
                for (addr in iface.inetAddresses) {
                    if (addr is Inet4Address && !addr.isLoopbackAddress && addr.isSiteLocalAddress) {
                        val host = addr.hostAddress ?: continue
                        if (!host.startsWith("169.254.")) {
                            candidates.add(priority to host)
                        }
                    }
                }
            }
            // Prefer Wi-Fi / hotspot interfaces even if active network reports cellular (hotspot mode)
            val best = candidates.minByOrNull { it.first }
            return when {
                best != null -> best.second
                hasWifiOrLocal -> null
                else -> null
            }
        }

        private fun formatSizeMb(bytes: Long): String {
            val mb = bytes / (1024.0 * 1024.0)
            return String.format(Locale.US, "%.1f", mb)
        }

        private fun escapeHtml(raw: String): String =
            raw.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;")
    }
}
