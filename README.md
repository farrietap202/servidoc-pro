# ServiDoc Pro — Documentación Técnica Android

Aplicación nativa para Android 11+ (Kotlin + Jetpack Compose + Material 3) diseñada para técnicos de soporte de campo y taller (HP / Lenovo / NETSER).

## Características principales
- **Plantillas 100% determinísticas**: Cada falla del catálogo genera siempre la misma documentación estandarizada, con fecha automática editable y selector **Onsite / Bench**.
- **Catálogo completo de laptops**: 22+ fallas técnicas y 24+ componentes con selección múltiple.
- **Copiar inmediato**: Botón directo para copiar la documentación con formato exacto antes de cualquier firma o PDF.
- **Asistente IA gratuito**: Motor inteligente local (offline) que interpreta descripciones en español y autocompleta fallas y componentes, más soporte opcional para Cloudflare Workers AI gratis.
- **Boleta PDF NETSER + Firma Táctil (Opcional)**: Réplica vectorial de la boleta Orden de Servicio NETSER con selector de marca (**HP** o **Lenovo** en esquina superior derecha), firma táctil del cliente y encuesta de satisfacción 1-10.
- **Modo Claro / Oscuro / Sistema** y **Auto-actualizador integrado** en Ajustes (descarga e instala la última versión desde GitHub Releases).

## Cómo publicar una nueva actualización para el auto-actualizador
1. Incrementa `versionCode` y `versionName` en `app/build.gradle.kts` (ej. `1.0.1`).
2. Compila el APK firmado (`assembleRelease`).
3. Crea un Release en GitHub con el tag `v1.0.1` y adjunta el archivo `.apk`.
4. En la app, abre **Ajustes → Buscar y Actualizar a Última Versión**.
