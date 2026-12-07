# TransformerDS · Proyecto final en Java

**UTP · Algoritmos y Estructuras de Datos**

Clasifica solicitudes de un asistente en español. El motor de IA está listo para ejecutar. El equipo implementa y conecta sus propias estructuras con los contratos del proyecto.

## Primer arranque

1. Descomprime el ZIP.
2. Abre PowerShell, CMD o la terminal del IDE en la carpeta que contiene `transformer-ds.jar`.
3. Comprueba que tienes Java 17 o superior y ejecuta la demo.

```text
java -version
java -jar transformer-ds.jar demo
```

La demo funciona sin conexión, en CPU. Carga el encoder preentrenado, ajusta sus pesos junto con la cabeza de clasificación, selecciona una época con validación y evalúa la prueba reservada. Luego pasa tres solicitudes por la cola y consulta el historial y los índices.

La corrida de referencia con semilla 42 obtuvo **91.79 % de exactitud** y **0.9167 de macro-F1** en los **280 casos** de prueba del subconjunto incluido. Son resultados de esa configuración y de seis intenciones.

## Compilar al editar el código

Usa un **JDK 17 o superior** y ejecuta desde esta misma carpeta. El proyecto utiliza la biblioteca estándar de Java.

```text
java Compilar.java
java -jar transformer-ds.jar verificar
```

El ZIP incluye un JAR listo para la primera ejecución. `Compilar.java` lo reconstruye a partir del código fuente. Las siete pruebas de estructuras empiezan pendientes. Reportan una línea por estructura y código de salida 2 mientras quede alguna pendiente.

Para abrirlo en IntelliJ, Eclipse o NetBeans, importa la carpeta como proyecto Maven. Con Maven instalado puedes empaquetar y ejecutar así. Maven puede descargar sus plugins durante la primera compilación.

```text
mvn package
java -jar target/transformer-ds.jar demo
```

## Dónde trabaja el equipo

Las rutas Java se encuentran bajo `src/main/java/utp/transformerds/`.

| Carpeta o archivo | Contenido |
|---|---|
| `alumno/` | Siete clases con TODO. Aquí se implementan las estructuras. |
| `ds/Estructuras.java` | Interfaces que conectan las implementaciones con el pipeline. |
| `ds/Referencia.java` | Adaptadores de Java para ejecutar la demo desde el primer día. |
| `ai/` | Tokenizador, Transformer, preentrenamiento, ajuste, predicción y evaluación provistos. |
| `data/` en el código Java | Lectura de CSV, validación de particiones y preparación de MASSIVE. |
| `data/massive-es/` en la raíz | Dataset preparado, corpus de preentrenamiento y licencia. |
| `modelo/` | Encoder base entrenado y curva del preentrenamiento. |

`--ds alumno` conecta las implementaciones del equipo. Puedes probar cada clase mientras avanzas.

```text
java Compilar.java
java -jar transformer-ds.jar verificar --solo repo
java -jar transformer-ds.jar verificar --solo avl
java -jar transformer-ds.jar verificar
java -jar transformer-ds.jar demo --ds alumno
```

[Contratos y casos límite](docs/CONTRATOS.md)  
[Guía de entrega y sustentación](docs/ENTREGA.md)

## Menú interactivo (consola)

```text
java -jar transformer-ds.jar
```

Sin argumentos abre el menú con las estructuras del equipo (`menu --ds alumno`). Opciones: 1 Agregar solicitud, 2 Procesar siguiente, 3 Buscar por ID, 4 Mostrar, 5 Eliminar por ID, 6 Salir. La demo automática sigue en `demo --ds alumno`.

## Ejecutar el pipeline por partes

```text
java -jar transformer-ds.jar entrenar
java -jar transformer-ds.jar evaluar
java -jar transformer-ds.jar predecir --texto "pon una alarma para mañana a las siete"
java -jar transformer-ds.jar consola
```

En la consola escribe una orden por línea. Las solicitudes se procesan en el orden en que entraron. Cada resultado se apila y se registra por ID en ambos árboles.

```text
agregar qué temperatura hará mañana en Madrid
agregar reproduce una canción de rock
estado
procesar
frente
procesar
ultimo
buscar 1
orden
eliminar 1
desapilar
estado
salir
```

| Archivo de `resultados/` | Cómo se usa |
|---|---|
| `modelo.tds` | Checkpoint ajustado, con vocabulario, clases y pesos. |
| `historial_validacion.csv` | Pérdidas y métricas por época. La época 0 usa el encoder base con una cabeza recién inicializada. |
| `metrics.json` | Exactitud, macro-F1, métricas por clase, parámetros, huellas SHA-256 y cambio L2 del encoder. |
| `confusion_matrix.csv` | En modo simple, fila real y columna predicha. En modo multi, TN, FP, FN y TP por clase. |
| `predicciones.csv` | Etiquetas y puntuaciones por cada caso de prueba. |

