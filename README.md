# TiviMate Lite (Android Studio ucun starter kod)

Bu repo Android Studio-da IPTV player APK yigmaq ucun **hazir baslangic kodudur**.
TiviMate-in eynisi deyil, amma oxsar mentiqle:

- M3U link daxil et
- Playlist yukle
- Kanala klik et ve videonu oynat (ExoPlayer/Media3)

## Vacib

Bu kod **yalniz oyrenme ve test** meqsedlidir.
Yalniz huquqi icazen olan stream/playlistlerden istifade et.

## Android Studio-da acmaq

1. Android Studio > **Open** > bu qovlugu sec.
2. Gradle sync bitenden sonra emulator ve ya telefon sec.
3. Run (▶️) et.

## APK almaq

Debug APK:

```bash
./gradlew assembleDebug
```

Nəticə faylı:

`app/build/outputs/apk/debug/app-debug.apk`

## Kodun qurulusu

- `MainActivity.kt` - UI, playlist yukleme, kanal secimi, player idaresi
- `M3uParser.kt` - M3U parser
- `Channel.kt` - data model

## Sonraki inkisaf ideyalari

- Kategoriya filteri (group-title)
- Axtaris
- Favoriler
- EPG (TV guide)
- Remote/TV UI ucun focus optimizasiyasi
