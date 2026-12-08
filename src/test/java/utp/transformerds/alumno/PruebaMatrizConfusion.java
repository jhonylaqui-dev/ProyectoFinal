package utp.transformerds.alumno;

/** Prueba de MatrizConfusion: modo simple, modo multi y copia independiente. */
public final class PruebaMatrizConfusion {
    private static void verificar(boolean condicion, String mensaje) {
        if (!condicion) throw new AssertionError(mensaje);
    }

    public static void main(String[] args) {
        // Modo simple: [real][predicha]
        var simple = new MatrizConfusion(3, false);
        int[][] vacia = simple.copia();
        verificar(vacia.length == 3 && vacia[0].length == 3, "simple es K x K");
        verificar(vacia[0][0] == 0 && vacia[2][2] == 0, "inicia en ceros");

        simple.registrar(new int[]{0}, new int[]{0});
        simple.registrar(new int[]{0}, new int[]{0});
        simple.registrar(new int[]{1}, new int[]{2});
        int[][] s = simple.copia();
        verificar(s[0][0] == 2, "dos aciertos de la clase 0");
        verificar(s[1][2] == 1, "real 1 predicha 2 cuenta como error");
        verificar(s[2][1] == 0, "la celda opuesta no cambia");

        // Copia independiente
        s[0][0] = 99;
        verificar(simple.copia()[0][0] == 2, "modificar la copia no altera la matriz");

        // Modo multi: columnas TN, FP, FN, TP por clase
        var multi = new MatrizConfusion(3, true);
        int[][] m0 = multi.copia();
        verificar(m0.length == 3 && m0[0].length == 4, "multi es K x 4");

        multi.registrar(new int[]{0, 1}, new int[]{1, 2});
        int[][] m = multi.copia();
        verificar(m[0][2] == 1, "clase 0: real y no predicha es FN");
        verificar(m[1][3] == 1, "clase 1: real y predicha es TP");
        verificar(m[2][1] == 1, "clase 2: no real y predicha es FP");

        var otra = new MatrizConfusion(2, true);
        otra.registrar(new int[]{}, new int[]{});
        int[][] o = otra.copia();
        verificar(o[0][0] == 1 && o[1][0] == 1, "sin etiquetas todo es TN");

        System.out.println("PruebaMatrizConfusion: OK");
    }
}
