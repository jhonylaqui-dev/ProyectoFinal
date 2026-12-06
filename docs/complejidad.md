# Complejidad

`n` es el número de elementos de la estructura, `h` la altura del árbol y `K` el número de clases.

| Estructura | Operación | Mejor | Promedio / peor | Justificación |
|---|---|---|---|---|
| Lista enlazada | `insertar` | O(n) | O(n) | Antes de añadir al final recorre la lista para rechazar IDs repetidos. |
| Lista enlazada | `buscar`, `eliminar` | O(1) | O(n) | Recorrido secuencial desde la cabeza. |
| Lista enlazada | `recorrer` | O(n) | O(n) | Visita todos los nodos y copia a un arreglo. |
| Cola | `encolar`, `frente`, `desencolar`, `cantidad` | O(1) | O(1) | Operan sobre los extremos con referencias directas. |
| Pila | `apilar`, `cima`, `desapilar`, `cantidad` | O(1) | O(1) | Operan sobre la cima. |
| ABB | `insertar`, `buscar`, `eliminar` | O(1) | O(h): O(log n) promedio, O(n) peor | Con IDs ascendentes el árbol degenera en lista y `h = n`. |
| AVL | `insertar`, `buscar`, `eliminar` | O(1) | O(log n) | El balance mantiene `h ≤ 1.44·log₂(n+2)`; cada inserción o borrado hace como máximo O(log n) rotaciones. |
| ABB / AVL | `enOrden` | O(n) | O(n) | Recorrido en orden de todos los nodos. |
| ArregloEtiquetas | `codificar` | O(K) | O(m·K + m²) | Para cada etiqueta (m) busca su clase entre K y revisa repetidas. En modo simple, m = 1. |
| MatrizConfusion | `registrar` | O(1) | O(1) simple; O(K·(r+p)) multi | En modo multi revisa cada clase contra los arreglos de etiquetas reales (r) y predichas (p). |
| MatrizConfusion | `copia` | O(K²) | O(K²) simple; O(4K) multi | Copia fila por fila. |

## Comprobación con IDs ascendentes

Al insertar los IDs 1 a 7 en orden, medido en el programa (`Mostrar`):

| Estructura | Altura | Pasos de búsqueda en el peor caso |
|---|---:|---:|
| ABB | 7 | 7 (degenera en lista) |
| AVL | 3 | 3 |

El ABB crece como `n` y el AVL como `log₂ n`. Por eso la búsqueda por ID es más barata en el AVL cuando hay muchos resultados.
