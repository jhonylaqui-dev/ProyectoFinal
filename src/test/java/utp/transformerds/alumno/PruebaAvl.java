package utp.transformerds.alumno;

import utp.transformerds.ds.Resultado;
import utp.transformerds.ds.Solicitud;

/** Prueba de IndiceAvl frente a IndiceAbb con IDs ascendentes. */
public final class PruebaAvl {
    private static void verificar(boolean condicion, String mensaje) {
        if (!condicion) throw new AssertionError(mensaje);
    }

    private static Resultado r(long id) {
        return new Resultado(new Solicitud(id, "texto " + id), new String[]{"a"}, new double[]{1.0}, new String[]{"a"});
    }

    public static void main(String[] args) {
        var abb = new IndiceAbb();
        var avl = new IndiceAvl();
        verificar(avl.altura() == 0 && avl.buscar(1) == null && !avl.eliminar(1) && avl.enOrden().length == 0, "árbol vacío");

        int n = 127;
        for (long id = 1; id <= n; id++) {
            verificar(abb.insertar(r(id)) && avl.insertar(r(id)), "insertar " + id);
        }
        verificar(!avl.insertar(r(5)), "ID repetido se rechaza");
        verificar(abb.altura() == n, "ABB degenera en lista: altura " + abb.altura());
        verificar(avl.altura() == 7, "AVL con 127 IDs tiene altura 7, tiene " + avl.altura());

        Resultado[] orden = avl.enOrden();
        verificar(orden.length == n, "enOrden devuelve todos");
        for (int i = 0; i < n; i++) verificar(orden[i].id() == i + 1, "enOrden ascendente");

        for (long id = 1; id <= 100; id++) verificar(avl.eliminar(id), "eliminar " + id);
        verificar(avl.cantidad() == 27 && avl.buscar(50) == null && avl.buscar(120) != null, "tras eliminar");
        verificar(avl.altura() <= 6, "altura logarítmica tras eliminar: " + avl.altura());
        System.out.println("PruebaAvl: OK");
    }
}
