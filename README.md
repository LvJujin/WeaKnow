

# WeaKnow

一款简洁优雅的 Android 天气应用，基于 Jetpack Compose 开发，支持多城市管理、逐小时预报、逐日预报、空气质量、气象预警等功能。

## 功能特性

- **多城市管理**：支持添加、删除、设置默认城市
- **实时天气**：获取当前位置或城市的实时天气状况
- **逐小时预报**：显示未来24/72/168小时的天气变化
- **逐日预报**：显示未来3/7/10/15/30天的天气预报
- **空气质量**：显示空气质量指数和主要污染物
- **气象预警**：接收并显示气象灾害预警信息
- **生活指数**：提供钓鱼、穿衣、紫外线等生活指数建议
- **天气图标**：支持填充型和线性两种天气图标风格
- **后台同步**：使用 WorkManager 定期同步天气数据

## 技术栈

- **语言**：Kotlin
- **UI框架**：Jetpack Compose
- **架构**：MVVM + Clean Architecture
- **依赖注入**：Koin
- **本地存储**：Room
- **网络**：Retrofit + OkHttp
- **后台任务**：WorkManager
- **地图定位**：高德地图 SDK
- **天气数据**：和风天气 API

## 项目结构

```
app/src/main/kotlin/me/ljj/weaknow/
├── application/          # Application 类
├── core/
│   ├── config/           # Koin 模块配置
│   ├── constant/         # 常量定义
│   ├── extension/        # 扩展函数
│   ├── interfaze/       # 接口定义
│   └── util/             # 工具类
├── data/
│   ├── local/            # 本地数据（Room数据库）
│   ├── remote/          # 远程API（和风天气、高德地图）
│   ├── repository/      # 数据仓库
│   └── worker/          # 后台同步 Worker
├── domain/
│   ├── model/           # 领域模型
│   └── response/        # API 响应模型
└── ui/
    ├── activity/        # Activity
    ├── component/       # Compose 组件
    ├── dialog/          # 对话框
    ├── layout/          # 布局组件
    ├── screen/          # 页面
    ├── theme/           # 主题
    └── viewmodel/       # ViewModel
```

## 配置说明

使用本项目需要配置以下 API Key：

1. **和风天气 Web API Key**：在 [和风天气开发者平台](https://dev.qweather.com/) 注册获取
2. **高德地图 Web API Key**：在 [高德开放平台](https://lbs.amap.com/) 注册获取

在 `KeyConstants.kt` 中配置：

```kotlin
object Key {
    const val QWEATHER_WEB_API_KEY = "YOUR_QWEATHER_KEY"
    const val AMAP_WEB_API_KEY = "YOUR_AMAP_KEY"
}
```

## 构建运行

1. 克隆项目
2. 配置 API Key
3. 使用 Android Studio 打开并运行

```bash
./gradlew assembleDebug
```

## 许可证

本项目仅供学习交流，请勿用于商业用途。天气数据来源于和风天气，使用时请遵守其服务条款。