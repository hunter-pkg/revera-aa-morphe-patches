package app.revera.aa.patches.branding

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.decode
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import org.w3c.dom.Element

private const val ANDROID_NAMESPACE = "http://schemas.android.com/apk/res/android"
private const val APP_NAME = "Spotify"

private const val LATEST_REVERA_AA_VERSION = "1.3.1"

private val reveraAA = Compatibility(
    name = "Spotify (IMA)",
    packageName = "app.revera.aa",
    description = "Ad free Spotify client for Android Auto and Android phones. If Morphe shows Continue to Google right after a new release, wait a few hours until the direct GitHub link appears (or download from https://github.com/hunter-pkg/Revera-AA/releases/latest).",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x1ED760,
    targets = listOf(
        AppTarget(
            version = LATEST_REVERA_AA_VERSION,
            description = "If Morphe opens Google instead of GitHub, wait a few hours for the direct GitHub link to appear.",
        ),
        AppTarget(
            version = "1.2.2",
        ),
        AppTarget(
            version = null,
            isExperimental = true,
            description = "Any other IMA APK from https://github.com/hunter-pkg/Revera-AA/releases",
        ),
    ),
)

private const val SPOTIFY_MARK_PATH = """M70.563,50.822C61.537,45.462 46.65,44.97 38.034,47.585C36.65,48.005 35.187,47.223 34.768,45.84C34.348,44.455 35.129,42.993 36.513,42.573C46.404,39.57 62.846,40.15 73.236,46.318C74.481,47.057 74.889,48.664 74.151,49.907C73.413,51.151 71.804,51.561 70.563,50.822ZM70.267,58.761C69.634,59.789 68.29,60.111 67.264,59.48C59.74,54.855 48.266,53.515 39.363,56.217C38.209,56.566 36.99,55.915 36.639,54.763C36.291,53.609 36.942,52.391 38.095,52.041C48.264,48.954 60.907,50.449 69.549,55.76C70.575,56.392 70.898,57.736 70.267,58.761ZM66.841,66.386C66.338,67.211 65.264,67.469 64.441,66.966C57.866,62.948 49.59,62.04 39.844,64.267C38.905,64.482 37.969,63.893 37.755,62.955C37.539,62.015 38.126,61.079 39.067,60.865C49.733,58.427 58.882,59.476 66.262,63.986C67.085,64.488 67.344,65.563 66.841,66.386ZM54,26C38.536,26 26,38.536 26,53.999C26,69.465 38.536,82 54,82C69.464,82 82,69.465 82,53.999C82,38.536 69.464,26 54,26L54,26Z"""

private fun markVector(color: String) = """
    <?xml version="1.0" encoding="utf-8"?>
    <vector xmlns:android="http://schemas.android.com/apk/res/android"
        android:width="108dp"
        android:height="108dp"
        android:viewportWidth="108"
        android:viewportHeight="108">
        <path
            android:fillColor="$color"
            android:pathData="$SPOTIFY_MARK_PATH" />
    </vector>
""".trimIndent() + "\n"

private val spotifyBackground = """
    <?xml version="1.0" encoding="utf-8"?>
    <vector xmlns:android="http://schemas.android.com/apk/res/android"
        android:width="108dp"
        android:height="108dp"
        android:viewportWidth="108"
        android:viewportHeight="108">
        <path
            android:fillColor="#000000"
            android:pathData="M0,0h108v108h-108z" />
    </vector>
""".trimIndent() + "\n"

private val spotifyAdaptiveIcon = """
    <?xml version="1.0" encoding="utf-8"?>
    <adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
        <background android:drawable="@drawable/ic_launcher_background" />
        <foreground android:drawable="$foregroundRef" />
        <monochrome android:drawable="@drawable/ic_launcher_monochrome" />
    </adaptive-icon>
""".trimIndent() + "\n"

private val spotifyNotification = """
    <?xml version="1.0" encoding="utf-8"?>
    <vector xmlns:android="http://schemas.android.com/apk/res/android"
        android:width="24dp"
        android:height="24dp"
        android:viewportWidth="108"
        android:viewportHeight="108">
        <group
            android:scaleX="1.4464286"
            android:scaleY="1.4464286"
            android:translateX="-24.107143"
            android:translateY="-24.107143">
            <path
                android:fillColor="#FFFFFFFF"
                android:pathData="$SPOTIFY_MARK_PATH" />
        </group>
    </vector>
""".trimIndent() + "\n"

