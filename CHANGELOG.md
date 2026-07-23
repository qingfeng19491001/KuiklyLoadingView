# Changelog

## 1.0.0

- 初版 KuiklyLoadingView：全屏 / 局部加载、LoadingController show/hide、超时自动关闭
- Config 单一真相源：Overlay DSL 默认外观；`show` 可选参数仅覆盖当前会话
- 内置指示器：`CIRCULAR` / `SPINNER` / `DOTS`、尺寸与布局、Theme / Slot
- 全屏 Modal 始终拦截触摸；局部 `blockTouch: () -> Boolean` 响应式拦截
- 显隐 opacity 动画时长跟随 `theme.animationDuration`；Dots 指示器卸载时清理定时器
- Demo：router + loading_basic / local / style / custom / ux
- 全屏 Modal 单内核；Controller 路径用 `contentEpoch` + `vbind` 刷新会话内容
- `LoadingSlotOptions` Slot 扩展面
- 移除半成品 `LoadingOverlay(visible)`；全屏仅保留 Controller 入口
- 局部加载与全屏共用 VisibilityGate：`vif` 卸载遮罩/指示器，避免隐藏后定时器空转
- 全屏 Modal 与局部一致：仅 `animated=true` 时挂 opacity 动画
- `LoadingController.updateMessage` 支持会话内更新提示文案（如倒计时）
- Demo 在 `pageWillDestroy` 调用 `LoadingController.dispose()`
- 精简 Demo 宿主：去掉 Chat 脚手架残留（Bridge/assets/`package.json`）；局部加载用 `gate.syncFrom`；工程 / Maven / 模块名对齐 `KuiklyLoadingView`
