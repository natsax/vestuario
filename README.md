# Vestuario

App de Android para organizar tu clóset y armar outfits con fotos de tus propias prendas.

## Paso 1 (esta versión)

- Barra de abajo con 5 pestañas: Arma tu outfit, Clóset, Biblioteca, Calendario y Listas.
  Por ahora solo **Clóset** funciona; las demás dicen qué llegará.
- **Agregar prenda:** foto del frente y de la espalda (cámara o galería). El teléfono quita el
  fondo solo, sin internet, con ML Kit de Google. Tú apruebas o repites cada foto.
- **Ficha:** la app pone la clave (por ejemplo `BLU-001`), la fecha, la capa y el estado.
  Tú eliges tipo, color, clima y hasta 3 palabras clave.
- **Clóset:** cuadrícula con todas tus prendas, filtro por tipo y buscador por clave.
- Todo se guarda solo en el teléfono.

## Cómo obtener el APK

Cada cambio en GitHub compila la app sola (pestaña **Actions** → la última ejecución verde →
sección **Artifacts** → `Vestuario-APK`). Se descarga un .zip con `app-debug.apk` dentro.
