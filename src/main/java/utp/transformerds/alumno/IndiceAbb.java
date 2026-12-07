package utp.transformerds.alumno;

import utp.transformerds.ds.Estructuras;
import utp.transformerds.ds.Resultado;

/** Árbol binario de búsqueda por ID de resultado (sin balanceo). */
public final class IndiceAbb implements Estructuras.Indice {
    private static final class Nodo {
        final Resultado resultado;
        Nodo izq, der;
        Nodo(Resultado resultado) { this.resultado = resultado; }
    }

    private Nodo raiz;
    private int tamano;

    public boolean insertar(Resultado resultado) {
        if (buscar(resultado.id()) != null) return false;
        raiz = insertar(raiz, resultado);
        tamano++;
        return true;
    }

    private Nodo insertar(Nodo n, Resultado r) {
        if (n == null) return new Nodo(r);
        if (r.id() < n.resultado.id()) n.izq = insertar(n.izq, r);
        else n.der = insertar(n.der, r);
        return n;
    }

    public Resultado buscar(long id) {
        Nodo n = raiz;
        while (n != null) {
            if (id == n.resultado.id()) return n.resultado;
            n = id < n.resultado.id() ? n.izq : n.der;
        }
        return null;
    }

    public boolean eliminar(long id) {
        if (buscar(id) == null) return false;
        raiz = eliminar(raiz, id);
        tamano--;
        return true;
    }

    private Nodo eliminar(Nodo n, long id) {
        if (id < n.resultado.id()) {
            n.izq = eliminar(n.izq, id);
        } else if (id > n.resultado.id()) {
            n.der = eliminar(n.der, id);
        } else {
            if (n.izq == null) return n.der;
            if (n.der == null) return n.izq;
            Nodo sucesor = n.der;
            while (sucesor.izq != null) sucesor = sucesor.izq;
            Nodo nuevo = new Nodo(sucesor.resultado);
            nuevo.izq = n.izq;
            nuevo.der = eliminar(n.der, sucesor.resultado.id());
            return nuevo;
        }
        return n;
    }

    public Resultado[] enOrden() {
        Resultado[] salida = new Resultado[tamano];
        llenar(raiz, salida, new int[]{0});
        return salida;
    }

    private void llenar(Nodo n, Resultado[] salida, int[] pos) {
        if (n == null) return;
        llenar(n.izq, salida, pos);
        salida[pos[0]++] = n.resultado;
        llenar(n.der, salida, pos);
    }

    public int cantidad() { return tamano; }

    public int altura() { return altura(raiz); }

    private int altura(Nodo n) {
        return n == null ? 0 : 1 + Math.max(altura(n.izq), altura(n.der));
    }
}
