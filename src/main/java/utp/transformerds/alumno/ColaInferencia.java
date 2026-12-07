package utp.transformerds.alumno;

import utp.transformerds.ds.Estructuras;
import utp.transformerds.ds.Solicitud;

/** Cola FIFO con nodos enlazados, referencias al frente y al final. */
public final class ColaInferencia implements Estructuras.Cola {
    private static final class Nodo {
        final Solicitud solicitud;
        Nodo siguiente;
        Nodo(Solicitud solicitud) { this.solicitud = solicitud; }
    }

    private Nodo frente, fin;
    private int tamano;

    public void encolar(Solicitud solicitud) {
        Nodo nuevo = new Nodo(solicitud);
        if (fin == null) frente = nuevo;
        else fin.siguiente = nuevo;
        fin = nuevo;
        tamano++;
    }

    public Solicitud frente() { return frente == null ? null : frente.solicitud; }

    public Solicitud desencolar() {
        if (frente == null) return null;
        Solicitud s = frente.solicitud;
        frente = frente.siguiente;
        if (frente == null) fin = null;
        tamano--;
        return s;
    }

    public int cantidad() { return tamano; }
}
