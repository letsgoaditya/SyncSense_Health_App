
# 🧠 SyncSense – Health Insights Tracking App


SyncSense is a modern Android application designed to provide personalized health insights, tracking, and data-driven visualizations. Built with Jetpack Compose and powered by Firebase, the app delivers real-time analytics through beautifully crafted charts and intuitive UI. And also follows MVVM architecture and hilt dependency injection.

---
## 🚀 Key Features

- 📊 Advanced Health Insights Dashboard
- 🔄 Real-time Data Sync with Firebase Firestore
- 📈 Custom Charts & Visualizations (Line, Area, Segment Bars)
- 🎨 Modern UI with Jetpack Compose
- ⚡ Smooth Animations & Transitions
- 🧠 Data-driven UI Architecture (MVVM)
- 🔄 Seamless Navigation across 3+ screens

---

## 🏗️ Architecture

The app follows MVVM (Model-View-ViewModel) architecture:

- View → Jetpack Compose UI
- ViewModel → State management using StateFlow
- Repository → Handles Firebase data
- Model → Data classes mapped from Firestore

---

## 🛠️ Tech Stack

- Language: Kotlin
- UI: Jetpack Compose
- Architecture: MVVM
- Dependency Injection: Hilt
- Backend: Firebase Firestore
- Async Handling: Kotlin Coroutines + Flow
- State Management: StateFlow
- Charts: Custom Canvas-based visualizations

---

## 📦 Key Implementations

### ☁️ Firebase Integration
- Firestore used for real-time health data
- Structured collections for:
    - Stability Summary
    - Cycle Trends
    - Body Metabolic Metrics
    - Lifestyle Insights
    - Body Signals Metrics

### 📊 Custom Charts Engine
- Canvas-based drawing for:
    - Line charts
    - Area charts
    - Segment-based bar charts

### 🔄 State Management
- StateFlow + ViewModel
- Reactive UI updates
- Single source of truth

### ⚡ Performance Optimization
- Cached calculations using remember
- Minimal recompositions
- Efficient animations using Animatable

---

## 📈 Future Enhancements

- 🔔 Smart Health Notifications
- 📊 AI-based Predictions & Insights
- 🧬 Personalized Recommendations
- ☁️ Multi-device Sync
- 📉 Advanced Analytics Dashboard

---

## Contributing

Contributions are always welcome!

Feel free to fork the project and submit pull requests!

---
## Authors

- [@letsgoaditya](https://github.com/letsgoaditya)

---


## Feedback

If you have any feedback, please reach out to me at adityarana65@gmail.com

<p align="center">
  Made with ❤️ by Aditya Rana
</p>

---

## 📸 Screenshots

### 🏠 Home
<p align="center">
  <img src="photos/homeScreen1.png" width="250"/>
</p>

### 📊 Track
<p align="center">
  <img src="photos/trackScreen2.png" width="250"/>
</p>

### 📊 Insights
<p align="center">
  <img src="photos/insightsScreen3.png" width="250"/>
</p>

### 📊 Fab
<p align="center">
  <img src="photos/addFab4.png" width="250"/>
</p>

### 🧘 Stability
<p align="center">
  <img src="photos/stabilityCard5.png" width="250"/>
</p>

### 🔄 Cycle Trend
<p align="center">
  <img src="photos/cycletrend6.png" width="250"/>
  <img src="photos/cycletrend7.png" width="250"/>
</p>

### 🌿 Lifestyle Impact
<p align="center">
  <img src="photos/lifestyleimpact8.png" width="250"/>
  <img src="photos/lifestyleimpact9.png" width="250"/>
</p>

### 🔥 Body Metabolic Trend
<p align="center">
  <img src="photos/bodymetabolictrend10.png" width="250"/>
  <img src="photos/bodymetabolictrend11.png" width="250"/>
</p>

### 💪 Body Signals
<p align="center">
  <img src="photos/bodysignals12.png" width="250"/>
</p>

### ☁️ Firebase / Backend
<p align="center">
  <img src="photos/firebase13.png" width="250"/>
  <img src="photos/firebase14.png" width="250"/>
  <img src="photos/firebase15.png" width="250"/>
</p>

---

# ⚠️ Setup Notes

> Please complete the following steps before running the project:

---

### 🔑 Firebase Configuration

- Set up your project in the **Firebase Console**
- Download the `google-services.json` file
- Place it inside the project directory:app/google-services.json


- Ensure the file name is exactly **`google-services.json`** (do not rename)

---

### ☁️ Firestore Database Setup

- Configure **Firebase Firestore** according to the project structure
- Refer to the screenshots provided in this repository for guidance

---

## 💡 Important Note

- The `google-services.json` file is **not included** in this repository for security reasons so it is added to my `.gitignore` file to prevent accidental exposure.

---