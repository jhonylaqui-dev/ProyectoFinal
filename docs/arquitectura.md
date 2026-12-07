# Arquitectura

Track **D · MASSIVE** (español, seis intenciones). Modelo: Transformer encoder didáctico de una capa, dos cabezas de atención y dimensión 24, entrenado en Java puro (sin librerías de ML). Se eligió porque viene incluido en el proyecto base, corre sin conexión y en CPU, y permite reproducir los resultados.

## Pipeline de entrenamiento

```mermaid
flowchart TD
    D["CSV train / valid"] --> R["RepositorioEnlazado (lista enlazada)"]
    R --> E["ArregloEtiquetas (int[] de clases)"]
    E --> T["Ajuste fino del Transformer"]
    T --> M["MatrizConfusion"]
    M --> S["metrics.json y confusion_matrix.csv"]
```

## Pipeline de inferencia

```mermaid
flowchart TD
    U["Usuario (menú)"] --> C["ColaInferencia"]
    C --> P["Transformer: predicción"]
    P --> H["PilaHistorial"]
    P --> A["IndiceAbb"]
    P --> V["IndiceAvl"]
    A --> B["Buscar / Eliminar / Mostrar"]
    V --> B
```

## Particiones

Se usan las particiones oficiales de MASSIVE: `train` (960), `valid` (191) y `test` (280). El entrenamiento usa solo train y valid, y `test` se abre únicamente al evaluar. El comando `preparar-massive` regenera los CSV desde el origen oficial (ver `data/README.md`).

## Resultados de referencia (semilla 42)

- Exactitud en test: 91.79 %
- Macro-F1 en test: 0.9167
- Época elegida: 14

En la matriz de confusión (`resultados/confusion_matrix.csv`), las confusiones más frecuentes son `weather_query` → `cooking_recipe` (4), `alarm_set` → `calendar_set` (4) y `cooking_recipe` → `play_music` (3), por la poca diferencia de vocabulario entre esas intenciones.

## Uso del sistema

`java -jar transformer-ds.jar` abre el menú con 1 Agregar, 2 Procesar, 3 Buscar, 4 Mostrar, 5 Eliminar y 6 Salir. `java -jar transformer-ds.jar verificar` ejecuta las siete pruebas de contrato y `demo --ds alumno` corre el flujo completo.
