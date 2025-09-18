# 英语单词卡片小程序设计方案

## A. 信息架构图

```mermaid
graph TD
    A[启动页] --> B[词库选择]
    B --> C[学习模式]
    C --> D[卡片详情页]
    D --> E[手写输入]
    E --> F[结果反馈]
    F -->|下一词| D
    F -->|完成| G[统计报告]
    C --> H[收藏夹]
    C --> I[设置]
```

## B. 核心页面交互流程（文字版 Storyboard）

1. 启动页 1 s 品牌 Logo 淡入主色背景。
2. 词库选择页：年级标签横向滑动，选中后高亮放大 1.1。
3. 学习模式：
   3.1 卡片由底部 300 ms 弹性滑入（ease-out back）。
   3.2 单词字母从中心向两侧依次淡入，每个字母延迟 120 ms，透明度 0->1 同时放大 0.8->1。
   3.3 汉语释义在整词出现 400 ms 后，以"心跳"放大 1->1.05->1 提示出现（颜色 #FF4D4F）。
   3.4 手写区：Canvas 占屏宽 90%，默认显示灰色虚线四线三格；手写完成后按钮由灰->主色可点击。
   3.5 提交：
        - 正确：绿色涟漪扩散 + 正确音效 + 星星粒子（Lottie）。
        - 错误：红色抖动 100 ms + 震动 50 ms + 展示正确拼写 1.5 s 后自动下一词。
4. 统计报告：雷达图展示"熟练度 / 速度 / 拼写正确率 / 收藏数"。

## C. 视觉与动效规范

- 主色：#6366F1（Indigo 500）
- 辅色：#22C55E（正确）、#EF4444（错误）、#FBBF24（收藏）
- 字体：
  - 英文：Nunito Bold 32-48 px（随字数自动缩放）
  - 中文：思源黑体 Regular 24 px
- 图标：Heroicons outline 24 px
- 缓动库：
  - 弹性：cubic-bezier(0.68,-0.55,0.265,1.55)
  - 标准：ease-out cubic-bezier(0,0,0.58,1)
- 动效时长：
  - 卡片滑入 300 ms
  - 字母淡入每字母 120 ms
  - 心跳放大 200 ms
  - 粒子 800 ms

## D. 文案示例

| 英文 | 汉语"深入人心"文案 | 场景音效 |
| ---- | ------------------ | -------- |
| umbrella | "下雨啦！umbrella 撑起小伞，雨点噼啪全挡外！" | 雨声+撑伞 |
| volcano | "轰隆隆！volcano 火山喷发，岩浆像橙汁咕嘟咕嘟！" | 火山爆发 |
| whisper | "嘘——whisper 悄悄话，小风在耳边说秘密。" | 风声 |

## E. 数据结构（单卡）

```json
{
  "id": "umbrella_1",
  "word": "umbrella",
  "phonetic": "/ʌmˈbrɛlə/",
  "chinese": "雨伞",
  "copy": "下雨啦！umbrella 撑起小伞，雨点噼啪全挡外！",
  "audio": "umbrella.mp3",
  "difficulty": 2,
  "tags": ["weather", "noun"]
}
```

## F. 技术实现要点

- 字母淡入：使用 React keyframes 或 CSS custom properties，每个字母 `<span>` 设置 `--delay` 变量。
- 手写 Canvas：
  - 使用 `@tarojs/taro-canvas` 或微信小程序原生 Canvas 2d。
  - 点阵优化：move 事件节流 16 ms，贝塞尔曲线平滑。
  - 提交后调用 `canvasToTempFilePath` 生成 128*64 缩略图，与正确模板进行像素级匹配（汉明距离 < 8% 算正确）。
- 离线缓存：
  - 词库 JSON + 音频 mp3 存入 IndexedDB；首次进入后台静默下载 zip 并解压。
- 组件拆分：
  - `<WordCard>` 负责动效 & 状态机。
  - `<HandwritingPad>` 暴露 `onSubmit(path)` 事件。
  - `<Confetti>` 通用粒子组件，支持颜色、数量参数。

## G. 无障碍 & 国际化 checklist

- 语义化：每个卡片 `role="article"`，字母 `<span aria-label="letter U">U</span>`。
- 朗读顺序：英文 -> 拼写字母 -> 汉语 -> 手写提示。
- 色彩：对比度 > 4.5:1。
- 国际化：文案 key 化，支持后续拓展 Spanish、French。

## H. 可交付物清单

- 1 Figma 源文件：iPhone 14 + 微信小程序 750 rpx 画板
- 3 Lottie JSON（正确/错误/收藏）
- 12 PNG 图标（@2, @3）
- 1 字体子集（Nunito Bold + 思源黑体，含 A-Z a-z 及常用中文，woff2 < 200 KB）
- 音频包：每个单词 mp3 + 音效 ogg，共 < 800 KB
- README.md：组件接口、离线缓存脚本、构建命令