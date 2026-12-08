package utp.transformerds.alumno;

import utp.transformerds.ds.Resultado;
import utp.transformerds.ds.Solicitud;

/** Prueba de IndiceAvl: las 4 rotaciones al insertar y el rebalanceo tras eliminar. */
public final class PruebaAvlRotaciones {
    private static void verificar(boolean condicion, String mensaje) {
        if (!condicion) throw new AssertionError(mensaje);
    }

    private static Resultado r(long id) {
        return new Resultado(new Solicitud(id, "texto " + id), new String[]{"a"}, new double[]{1.0}, new String[]{"a"});
    }

    private static IndiceAvl con(long... ids) {
        var avl = new IndiceAvl();
        for (long id : ids) verificar(avl.insertar(r(id)), "insertar " + id);
        return avl;
    }

    private static void verificarOrdenado(IndiceAvl avl, int cantidad) {
        Resultado[] orden = avl.enOrden();
        verificar(orden.length == cantidad, "cantidad en orden: " + orden.length);
        for (int i = 1; i < orden.length; i++) {
            verificar(orden[i - 1].id() < orden[i].id(), "enOrden ascendente");
        }
    }

    public static void main(String[] args) {
        // Rotación simple a la derecha (caso izquierda-izquierda)
        var ll = con(30, 20, 10);
        verificar(ll.altura() == 2, "LL: altura " + ll.altura());
        verificarOrdenado(ll, 3);

        // Rotación simple a la izquierda (caso derecha-derecha)
        var rr = con(10, 20, 30);
        verificar(rr.altura() == 2, "RR: altura " + rr.altura());
        verificarOrdenado(rr, 3);

        // Rotación doble izquierda-derecha
        var lr = con(30, 10, 20);
        verificar(lr.altura() == 2, "LR: altura " + lr.altura());
        verificarOrdenado(lr, 3);

        // Rotación doble derecha-izquierda
        var rl = con(10, 30, 20);
        verificar(rl.altura() == 2, "RL: altura " + rl.altura());
        verificarOrdenado(rl, 3);

        // Rotación doble dentro de un árbol más grande
        var grande = con(50, 25, 75, 10, 30, 60, 90, 28);
        verificar(grande.altura() == 4, "grande: altura " + grande.altura());
        verificar(grande.insertar(r(29)), "grande: insertar 29");
        verificar(grande.altura() == 4, "grande tras rotación doble: altura " + grande.altura());
        verificarOrdenado(grande, 9);

        // Rebalanceo tras eliminar con rotación simple: sacar 10 desbalancea la raíz hacia la derecha
        var a = con(50, 25, 75, 10, 60, 90, 95);
        verificar(a.altura() == 4, "rebalanceo simple: altura inicial " + a.altura());
        verificar(a.eliminar(10), "rebalanceo simple: eliminar 10");
        verificar(a.altura() == 3, "rebalanceo simple tras eliminar: altura " + a.altura());
        verificarOrdenado(a, 6);

        // Rebalanceo tras eliminar con rotación doble: sacar 25 deja la raíz inclinada con hijo inclinado al otro lado
        var d = con(50, 25, 75, 60);
        verificar(d.altura() == 3, "rebalanceo doble: altura inicial " + d.altura());
        verificar(d.eliminar(25), "rebalanceo doble: eliminar 25");
        verificar(d.altura() == 2, "rebalanceo doble tras eliminar: altura " + d.altura());
        verificarOrdenado(d, 3);

        // Eliminar la raíz con dos hijos mantiene el balance
        var b = con(40, 20, 60, 10, 30, 50, 70);
        verificar(b.altura() == 3, "raíz: altura inicial");
        verificar(b.eliminar(40), "eliminar raíz");
        verificar(b.buscar(40) == null && b.cantidad() == 6, "raíz eliminada");
        verificar(b.altura() <= 3, "raíz: altura " + b.altura());
        verificarOrdenado(b, 6);

        // Eliminar y reinsertar muchos IDs mantiene la altura logarítmica
        var c = new IndiceAvl();
        for (long id = 1; id <= 255; id++) c.insertar(r(id));
        verificar(c.altura() == 8, "255 IDs: altura " + c.altura());
        for (long id = 1; id <= 255; id += 2) verificar(c.eliminar(id), "eliminar impares " + id);
        verificar(c.cantidad() == 127, "tras eliminar impares");
        verificar(c.altura() <= 9, "altura logarítmica: " + c.altura());
        verificarOrdenado(c, 127);

        System.out.println("PruebaAvlRotaciones: OK");
    }
}
