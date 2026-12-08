package utp.transformerds.alumno;

/** Prueba de ArregloEtiquetas: orden de clases, etiqueta desconocida, repetida y vacía. */
public final class PruebaArregloEtiquetas {
    private static void verificar(boolean condicion, String mensaje) {
        if (!condicion) throw new AssertionError(mensaje);
    }

    private static boolean lanza(Runnable r) {
        try { r.run(); return false; } catch (IllegalArgumentException e) { return true; }
    }

    public static void main(String[] args) {
        var arr = new ArregloEtiquetas();
        String[] clases = {"alarm_set", "calendar_set", "play_music"};

        int[] uno = arr.codificar(clases, new String[]{"play_music"});
        verificar(uno.length == 1 && uno[0] == 2, "play_music es el índice 2");

        int[] varias = arr.codificar(clases, new String[]{"calendar_set", "alarm_set"});
        verificar(varias[0] == 1 && varias[1] == 0, "respeta el orden de las etiquetas dadas");

        verificar(arr.codificar(clases, new String[]{}).length == 0, "sin etiquetas devuelve arreglo vacío");

        verificar(lanza(() -> arr.codificar(clases, new String[]{"weather_query"})), "etiqueta desconocida lanza excepción");
        verificar(lanza(() -> arr.codificar(clases, new String[]{"alarm_set", "alarm_set"})), "etiqueta repetida lanza excepción");
        verificar(lanza(() -> arr.codificar(new String[]{}, new String[]{"alarm_set"})), "sin clases toda etiqueta es desconocida");

        System.out.println("PruebaArregloEtiquetas: OK");
    }
}
