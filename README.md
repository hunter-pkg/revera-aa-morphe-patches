# Revera-AA Patches

Community patches for **[Revera-AA](https://github.com/hunter-pkg/Revera-AA)** compatible with [Morphe](https://github.com/MorpheApp).

## About Revera-AA

**[Revera-AA](https://hunter-pkg.github.io/Revera-AA/)** is a separate, independent fork of Revera engineered specifically for **Android Auto**, while also working seamlessly on **standard Android phones**.

Compared to the official Revera app, Revera-AA includes extensive bug fixes and real-world driving improvements, including:

- **Live Android Auto Play Queue sync:** Switching playlists or starting a Daylist via Gemini and Google Assistant clears the old queue and updates upcoming tracks right away, even while your phone stays locked.
- **Smoother Song Radio transitions:** Eliminates duplicate Song Radio reloads and track flashes at the end of a playlist.
- **Instant steering wheel skips & faster startup:** Removes delay on Next and Previous controls, prewarms audio startup, and adds a mobile data rebuffer cushion for steadier playback.
- **Android Auto auto-play toggle & signal recovery:** Lets you choose whether playback starts automatically on car connect, and pauses/resumes cleanly across tunnels and network drops.
- **Phone & usability fixes:** Fixes false sign-out errors from search, local volume sync, Android 17 background audio startup, phone call pause/resume, and Library scrolling.

Download official Revera-AA APKs from **[Revera-AA Website](https://hunter-pkg.github.io/Revera-AA/)** or **[GitHub Releases](https://github.com/hunter-pkg/Revera-AA/releases/latest)**.

## How to Use These Patches

Tap the button below, or manually add `https://github.com/hunter-pkg/revera-aa-morphe-patches` as a patch source in Morphe Manager:

<a href="https://morphe.software/add-source?github=hunter-pkg/revera-aa-morphe-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

- **Supported package:** `app.revera.aa` (all Revera-AA release versions).
- **Updating later:** Because Morphe Manager signs patched APKs with your local keystore, update future Revera-AA releases by repatching the new APK inside Morphe Manager instead of installing an unpatched APK directly over a patched build.

## Patches List

<!-- PATCHES_START -->
> **[v1.0.10](https://github.com/hunter-pkg/revera-aa-morphe-patches/releases/tag/v1.0.10)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**1 patch** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Spotify (Revera-AA)**](PATCHES.md#spotify-revera-aa-appreveraaa) | 1 | `1.1.9` | [`app.revera.aa`](https://play.google.com/store/apps/details?id=app.revera.aa) |
<!-- PATCHES_END -->

## Credits & License

- Built from [MorpheApp/morphe-patches-template](https://github.com/MorpheApp/morphe-patches-template).
- Spotify branding patch adapted from [tomi38/revera-morphe-patches](https://github.com/tomi38/revera-morphe-patches) and extended for Revera-AA's adaptive launcher resources.
- Licensed under the [GNU General Public License v3.0](LICENSE). See [NOTICE](NOTICE) for naming terms.
