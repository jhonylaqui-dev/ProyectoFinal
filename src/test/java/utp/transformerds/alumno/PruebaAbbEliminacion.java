package utp.transformerds.alumno;

import utp.transformerds.ds.Resultado;
import utp.transformerds.ds.Solicitud;

/** Prueba de IndiceAbb: árbol vacío y eliminación de hoja, un hijo y dos hijos. */
public final class PruebaAbbEliminacion {
    private static void verificar(boolean condicion, String mensaje) {
        if (!condicion) throw new AssertionError(mensaje);
    }

    private static Resultado r(long id) {
        return new Resultado(new Solicitud(id, "texto " + id), new String[]{"a"}, new double[]{1.0}, new String[]{"a"});
    }

    private static void cargar(IndiceAbb abb, long... ids) {
        for (long id : ids) verificar(abb.insertar(r(id)), "insertar " + id);
    }

    private static void verificarOrden(IndiceAbb abb, long... esperado) {
        Resultado[] orden = abb.enOrden();
        verificar(orden.length == esperado.length, "cantidad en orden: " + orden.length);
        for (int i = 0; i < esperado.length; i++) {
            verificar(orden[i].id() == esperado[i], "enOrden posición " + i + ": " + orden[i].id());
        }
    }

    public static void main(String[] args) {
        // Árbol vacío
        var vacio = new IndiceAbb();
        verificar(vacio.cantidad() == 0 && vacio.altura() == 0, "vacío: cantidad y altura");
        verificar(vacio.buscar(1) == null, "vacío: buscar devuelve null");
        verificar(!vacio.eliminar(1), "vacío: eliminar devuelve false");
        verificar(vacio.enOrden().length == 0, "vacío: enOrden sin elementos");

        // Forma: 50 -> (30 -> (20, 40 -> (35)), 70 -> (60, 80))
        var abb = new IndiceAbb();
        cargar(abb, 50, 30, 70, 20, 40, 60, 80, 35);
        verificar(abb.cantidad() == 8, "cantidad inicial");
        verificar(!abb.insertar(r(40)), "ID repetido se rechaza");
        verificar(abb.cantidad() == 8, "repetido no cambia la cantidad");
        verificarOrden(abb, 20, 30, 35, 40, 50, 60, 70, 80);

        // Eliminar una hoja
        verificar(abb.eliminar(20), "eliminar hoja");
        verificar(abb.buscar(20) == null && abb.cantidad() == 7, "hoja eliminada");
        verificarOrden(abb, 30, 35, 40, 50, 60, 70, 80);

        // Eliminar un nodo con un solo hijo (40 tiene solo a 35)
        verificar(abb.eliminar(40), "eliminar nodo con un hijo");
        verificar(abb.buscar(40) == null && abb.buscar(35) != null, "un hijo: 35 se conserva");
        verificarOrden(abb, 30, 35, 50, 60, 70, 80);

        // Eliminar un nodo con dos hijos (70 tiene 60 y 80; sucesor = 80)
        verificar(abb.eliminar(70), "eliminar nodo con dos hijos");
        verificar(abb.buscar(70) == null && abb.buscar(60) != null && abb.buscar(80) != null, "dos hijos: se conservan los demás");
        verificarOrden(abb, 30, 35, 50, 60, 80);

        // Eliminar la raíz (50 tiene dos hijos)
        verificar(abb.eliminar(50), "eliminar raíz");
        verificar(abb.buscar(50) == null && abb.cantidad() == 4, "raíz eliminada");
        verificarOrden(abb, 30, 35, 60, 80);

        // Eliminar un ID que no existe
        verificar(!abb.eliminar(999), "eliminar inexistente devuelve false");
        verificar(abb.cantidad() == 4, "inexistente no cambia la cantidad");

        // Vaciar el árbol por completo
        for (long id : new long[]{30, 35, 60, 80}) verificar(abb.eliminar(id), "vaciar " + id);
        verificar(abb.cantidad() == 0 && abb.altura() == 0 && abb.enOrden().length == 0, "árbol vaciado");

        System.out.println("PruebaAbbEliminacion: OK");
    }
}
