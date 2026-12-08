# Rotaciones del AVL (`IndiceAvl`)

El AVL guarda en cada nodo su altura y exige que el balance `b = altura(izq) - altura(der)` cumpla `|b| ≤ 1`. Tras cada inserción o eliminación, `balancear` recalcula la altura del nodo y corrige el desbalance con una de cuatro rotaciones. Es la única operación que mantiene la altura en O(log n).

| Caso | Condición | Corrección | Ejemplo (orden de inserción) |
|---|---|---|---|
| Izquierda-izquierda | `b > 1` y `balance(izq) ≥ 0` | `rotarDerecha(n)` | 30, 20, 10 |
| Derecha-derecha | `b < -1` y `balance(der) ≤ 0` | `rotarIzquierda(n)` | 10, 20, 30 |
| Izquierda-derecha | `b > 1` y `balance(izq) < 0` | `rotarIzquierda(n.izq)` y luego `rotarDerecha(n)` | 30, 10, 20 |
| Derecha-izquierda | `b < -1` y `balance(der) > 0` | `rotarDerecha(n.der)` y luego `rotarIzquierda(n)` | 10, 30, 20 |

En los cuatro ejemplos el árbol termina con raíz 20 y altura 2, en vez de la altura 3 que tendría un ABB con esos IDs en cadena.

## Eliminación

`eliminar` reemplaza el nodo con dos hijos por su sucesor en orden (el menor de la rama derecha) y luego llama a `balancear` en el camino de regreso. Por eso un borrado también puede disparar rotaciones, simples o dobles, en cualquier nodo del camino.

## Complejidad

Cada rotación cambia un número constante de referencias, O(1). Una inserción o eliminación recorre un camino de longitud `h ≤ 1.44·log₂(n+2)` y hace como máximo una rotación por nivel, así que el costo total es O(log n). La tabla completa está en [complejidad.md](complejidad.md).

## Pruebas

`PruebaAvlRotaciones` cubre los cuatro casos de inserción, el rebalanceo tras eliminar con rotación simple y doble, y la altura logarítmica con 255 IDs. `PruebaAvl` compara el AVL con el ABB usando IDs ascendentes.
