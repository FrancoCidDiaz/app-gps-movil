# 📱 App GPS Móvil - Sistema de Gestión Logística

Una aplicación Android desarrollada en **Kotlin** con **Jetpack Compose** que integra autenticación Firebase, geolocalización GPS y control de temperatura para operaciones logísticas.

## 🎯 Descripción General

Esta aplicación móvil está diseñada para empresas de logística y distribución que necesitan:
- Control de acceso de usuarios
- Seguimiento de ubicación en tiempo real
- Cálculo de distancias entre puntos
- Monitoreo de cadena de frío para productos perecederos

## 👥 Historias de Usuario

### 🔐 **Módulo de Autenticación**

#### **HU-001: Inicio de Sesión**
**Como** usuario registrado  
**Quiero** iniciar sesión con mi email y contraseña  
**Para** acceder a las funcionalidades de la aplicación

**Criterios de Aceptación:**
- ✅ El usuario puede introducir email y contraseña
- ✅ El sistema valida que el email tenga formato correcto
- ✅ La contraseña debe tener mínimo 6 caracteres
- ✅ Se muestra mensaje de error si las credenciales son incorrectas
- ✅ Tras login exitoso, se redirige a la pantalla principal
- ✅ El estado de sesión se mantiene entre reinicios de la app

#### **HU-002: Registro de Usuario**
**Como** nuevo usuario  
**Quiero** registrarme con mi cuenta de Google  
**Para** obtener acceso a la aplicación

**Criterios de Aceptación:**
- ✅ El usuario puede registrarse usando Google Sign-In
- ✅ Se obtiene automáticamente el nombre y email del usuario
- ✅ Tras registro exitoso, se redirige al menú principal
- ✅ Los datos del usuario se almacenan en Firebase Authentication

### 📍 **Módulo de Geolocalización**

#### **HU-003: Captura de Ubicación Automática**
**Como** usuario autenticado  
**Quiero** que la app capture mi ubicación automáticamente al iniciar  
**Para** tener registro de mi posición actual

**Criterios de Aceptación:**
- ✅ La app solicita permisos de ubicación al usuario
- ✅ Se obtiene la ubicación GPS actual (latitud y longitud)
- ✅ La ubicación se guarda automáticamente en Firebase Database
- ✅ Se muestra la ubicación actual en pantalla
- ✅ Incluye precisión y timestamp de la ubicación

#### **HU-004: Actualización Manual de Ubicación**
**Como** usuario  
**Quiero** actualizar manualmente mi ubicación  
**Para** registrar cambios de posición cuando sea necesario

**Criterios de Aceptación:**
- ✅ Existe un botón "Actualizar ubicación"
- ✅ Se solicita nueva ubicación GPS al presionar el botón
- ✅ Se muestra indicador de "Guardando..." durante el proceso
- ✅ Se actualiza la información en pantalla y en Firebase
- ✅ Se muestra mensaje de confirmación o error

#### **HU-005: Persistencia de Ubicación**
**Como** administrador del sistema  
**Quiero** que las ubicaciones se almacenen en la base de datos  
**Para** tener histórico de movimientos de los usuarios

**Criterios de Aceptación:**
- ✅ Cada ubicación se guarda en `/users/{uid}/lastLocation`
- ✅ Incluye: latitud, longitud, precisión y timestamp
- ✅ Solo el usuario propietario puede leer/escribir sus datos
- ✅ La información persiste entre sesiones

### 📏 **Módulo de Cálculo de Distancias**

#### **HU-006: Cálculo de Distancia Haversine**
**Como** usuario operativo  
**Quiero** calcular la distancia entre mi ubicación y una bodega  
**Para** planificar rutas y tiempos de entrega

**Criterios de Aceptación:**
- ✅ Se puede ingresar coordenadas de destino (latitud/longitud)
- ✅ Coordenadas por defecto: Plaza de Armas (-33.4372, -70.6506)
- ✅ Utiliza algoritmo Haversine para cálculo preciso
- ✅ Muestra resultado en kilómetros con 2 decimales
- ✅ Requiere permisos de ubicación para funcionar
- ✅ Maneja errores si no hay GPS disponible

#### **HU-007: Configuración de Punto de Referencia**
**Como** supervisor  
**Quiero** modificar las coordenadas del punto de referencia  
**Para** adaptarme a diferentes bodegas o centros de distribución

**Criterios de Aceptación:**
- ✅ Se pueden editar las coordenadas de destino
- ✅ Los campos aceptan valores decimales
- ✅ Se valida formato numérico de las coordenadas
- ✅ Los cambios se aplican inmediatamente al cálculo

### 🌡️ **Módulo de Control de Temperatura**

#### **HU-008: Monitoreo de Cadena de Frío**
**Como** operador de logística  
**Quiero** monitorear la temperatura de productos congelados  
**Para** garantizar la calidad de la cadena de frío

