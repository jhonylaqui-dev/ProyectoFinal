package utp.transformerds.alumno;

import utp.transformerds.ds.Estructuras;
import utp.transformerds.ds.Resultado;

/** Árbol AVL por ID de resultado: mantiene alturas y balance |b| <= 1. */
public final class IndiceAvl implements Estructuras.Indice {
    private static final class Nodo {
        Resultado resultado;
        Nodo izq, der;
        int altura = 1;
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
        return balancear(n);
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
            n.resultado = sucesor.resultado;
            n.der = eliminar(n.der, sucesor.resultado.id());
        }
        return balancear(n);
    }

    private static int alt(Nodo n) { return n == null ? 0 : n.altura; }

    private static void actualizar(Nodo n) { n.altura = 1 + Math.max(alt(n.izq), alt(n.der)); }

    private static int balance(Nodo n) { return alt(n.izq) - alt(n.der); }

    private static Nodo rotarDerecha(Nodo y) {
        Nodo x = y.izq;
        y.izq = x.der;
        x.der = y;
        actualizar(y);
        actualizar(x);
        return x;
    }

    private static Nodo rotarIzquierda(Nodo x) {
        Nodo y = x.der;
        x.der = y.izq;
        y.izq = x;
        actualizar(x);
        actualizar(y);
        return y;
    }

    private static Nodo balancear(Nodo n) {
        actualizar(n);
        int b = balance(n);
        if (b > 1) {
            if (balance(n.izq) < 0) n.izq = rotarIzquierda(n.izq);
            return rotarDerecha(n);
        }
        if (b < -1) {
            if (balance(n.der) > 0) n.der = rotarDerecha(n.der);
            return rotarIzquierda(n);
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

    public int altura() { return alt(raiz); }
}
