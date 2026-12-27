# Ondelaga Care

An offline-first Android application for detecting and diagnosing plant leaf diseases using a 3-stage ONNX Runtime pipeline, built with Kotlin, Jetpack Compose, and Room DB.

## Features
- **Offline 3-Stage Inference:** Runs directly on-device using ONNX Runtime—no internet connection required after installation.
- **3-Stage Diagnostic Pipeline:**
  1. **Leaf Detection** (`stage1_leaf_notleaf.onnx`) — Filters out non-leaf images.
  2. **Species Gate** (`stage2_ondelaga_not_ondelaga.onnx`) — Verifies whether the leaf is Ondelaga.
  3. **Condition Diagnosis** (`stage3_diagnosis_8class.onnx`) — Classifies the leaf into 1 of 8 diagnostic classes.
- **8 Diagnostic Classes:** `LI`, `ND`, `NL`, `PHD`, `PD`, `RM`, `WD`, `WCD`.
- **On-Device History:** Stores past scans and results locally using Room Database (`HistoryScreen.kt`).
- **Severity & Recommendations:** Includes offline severity estimation and localized care recommendations (`OfflineSeverityEstimator.kt`, `OfflineRecommendationEngine.kt`).

## Tech Stack
- **Mobile App:** Kotlin, Jetpack Compose, Room DB, ONNX Runtime
- **Backend / Model Pipeline:** Python (`backend/main.py`, `backend/severity.py`, `backend/localization.py`, `convert_models.py`)
- **Model Checkpoints:** PyTorch (`.pth`) exported to ONNX (`.onnx` + `.onnx.data`)

## Repository Structure
- `mobile/` — Android Studio project (Kotlin/Jetpack Compose source, Room DB, ONNX graphs, assets)
- `backend/` — Python backend scripts for severity estimation and localization
- `convert_models.py` — Script to convert PyTorch checkpoints to ONNX format
- `models/` — Placeholder directory for `.pth` model checkpoints (hosted under Releases)

## Downloads (APK & Model Weights)
Large binary files are kept out of Git history and hosted in the [**v1.0.0 GitHub Release**](https://github.com/dhanyashri-kamble/ondelaga-care/releases/tag/v1.0.0):
- **`app-release.apk`** (184 MB) — Install directly on an Android device.
- **PyTorch checkpoints (`.pth`)** — Download and place inside `models/`.
- **ONNX external data (`.onnx.data`)** — Download and place inside `mobile/app/src/main/assets/`.

## Getting Started (For Developers)
1. Clone this repository:
   ```bash
   git clone [https://github.com/dhanyashri-kamble/ondelaga-care.git](https://github.com/dhanyashri-kamble/ondelaga-care.git)
