package utp.transformerds.alumno;

import utp.transformerds.ds.Resultado;
import utp.transformerds.ds.Solicitud;

/** Prueba de ColaInferencia y PilaHistorial: casos vacíos y orden FIFO/LIFO. */
public final class PruebaColaPila {
    private static void verificar(boolean condicion, String mensaje) {
        if (!condicion) throw new AssertionError(mensaje);
    }

    private static Resultado r(long id) {
        return new Resultado(new Solicitud(id, "texto " + id), new String[]{"a"}, new double[]{1.0}, new String[]{"a"});
    }

    public static void main(String[] args) {
        var cola = new ColaInferencia();
        verificar(cola.frente() == null && cola.desencolar() == null && cola.cantidad() == 0, "cola vacía");
        cola.encolar(new Solicitud(1, "uno"));
        cola.encolar(new Solicitud(2, "dos"));
        cola.encolar(new Solicitud(3, "tres"));
        verificar(cola.frente().id() == 1 && cola.cantidad() == 3, "frente es el primero");
        verificar(cola.desencolar().id() == 1 && cola.desencolar().id() == 2, "orden FIFO");
        verificar(cola.desencolar().id() == 3 && cola.desencolar() == null, "se vacía");
        cola.encolar(new Solicitud(4, "cuatro"));
        verificar(cola.frente().id() == 4 && cola.cantidad() == 1, "reutilizable tras vaciarse");

        var pila = new PilaHistorial();
        verificar(pila.cima() == null && pila.desapilar() == null && pila.cantidad() == 0, "pila vacía");
        pila.apilar(r(1));
        pila.apilar(r(2));
        pila.apilar(r(3));
        verificar(pila.cima().id() == 3 && pila.cantidad() == 3, "cima es el último");
        verificar(pila.desapilar().id() == 3 && pila.desapilar().id() == 2, "orden LIFO");
        verificar(pila.desapilar().id() == 1 && pila.desapilar() == null, "se vacía");
        System.out.println("PruebaColaPila: OK");
    }
}
