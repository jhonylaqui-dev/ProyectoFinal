# TAD informal

Track: **D · MASSIVE (es-ES)**, seis intenciones de un asistente: `alarm_set`, `calendar_set`, `cooking_recipe`, `email_sendemail`, `play_music`, `weather_query`.

Cada TAD se implementa con nodos o arreglos propios en `src/main/java/utp/transformerds/alumno/`, sin usar `ArrayList`, `LinkedList`, `Stack`, `Queue` ni `TreeMap`.

| TAD | Propósito | Datos | Operaciones |
|---|---|---|---|
| RepositorioMuestras (`RepositorioEnlazado`) | Guardar las muestras del dataset (id, texto, etiquetas) en el orden en que llegan. | Lista simplemente enlazada con cabeza, cola y tamaño. IDs únicos. | `insertar`, `buscar`, `eliminar`, `cantidad`, `recorrer`, `estaVacio` |
| ColaSolicitudes (`ColaInferencia`) | Mantener las solicitudes del usuario que esperan ser clasificadas, en orden de llegada. | Nodos enlazados con referencias al frente y al final. | `encolar`, `frente`, `desencolar`, `cantidad` |
| PilaHistorial (`PilaHistorial`) | Guardar los resultados ya procesados; el más reciente queda arriba. | Nodos enlazados con una referencia a la cima. | `apilar`, `cima`, `desapilar`, `cantidad` |
| IndiceResultados (`IndiceAbb`, `IndiceAvl`) | Buscar un resultado por su ID sin recorrer todo el historial. | Árbol binario de búsqueda por ID; el AVL además mantiene altura y balance. | `insertar`, `buscar`, `eliminar`, `enOrden`, `cantidad`, `altura` |
| Etiquetas (`ArregloEtiquetas`) | Traducir nombres de etiqueta a índices numéricos. | Arreglo de clases que fija el orden de las columnas. | `codificar` |
| MatrizConfusion | Contar aciertos y errores del modelo por clase. | Matriz 2D de enteros (K×K en modo simple). | `registrar`, `copia` |

## Dónde se usan en el sistema

- **Entrenamiento:** el repositorio guarda las muestras, `ArregloEtiquetas` genera los índices de clase y la matriz acumula los resultados de la prueba.
- **Inferencia (menú):** la cola recibe las solicitudes, el modelo las clasifica, y cada resultado se apila en el historial y se inserta en el ABB y en el AVL.
- **Búsqueda y eliminación:** buscar y eliminar por ID consultan ambos árboles y verifican que devuelvan el mismo resultado. Eliminar quita el ID de los árboles pero conserva el historial.
