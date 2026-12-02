package com.mycompany.simuladoremergencias;

import java.awt.Color;

public class Sede {
    public static final String HOSPITAL = "HOSPITAL";
    public static final String BOMBEROS = "BOMBEROS";
    public static final String POLICIA = "POLICIA";

    int id;
    String tipo;
    Vertice ubicacion;
    String nombre;

    public Sede(int id, String tipo, Vertice ubicacion) {
        this.id = id;
        this.tipo = tipo;
        this.ubicacion = ubicacion;
        String inicial;
        if (tipo.equals(HOSPITAL)) {
            inicial = "H";
        } else if (tipo.equals(BOMBEROS)) {
            inicial = "B";
        } else {
            inicial = "P";
        }
        this.nombre = inicial + id;
    }

    public static Color color(String tipo) {
        if (HOSPITAL.equals(tipo) || "ACCIDENTE".equals(tipo)) {
            return Tema.VERDE;
        }
        if (BOMBEROS.equals(tipo) || "INCENDIO".equals(tipo)) {
            return Tema.ROJO;
        }
        return Tema.AZUL;
    }

    public static String tipoServicio(String emergencia) {
        if ("ACCIDENTE".equals(emergencia)) return HOSPITAL;
        if ("INCENDIO".equals(emergencia)) return BOMBEROS;
        return POLICIA;
    }

    public static String nombreUnidad(String emergencia) {
        if ("ACCIDENTE".equals(emergencia)) return "Ambulancia";
        if ("INCENDIO".equals(emergencia)) return "Camión de bomberos";
        return "Patrulla";
    }
}
