# Arquitectura de la Aplicación - Diagrama

## 📐 Estructura del Proyecto

```
app/src/main/java/com/example/nativecomposescanner/
│
├── 📱 MainActivity.kt
│
├── 🎨 presentation/
│   └── scanner/
│       ├── ScannerScreen.kt          # UI Principal (Compose)
│       ├── ScannerViewModel.kt       # Estado y Lógica (MVI)
│       ├── ScannerContract.kt        # Contrato MVI (State/Intent/Effect)
│       └── components/
│           └── CameraPreview.kt      # Componente de Preview de Cámara
│
├── 💼 domain/
│   ├── model/
│   │   └── BarcodeResult.kt         # Modelo de Dominio
│   └── repository/
│       └── BarcodeScannerRepository.kt  # Interfaz del Repositorio
│
└── 💾 data/
    ├── scanner/
    │   └── CameraXBarcodeScanner.kt  # Implementación CameraX
    └── mapper/
        └── BarcodeMapper.kt          # Mapper MLKit → Domain
```

## 🔄 Flujo de Datos MVI

```
┌─────────────────────────────────────────────────────────────┐
│                         USER                                 │
│                    (Acciones del Usuario)                    │
└────────────────────────┬────────────────────────────────────┘
                         │
                         ▼
┌─────────────────────────────────────────────────────────────┐
│                     SCANNER SCREEN                           │
│                   (Jetpack Compose UI)                       │
│  • CameraPreview                                             │
│  • Flash Button                                              │
│  • Auto Focus Button                                         │
│  • Result Display Card                                       │
└────────────────────────┬────────────────────────────────────┘
                         │
                         │ handleIntent()
                         ▼
┌─────────────────────────────────────────────────────────────┐
│                   SCANNER VIEWMODEL                          │
│                     (MVI Pattern)                            │
│                                                              │
│  State:                                                      │
│    • scannedResult                                           │
│    • isFlashEnabled                                          │
│    • isAutoFocusEnabled                                      │
│    • isCameraPermissionGranted                               │
│                                                              │
│  Intents:                                                    │
│    • OnBarcodeScanned                                        │
│    • ToggleFlash                                             │
│    • ToggleAutoFocus                                         │
│    • ClearResult                                             │
│    • OnPermissionResult                                      │
│                                                              │
│  Effects:                                                    │
│    • VibrateOnScan                                           │
│    • ShowError                                               │
└────────────────────────┬────────────────────────────────────┘
                         │
                         │ getCameraScanner()
                         ▼
┌─────────────────────────────────────────────────────────────┐
│               CAMERAX BARCODE SCANNER                        │
│                    (Data Layer)                              │
│  • startScanning()                                           │
│  • processImageProxy()                                       │
│  • enableFlash()                                             │
│  • getCamera()                                               │
└────────────────────────┬────────────────────────────────────┘
                         │
         ┌───────────────┴───────────────┐
         │                               │
         ▼                               ▼
┌──────────────────┐          ┌──────────────────────┐
│   CAMERAX API    │          │    MLKIT BARCODE     │
│  (Jetpack)       │          │     SCANNING         │
│  • Camera2       │          │  • QR Code           │
│  • Lifecycle     │          │  • Code 128          │
│  • Preview       │          │  • EAN-13            │
│  • ImageAnalysis │          │  • UPC-A             │
└──────────────────┘          │  • etc.              │
                              └──────────────────────┘
                                       │
                                       │ Barcode → BarcodeMapper
                                       ▼
                              ┌──────────────────────┐
                              │   BARCODE MAPPER     │
                              │   (Data → Domain)    │
                              └──────────────────────┘
                                       │
                                       ▼
                              ┌──────────────────────┐
                              │   BARCODE RESULT     │
                              │  (Domain Model)      │
                              │  • rawValue          │
                              │  • format            │
                              │  • displayValue      │
                              └──────────────────────┘
```

## 🎯 Patrón MVI en Detalle

```
┌───────────────────────────────────────────────────────────────┐
│                         MVI CYCLE                              │
└───────────────────────────────────────────────────────────────┘

    Intent (User Action)
           │
           ▼
    ┌─────────────┐
    │  ViewModel  │
    │   Process   │
    │   Intent    │
    └──────┬──────┘
           │
           ▼
    ┌─────────────┐
    │   Update    │
    │    State    │
    └──────┬──────┘
           │
           ▼
    ┌─────────────┐
    │ UI Observes │
    │    State    │
    │ & Recomposes│
    └──────┬──────┘
           │
           ▼
    ┌─────────────┐
    │  Side       │
    │  Effects    │
    │ (Optional)  │
    └─────────────┘
```

## 🏛️ Clean Architecture Layers

