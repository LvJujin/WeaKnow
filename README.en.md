# WeaKnow

A sleek and elegant Android weather app built with Jetpack Compose, featuring multi-city management, hourly forecasts, daily forecasts, air quality, and weather alerts.

## Features

- **Multi-City Management**: Add, delete, and set default cities
- **Real-Time Weather**: Obtain current weather conditions for your location or a specified city
- **Hourly Forecast**: Display weather changes over the next 24/72/168 hours
- **Daily Forecast**: Provide weather forecasts for the next 3/7/10/15/30 days
- **Air Quality**: Show Air Quality Index (AQI) and primary pollutants
- **Weather Alerts**: Receive and display meteorological disaster warnings
- **Lifestyle Indexes**: Offer suggestions for activities such as fishing, clothing, and UV exposure
- **Weather Icons**: Support both filled and line-style weather icon themes
- **Background Sync**: Regularly sync weather data using WorkManager

## Technology Stack

- **Language**: Kotlin
- **UI Framework**: Jetpack Compose
- **Architecture**: MVVM + Clean Architecture
- **Dependency Injection**: Koin
- **Local Storage**: Room
- **Networking**: Retrofit + OkHttp
- **Background Tasks**: WorkManager
- **Location Mapping**: Amap SDK
- **Weather Data**: QWeather API

## Project Structure

```
app/src/main/kotlin/me/ljj/weaknow/
├── application/          # Application class
├── core/
│   ├── config/           # Koin module configurations
│   ├── constant/         # Constant definitions
│   ├── extension/        # Extension functions
│   ├── interfaze/        # Interface definitions
│   └── util/             # Utility classes
├── data/
│   ├── local/            # Local data (Room database)
│   ├── remote/           # Remote APIs (QWeather, Amap)
│   ├── repository/       # Data repositories
│   └── worker/           # Background sync Worker
├── domain/
│   ├── model/            # Domain models
│   └── response/         # API response models
└── ui/
    ├── activity/         # Activities
    ├── component/        # Compose components
    ├── dialog/           # Dialogs
    ├── layout/           # Layout components
    ├── screen/           # Screens
    ├── theme/            # Theme
    └── viewmodel/        # ViewModels
```

## Configuration

To use this project, configure the following API keys:

1. **QWeather Web API Key**: Register and obtain at [QWeather Developer Platform](https://dev.qweather.com/)
2. **Amap Web API Key**: Register and obtain at [Amap Open Platform](https://lbs.amap.com/)

Configure them in `KeyConstants.kt`:

```kotlin
object Key {
    const val QWEATHER_WEB_API_KEY = "YOUR_QWEATHER_KEY"
    const val AMAP_WEB_API_KEY = "YOUR_AMAP_KEY"
}
```

## Build and Run

1. Clone the project
2. Configure the API keys
3. Open and run in Android Studio

```bash
./gradlew assembleDebug
```

## License

This project is intended solely for learning and communication purposes and must not be used for commercial purposes. Weather data is sourced from QWeather; please comply with their terms of service when using this application.