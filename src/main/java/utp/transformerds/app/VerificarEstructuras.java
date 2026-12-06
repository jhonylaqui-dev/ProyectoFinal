package utp.transformerds.app;

import java.util.Arrays;
import java.util.List;
import utp.transformerds.alumno.Alumno;
import utp.transformerds.data.Muestra;
import utp.transformerds.ds.Estructuras;
import utp.transformerds.ds.Resultado;
import utp.transformerds.ds.Solicitud;

/** Pruebas de contrato por estructura. Reporta cada grupo aunque otro esté pendiente. */
final class VerificarEstructuras {
    private VerificarEstructuras() {}

    private record Prueba(String nombre, Runnable ejecutar) {}

    static boolean ejecutar(String solo) {
        Estructuras ds = new Alumno();
        var pruebas = List.of(
                new Prueba("repo", () -> repo(ds)),
                new Prueba("cola", () -> cola(ds)),
                new Prueba("pila", () -> pila(ds)),
                new Prueba("abb", () -> abb(ds)),
                new Prueba("avl", () -> avl(ds)),
                new Prueba("arreglo", () -> arreglo(ds)),
                new Prueba("matriz", () -> matriz(ds)));
        int n = 0;
        int aprobadas = 0;
        for (Prueba prueba : pruebas) {
            if (!solo.equals("todas") && !solo.equals(prueba.nombre)) {
                continue;
            }
            n++;
            try {
                prueba.ejecutar.run();
                aprobadas++;
                System.out.println("[OK] " + prueba.nombre);
            } catch (RuntimeException | AssertionError e) {
                System.out.println("[PENDIENTE] " + prueba.nombre + " | "
                        + e.getClass().getSimpleName() + " | " + e.getMessage());
            }
        }
        if (n == 0) {
            throw new IllegalArgumentException("--solo admite repo, cola, pila, abb, avl, arreglo o matriz.");
        }
        System.out.println("Estructuras aprobadas: " + aprobadas + "/" + n);
        return n == aprobadas;
    }

    private static void repo(Estructuras ds) {
        var repo = ds.repositorio();
        var a = new Muestra("A", "pon una alarma", new String[]{"alarma"});
        var b = new Muestra("B", "reproduce jazz", new String[]{"musica"});
        var c = new Muestra("C", "cómo está el clima", new String[]{"clima"});
        exigir(repo.estaVacio() && repo.recorrer().length == 0, "Repositorio inicialmente vacío");
        exigir(repo.buscar("A") == null && !repo.eliminar("A"), "ID ausente");
        exigir(repo.insertar(a) && repo.insertar(b) && repo.insertar(c), "Insertar tres IDs nuevos");
        exigir(!repo.insertar(a) && repo.cantidad() == 3, "Un ID duplicado no altera el tamaño");
        exigir(repo.buscar("B") == b, "Buscar por ID");
        var copia = repo.recorrer();
        exigir(Arrays.equals(copia, new Muestra[]{a, b, c}), "Orden de inserción");
        copia[0] = null;
        exigir(repo.recorrer()[0] == a, "El arreglo de recorrido es una copia");
        exigir(repo.eliminar("B") && repo.eliminar("A") && repo.eliminar("C"), "Eliminar medio, primero y último");
        exigir(repo.estaVacio() && repo.insertar(b) && repo.buscar("B") == b, "Reutilizar después de vaciar");
    }

    private static void cola(Estructuras ds) {
        var cola = ds.cola();
        var a = new Solicitud(1, "clima");
        var b = new Solicitud(2, "alarma");
        exigir(cola.frente() == null && cola.desencolar() == null && cola.cantidad() == 0, "Cola vacía");
        cola.encolar(a);
        cola.encolar(b);
        exigir(cola.frente() == a && cola.cantidad() == 2, "Consultar frente conserva la cola");
        exigir(cola.desencolar() == a && cola.desencolar() == b && cola.cantidad() == 0, "FIFO");
        cola.encolar(b);
        exigir(cola.desencolar() == b && cola.frente() == null, "Reutilizar después de vaciar");
    }

    private static void pila(Estructuras ds) {
        var pila = ds.pila();
        var a = resultado(1);
        var b = resultado(2);
        exigir(pila.cima() == null && pila.desapilar() == null && pila.cantidad() == 0, "Pila vacía");
        pila.apilar(a);
        pila.apilar(b);
        exigir(pila.cima() == b && pila.cantidad() == 2, "Consultar cima conserva la pila");
        exigir(pila.desapilar() == b && pila.desapilar() == a && pila.cantidad() == 0, "LIFO");
        pila.apilar(a);
        exigir(pila.desapilar() == a && pila.cima() == null, "Reutilizar después de vaciar");
    }

