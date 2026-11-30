# Pogodynka – projekt finalny z przedmiotu Systemy Mobilne

Aplikacja pogodowa na **iOS (SwiftUI)** i **Androida (Kotlin + Jetpack Compose)** z tymi samymi funkcjami na obu platformach.

## Funkcje

- pobieranie aktualnej pogody i prognozy na 7 dni dla bieżącej lokalizacji (GPS),
- wyszukiwanie dowolnego miasta po nazwie (np. „Białystok”) i wyświetlanie dla niego pogody,
- mapa z pinezką wybranego miejsca,
- **potrząśnięcie telefonem odświeża dane** (akcelerometr),
- przycisk odświeżania i pull-to-refresh (iOS), opisy pogody po polsku.

## Spełnienie wymagań projektu

| Wymaganie | iOS | Android |
|---|---|---|
| **a) Sensor** | GPS – `CoreLocation` (`LocationService.swift`), akcelerometr – `CoreMotion` (`ShakeDetector.swift`) | GPS – `LocationManager` (`LocationProvider.kt`), akcelerometr – `SensorManager` (`ShakeDetector.kt`) |
| **b) Biblioteka zewnętrzna** | **Alamofire** (Swift Package Manager) – komunikacja HTTP | **Retrofit + Gson** – komunikacja HTTP, **osmdroid** – mapa OpenStreetMap |
| **c) Połączenie z API** | REST API Open-Meteo: prognoza + geokodowanie | REST API Open-Meteo: prognoza + geokodowanie |

Użyte API (darmowe, bez klucza):
- prognoza: `https://api.open-meteo.com/v1/forecast`
- wyszukiwanie miast: `https://geocoding-api.open-meteo.com/v1/search`

## Podział pracy

- **Osoba A** – wersja iOS (`ios/`)
- **Osoba B** – wersja Android (`android/`)

## Struktura repozytorium

```
ios/
  Pogodynka.xcodeproj
  Pogodynka/
    PogodynkaApp.swift      – punkt wejścia aplikacji
    ContentView.swift       – interfejs (lista, mapa MapKit, prognoza)
    WeatherViewModel.swift  – logika i stan ekranu
    WeatherAPI.swift        – zapytania REST przez Alamofire
    Models.swift            – modele danych (Decodable)
    WeatherCode.swift       – opisy kodów pogody WMO
    LocationService.swift   – sensor GPS
    ShakeDetector.swift     – sensor akcelerometru
android/
  app/src/main/java/pl/pb/pogodynka/
    MainActivity.kt         – punkt wejścia, uprawnienia, cykl życia sensorów
    data/                   – modele, Retrofit, opisy kodów pogody
    sensors/                – GPS (LocationProvider) i akcelerometr (ShakeDetector)
    ui/                     – ViewModel, ekran Compose, mapa osmdroid
```

## Uruchomienie – iOS

1. Otwórz `ios/Pogodynka.xcodeproj` w Xcode 16 lub nowszym.
2. Xcode sam pobierze pakiet Alamofire (File → Packages → Resolve Package Versions, jeśli nie zrobi tego automatycznie).
3. W ustawieniach targetu *Signing & Capabilities* wybierz swój zespół (Personal Team), jeśli uruchamiasz na telefonie.
4. Uruchom na symulatorze lub iPhonie (iOS 17+).

Testowanie w symulatorze:
- lokalizacja: menu symulatora **Features → Location → Custom Location…**,
- potrząśnięcie: menu **Device → Shake** (symulator nie ma akcelerometru, więc aplikacja obsługuje też systemowe zdarzenie „shake”).

## Uruchomienie – Android

1. Otwórz folder `android/` w Android Studio.
2. Poczekaj na synchronizację Gradle (pobierze Retrofit i osmdroid).
3. Uruchom na emulatorze lub telefonie (Android 8.0+).

Testowanie w emulatorze:
- lokalizacja: **Extended Controls (⋯) → Location** → ustaw punkt i kliknij *Set location*,
- potrząśnięcie: **Extended Controls → Virtual sensors → Move/Shake** albo telefon fizyczny.

## Wysłanie repozytorium na GitHub

```bash
git remote add origin https://github.com/<login>/pogodynka.git
git branch -M main
git push -u origin main
```
