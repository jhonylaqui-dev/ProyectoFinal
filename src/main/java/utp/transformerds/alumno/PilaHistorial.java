package utp.transformerds.alumno;

import utp.transformerds.ds.Estructuras;
import utp.transformerds.ds.Resultado;

/** Pila LIFO con nodos enlazados y una referencia a la cima. */
public final class PilaHistorial implements Estructuras.Pila {
    private static final class Nodo {
        final Resultado resultado;
        final Nodo abajo;
        Nodo(Resultado resultado, Nodo abajo) { this.resultado = resultado; this.abajo = abajo; }
    }

    private Nodo cima;
    private int tamano;

    public void apilar(Resultado resultado) {
        cima = new Nodo(resultado, cima);
        tamano++;
    }

    public Resultado cima() { return cima == null ? null : cima.resultado; }

    public Resultado desapilar() {
        if (cima == null) return null;
        Resultado r = cima.resultado;
        cima = cima.abajo;
        tamano--;
        return r;
    }

    public int cantidad() { return tamano; }
}