`entrenar` usa exclusivamente `train.csv` y `valid.csv`. Guarda la época con mayor macro-F1 de validación, con desempate por menor pérdida. `evaluar` comprueba que train y valid coincidan con el checkpoint y abre `test.csv`. Usa `--salida` para conservar corridas separadas.

## Usar otro track aprobado

Prepara los tres CSV UTF-8 descritos en [data/README.md](data/README.md). El proyecto incluye MASSIVE es-ES. Para los demás tracks se requiere el dataset preparado por el equipo o el docente.

```text
java -jar transformer-ds.jar entrenar --datos data/mi-track --base modelo/base.tds --salida resultados/mi-track
java -jar transformer-ds.jar evaluar --datos data/mi-track --modelo resultados/mi-track/modelo.tds --salida resultados/mi-track
```

Para GoEmotions u otro problema multietiqueta, agrega `--modo multi` al comando de entrenamiento. En ese modo cada clase tiene una probabilidad independiente y se selecciona con umbral fijo de 0.50. La exactitud exige coincidencia de todo el conjunto de etiquetas. Si tu corpus está en otro idioma, prepara un archivo de textos de entrenamiento en ese idioma, crea su encoder base y pasa la ruta con `--base`.

## Modelo y reproducción del encoder base

El motor incluye un Transformer encoder didáctico de una capa, dos cabezas de atención, dimensión 24 y hasta 23 tokens de texto más `[CLS]`. Tiene embeddings de tokens y posiciones, autoatención bidireccional, conexiones residuales, normalización y una red feed-forward. En preentrenamiento aprende a recuperar un token enmascarado por ejemplo. En el ajuste supervisado, Adam aplica gradientes al encoder y a la cabeza de clasificación.

La demo carga `modelo/base.tds`. Si necesitas reproducirlo, el siguiente comando lee el corpus provisto y guarda un nuevo checkpoint y su curva. El checkpoint incluido se generó con estos parámetros.

```text
java -jar transformer-ds.jar preentrenar --corpus data/massive-es/pretrain.txt --base resultados/base.tds --epocas 8 --semilla 2026
java -jar transformer-ds.jar verificar-motor
java -jar transformer-ds.jar ayuda
```

El encoder y el vocabulario están diseñados para clasificación de textos cortos. La demo es un punto de partida para medir el pipeline y justificar las estructuras del sistema.

Referencias del diseño [Attention Is All You Need](https://arxiv.org/abs/1706.03762) · [BERT y modelado de lenguaje enmascarado](https://arxiv.org/abs/1810.04805).

## Equipo y entrega

- Track: **D · MASSIVE (es-ES)**, seis intenciones. Justificación y particiones en [docs/arquitectura.md](docs/arquitectura.md) y [data/README.md](data/README.md).
- Integrantes: Jhony Laqui (jhonylaqui-dev), Orcoapaza Ccasa Cristhofer Eddy (Haku-Ar) y Yocafry Salcedo Clavijo (Yocafry).
- TAD informal y formal: [docs/tad_informal.md](docs/tad_informal.md) · [docs/tad_formal.md](docs/tad_formal.md).
- Informe de una página (PDF): [INFORME_TransformerDS.pdf](INFORME_TransformerDS.pdf).
- Complejidad: [docs/complejidad.md](docs/complejidad.md).
- Guía de sustentación: [docs/DEFENSA.md](docs/DEFENSA.md).
- Pruebas de las estructuras: `java -jar transformer-ds.jar verificar` (7/7).

## Flujo del proceso y product pipeline

**Flujo:** el usuario escribe una solicitud, entra a la **cola** de pendientes, el **Transformer** la clasifica en una de seis intenciones, el resultado se apila en el **historial (pila)** y se indexa por ID en el **ABB** y el **AVL**, desde donde el menú permite buscar, mostrar y eliminar. En el entrenamiento, el CSV pasa por la **lista enlazada**, el **arreglo** de etiquetas y el ajuste fino, y la evaluación llena la **matriz de confusión**.

| Fase | Qué se hizo |
|---|---|
| Brainstorming | Elección del Track D (MASSIVE), asignación de cada estructura a un problema y contratos TAD informal y formal. |
| Development | Implementación repartida entre los tres integrantes, menú en consola y 18 commits (6 por integrante). |
| Testing | `verificar` 7/7, tres pruebas propias en `src/test`, y en test 280 casos con exactitud 91.79 % y macro-F1 0.9167. |
| Launch | Repositorio público en GitHub, este README, documentación en `docs/` y el informe PDF de una página. |
