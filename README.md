# ScanRYA - Clon de CamScanner

Aplicación Android nativa para escaneo de documentos desarrollada en Kotlin con Jetpack Compose.

## Características

- **Escaneo de documentos** con detección automática de bordes
- **OCR** (Reconocimiento Óptico de caracteres) on-device con ML Kit
- **Generación de PDF** con capa de texto invisible para búsqueda
- **Filtros de imagen** (Blanco y Negro, Escaneo, Color Mejorado)
- **Ajustes de brillo y contraste**
- **Organización de documentos** con carpetas y favoritos
- **Búsqueda global** de documentos
- **Compartir documentos** vía redes sociales, email, etc.

## Requisitos

- Android Studio Ladybug (2024.2.1) o posterior
- JDK 17
- Android SDK 35
- Dispositivo Android con cámara (API 24+)

## Instalación

1. Abrir Android Studio
2. Seleccionar "Open an existing project"
3. Navegar a la carpeta `ScanRYA`
4. Esperar a que Gradle sincronice las dependencias
5. Conectar un dispositivo Android o iniciar un emulador
6. Hacer clic en "Run" o presionar `Shift+F10`

## Estructura del Proyecto

```
ScanRYA/
├── app/
│   ├── src/main/
│   │   ├── java/com/scanrya/app/
│   │   │   ├── data/           # Capa de datos
│   │   │   │   ├── local/      # Room Database, DAOs, Entities
│   │   │   │   ├── model/      # Modelos de dominio
│   │   │   │   └── repository/ # Repositorios
│   │   │   ├── di/             # Dependency Injection (Hilt)
│   │   │   ├── domain/         # Casos de uso y motores
│   │   │   │   ├── engine/     # ImageProcessor, OcrEngine, PdfEngine
│   │   │   │   └── usecase/    # Casos de uso
│   │   │   └── ui/             # Interfaz de usuario
│   │   │       ├── components/ # Componentes reutilizables
│   │   │       ├── navigation/ # Navegación
│   │   │       ├── screens/    # Pantallas
│   │   │       └── theme/      # Tema Material 3
│   │   └── res/                # Recursos
│   └── build.gradle.kts
├── gradle/
│   └── libs.versions.toml      # Versiones de dependencias
├── build.gradle.kts
└── settings.gradle.kts
```

## Tecnologías

- **Kotlin** 2.0.21
- **Jetpack Compose** - UI declarativa
- **CameraX** - API de cámara
- **ML Kit** - OCR on-device
- **Room** - Base de datos local
- **Hilt** - Dependency Injection
- **Coil** - Carga de imágenes
- **Material 3** - Diseño Material Design

## Funcionalidades Implementadas

### Pantalla de Inicio
- Grid de documentos escaneados
- Búsqueda por nombre
- Filtrar favoritos
- Acceso rápido a escaneo

### Escáner
- Preview de cámara en tiempo real
- Captura de imagen
- Control de flash

### Filtros
- Original
- Blanco y Negro
- Escaneo (alto contraste)
- Color Mejorado
- Ajuste de brillo y contraste

### OCR
- Reconocimiento de texto con ML Kit
- Copiar texto al portapapeles
- Compartir texto

### Detalle del Documento
- Ver todas las páginas
- Renombrar documento
- Marcar como favorito
- Eliminar documento

### Visor PDF
- Generar PDF desde páginas
- Compartir PDF

### Configuración
- Mejora automática
- Guardar original
- Calidad de imagen
- Tema (Claro/Oscuro)

## Permisos

- `CAMERA` - Para escanear documentos
- `READ_EXTERNAL_STORAGE` - Para acceder a imágenes
- `WRITE_EXTERNAL_STORAGE` - Para guardar documentos
- `READ_MEDIA_IMAGES` - Para Android 13+

## Próximas Mejoras

- [ ] Detección automática de bordes con OpenCV
- [ ] Corrección de perspectiva
- [ ] Modos de escaneo (ID Card, Pasaporte, Recibo, etc.)
- [ ] Captura automática
- [ ] Búsqueda full-text con Room FTS
- [ ] Carpetas y organización avanzada
- [ ] Sincronización en la nube
- [ ] Exportar a múltiples formatos

## Licencia

MIT License
