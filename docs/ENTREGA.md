# Guía de entrega · TransformerDS en Java

Esta guía fija la ruta de implementación Java para la consigna del curso. El equipo utiliza el motor de IA provisto y sustenta el diseño, la implementación y las pruebas de sus estructuras.

## Tres hitos

| Hito | Trabajo | Evidencia |
|---|---|---|
| 1. Datos y TAD | Ejecutar la demo. Declarar el track y especificar el repositorio de muestras. | Justificación del dataset, origen de las particiones, TAD informal y formal, e integrantes con aportes identificables. |
| 2. Entrenamiento | Implementar lista, vector y matriz. Compilar y ejecutar `entrenar --ds alumno` y `evaluar --ds alumno`. | Pruebas de las tres clases, curva de validación, matriz y métricas de test. |
| 3. Inferencia | Implementar cola, pila, ABB y AVL. Ejecutar `verificar` y `demo --ds alumno`. | Pruebas de todos los contratos y demostración de encolado, procesamiento, búsqueda y borrado. |

## Arquitectura a sustentar

```mermaid
flowchart TD
    D["CSV de train y valid"] --> R["TAD y lista enlazada"]
    R --> E["Vector de etiquetas"]
    E --> T["Ajuste fino del Transformer"]
    T --> M["Matriz de confusión"]
    C["Cola de solicitudes"] --> P["Predicción"]
    T --> P
    P --> H["Pila de historial"]
    P --> A["Índices ABB y AVL"]
```

Durante la sustentación, encola tres solicitudes y procesa solo dos. Muestra el frente restante y la cima del historial. Busca el primer ID, bórralo de ambos árboles y verifica el recorrido. Para discutir el balanceo usa la misma secuencia ascendente en ambos índices y explica cómo cambia el costo en función de la altura.

## Criterios de la consigna

| Evaluación | Criterio | Peso |
|---|---|---:|
| Grupal | Dataset y pipeline Transformer | 10 % |
| Grupal | TAD informal y formal | 10 % |
| Grupal | Lista enlazada | 15 % |
| Grupal | Pila y cola | 8 % |
| Grupal | ABB y AVL | 15 % |
| Grupal | Integración y reproducibilidad | 12 % |
| Individual | Calidad de commits | 20 % |
| Individual | Sustentación individual | 10 % |

Entrega el repositorio con instrucciones de compilación, TAD, explicación de complejidad, comandos de tu corrida, resultados y evidencia de pruebas. Identifica los cambios de cada integrante. Cada estudiante debe poder explicar y modificar su propio aporte. Usa macro-F1 y matriz para discutir qué clases confundió el sistema y usa las pruebas de contrato para demostrar el comportamiento de las estructuras.