**Criterios de Aceptación:**
- ✅ Se puede ingresar valor de temperatura en °C
- ✅ Umbral configurado: -18°C para productos congelados
- ✅ Muestra estado "OK" si temperatura ≤ umbral
- ✅ Muestra "ALERTA" si temperatura > umbral
- ✅ Valida que el input sea un número válido

#### **HU-009: Sistema de Alertas por Temperatura**
**Como** supervisor de calidad  
**Quiero** recibir notificaciones cuando la temperatura exceda el umbral  
**Para** tomar acciones correctivas inmediatas

**Criterios de Aceptación:**
- ✅ Se envía notificación push cuando temperatura > -18°C
- ✅ La notificación incluye valor actual y umbral excedido
- ✅ Notificación tiene prioridad alta para llamar la atención
- ✅ Se crea canal de notificación "Cadena de frío"

### 🧭 **Módulo de Navegación**

#### **HU-010: Menú Principal**
**Como** usuario autenticado  
**Quiero** acceder a un menú principal con todas las funcionalidades  
**Para** navegar fácilmente entre las diferentes herramientas

**Criterios de Aceptación:**
- ✅ Muestra saludo personalizado con nombre del usuario
- ✅ Botón "Calcular distancia (Haversine)"
- ✅ Botón "Controlar temperatura"
- ✅ Navegación fluida entre pantallas
- ✅ Tema visual consistente en toda la app

## 🛠️ Tecnologías Utilizadas

### **Frontend**
- **Kotlin** - Lenguaje de programación principal
- **Jetpack Compose** - UI moderna y declarativa
- **Material Design 3** - Componentes de interfaz
- **Navigation Compose** - Navegación entre pantallas

### **Backend & Servicios**
- **Firebase Authentication** - Gestión de usuarios
- **Firebase Realtime Database** - Base de datos en tiempo real
- **Google Sign-In** - Autenticación con Google
- **Fused Location Provider** - Servicios de ubicación GPS

### **Permisos Requeridos**
- `ACCESS_FINE_LOCATION` - Ubicación precisa GPS
- `ACCESS_COARSE_LOCATION` - Ubicación aproximada
- `INTERNET` - Conexión a internet
- `ACCESS_NETWORK_STATE` - Estado de la red
- `POST_NOTIFICATIONS` - Notificaciones push (Android 13+)

## 📦 Estructura del Proyecto

```
app/src/main/java/com/example/myapplication/
├── ui/theme/           # Configuración de tema y colores
│   ├── Color.kt
│   ├── Theme.kt
│   └── Type.kt
├── data/              # Gestión de datos y preferencias
│   └── UserPrefs.kt
├── util/              # Utilidades y funciones auxiliares
│   └── GeoUtils.kt
├── LoginActivity.kt    # Pantalla de inicio de sesión
├── RegisterActivity.kt # Registro con Google
├── MainActivity.kt     # Pantalla principal con GPS
├── MenuActivity.kt     # Menú de navegación
├── DistanceActivity.kt # Cálculo de distancias
└── TemperatureActivity.kt # Control de temperatura
```

## 🚀 Configuración del Proyecto

### **Requisitos Previos**
- Android Studio Arctic Fox o superior
- SDK mínimo: Android 24 (Android 7.0)
- SDK objetivo: Android 36
- Cuenta de Firebase configurada

### **Instalación**
1. Clona el repositorio
2. Abre el proyecto en Android Studio
3. Configura tu archivo `google-services.json` de Firebase
4. Sincroniza las dependencias de Gradle
5. Ejecuta la aplicación en un dispositivo o emulador

### **Configuración de Firebase**
1. Crea un proyecto en [Firebase Console](https://console.firebase.google.com/)
2. Habilita Authentication (Email/Password y Google)
3. Configura Realtime Database
4. Descarga `google-services.json` y colócalo en `/app/`

## 📱 Capturas de Pantalla

| Login | Ubicación GPS | Cálculo Distancia | Control Temperatura |
|-------|---------------|-------------------|-------------------|
| 🔐 Autenticación segura | 📍 GPS en tiempo real | 📏 Algoritmo Haversine | 🌡️ Alertas automáticas |

## 🤝 Contribuciones

Este proyecto fue desarrollado como parte de un sistema de gestión logística. Para contribuir:

1. Fork el proyecto
2. Crea una rama para tu feature (`git checkout -b feature/nueva-funcionalidad`)
3. Commit tus cambios (`git commit -m 'Agregar nueva funcionalidad'`)
4. Push a la rama (`git push origin feature/nueva-funcionalidad`)
5. Abre un Pull Request

## 📄 Licencia

Este proyecto está bajo la Licencia MIT. Ver el archivo `LICENSE` para más detalles.

---

**Desarrollado con ❤️ para optimizar operaciones logísticas**