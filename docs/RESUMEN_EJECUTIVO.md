# Resumen ejecutivo · TransformerDS

**UTP · Algoritmos y Estructuras de Datos · Proyecto final en Java**

## Descripción del proyecto (alto nivel)

TransformerDS es un sistema en Java que clasifica solicitudes de un asistente virtual escritas en español, por ejemplo "pon una alarma para mañana a las siete", en una de seis intenciones. Usa el dataset MASSIVE es-ES (track D).

El sistema sigue este recorrido:

1. **Entrada:** el usuario agrega solicitudes de texto, que entran a una cola en orden de llegada.
2. **Clasificación:** un modelo Transformer encoder de una capa, ajustado con los datos de entrenamiento, predice la intención de cada solicitud.
3. **Registro:** cada resultado se apila en un historial y se indexa por ID en dos árboles de búsqueda.
4. **Evaluación:** se miden exactitud, macro-F1 y matriz de confusión sobre un conjunto de prueba reservado.

El motor de IA fue entregado como base. El aporte del equipo son las estructuras de datos, que se conectan al sistema mediante interfaces y se verifican con 7 pruebas automáticas.

| Estructura | Uso en el sistema |
|---|---|
| Arreglo (`ArregloEtiquetas`) | Almacena y valida las etiquetas de intención |
| Lista enlazada (`RepositorioEnlazado`) | Repositorio de muestras: insertar, buscar, eliminar y recorrer |
| Matriz (`MatrizConfusion`) | Matriz de confusión de la evaluación |
| Cola (`ColaInferencia`) | Atiende las solicitudes en orden de llegada |
| Pila (`PilaHistorial`) | Historial de resultados, el último en entrar sale primero |
| ABB (`IndiceAbb`) | Índice por ID con inserción, búsqueda y eliminación |
| AVL (`IndiceAvl`) | Índice por ID balanceado, con altura logarítmica |

**Resultados de la corrida de referencia (semilla 42):** 91.79 % de exactitud y 0.9167 de macro-F1 sobre 280 casos de prueba.

## Tabla de contribución

| Integrante | Usuario GitHub | Aporte principal | Commits | Participación |
|---|---|---|---|---|
| Jhony Laqui | jhonylaqui-dev | TAD y lista enlazada | 6 | 100 % |
| Orcoapaza Ccasa Cristhofer Eddy | Haku-Ar | Arreglo, matriz, cola y pila | 6 | 100 % |
| Yocafry Salcedo Clavijo | Yocafry | ABB, AVL, arquitectura y README | 6 | 100 % |

Los tres integrantes participaron de forma equitativa y completa. El detalle de cada commit puede verificarse en el historial del repositorio con `git log --oneline`.

**Repositorio:** https://github.com/jhonylaqui-dev/ProyectoFinal
