# WeaKnow | 知风雨

<div align="center">

![Version](https://img.shields.io/badge/Version-0.9.5-blue.svg)
![Platform](https://img.shields.io/badge/Platform-Android-green.svg)
![MinSDK](https://img.shields.io/badge/minSDK-26-orange.svg)
![License](https://img.shields.io/badge/License-GPL%20v3.0-red.svg)

**A Clean and Elegant Android Weather Application**

[Features](#-features) • [Tech Stack](#-tech-stack) • [Quick Start](#-quick-start) • [Architecture](#-architecture) • [Contributing](#-contributing)

</div>

---

## 📖 Introduction

WeaKnow is an Android application focused on providing accurate and timely weather information services. Through the combination of "localized data + multi-source API + intelligent background synchronization", it provides users with a one-stop weather experience including real-time weather, hourly/daily forecasts, air quality, and life indices.

### Design Philosophy

- **Accuracy & Timeliness**: Based on Amap (Gaode Maps) positioning and QWeather API, combined with local database caching and periodic background synchronization to ensure data freshness and stability
- **Multi-location Management**: Supports adding, switching, and deleting multiple cities or locations to meet diverse needs such as cross-city travel and hometown monitoring
- **Visual & Interaction**: Adopts Material Design 3 theme and Lottie dynamic backgrounds, automatically switching background animations based on weather types to enhance user experience

---

## ✨ Features

### Core Features

- 🌡️ **Real-time Weather Information** - Current temperature, feels-like temperature, weather phenomena, wind direction and speed, and other real-time data
- ⏰ **Hourly Weather Forecast** - 6-24 hour weather trends with temperature curve visualization
- 📅 **Future Weather Forecast** - 7-15 day weather predictions including high/low temperatures, precipitation probability, humidity, and other detailed metrics
- 🌬️ **Air Quality Monitoring** - AQI index, major pollutant concentrations, and air quality level visualization
- 📊 **Life Index Reminders** - Multi-dimensional life advice including clothing, car washing, UV index, and sports
- 📍 **Multi-location Management** - Supports adding, switching, and deleting multiple cities for quick weather checks in different regions
- ⚠️ **Weather Warning Notifications** - Real-time push notifications for meteorological disaster warnings
- 🎨 **Smart Background Animation** - Automatically switches Lottie dynamic backgrounds based on weather types

### Technical Highlights

- 🔄 **Intelligent Background Synchronization** - Four-level synchronization strategy (real-time/short-term/mid-term/long-term) balancing data freshness and battery consumption
- 💾 **Offline Availability** - Room local cache allows viewing historical data in weak or no network environments
- 🎯 **Material Design 3** - Follows the latest design specifications, supports dynamic colors and dark mode
- ⚡ **Coroutine Concurrency** - Multi-interface concurrent requests improve data synchronization efficiency
- 🏗️ **MVVM Architecture** - Clear layered design, easy to maintain and extend

---

## 🛠️ Tech Stack

### Core Technologies

| Technology | Description |
|------------|-------------|
| **Kotlin** | Primary development language |
| **Jetpack Compose** | Modern UI toolkit |
| **Material Design 3** | UI design specification |
| **MVVM** | Architecture pattern |
| **Room** | Local database |
| **Retrofit + OkHttp** | Network requests |
| **WorkManager** | Background task scheduling |
| **Koin** | Dependency injection |
| **Coroutines + Flow** | Asynchronous programming |
| **Lottie** | Animation rendering |

### Third-party Services

- **QWeather API** - Weather data source
- **Amap (Gaode Maps) API** - Positioning and geocoding services

---

## 🚀 Quick Start

### Requirements

- Android Studio Arctic Fox or higher
- JDK 17+
- Android SDK 35
- Gradle 8.10.2

### Clone the Project

```bash
git clone https://github.com/LvJujin/WeaKnow.git
cd WeaKnow
```

### Configure API Keys

1. Create a `local.properties` file in the project root directory
2. Add the following configurations:

```properties
# QWeather API Key
QWEATHER_WEB_API_KEY=your_qweather_api_key

# Amap API Keys
AMAP_WEB_API_KEY=your_amap_api_key
AMAP_ANDROID_API_KEY=your_amap_android_key

# Application Signature SHA1
CERT_SHA1=your_cert_sha1
```

### Build and Run

1. Open the project with Android Studio
2. Wait for Gradle synchronization to complete
3. Connect an Android device or start an emulator
4. Click the run button

---

## 🏗️ Architecture

### Layered Architecture

```
┌─────────────────────────────────────┐
│            UI Layer                 │
│  (Compose UI, Activity, Screen)     │
└─────────────────┬───────────────────┘
                  │
┌─────────────────▼───────────────────┐
│         ViewModel Layer             │
│    (State Management, Logic)        │
└─────────────────┬───────────────────┘
                  │
┌─────────────────▼───────────────────┐
│        Repository Layer             │
│   (Data Coordination, Cache)        │
└─────┬───────────────────────┬───────┘
      │                       │
┌─────▼────────┐      ┌──────▼───────┐
│  Remote API  │      │ Local Database│
│  (Retrofit)  │      │    (Room)     │
└──────────────┘      └──────────────┘
```

### Core Modules

#### Data Layer
- **Repository**: Encapsulates data access logic, coordinates remote API and local database
- **DAO**: Room data access objects, defines database operations
- **Entity**: Database entity models
- **API Client**: Retrofit service interfaces, encapsulates network requests

#### Business Layer
- **ViewModel**: Manages UI state, handles business logic
- **Worker**: Background synchronization tasks, ensures data freshness
- **UseCase**: Business use case encapsulation (if applicable)

#### Presentation Layer
- **Activity**: Application entry point, permission management, navigation control
- **Screen**: Compose page components
- **Component**: Reusable UI components
- **Theme**: Theme and style definitions

### Background Synchronization Strategy

| Sync Type | Frequency | Data Content |
|-----------|-----------|--------------|
| Real-time Sync | 15 minutes | Real-time weather, warning information |
| Short-term Sync | 30 minutes | Hourly forecast, air quality |
| Mid-term Sync | 1 hour | Multi-day forecast |
| Long-term Sync | 6 hours | Weather indices |

---

## 📱 Screenshots

> Note: Please add actual screenshots based on the application interface

---

## 📂 Project Structure

```
app/src/main/
├── kotlin/me/ljj/weaknow/
│   ├── application/          # Application class
│   ├── ui/                   # UI Layer
│   │   ├── activity/         # Activities
│   │   ├── screen/           # Screen components
│   │   ├── component/        # Reusable components
│   │   ├── layout/           # Layout components
│   │   ├── dialog/           # Dialogs
│   │   └── theme/            # Theme styles
│   ├── viewmodel/            # ViewModels
│   ├── data/                 # Data Layer
│   │   ├── remote/           # Remote data
│   │   │   ├── api/          # API interfaces
│   │   │   └── client/       # API clients
│   │   ├── local/            # Local data
│   │   │   ├── database/     # Database
│   │   │   ├── dao/          # DAOs
│   │   │   └── entity/       # Entities
│   │   └── repository/       # Repositories
│   ├── domain/               # Domain Layer
│   │   ├── model/            # Business models
│   │   └── response/         # API response models
│   └── core/                 # Core utilities
│       ├── constant/         # Constants
│       ├── util/             # Utilities
│       ├── extension/        # Extension functions
│       ├── config/           # Configuration
│       └── interfaze/        # Interface definitions
├── res/                      # Resource files
└── assets/                   # Static assets
    └── ic_qweather/          # Weather icons
```

---

## 🔧 Development Guide

### Code Standards

- Follow Kotlin official coding conventions
- Use KDoc for documentation comments
- Follow MVVM architecture layering principles
- Compose UI components use functional programming style

### Commit Convention

```
feat: New feature
fix: Bug fix
docs: Documentation update
style: Code formatting
refactor: Code refactoring
test: Testing
chore: Build/tooling
```

---

## 🧪 Testing

### Run Unit Tests

```bash
./gradlew test
```

### Run UI Tests

```bash
./gradlew connectedAndroidTest
```

---

## 📄 License

This project is licensed under the [GNU General Public License v3.0](LICENSE).

```
Copyright (C) 2024 吕钜进 (Lv Jujin)

This program is free software: you can redistribute it and/or modify
it under the terms of the GNU General Public License as published by
the Free Software Foundation, either version 3 of the License, or
(at your option) any later version.

This program is distributed in the hope that it will be useful,
but WITHOUT ANY WARRANTY; without even the implied warranty of
MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
GNU General Public License for more details.
```

---

## 👨‍💻 Author

**Lv Jujin (吕钜进)**

- GitHub: [@LvJujin](https://github.com/LvJujin)
- Gitee: [@ljj2987145363](https://gitee.com/ljj2987145363)

---

## 🤝 Contributing

Issues and Pull Requests are welcome!

1. Fork this repository
2. Create a feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'feat: Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

---

## 📮 Contact

If you have any questions or suggestions, feel free to contact us through:

- Submit an Issue: [GitHub Issues](https://github.com/LvJujin/WeaKnow/issues)
- Project Homepage: [https://github.com/LvJujin/WeaKnow](https://github.com/LvJujin/WeaKnow)

---

## 🙏 Acknowledgments

- [QWeather](https://www.qweather.com/) - Weather data API provider
- [Amap](https://lbs.amap.com/) - Positioning and geocoding services
- [Material Design](https://m3.material.io/) - UI design specification
- [Jetpack Compose](https://developer.android.com/jetpack/compose) - Modern UI toolkit

---

<div align="center">

**⭐ If this project helps you, please give it a star! ⭐**

Made with ❤️ by Lv Jujin

</div>