    private static void abb(Estructuras ds) {
        var arbol = ds.abb();
        exigir(arbol.altura() == 0 && arbol.enOrden().length == 0, "Altura y recorrido de árbol vacío");
        for (long id : new long[]{4, 2, 6, 1, 3, 5, 7}) {
            exigir(arbol.insertar(resultado(id)), "Insertar ID " + id);
        }
        var existente = arbol.buscar(6);
        exigir(existente != null && !arbol.insertar(resultado(6)) && arbol.buscar(6) == existente,
                "Duplicado conserva el resultado original");
        exigir(arbol.cantidad() == 7 && arbol.altura() == 3, "Tamaño y altura del ABB");
        exigir(ids(arbol).equals("[1, 2, 3, 4, 5, 6, 7]"), "Recorrido inorden");
        exigir(arbol.eliminar(4) && arbol.buscar(4) == null, "Eliminar raíz con dos hijos");
        exigir(arbol.eliminar(1) && arbol.eliminar(2) && !arbol.eliminar(99), "Eliminar hoja e hijo único");
        exigir(ids(arbol).equals("[3, 5, 6, 7]") && arbol.cantidad() == 4, "Índice tras borrados");

        var cadena = ds.abb();
        for (int i = 1; i <= 10; i++) {
            cadena.insertar(resultado(i));
        }
        exigir(cadena.altura() == 10, "La inserción ascendente degenera el ABB sin balanceo");
    }

    private static void avl(Estructuras ds) {
        for (int[] secuencia : new int[][]{{3, 2, 1}, {1, 2, 3}, {3, 1, 2}, {1, 3, 2}}) {
            var tres = ds.avl();
            exigir(tres.altura() == 0, "Altura de AVL vacío");
            for (int id : secuencia) {
                exigir(tres.insertar(resultado(id)), "Insertar ID " + id);
            }
            exigir(tres.altura() == 2 && ids(tres).equals("[1, 2, 3]"),
                    "Rotación para " + Arrays.toString(secuencia));
            exigir(tres.eliminar(2) && ids(tres).equals("[1, 3]"), "Eliminar raíz de AVL");
        }

        var arbol = ds.avl();
        for (int i = 1; i <= 127; i++) {
            exigir(arbol.insertar(resultado(i)), "Insertar ascendente ID " + i);
        }
        var existente = arbol.buscar(126);
        exigir(arbol.cantidad() == 127 && arbol.altura() <= 9 && arbol.altura() >= 7, "Altura logarítmica");
        exigir(existente != null && !arbol.insertar(resultado(126)) && arbol.buscar(126) == existente,
                "Duplicado conserva el resultado original");
        for (int i = 1; i <= 110; i++) {
            exigir(arbol.eliminar(i) && arbol.buscar(i) == null, "Borrado ID " + i);
        }
        var restantes = arbol.enOrden();
        exigir(arbol.cantidad() == 17 && restantes.length == 17 && arbol.altura() == 5,
                "Árbol balanceado tras borrados sucesivos");
        for (int i = 0; i < restantes.length; i++) {
            exigir(restantes[i].id() == 111 + i, "Orden correcto después de eliminar");
        }
        for (int i = 111; i <= 127; i++) {
            exigir(arbol.eliminar(i), "Eliminar los resultados restantes");
        }
        exigir(arbol.altura() == 0 && arbol.cantidad() == 0 && !arbol.eliminar(1), "AVL nuevamente vacío");
    }

    private static void arreglo(Estructuras ds) {
        var codificador = ds.etiquetas();
        String[] clases = {"alarma", "clima", "musica"};
        exigir(Arrays.equals(codificador.codificar(clases, new String[]{"musica", "alarma"}), new int[]{2, 0}),
                "Conservar orden y usar índices desde cero");
        exigir(codificador.codificar(clases, new String[0]).length == 0, "Arreglo vacío");
        exigirInvalida(() -> codificador.codificar(clases, new String[]{"desconocida"}));
        exigirInvalida(() -> codificador.codificar(clases, new String[]{"clima", "clima"}));
    }

    private static void matriz(Estructuras ds) {
        var simple = ds.matriz(2, false);
        simple.registrar(new int[]{0}, new int[]{1});
        simple.registrar(new int[]{0}, new int[]{1});
        simple.registrar(new int[]{1}, new int[]{1});
        var copia = simple.copia();
        exigir(Arrays.deepEquals(copia, new int[][]{{0, 2}, {0, 1}}), "Filas reales y columnas predichas");
        copia[0][1] = -1;
        exigir(simple.copia()[0][1] == 2, "La matriz se devuelve como copia profunda");

        var multi = ds.matriz(3, true);
        multi.registrar(new int[]{0, 2}, new int[]{0, 1});
        multi.registrar(new int[]{1}, new int[0]);
        exigir(Arrays.deepEquals(multi.copia(), new int[][]{{1, 0, 0, 1}, {0, 1, 1, 0}, {1, 0, 1, 0}}),
                "Multietiqueta: TN, FP, FN y TP por clase");
    }

    private static Resultado resultado(long id) {
        return new Resultado(new Solicitud(id, "texto " + id), new String[]{"clima"},
                new double[]{1}, new String[]{"clima"});
    }

    private static String ids(Estructuras.Indice arbol) {
        return Arrays.toString(Arrays.stream(arbol.enOrden()).mapToLong(Resultado::id).toArray());
    }

    private static void exigir(boolean condicion, String mensaje) {
        if (!condicion) {
            throw new AssertionError(mensaje);
        }
    }

    private static void exigirInvalida(Runnable operacion) {
        try {
            operacion.run();
        } catch (IllegalArgumentException esperada) {
            return;
        }
        throw new AssertionError("Etiqueta desconocida o duplicada debe lanzar IllegalArgumentException");
    }
}
