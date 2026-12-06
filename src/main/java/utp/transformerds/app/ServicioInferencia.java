package utp.transformerds.app;

import java.util.Arrays;
import java.util.Locale;
import java.util.stream.IntStream;
import utp.transformerds.ai.Clasificador;
import utp.transformerds.ai.Evaluacion;
import utp.transformerds.ds.Estructuras;
import utp.transformerds.ds.Resultado;
import utp.transformerds.ds.Solicitud;

/** La cola, la pila y los dos árboles reciben trabajo real de la consola. */
final class ServicioInferencia {
    private final Clasificador modelo;
    private final Estructuras.Cola cola;
    private final Estructuras.Pila historial;
    private final Estructuras.Indice abb;
    private final Estructuras.Indice avl;
    private long siguiente = 1;

    ServicioInferencia(Clasificador modelo, Estructuras ds) {
        this.modelo = modelo;
        cola = ds.cola();
        historial = ds.pila();
        abb = ds.abb();
        avl = ds.avl();
    }

    long encolar(String texto) {
        cola.encolar(new Solicitud(siguiente, texto));
        return siguiente++;
    }

    Resultado procesar() {
        Solicitud solicitud = cola.frente();
        if (solicitud == null) {
            return null;
        }
        Resultado resultado = predecir(modelo, solicitud);
        if (!abb.insertar(resultado)) {
            throw new IllegalStateException("El ABB rechazó un resultado nuevo.");
        }
        if (!avl.insertar(resultado)) {
            abb.eliminar(resultado.id());
            throw new IllegalStateException("El AVL rechazó un resultado nuevo.");
        }
        historial.apilar(resultado);
        cola.desencolar();
        return resultado;
    }

    Resultado buscar(long id) {
        Resultado resultado = avl.buscar(id);
        if (resultado != abb.buscar(id)) {
            throw new IllegalStateException("El ABB y el AVL deben devolver el mismo resultado por ID.");
        }
        return resultado;
    }

    boolean eliminar(long id) {
        Resultado resultado = buscar(id);
        if (resultado == null) {
            return false;
        }
        if (!abb.eliminar(id)) {
            throw new IllegalStateException("El ABB no pudo eliminar un resultado existente.");
        }
        if (!avl.eliminar(id)) {
            abb.insertar(resultado);
            throw new IllegalStateException("El AVL no pudo eliminar un resultado existente.");
        }
        return true;
    }

    Resultado ultimo() { return historial.cima(); }
    Resultado desapilar() { return historial.desapilar(); }
    Solicitud frente() { return cola.frente(); }
    Resultado[] enOrden() { return avl.enOrden(); }

    String estado() {
        return "Pendientes " + cola.cantidad() + " | historial " + historial.cantidad()
                + " | ABB " + abb.cantidad() + " (altura " + altura(abb) + ")"
                + " | AVL " + avl.cantidad() + " (altura " + altura(avl) + ")";
    }

    private static String altura(Estructuras.Indice arbol) {
        int altura = arbol.altura();
        return altura < 0 ? "s/d" : Integer.toString(altura);
    }

    static Resultado predecir(Clasificador modelo, Solicitud solicitud) {
        var salida = modelo.predecir(solicitud.texto());
        String[] clases = modelo.clases();
        return new Resultado(solicitud, clases, salida.probabilidades(), Evaluacion.nombres(clases, salida.indices()));
    }

    static void mostrar(Resultado resultado) {
        if (resultado == null) {
            System.out.println("Sin resultado.");
            return;
        }
        String etiquetas = String.join(" | ", resultado.etiquetas());
        String[] clases = resultado.clases();
        double[] p = resultado.probabilidades();
        Integer[] orden = IntStream.range(0, p.length).boxed().toArray(Integer[]::new);
        Arrays.sort(orden, (a, b) -> Double.compare(p[b], p[a]));
        System.out.printf("#%d %s -> %s%n", resultado.id(), resultado.solicitud().texto(),
                etiquetas.isEmpty() ? "sin etiquetas sobre el umbral" : etiquetas);
        for (int i = 0; i < Math.min(3, orden.length); i++) {
            int indice = orden[i];
            System.out.printf(Locale.ROOT, "  %-18s %.4f%n", clases[indice], p[indice]);
        }
    }
}
