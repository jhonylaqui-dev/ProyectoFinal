package utp.transformerds.alumno;

import utp.transformerds.data.Muestra;
import utp.transformerds.ds.Estructuras;

/** Lista simplemente enlazada con cabeza y cola. Conserva el orden de inserción. */
public final class RepositorioEnlazado implements Estructuras.Repositorio {
    private static final class Nodo {
        final Muestra muestra;
        Nodo siguiente;
        Nodo(Muestra muestra) { this.muestra = muestra; }
    }

    private Nodo cabeza, cola;
    private int tamano;

    public boolean insertar(Muestra muestra) {
        if (buscar(muestra.id()) != null) return false;
        Nodo nuevo = new Nodo(muestra);
        if (cola == null) cabeza = nuevo;
        else cola.siguiente = nuevo;
        cola = nuevo;
        tamano++;
        return true;
    }

    public Muestra buscar(String id) {
        for (Nodo n = cabeza; n != null; n = n.siguiente) {
            if (n.muestra.id().equals(id)) return n.muestra;
        }
        return null;
    }

    public boolean eliminar(String id) {
        Nodo anterior = null;
        for (Nodo n = cabeza; n != null; anterior = n, n = n.siguiente) {
            if (n.muestra.id().equals(id)) {
                if (anterior == null) cabeza = n.siguiente;
                else anterior.siguiente = n.siguiente;
                if (n == cola) cola = anterior;
                tamano--;
                return true;
            }
        }
        return false;
    }

    public int cantidad() { return tamano; }

    public Muestra[] recorrer() {
        Muestra[] salida = new Muestra[tamano];
        int i = 0;
        for (Nodo n = cabeza; n != null; n = n.siguiente) salida[i++] = n.muestra;
        return salida;
    }
}
