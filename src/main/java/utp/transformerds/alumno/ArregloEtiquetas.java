package utp.transformerds.alumno;

import utp.transformerds.ds.Estructuras;

/** Traduce etiquetas de texto a índices según el orden del arreglo de clases. */
public final class ArregloEtiquetas implements Estructuras.Etiquetas {
    public int[] codificar(String[] clases, String[] etiquetas) {
        int[] indices = new int[etiquetas.length];
        for (int i = 0; i < etiquetas.length; i++) {
            int pos = -1;
            for (int j = 0; j < clases.length; j++) {
                if (clases[j].equals(etiquetas[i])) { pos = j; break; }
            }
            if (pos == -1) {
                throw new IllegalArgumentException("Etiqueta desconocida: " + etiquetas[i]);
            }
            for (int k = 0; k < i; k++) {
                if (indices[k] == pos) {
                    throw new IllegalArgumentException("Etiqueta repetida: " + etiquetas[i]);
                }
            }
            indices[i] = pos;
        }
        return indices;
    }
}
