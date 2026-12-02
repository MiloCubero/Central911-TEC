package com.mycompany.simuladoremergencias;

public class Ruta {
    Vertice[] puntos;
    int costo;
    boolean existe;

    public Ruta(Vertice[] puntos, int costo, boolean existe) {
        this.puntos = puntos;
        this.costo = costo;
        this.existe = existe;
    }

    public static Ruta noExiste() {
        return new Ruta(new Vertice[0], Integer.MAX_VALUE, false);
    }

    public String describir() {
        if (!existe) {
            return "Sin ruta disponible";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < puntos.length; i++) {
            if (i > 0) {
                sb.append(" -> ");
            }
            sb.append(puntos[i].nombre);
        }
        return sb.toString();
    }
}
