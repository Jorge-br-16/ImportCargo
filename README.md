# 📱 A Import Cargo — E & G Express Logistic (`Jorge-br-16/ImportCargo`)

[![Release](https://img.shields.io/badge/Release-v1.0.0-blue.svg)](https://github.com/Jorge-br-16/ImportCargo/releases)
[![Repositorio](https://img.shields.io/badge/GitHub-ImportCargo-181717.svg)](https://github.com/Jorge-br-16/ImportCargo)
[![Android](https://img.shields.io/badge/Android-API%2024%2B-green.svg)](https://developer.android.com)
[![Firebase](https://img.shields.io/badge/Firebase-Firestore-orange.svg)](https://firebase.google.com)

Aplicación Android Oficial de **A Import Cargo (E & G Express Logistic)** para **Repartidores de Zona**, **Gestores de Devolución & Canjes** y **Supervisores**.

---

### 📲 Descarga Directa e Inmediata del APK

* **Enlace de Descarga Directa (`ImportCargo`)**:  
  👉 **[AImportCargoApp_v1.0.0.apk](https://raw.githubusercontent.com/Jorge-br-16/ImportCargo/main/apk/AImportCargoApp_v1.0.0.apk)**
* **Alternativa desde GitHub Releases**:  
  📦 **[Ver última versión en Releases](https://github.com/Jorge-br-16/ImportCargo/releases)**

> **Importante (para evitar error `404: Not Found`):**  
> 1. El repositorio `Jorge-br-16/ImportCargo` debe estar en modo **Public** (si es privado, GitHub bloquea el QR y el enlace directo con error 404).  
> 2. Debes generar el APK y subirlo exactamente en la ruta `apk/AImportCargoApp_v1.0.0.apk` dentro de la rama `main`.

---

### 📱 Código QR Exclusivo para Descargar el APK

Apunta la cámara de cualquier teléfono celular al siguiente código QR para **descargar directamente el instalable `AImportCargoApp_v1.0.0.apk` en tu celular** desde `Jorge-br-16/ImportCargo`:

![Código QR Descarga Directa APK](https://api.qrserver.com/v1/create-qr-code/?size=300x300&data=https%3A%2F%2Fraw.githubusercontent.com%2FJorge-br-16%2FImportCargo%2Fmain%2Fapk%2FAImportCargoApp_v1.0.0.apk)

---

## Características Principales

1. **Gestión de Roles**:
   - 🚚 **REPARTIDOR**: Carga y gestión de entregas (En Ruta, Entregado, Fallida), captura de evidencias con cámara, escáner de código de barras/QR, mapa interactivo por fecha de subida, comprobante PDF físico y tipos de operación (*Canje*, *Cambio*, *Devolución*, *Entrega Estándar*).
   - 📦 **DEVOLUCIÓN**: Control de calidad de prendas en almacén, logística inversa y exportación de pedidos a CSV con **N° de Guía**, **Nombre Completo** y **Número de Teléfono**.
   - 📊 **SUPERVISOR**: Dashboard principal con acceso a **Datas Excel** (subida exclusiva de archivos Excel `.xlsx`/`.csv`, filtros por campaña/proveedor/fechas y gestión en **Ver Pedidos** con fotos, entrega, devolución a reparto y registro de motivos), **Entregas** (gráfico de efectividad por regiones y avance interactivo por bloques), **Repartidores** y **CRM Operativo**.

2. **Carga y Parsing de Manifiestos Excel (.xlsx / .csv)**:
   - Motor OpenXML de descompresión ZIP/XML que lee e importa todos los registros del manifiesto con auto-detección de columnas de guías, destinatarios, DNI, teléfonos y direcciones.

3. **Sincronización Offline y Push Notifications**:
   - Persistencia local Firestore de 100 MiB y alertas en barra de estado Android.

---

## Requisitos locales

- Android Studio compatible con Android Gradle Plugin 8.13.2.
- JDK 17.
- Android SDK Platform 36 y Build Tools 36.x.
- Node.js 22 y npm (para Firebase Functions).
- Firebase CLI reciente (`npm install -g firebase-tools`).
- Conexión a Internet durante la primera descarga de dependencias y emuladores.

## Abrir en Android Studio

1. Descomprime `AImportCargoAndroid.zip`.
2. Abre Android Studio → **Open** → selecciona la carpeta `AImportCargoAndroid` (la que contiene `settings.gradle.kts`).
3. Configura Gradle JDK en **17**: Settings → Build, Execution, Deployment → Build Tools → Gradle → Gradle JDK.
4. En SDK Manager instala **Android 16 / API 36** y Android SDK Build-Tools 36.x.
5. Selecciona **Sync Project with Gradle Files**.
6. Crea un emulador Android con Google APIs/Google Play o conecta un dispositivo con depuración USB.
7. Ejecuta la configuración `app`.

El primer Sync descargará Gradle 8.13 y bibliotecas. `gradlew.bat` y `gradlew` están incluidos como lanzadores de descarga de Gradle para este paquete.

## 1. Crear el proyecto Firebase

1. Entra a https://console.firebase.google.com/ y crea un proyecto nuevo para A Import Cargo. No reutilices ni modifiques el proyecto del tracking web.
2. Agrega una aplicación Android con el identificador exacto: `pe.aimportcargo.app`.
3. Activa Authentication → Sign-in method → **Email/Password**.
4. Crea Cloud Firestore en modo nativo.
5. Inicializa Firebase Storage.
6. En Project settings → Your apps, descarga `google-services.json`.
7. Copia el archivo en `app/google-services.json` (no cambies su nombre).
8. Ejecuta de nuevo **Sync Project with Gradle Files**. Los plugins Google Services y Crashlytics se aplicarán automáticamente al detectar el archivo.

**Región:** al crear Firestore, Storage y Functions selecciona una región cercana a Perú y utiliza la misma región donde sea posible. `southamerica-east1` (São Paulo) es una opción regional a evaluar. La ubicación de Firestore no se puede cambiar después de crear la base.

## 2. Firebase CLI y emuladores

Desde una terminal en la carpeta raíz:

```bash
npm install -g firebase-tools
firebase login
```

Para emuladores locales no hace falta asociar un proyecto de producción. Usa el ID de demostración `demo-aimportcargo`:

```bash
firebase emulators:start --project demo-aimportcargo
```

En la primera ejecución Firebase CLI descargará los emuladores. Las reglas, índices y los cuatro emuladores quedan configurados en `firebase.json`.

| Servicio | Puerto local |
|---|---:|
| Authentication | 9099 |
| Firestore | 8080 |
| Storage | 9199 |
| Functions | 5001 |
| Emulator UI | 4000 |

Abre `http://127.0.0.1:4000` para la interfaz de emuladores.

En Windows, deja esta terminal abierta mientras pruebas la app. En Android Emulator, la app usa `10.0.2.2` para acceder al host del PC. En un teléfono físico reemplaza `FIREBASE_EMULATOR_HOST` en `app/build.gradle.kts` por la IP LAN del PC (por ejemplo `192.168.1.20`), permite esos puertos en el firewall y conecta ambos dispositivos a la misma red.

## 3. Compilar Functions para el emulador

Antes de iniciar los emuladores, instala y compila el código TypeScript:

```bash
cd functions
npm install
npm run build
cd ..
firebase emulators:start --project demo-aimportcargo
```

La callable `comprobarConexion` es solo una prueba de conectividad autenticada. Las funciones de contadores, idempotencia y alta de repartidores se desarrollarán en la Fase 6.

## 4. Reglas e índices

Se incluyen `firestore.rules`, `storage.rules` y `firestore.indexes.json` como base de seguridad. Las reglas usan Custom Claims `rol = SUPERVISOR` y un perfil `usuarios/{uid}` con `activo = true`; las cuentas nuevas no obtienen permisos de supervisor por crear o modificar su perfil.

Para desplegar en un proyecto real, primero configura el alias local:

```bash
cp .firebaserc.example .firebaserc
```

Edita `.firebaserc` y reemplaza `demo-aimportcargo` por el ID real del proyecto Firebase. Después ejecuta:

```bash
firebase use <ID_PROYECTO_REAL>
firebase deploy --only firestore:rules,firestore:indexes,storage
```

**Importante:** verifica en Firebase Console que Firestore y Storage estén inicializados y revisa el contenido de las reglas antes de desplegarlas en producción. En la Fase 6 se cerrarán las reglas definitivas y se probarán con Emulator Suite. Nunca despliegues sobre el proyecto del tracking web.

## 5. App Check

- Build `debug`: usa `DebugAppCheckProviderFactory`. Para servicios reales de Firebase, registra el token de depuración mostrado en Logcat en Firebase Console → App Check → Apps.
- Build `release`: usa `PlayIntegrityAppCheckProviderFactory`.
- No actives enforcement en producción hasta registrar Play Integrity y verificar primero las solicitudes legítimas.
- La integración local con Emulator Suite permanece configurada en la variante debug.

## 6. Configuración técnica inicial

- `applicationId`: `pe.aimportcargo.app`
- `minSdk`: 24
- `compileSdk` / `targetSdk`: 36
- Java / Kotlin JVM target: 17
- Firestore persistencia offline: activada explícitamente, caché de 100 MiB.
- Firebase Emulator Suite: conectada automáticamente en `debug` cuando existe `google-services.json`.

## 7. Solución de problemas frecuentes

- **No encuentra SDK 36:** abre Tools → SDK Manager e instala Android 16 (API 36) y Build Tools 36.x.
- **Gradle no descarga:** comprueba conexión, proxy/firewall y Gradle JDK 17; vuelve a ejecutar Sync.
- **No encuentra `google-services.json`:** coloca el archivo en `app/` y confirma que se llama exactamente `google-services.json`.
- **Emulador Firebase no conecta:** inicia `firebase emulators:start --project demo-aimportcargo`; usa `10.0.2.2` en Android Emulator y no `localhost`.
- **El teléfono físico no conecta:** usa la IP LAN del PC y habilita los puertos 9099, 8080, 9199 y 5001 en el firewall.

## Próximas fases

- Fase 3: autenticación, roles y repositorios.
- Fase 4: pantallas de repartidor, entregas offline, fotos y WorkManager.
- Fase 5: dashboard y administración del supervisor.
- Fase 6: funciones idempotentes y reglas definitivas.
- Fase 7: pruebas end-to-end, modo avión y APK release.
