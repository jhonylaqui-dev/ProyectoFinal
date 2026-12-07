# Guía para la sustentación individual

Cada integrante debe poder **explicar y modificar** su parte. Preguntas probables y dónde está la respuesta.

## Secuencia de demo pedida (ENTREGA.md)
1. `java -jar transformer-ds.jar` (menú). Agregar 3 solicitudes (opción 1).
2. Procesar solo 2 (opción 2 dos veces). Mostrar (opción 4): frente restante de la cola y cima del historial.
3. Buscar el ID 1 (opción 3), eliminarlo (opción 5) y volver a mostrar para verificar el recorrido en orden.
4. Para balanceo: insertar IDs ascendentes y comparar altura ABB vs AVL.

## Preguntas por estructura
| Estructura | Pregunta típica | Respuesta corta |
|---|---|---|
| Lista enlazada | ¿Por qué `insertar` es O(n) si agrega al final? | Hay que recorrer para rechazar IDs repetidos. El enlace a la cola es O(1), la validación de duplicado es O(n). |
| Lista enlazada | ¿Qué pasa al eliminar la cola? | `cola` pasa al nodo anterior; si queda vacía, cabeza y cola son `null`. |
| Cola | ¿Por qué mantener `fin`? | Para encolar en O(1) sin recorrer. |
| Pila | ¿Qué cambia si desapilas? | Solo el historial; los árboles conservan el resultado. |
| ABB | ¿Peor caso? | IDs ascendentes: altura n, búsqueda O(n). |
| AVL | ¿Cuándo hay rotación doble? | Si el hijo del lado pesado se inclina al lado contrario (balance del hijo de signo opuesto). |
| AVL | ¿Por qué `actualizar` antes de `balance`? | La altura del nodo debe reflejar sus hijos ya modificados. |
| Arreglo | ¿Costo de `codificar`? | O(m·K + m²) en general; en modo simple m = 1, o sea O(K). |
| Matriz | ¿Qué significa la fila `weather_query`, columna `cooking_recipe`? | Casos reales de clima que el modelo predijo como receta (4 en la corrida de referencia). |

## Modificaciones que podrían pedirte (practica cada una)
- Agregar `ultimo()` o `contiene(id)` a la lista, cola o pila.
- Cambiar el borrado de dos hijos de sucesor a **predecesor**.
- Agregar `minimo()` / `maximo()` al ABB y AVL.
- Hacer que `altura()` del ABB sea iterativo.
- Agregar un `invertir()` a la lista enlazada.
- Contar rotaciones del AVL e imprimirlas.

## Frase de arquitectura (30 s)
"El Transformer clasifica. La cola ordena las solicitudes que esperan, la pila guarda lo procesado, y los índices ABB y AVL permiten recuperar un resultado por ID. La lista, el arreglo y la matriz trabajan en entrenamiento y evaluación."
