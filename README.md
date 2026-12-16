# 4D Results (Ad-Free) — Publish-Ready Android Project

A complete, ad-free **4D Result** Android application built with **Kotlin**, **Jetpack Compose**, **Material 3**, and **Retrofit**, ready to open in Android Studio and build for the Google Play Store.

## What's Included
- **Zero Ads & Zero Tracking**: No AdMob, no third-party ad SDKs, and only `INTERNET` permission.
- **7 Operators Supported**: Magnum 4D, Sports Toto, Da Ma Cai 1+3D, Singapore 4D, Sabah 88, Sandakan STC, and Special CashSweep.
- **Retrofit API Client (`FourDApiService.kt`)**: Pre-wired JSON client with automatic fallback to offline preview data until you set your live `BASE_URL`.
- **Adaptive Launcher Icon**: Vector adaptive icon (`ic_launcher.xml`) included so release `.aab` builds pass Play Store checks.
- **Play Store Docs**: `PRIVACY_POLICY.md` and `PLAY_STORE_LISTING.md` ready to copy into Google Play Console.

## Steps to Publish on Google Play Store
1. Open this folder in **Android Studio** (Ladybug or newer) and let Gradle sync.
2. In `app/build.gradle.kts`, change `applicationId` from `"com.fourdresults.app"` to your unique reverse-domain ID (e.g., `"com.yourname.fourdresults"`).
3. In `app/src/main/java/com/fourdresults/app/data/FourDApiService.kt`, replace `BASE_URL` with your live JSON API endpoint.
4. Go to **Build > Generate Signed Bundle / APK > Android App Bundle (.aab)**, create/select your upload keystore, and build the `release` `.aab`.
5. Upload the `.aab` in **Google Play Console**, paste `PLAY_STORE_LISTING.md` for your store listing, host `PRIVACY_POLICY.md` on any public URL (e.g., GitHub Pages), and complete the Data Safety & Content Rating forms.
