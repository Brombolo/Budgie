<p align="center">
  <img src="app/src/main/res/drawable/budgie_logo.jpg" alt="Logo di Budgie" width="140" />
</p>

<h1 align="center">Budgie</h1>

<p align="center">
  App Android per tenere sotto controllo spese, conti, budget e risparmi — completamente offline.
</p>

---

Budgie è un'app di finanza personale pensata per essere semplice da usare tutti i giorni senza chiedere account, cloud o permessi inutili. Tutti i movimenti restano salvati in locale sul telefono, in un database Room sul dispositivo.

## Cosa puoi fare

- **Conti e saldi**: gestisci conti bancari, carte e contanti, con saldo totale aggiornato e possibilità di escludere o includere i giroconti.
- **Cronologia e filtri**: cerca e raggruppa entrate e uscite seguendo il tuo *mese finanziario* (puoi scegliere il giorno di inizio nelle impostazioni).
- **Budget**: imposta limiti di spesa mensili o per categoria e ricevi avvisi quando ti avvicini o superi la soglia.
- **Obiettivi di risparmio**: metti da parte quote per i tuoi traguardi e segui l'avanzamento.
- **Transazioni pianificate**: programma movimenti ricorrenti o futuri (entrate, uscite e trasferimenti).
- **Statistiche e grafici**: visualizza l'andamento delle spese e la distribuzione per categoria.
- **Backup e ripristino in JSON**: esporta l'intero database in locale e importalo quando cambi telefono o reinstalli l'app.
- **Moduli personalizzabili**: attiva o nascondi le sezioni che non usi (Budget, Obiettivi, Statistiche, Pianificazione, Export).
- **Tema e valuta**: tema chiaro/scuro, scelta della valuta e giorno di inizio settimana personalizzabile.
- **Lingue supportate**: Italiano, English, Español, Català, Français e Deutsch.

## Download

L'ultima versione pronta da installare è la **v0.9.9**:

- [Budgie-v0.9.9.apk](./release_apks/Budgie-v0.9.9.apk)

Tutti gli APK di release vengono pubblicati nella cartella [`release_apks/`](./release_apks/) e nella sezione [Releases](https://github.com/Brombolo/Budgie/releases).

> Se aggiorni da una versione precedente e vuoi essere sicuro di non perdere dati, fai prima un backup JSON dalla schermata **Export**. Se il telefono dovesse mostrare ancora la vecchia icona per colpa della cache del launcher, disinstalla la vecchia versione e reinstalla l'APK (poi ripristina il backup).

### Novità della v0.9.9

- Nuovo logo **Budgie** aggiornato su icona adattiva, icone legacy e dashboard.
- Corrette le icone legacy `.webp` in `mipmap-*` (prima corrotte) e aggiunta l'icona monocromatica trasparente per Android 13+.
- Splash Screen di avvio (Android 12+) coordinata con lo sfondo del logo (`#2E464A`) per evitare scatti o vecchie immagini all'apertura.
- Aggiornati `versionName` a `0.9.9` e `versionCode` a `4`.

## Come è fatta

- **Linguaggio**: Kotlin
- **Interfaccia**: Jetpack Compose + Material 3
- **Persistenza**: Room Database (schema in `app/schemas/`) con KSP
- **Backup/Serializzazione**: Moshi
- **Concorrenza e stato**: Kotlin Coroutines & StateFlow (MVVM)
- **Grafici**: Canvas personalizzati in Compose
- **Test**: JUnit, Robolectric e Roborazzi

## Compilazione in locale

### Requisiti
- Android Studio recente (il daemon Gradle è configurato su JDK 21; sorgenti compilati per Java 11)
- Android SDK con `compileSdk 36`, `targetSdk 35`, `minSdk 24` (Android 7.0+)

### Comandi

Su Linux/macOS:
```bash
# Build di debug
./gradlew assembleDebug

# Unit test
./gradlew testDebugUnitTest

# Build di release
./gradlew assembleRelease
```

Su Windows (PowerShell / cmd):
```powershell
.\gradlew.bat assembleDebug
.\gradlew.bat testDebugUnitTest
.\gradlew.bat assembleRelease
```

Gli APK generati si trovano in `app/build/outputs/apk/debug/app-debug.apk` e `app/build/outputs/apk/release/app-release.apk`. Nota: finché non verrà configurato un keystore dedicato, la build di release usa la firma locale di debug per mantenere compatibilità di aggiornamento con gli APK precedenti.

## Privacy

- Nessun server esterno, nessuna telemetria, nessun account richiesto.
- `android:allowBackup="false"`: i dati non vengono caricati automaticamente su Google Drive; i backup sono gestiti solo manualmente in locale in formato JSON.

## Sviluppatore e licenza

Sviluppata da [Brombolo](https://github.com/Brombolo) — repository ufficiale: [github.com/Brombolo/Budgie](https://github.com/Brombolo/Budgie).

Distribuito sotto licenza **GNU General Public License v3.0 (GPL-3.0)** — vedi [LICENSE](./LICENSE).
