package utp.transformerds.alumno;

import utp.transformerds.ds.Estructuras;

/** Matriz de confusión. Simple: [real][predicha]. Multi: por clase, columnas TN, FP, FN, TP. */
public final class MatrizConfusion implements Estructuras.Matriz {
    private final int[][] celdas;
    private final boolean multi;

    public MatrizConfusion(int clases, boolean multi) {
        this.celdas = new int[clases][multi ? 4 : clases];
        this.multi = multi;
    }

    public void registrar(int[] reales, int[] predichas) {
        if (!multi) {
            celdas[reales[0]][predichas[0]]++;
            return;
        }
        for (int c = 0; c < celdas.length; c++) {
            boolean real = contiene(reales, c);
            boolean pred = contiene(predichas, c);
            int columna = real ? (pred ? 3 : 2) : (pred ? 1 : 0); // TN, FP, FN, TP
            celdas[c][columna]++;
        }
    }

    private static boolean contiene(int[] a, int valor) {
        for (int x : a) if (x == valor) return true;
        return false;
    }

    public int[][] copia() {
        int[][] c = new int[celdas.length][];
        for (int i = 0; i < celdas.length; i++) c[i] = celdas[i].clone();
        return c;
    }
}