/** Renames IMA to Spotify and replaces launcher, themed, splash, widget and notification icons. */
@Suppress("unused")
val spotifyBrandingPatch = patch(
    name = "Spotify branding",
    description = "Renames IMA to Spotify and replaces the launcher (all color variants), themed, splash, widget and notification icons with the Spotify mark.",
    default = true,
) {
    compatibleWith(reveraAA)

    execute {
        document("AndroidManifest.xml").use { manifest ->
            val application = manifest.getElementsByTagName("application").item(0) as? Element
                ?: error("IMA manifest has no application element")
            application.setAttributeNS(ANDROID_NAMESPACE, "android:label", APP_NAME)

            val receivers = manifest.getElementsByTagName("receiver")
            (0 until receivers.length)
                .mapNotNull { receivers.item(it) as? Element }
                .firstOrNull {
                    it.getAttributeNS(ANDROID_NAMESPACE, "name") ==
                        "com.music.spotui.widget.NowPlayingWidget"
                }
                ?.setAttributeNS(ANDROID_NAMESPACE, "android:label", APP_NAME)
        }

        var foundAppName = false
        val appNameElementPattern = Regex("""<string\b(?=[^>]*\bname\s*=\s*["']app_name["'])[^>]*>""")
        decode("res/values*/strings.xml").forEach { path ->
            if (!appNameElementPattern.containsMatchIn(resourceFile(path).readText())) return@forEach

            document(path).use { strings ->
                val resources = strings.getElementsByTagName("string")
                (0 until resources.length)
                    .mapNotNull { resources.item(it) as? Element }
                    .firstOrNull { it.getAttribute("name") == "app_name" }
                    ?.let {
                        it.textContent = APP_NAME
                        foundAppName = true
                    }
            }
        }
        check(foundAppName) { "IMA app_name string was not found" }

        fun replace(path: String, content: String, required: Boolean = false): Boolean {
            val name = path.substringAfterLast('/')
            val decoded = runCatching { decode("res/drawable/$name") }.getOrDefault(emptySet())
                .ifEmpty { runCatching { decode("res/drawable*/$name") }.getOrDefault(emptySet()) }
            if (decoded.isNotEmpty()) {
                decoded.forEach { resourceFile(it).writeText(content) }
                return true
            }
            val file = resourceFile(path)
            if (file.exists()) {
                file.writeText(content)
                return true
            }
            check(!required) { "$path was not found in IMA" }
            return false
        }

        val foreground = markVector("#1ED760")
        val patchedForegrounds = listOf(
            "ic_launcher_foreground",
            "ic_launcher_foreground_blue",
            "ic_launcher_foreground_purple",
            "ic_launcher_foreground_pink",
            "ic_launcher_foreground_orange",
        ).filter { name -> replace("res/drawable/$name.xml", foreground) }
        val primaryForeground = patchedForegrounds.firstOrNull()
            ?: error("No IMA launcher foreground drawable was found")
        val foregroundRef = "@drawable/$primaryForeground"

        val patchedBackgrounds = listOf(
            "ic_launcher_background",
            "ic_launcher_aa_background",
        ).filter { name -> replace("res/drawable/$name.xml", spotifyBackground) }
        val primaryBackground = patchedBackgrounds.firstOrNull()
            ?: error("No IMA launcher background drawable was found")
        val backgroundRef = "@drawable/$primaryBackground"

        val hasMonochrome = replace("res/drawable/ic_launcher_monochrome.xml", markVector("#FFFFFFFF"))
        replace("res/drawable/msp_ic_notification.xml", spotifyNotification)

        var patchedIcons = 0
        decode("res/mipmap*/ic_launcher*.xml").forEach { path ->
            document(path).use { doc ->
                if (doc.documentElement?.tagName != "adaptive-icon") return@use
                (doc.getElementsByTagName("background").item(0) as? Element)
                    ?.setAttributeNS(ANDROID_NAMESPACE, "android:drawable", backgroundRef)
                (doc.getElementsByTagName("foreground").item(0) as? Element)
                    ?.setAttributeNS(ANDROID_NAMESPACE, "android:drawable", foregroundRef)
                if (hasMonochrome) {
                    (doc.getElementsByTagName("monochrome").item(0) as? Element)
                        ?.setAttributeNS(ANDROID_NAMESPACE, "android:drawable", "@drawable/ic_launcher_monochrome")
                }
                patchedIcons++
            }
        }
        check(patchedIcons > 0) { "IMA adaptive launcher icons were not found" }

        val morpheUpdateNotice =
            "This app is patched with Morphe. Do not uninstall. Open Morphe Manager to download and patch the latest IMA update so your login and Spotify icon stay intact."
        decode("res/values*/strings.xml").forEach { path ->
            document(path).use { doc ->
                val nodes = doc.getElementsByTagName("string")
                for (i in 0 until nodes.length) {
                    val el = nodes.item(i) as? Element ?: continue
                    if (el.getAttribute("name") == "sys_update_conflict") {
                        el.textContent = morpheUpdateNotice
                    }
                }
            }
        }
        val spotifySplash = """
            <?xml version="1.0" encoding="utf-8"?>
            <inset xmlns:android="http://schemas.android.com/apk/res/android"
                android:drawable="$foregroundRef"
                android:inset="22%" />
        """.trimIndent() + "\n"
        replace("res/drawable/splash_icon.xml", spotifySplash)
    }
}
