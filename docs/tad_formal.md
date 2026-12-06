# TAD formal

Notación: `X'` es el estado después de la operación. `|S|` es la cantidad de elementos.

## RepositorioMuestras

**Invariantes:** `cantidad >= 0`; los IDs son únicos; si `cantidad == 0`, cabeza y cola son `null`; `cantidad` es igual al número de nodos alcanzables desde la cabeza.

| Operación | Precondición | Postcondición |
|---|---|---|
| `insertar(m): boolean` | `m != null` | Si no existe `m.id`: devuelve `true`, `cantidad' = cantidad + 1` y `recorrer'` es `recorrer` seguido de `m`. Si ya existe: devuelve `false` y el estado no cambia. |
| `buscar(id): Muestra` | `id != null` | Devuelve la muestra con ese ID o `null`. El estado no cambia. |
| `eliminar(id): boolean` | `id != null` | Si existe: devuelve `true`, `cantidad' = cantidad - 1`, el ID ya no está y el orden de los demás se conserva. Si no existe: devuelve `false` y el estado no cambia. |
| `cantidad(): int` | — | Devuelve el número de muestras. |
| `estaVacio(): boolean` | — | Devuelve `cantidad == 0`. |
| `recorrer(): Muestra[]` | — | Devuelve un arreglo nuevo con las muestras en orden de inserción. Modificarlo no altera el repositorio. |

## ColaSolicitudes (FIFO)

**Invariantes:** `cantidad >= 0`; el frente es el elemento que lleva más tiempo en la cola; si `cantidad == 0`, frente y final son `null`.

| Operación | Precondición | Postcondición |
|---|---|---|
| `encolar(s)` | `s != null` | `cantidad' = cantidad + 1`; `s` queda al final; el frente cambia solo si la cola estaba vacía. |
| `frente(): Solicitud` | — | Devuelve el primer elemento sin retirarlo, o `null` si está vacía. |
| `desencolar(): Solicitud` | — | Si no está vacía: devuelve el frente y `cantidad' = cantidad - 1`. Si está vacía: devuelve `null`. |
| `cantidad(): int` | — | Devuelve el número de elementos. |

## PilaHistorial (LIFO)

**Invariantes:** `cantidad >= 0`; la cima es el último elemento apilado.

| Operación | Precondición | Postcondición |
|---|---|---|
| `apilar(r)` | `r != null` | `cantidad' = cantidad + 1`; `cima' = r`. |
| `cima(): Resultado` | — | Devuelve la cima sin retirarla, o `null` si está vacía. |
| `desapilar(): Resultado` | — | Si no está vacía: devuelve la cima, `cantidad' = cantidad - 1` y la nueva cima es el elemento anterior. Si está vacía: devuelve `null`. |
| `cantidad(): int` | — | Devuelve el número de elementos. |

## IndiceResultados (ABB y AVL)

**Invariantes (ABB):** la clave es `Resultado.id()`; los IDs de la izquierda son menores que el del nodo y los de la derecha son mayores; no hay IDs repetidos.
**Invariante adicional (AVL):** para cada nodo, `|altura(izq) - altura(der)| <= 1` y `altura(nodo) = 1 + max(altura(izq), altura(der))`. Árbol vacío tiene altura 0 y una hoja, altura 1.

| Operación | Precondición | Postcondición |
|---|---|---|
| `insertar(r): boolean` | `r != null` | Si no existe `r.id`: devuelve `true`, `cantidad' = cantidad + 1` y se mantienen los invariantes. Si existe: devuelve `false` sin cambios. |
| `buscar(id): Resultado` | — | Devuelve el resultado guardado con ese ID o `null`. Sin cambios. |
| `eliminar(id): boolean` | — | Si existe: devuelve `true`, `cantidad' = cantidad - 1` y se mantienen los invariantes (con dos hijos, se promueve el sucesor en orden). Si no existe: devuelve `false`. |
| `enOrden(): Resultado[]` | — | Devuelve un arreglo nuevo con los resultados en orden ascendente de ID. |
| `cantidad(): int` / `altura(): int` | — | Número de nodos / altura en nodos. |

## ArregloEtiquetas

**Invariante:** `clases` tiene nombres únicos y su orden define las columnas.
`codificar(clases, etiquetas)`: devuelve un `int[]` nuevo donde la posición `i` es el índice de `etiquetas[i]` en `clases`. Si una etiqueta no está en `clases` o se repite, lanza `IllegalArgumentException`.

## MatrizConfusion

**Invariante:** los índices válidos están entre 0 y K−1; cada celda es un entero ≥ 0.
- `registrar(reales, predichas)`, modo simple: `matriz[reales[0]][predichas[0]]' = matriz[reales[0]][predichas[0]] + 1`.
- `registrar`, modo multi: para cada clase se incrementa una columna de TN, FP, FN o TP según esté o no presente en `reales` y en `predichas`.
- `copia()`: devuelve una copia profunda; modificarla no altera la matriz.

## Casos vacíos y casos límite (completan las tablas anteriores)

| Estructura | Situación | Resultado especificado |
|---|---|---|
| RepositorioMuestras | `cantidad == 0` | `buscar(id) = null`, `eliminar(id) = false`, `recorrer()` devuelve arreglo de longitud 0, `estaVacio() = true`, cabeza y cola son `null`. |
| RepositorioMuestras | `eliminar` del primer, de un nodo intermedio o del último | Se enlazan los vecinos; si se elimina la cola, la cola pasa al nodo anterior; si queda vacío, cabeza y cola son `null`. El orden de los demás no cambia. |
| ColaSolicitudes | Vacía | `frente() = null`, `desencolar() = null`, `cantidad() = 0`. |
| ColaSolicitudes | Se vacía y luego se encola | Tras `desencolar` del último elemento, frente y final vuelven a `null`; el siguiente `encolar` los reinicia a la nueva solicitud. |
| PilaHistorial | Vacía | `cima() = null`, `desapilar() = null`, `cantidad() = 0`. |
| IndiceResultados | Árbol vacío | `altura() = 0`, `buscar(id) = null`, `eliminar(id) = false`, `enOrden()` devuelve arreglo de longitud 0. |
| IndiceResultados | `eliminar` de hoja, nodo con un hijo, nodo con dos hijos | Hoja: se retira. Un hijo: el hijo ocupa su lugar. Dos hijos: el nodo toma el resultado de su sucesor en orden y se elimina el sucesor del subárbol derecho. En el AVL se rebalancea al regresar de la recursión. |
| IndiceResultados | `eliminar(id)` con ID ausente | Devuelve `false`; `cantidad` y la forma del árbol no cambian. |
| IndiceAvl | Inserción ascendente 1..n | Altura `h <= 1.44·log2(n+2)`; las rotaciones simples (izq-izq, der-der) y dobles (izq-der, der-izq) restablecen `|balance| <= 1`. |
| ArregloEtiquetas | `etiquetas` vacío | Devuelve `int[0]`. |
| MatrizConfusion | Modo simple con `reales[0]` y `predichas[0]` en `[0, K-1]` | Solo `matriz[reales[0]][predichas[0]]` aumenta en 1. |
| MatrizConfusion | `copia()` | Copia profunda; modificarla no altera la matriz interna. |
