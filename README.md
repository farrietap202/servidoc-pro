# ServiDoc Pro — Documentación Técnica Android

Aplicación nativa para Android 11+ (Kotlin + Jetpack Compose + Material 3) diseñada para técnicos de soporte de campo y taller (HP / Lenovo / NETSER).

## Características principales
- **Plantillas 100% determinísticas**: Cada falla del catálogo genera siempre la misma documentación estandarizada, con fecha automática editable y selector **Onsite / Bench**.
- **Catálogo completo de laptops**: 22+ fallas técnicas y 24+ componentes con selección múltiple.
- **Copiar inmediato**: Botón directo para copiar la documentación con formato exacto antes de cualquier firma o PDF.
- **Asistente IA gratuito**: Motor inteligente local (offline) que interpreta descripciones en español y autocompleta fallas y componentes, más soporte opcional para Cloudflare Workers AI gratis.
- **Boleta PDF NETSER + Firma Táctil (Opcional)**: Réplica vectorial de la boleta Orden de Servicio NETSER con selector de marca (**HP** o **Lenovo** en esquina superior derecha), firma táctil del cliente y encuesta de satisfacción 1-10.
- **Tres formatos: HP / Lenovo / J&J**: HP y Lenovo son soporte técnico (Lenovo sin escalada CEA); J&J es manos remotas con documentación y boleta PDF estructuradas como la boleta HCL J&J LATAM.
- **IA que redacta con tus palabras**, botón **Editar** en la documentación (se refleja en el PDF) y opción **Esperando parte**.
- **Boleta PDF Llena / En blanco / Solo firma**.
- **Modo Claro / Oscuro / Sistema** y **Auto-actualizador integrado** en Ajustes (descarga e instala la última versión desde GitHub Releases).

## Cómo publicar una nueva actualización para el auto-actualizador
1. Incrementa `versionCode` y `versionName` en `app/build.gradle.kts` (ej. `1.0.8`) y actualiza `RELEASE_NOTES.md`.
2. **Automático (GitHub Actions)**: con los secretos del repositorio `KEYSTORE_BASE64` (el archivo `servidocpro-release.jks` en base64), `KEYSTORE_PASSWORD`, `KEY_ALIAS` y `KEY_PASSWORD`, al crear el tag `v1.0.8` el flujo `.github/workflows/android.yml` compila, firma y publica el Release con el APK.
   **Manual**: compila `assembleRelease` con `keystore/servidocpro-release.jks` y crea el Release `v1.0.8` adjuntando el `.apk`.
3. En la app, abre **Ajustes → Buscar y Actualizar a Última Versión**.

> El APK debe firmarse siempre con la misma llave (`servidocpro-release.jks`); si no, Android no permite actualizar la app instalada.
