# Contratos para las estructuras del equipo

Implementa las clases en `src/main/java/utp/transformerds/alumno/` respetando las firmas de `ds/Estructuras.java`. Usa arreglos y nodos propios en las estructuras evaluadas. Los adaptadores de `ds/Referencia.java` están destinados a la demo.

| Clase | Estado e invariantes | Operaciones y comportamiento |
|---|---|---|
| `RepositorioEnlazado` | Lista de muestras, IDs únicos y tamaño igual al número de nodos alcanzables. Cabeza y cola vacías cuando el tamaño vale cero. | `insertar` agrega al final si el ID es nuevo. `buscar` devuelve la muestra guardada o `null`. `eliminar` retorna si se retiró un ID. `recorrer` devuelve un arreglo nuevo en orden de inserción. |
| `ColaInferencia` | Solicitudes pendientes en orden FIFO. Cuando se vacía, frente y final vuelven al estado vacío. | `encolar` agrega al final. `frente` consulta y `desencolar` retira del frente. En vacío, ambas consultas devuelven `null`. |
| `PilaHistorial` | Resultados procesados en orden LIFO. | `apilar` agrega arriba. `cima` consulta y `desapilar` retira la cima. En vacío, ambas consultas devuelven `null`. |
| `IndiceAbb` | Clave única `Resultado.id()`. A la izquierda van IDs menores y a la derecha IDs mayores. | `insertar` rechaza duplicados. `buscar` devuelve el objeto guardado o `null`. `eliminar` retorna si retiró un resultado. `enOrden` devuelve un arreglo nuevo con los IDs ascendentes. |
| `IndiceAvl` | Reglas del ABB. Cada nodo mantiene altura válida y el valor absoluto del balance es como máximo 1. | Mismo contrato público del ABB. Mantén alturas y restablece el balance tras inserciones y borrados. |
| `ArregloEtiquetas` | `clases` contiene nombres únicos y define el orden de columnas. | `codificar` devuelve un `int[]` nuevo con los índices desde cero, en el orden de las etiquetas recibidas. Una etiqueta desconocida o repetida produce `IllegalArgumentException`. |
| `MatrizConfusion` | Los índices válidos están entre 0 y K−1, donde K es la cantidad de clases. Cada celda acumula un conteo entero. | `registrar` agrega un caso. `copia` devuelve una copia profunda. |

### Convenciones

- Las inserciones, el encolado y el apilado reciben objetos válidos y no nulos. Las búsquedas y las eliminaciones reciben IDs válidos. La comparación de IDs de muestra se hace por valor.
- `cantidad()` cuenta las entradas actuales. El tamaño se conserva cuando un ID ya existe o cuando una eliminación busca un ID ausente.
- La altura se cuenta en nodos. Árbol vacío tiene altura 0 y hoja tiene altura 1. Al eliminar una raíz con dos hijos puedes promover su sucesor o su predecesor.
- En modo simple, ambos arreglos de `registrar` tienen exactamente un índice. Incrementa `matriz[real][predicha]`.
- En modo multi, los arreglos contienen índices distintos. Una predicción puede quedar vacía. Para cada clase, incrementa una de sus cuatro columnas en el orden **TN, FP, FN, TP**. Una clase ausente tanto en real como en predicha aporta un TN.
- La consola consulta ambos índices para cada búsqueda. Eliminar un ID retira el acceso por los árboles y conserva el registro histórico. Desapilar afecta únicamente al historial.

### Punto de partida para el TAD formal

Formula cada operación con su precondición, postcondición y cambio de estado. Para `insertar(m)`, si el ID está ausente, el nuevo recorrido contiene las muestras anteriores seguidas de `m` y el tamaño aumenta en uno. Si el ID existe, el estado se conserva y el método devuelve `false`. Completa esta especificación para búsqueda, eliminación, cantidad, recorrido y caso vacío.

Prueba borrado en medio, primer y último nodo. Prueba encolado después de vaciar la cola. Para árboles, contrasta las alturas con IDs ascendentes y comprueba el borrado de una raíz con dos hijos. Relaciona los costos de tu implementación con el número de elementos, la altura y el número de clases.
