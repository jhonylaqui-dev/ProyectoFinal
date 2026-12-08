package utp.transformerds.alumno;

import utp.transformerds.ds.Resultado;
import utp.transformerds.ds.Solicitud;

/** Prueba de IndiceAbb: árbol vacío, orden y eliminación de hoja, un hijo, dos hijos y raíz. */
public final class PruebaAbb {
    private static void verificar(boolean condicion, String mensaje) {
        if (!condicion) throw new AssertionError(mensaje);
    }

    private static Resultado r(long id) {
        return new Resultado(new Solicitud(id, "texto " + id), new String[]{"a"}, new double[]{1.0}, new String[]{"a"});
    }

    private static boolean ordenado(Resultado[] v, long... esperado) {
        if (v.length != esperado.length) return false;
        for (int i = 0; i < v.length; i++) if (v[i].id() != esperado[i]) return false;
        return true;
    }

    public static void main(String[] args) {
        var abb = new IndiceAbb();
        verificar(abb.altura() == 0 && abb.cantidad() == 0, "inicia vacío");
        verificar(abb.buscar(1) == null && !abb.eliminar(1) && abb.enOrden().length == 0, "operaciones sobre árbol vacío");

        // Inserción desordenada: la forma es 50 -> (30 -> 20, 40) y (70 -> 60, 80)
        long[] ids = {50, 30, 70, 20, 40, 60, 80};
        for (long id : ids) verificar(abb.insertar(r(id)), "insertar " + id);
        verificar(!abb.insertar(r(40)), "ID repetido se rechaza");
        verificar(abb.cantidad() == 7 && abb.altura() == 3, "7 nodos balanceados a mano tienen altura 3");
        verificar(ordenado(abb.enOrden(), 20, 30, 40, 50, 60, 70, 80), "enOrden sale ascendente");
        verificar(abb.buscar(60) != null && abb.buscar(65) == null, "buscar existente y ausente");

        verificar(abb.eliminar(20), "eliminar hoja");
        verificar(ordenado(abb.enOrden(), 30, 40, 50, 60, 70, 80), "tras eliminar hoja");

        verificar(abb.eliminar(30), "eliminar nodo con un hijo");
        verificar(ordenado(abb.enOrden(), 40, 50, 60, 70, 80), "tras eliminar nodo con un hijo");

        verificar(abb.eliminar(70), "eliminar nodo con dos hijos");
        verificar(ordenado(abb.enOrden(), 40, 50, 60, 80), "tras eliminar nodo con dos hijos");

        verificar(abb.eliminar(50), "eliminar la raíz");
        verificar(ordenado(abb.enOrden(), 40, 60, 80) && abb.buscar(50) == null, "tras eliminar la raíz");
        verificar(!abb.eliminar(50) && abb.cantidad() == 3, "eliminar ausente devuelve false");

        System.out.println("PruebaAbb: OK");
    }
}