```
┌─────────────────────────────────────────────────────────────┐
│                    PRESENTATION LAYER                        │
│  • UI (Composables)                                          │
│  • ViewModel (State Management)                              │
│  • Contract (MVI Definitions)                                │
│                                                              │
│  Dependencies: ↓ Domain Layer                                │
└─────────────────────────────────────────────────────────────┘
                         │
                         ▼
┌─────────────────────────────────────────────────────────────┐
│                     DOMAIN LAYER                             │
│  • Business Models (BarcodeResult)                           │
│  • Repository Interfaces                                     │
│  • Business Logic                                            │
│                                                              │
│  Dependencies: None (Pure Kotlin)                            │
└─────────────────────────────────────────────────────────────┘
                         │
                         ▼
┌─────────────────────────────────────────────────────────────┐
│                      DATA LAYER                              │
│  • Repository Implementation                                 │
│  • Data Sources (CameraX, MLKit)                             │
│  • Mappers (External → Domain)                               │
│                                                              │
│  Dependencies: ↑ Domain Layer, Android SDK, External Libs    │
└─────────────────────────────────────────────────────────────┘
```

## 📊 Estado de la Aplicación (State Flow)

```
User Opens App
      │
      ▼
┌─────────────────┐
│ Request Camera  │
│   Permission    │
└────────┬────────┘
         │
    ┌────┴────┐
    │         │
Granted    Denied
    │         │
    ▼         ▼
┌────────┐ ┌──────────────┐
│ Start  │ │ Show         │
│ Camera │ │ Permission   │
│        │ │ Denied UI    │
└───┬────┘ └──────────────┘
    │
    ▼
┌─────────────────┐
│ Camera Preview  │
│    Running      │
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│ Scan QR/Barcode │
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│ Display Result  │
│   + Vibrate     │
└────────┬────────┘
         │
    ┌────┴─────┐
    │          │
Clear      Keep
Result    Result
    │          │
    ▼          ▼
┌────────┐ ┌──────────┐
│ Reset  │ │ Result   │
│ State  │ │ Visible  │
└────────┘ └──────────┘
```

## 🎛️ Componentes de la UI

```
┌────────────────────────────────────────────────────────┐
│                    SCANNER SCREEN                       │
├────────────────────────────────────────────────────────┤
│  ┌──────────────────────────────────────────────────┐  │
│  │              TOP APP BAR                         │  │
│  │         "Escáner QR/Código de Barras"           │  │
│  └──────────────────────────────────────────────────┘  │
│                                                        │
│  ┌──────────────────────────────────────────────────┐  │
│  │  ┌────┐                            ┌────┐       │  │
│  │  │ 🎯 │                            │ ⚡ │       │  │
│  │  │Focus                            │Flash       │  │
│  │  └────┘                            └────┘       │  │
│  │                                                  │  │
│  │            CAMERA PREVIEW                        │  │
│  │                                                  │  │
│  │         ┌──────────────────┐                    │  │
│  │         │                  │                    │  │
│  │         │   SCAN AREA     │                    │  │
│  │         │   (Corners)     │                    │  │
│  │         │                  │                    │  │
│  │         └──────────────────┘                    │  │
│  │                                                  │  │
│  └──────────────────────────────────────────────────┘  │
│                                                        │
│  ┌──────────────────────────────────────────────────┐  │
│  │         RESULTADO DEL ESCANEO              [X]  │  │
│  │  ────────────────────────────────────────────   │  │
│  │  Formato: QR_CODE                               │  │
│  │                                                  │  │
│  │  ┌────────────────────────────────────────────┐ │  │
│  │  │ Contenido                                  │ │  │
│  │  │ https://example.com                        │ │  │
│  │  └────────────────────────────────────────────┘ │  │
│  └──────────────────────────────────────────────────┘  │
└────────────────────────────────────────────────────────┘
```

## 🔌 Integración de Librerías

```
┌──────────────────────────────────────────────────┐
│           JETPACK COMPOSE                         │
│  • Declarative UI                                 │
│  • Material 3 Design                              │
│  • Reactive State Management                     │
└────────────────┬─────────────────────────────────┘
                 │
    ┌────────────┼────────────┐
    │            │            │
    ▼            ▼            ▼
┌────────┐  ┌────────┐  ┌──────────────┐
│CAMERAX │  │ MLKIT  │  │ ACCOMPANIST  │
│        │  │BARCODE │  │ PERMISSIONS  │
│• Core  │  │SCANNING│  │              │
│• Camera│  │        │  │• Permission  │
│• Life- │  │• QR    │  │  States      │
│  cycle │  │• Codes │  │• Rationale   │
│• View  │  │        │  │              │
└────────┘  └────────┘  └──────────────┘
```

---

Este diagrama muestra cómo todas las piezas de la arquitectura trabajan juntas para crear una aplicación robusta, mantenible y escalable.

