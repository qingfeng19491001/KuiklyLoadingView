# KuiklyLoadingView

基于 KuiklyUI 的跨端加载框组件。支持全屏遮罩 / 局部区域加载、show/hide + 超时关闭、声明式 DSL，以及自定义样式、局部触摸拦截与显隐动画。

<img width="352" height="764" alt="loadingView" src="https://github.com/user-attachments/assets/ae7bfdf8-f11d-440c-bff7-2b759fba25ab" />

## 接入指南

### 源码接入

当前 Maven 产物尚未发布。将 `KuiklyLoadingView` 模块加入工程后，在使用方的
`commonMain` 中添加项目依赖：

```kotlin
kotlin {
    sourceSets {
        val commonMain by getting {
            dependencies {
                implementation(project(":KuiklyLoadingView"))
            }
        }
    }
}
```

### Maven 接入（发布后）

发布完成后，在 `settings.gradle.kts` 中添加与 KuiklyChatUI 一致的仓库：

```kotlin
dependencyResolutionManagement {
    repositories {
        maven {
            url = uri("https://mirrors.tencent.com/nexus/repository/maven-tencent/")
        }
    }
}
```

然后在 `commonMain` 中添加依赖：

```kotlin
kotlin {
    sourceSets {
        val commonMain by getting {
            dependencies {
                implementation("com.tencent.kuiklybase:KuiklyLoadingView:1.0.0-2.0.21")
            }
        }
    }
}
```

鸿蒙构建使用：

```kotlin
implementation("com.tencent.kuiklybase:KuiklyLoadingView:1.0.0-2.0.21-KBA-010")
```

## 核心 API

### LoadingController（全屏便捷调用）

在 `Pager` 内创建并传入页面作用域；外观默认值来自 Overlay 的 Config（单一真相源），`show` 可选参数仅覆盖当前会话。

```kotlin
val loading = LoadingController(this)

// 页面根部挂载
LoadingOverlay(loading) {
    text = "加载中..."
    size = LoadingSize.LARGE
    indicatorTheme = LoadingIndicatorTheme.DOTS
    timeoutMs = 8000          // show() 未传 timeout 时的默认自动关闭
    theme { animationDuration = 0.2f }
}

loading.show(text = "请稍候")  // 使用 Config 默认
loading.show(text = "上传中", size = LoadingSize.SMALL, timeoutMs = 3000)
loading.updateMessage("还剩 2 秒…")
loading.hide()
```

全屏基于 Kuikly `Modal`，**始终拦截**背景交互（无法点穿）；关闭依赖 `timeoutMs` / `hide()` / `dispose()`。

### Loading（局部声明式）

局部加载专用；全屏请用 `LoadingOverlay`。

```kotlin
var isLoading by observable(false)

Loading(
    loading = { isLoading },
    blockTouch = { true },
) {
    text = "加载中..."
    size = LoadingSize.MEDIUM
    indicatorTheme = LoadingIndicatorTheme.CIRCULAR // CIRCULAR | SPINNER | DOTS
    layout = LoadingLayout.VERTICAL                 // VERTICAL | HORIZONTAL
    animated = true
    theme {
        brandColor = 0xFF0052D9
        animationDuration = 0.2f
    }
} {
    // 被覆盖的内容
    YourContent()
}
```

| 字段 | 说明 |
|------|------|
| `text` | 提示文案 |
| `size` | `SMALL` / `MEDIUM` / `LARGE` |
| `layout` | `VERTICAL` / `HORIZONTAL` |
| `indicatorTheme` | `CIRCULAR`（默认 ActivityIndicator）/ `SPINNER` / `DOTS` |
| `animated` | 显隐 opacity 动画；退场结束后 `vif` 卸载（全屏 Modal / 局部遮罩一致） |
| `timeoutMs` | Controller `show` 默认自动关闭（毫秒）；`<=0` 不自动关 |

局部 `Loading` 的触摸拦截通过参数 `blockTouch: () -> Boolean` 传入（在 attr 中响应式读取）。

页面销毁时调用 `loading.dispose()`（Demo 在 `pageWillDestroy` 中清理）。

## 扩展面

### Theme

```kotlin
theme {
    brandColor = 0xFF0052D9
    maskColor = 0x99000000
    panelColor = 0xE6000000
    textColor = 0xFFFFFFFF
    showPanel = true
    animationDuration = 0.2f
}
```

`theme.resolved()` 生成不可变快照供渲染使用。

### Slot

```kotlin
slots {
    indicator = { /* 自定义指示器 */ }
    tip = { cfg ->
        Text { attr { text(cfg.text) } }
    }
}
```

优先级：Slot > 默认渲染。

### 内置指示器

库提供以下独立可用的子组件（`ViewContainer` 扩展函数），也是 `indicatorTheme` 的默认渲染实现：

| 组件 | 对应 `indicatorTheme` | 说明 |
|------|----------------------|------|
| Kuikly `ActivityIndicator` | `CIRCULAR`（默认） | 系统圆形指示器 |
| `LoadingSpinnerIndicator` | `SPINNER` | 旋转辐条 |
| `LoadingDotsIndicator` | `DOTS` | 三点脉冲 |

可单独使用，或放进 `slots { indicator = { … } }`：

```kotlin
LoadingSpinnerIndicator {
    attr {
        pixelSize = 28f
        color = 0xFF0052D9
    }
}

LoadingDotsIndicator {
    attr {
        dotSize = 8f
        color = 0xFF0052D9
    }
}
```

## 使用示例

全屏超时：

```kotlin
loading.show(text = "正在加载", timeoutMs = 3000)
```

局部卡片加载：

```kotlin
Loading(loading = { refreshing }) {
    text = "刷新中"
    size = LoadingSize.SMALL
} {
    ListContent()
}
```

自定义 Spinner：

```kotlin
loading.show(
    text = "同步中",
    indicatorTheme = LoadingIndicatorTheme.SPINNER,
    size = LoadingSize.LARGE,
)
```

## License

MIT
