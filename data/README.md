# Datos de TransformerDS

## Track D incluido · MASSIVE 1.1 en español

Subconjunto didáctico de **MASSIVE 1.1**, localización **es-ES**. Titular indicado en la distribución original, Amazon.com Inc. o sus afiliadas. Los datos incluidos se distribuyen con su licencia **CC BY 4.0**. [Texto de la licencia](massive-es/LICENSE-MASSIVE.txt) · [Repositorio oficial](https://github.com/alexa/massive) · [Ficha de Amazon Science](https://www.amazon.science/code-and-datasets/massive).

| Intención | Train | Valid | Test |
|---|---:|---:|---:|
| `alarm_set` | 160 | 31 | 40 |
| `calendar_set` | 160 | 32 | 48 |
| `cooking_recipe` | 160 | 32 | 48 |
| `email_sendemail` | 160 | 32 | 48 |
| `play_music` | 160 | 32 | 48 |
| `weather_query` | 160 | 32 | 48 |
| **Total** | **960** | **191** | **280** |

Se preservan las particiones oficiales `train`, `dev` y `test`. El importador filtra las seis intenciones, reordena cada partición con una semilla fija, limita los tamaños por clase y descarta textos normalizados repetidos. Se exportan ID, texto e intención. `pretrain.txt` contiene 6 000 textos sin etiquetas de otras intenciones de la partición oficial train. De ellos, 5 975 tenían al menos un token enmascarable con el vocabulario seleccionado. El importador prepara el corpus antes de filtrar validación y test y evita repetir sus textos en esas particiones.

Para recrear los datos, descarga la versión 1.1 del origen oficial, extrae el archivo `1.1/data/es-ES.jsonl` y pasa su ruta. El comando genera los tres CSV y el corpus en la carpeta indicada. El ZIP del proyecto trae esos archivos preparados. [Descarga oficial de MASSIVE 1.1](https://amazon-massive-nlu-dataset.s3.amazonaws.com/amazon-massive-dataset-1.1.tar.gz).

```text
java -jar transformer-ds.jar preparar-massive --origen "1.1/data/es-ES.jsonl" --datos resultados/massive-es
```

## Formato para otro track

Coloca `train.csv`, `valid.csv` y `test.csv` juntos. Cada archivo lleva encabezado `id,texto,etiqueta`, coma como separador y codificación UTF-8. Para un campo con comas, enciérralo entre comillas dobles. En modo multi, separa las etiquetas por `|`. Usa IDs y textos únicos en todas las particiones. Train debe contener todas las clases usadas en valid y test. Mantén los splits oficiales cuando estén disponibles.

```csv
id,texto,etiqueta
d-001,"Pon una alarma a las siete, por favor",alarm_set
d-002,"¿Qué tiempo hará mañana?",weather_query
```

```csv
id,texto,etiqueta
e-001,"I am relieved and grateful",gratitude|relief
```

Conserva un procedimiento de preparación reproducible para el track aprobado. Para reproducir preentrenamiento con un corpus propio usa un TXT UTF-8 con un ejemplo por línea y textos provenientes del entrenamiento. Mantén validación y test reservados. La aplicación admite clasificación simple y multietiqueta con el mismo contrato de datos.
