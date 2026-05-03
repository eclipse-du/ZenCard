# ZenCard - Neumorphic Flashcard App

![ZenCard Icon](./app/src/main/res/mipmap-xxxhdpi/ic_launcher.png)

ZenCard is a standalone knowledge management and flashcard Android application built with [Jetpack Compose](https://developer.android.com/jetpack/compose). It features an elegant **Neumorphism** design style combined with an intelligent scheduling algorithm based on the **Ebbinghaus Forgetting Curve**, providing a minimalist and immersive memorization experience.

*[阅读中文版说明 (Read this in Chinese)](./README_zh.md)*

## ✨ Core Features

- **Neumorphic Immersive Design**: Carefully tuned shadows and highlights, combined with a palette of MutedCoral, WarmGold, Sage, and Oatmeal. It provides an eye-friendly, high-quality, full-screen immersive interaction.
- **Intelligent Forgetting Curve Algorithm**: Inspired by the Ebbinghaus forgetting principle, it calculates the review probability of a card using the `P = 1 - e^(-t/τ)` function. The probability of the card appearing again adjusts automatically based on your retention (whether you mark it as "Known" or "Unknown").
- **Advanced Swipe Engine (Swipe UX)**:
  - **👉 Swipe Left (🗑️ Delete)**: Move the current card to the trash.
  - **👈 Swipe Right (💤 Hide for 7 Days)**: Temporarily suspend the appearance of the concept.
  - **👆 Swipe Up (» Skip)**: Skip the card directly without affecting its learning progress.
- **40-Second Auto-Play (Flow State)**:
  - After 10 seconds of no touch input, a MutedCoral progress bar will appear at the bottom.
  - After an additional 30 seconds (40 seconds total of idle time), the current card automatically transitions to the next one with a smooth dissolve animation, helping you maintain a "flow" state.
- **Powerful Library Hub**:
  - One-click import of external vocabulary/knowledge from CSV files (separated by `/`).
  - Dynamic tag search, favorites collection, and a 7-day auto-cleanup trash bin mechanism.
- **Fluid Animations**: True 3D Y/Z-axis card flipping animations.

## 🛠️ Tech Stack & Architecture

This project is built using modern Android development technologies and practices:

- **UI Layer**: Jetpack Compose (Material 3)
- **Architecture**: MVVM (Model-View-ViewModel) + StateFlow (Unidirectional Data Flow)
- **Local Database**: Room Database + KSP
- **Animation**: Compose Animation APIs (`animateFloatAsState`, `tween`, 3D `graphicsLayer`)
- **Dependency Management**: Kotlin DSL (`build.gradle.kts`)
- **Gestures**: `pointerInput` (`detectDragGestures`)

## 📝 Internal Documentation

Check out the `docs/` directory for detailed design and implementation paths (in Chinese):
- [`docs/implementation_plan_zh.md`](./docs/implementation_plan_zh.md): Architecture and implementation plan
- [`docs/task_zh.md`](./docs/task_zh.md): Task list and progress tracking
- [`docs/walkthrough_zh.md`](./docs/walkthrough_zh.md): Code implementation summary and details

---
*Built with ❤️ via AI Pair Programming.*
