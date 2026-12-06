package utp.transformerds.alumno;

import utp.transformerds.data.Muestra;

/** Prueba de RepositorioEnlazado: lista vacía y borrado de primero, medio y último. */
public final class PruebaLista {
    private static void verificar(boolean condicion, String mensaje) {
        if (!condicion) throw new AssertionError(mensaje);
    }

    private static Muestra m(String id) {
        return new Muestra(id, "texto " + id, new String[]{"alarm_set"});
    }

    public static void main(String[] args) {
        var lista = new RepositorioEnlazado();
        verificar(lista.estaVacio() && lista.cantidad() == 0, "debe iniciar vacía");
        verificar(lista.buscar("a") == null, "buscar en vacía devuelve null");
        verificar(!lista.eliminar("a"), "eliminar en vacía devuelve false");
        verificar(lista.recorrer().length == 0, "recorrer vacía devuelve arreglo de largo 0");

        verificar(lista.insertar(m("a")) && lista.insertar(m("b")) && lista.insertar(m("c")) && lista.insertar(m("d")), "insertar 4");
        verificar(!lista.insertar(m("b")), "ID repetido se rechaza");
        verificar(lista.cantidad() == 4, "cantidad 4");

        verificar(lista.eliminar("a"), "eliminar primero");
        verificar(lista.eliminar("c"), "eliminar del medio");
        verificar(lista.eliminar("d"), "eliminar último");
        verificar(!lista.eliminar("d"), "eliminar ID ausente devuelve false");
        Muestra[] resto = lista.recorrer();
        verificar(resto.length == 1 && resto[0].id().equals("b"), "queda solo b");

        verificar(lista.insertar(m("e")), "insertar tras borrar la cola");
        Muestra[] orden = lista.recorrer();
        verificar(orden.length == 2 && orden[0].id().equals("b") && orden[1].id().equals("e"), "orden de inserción");
        verificar(lista.eliminar("b") && lista.eliminar("e") && lista.estaVacio(), "vaciar la lista");
        verificar(lista.insertar(m("z")) && lista.recorrer().length == 1, "reutilizable tras vaciarse");
        System.out.println("PruebaLista: OK");
    }
}
