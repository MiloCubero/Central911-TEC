package com.mycompany.simuladoremergencias;

public class Vertice {
    int id;
    String nombre;
    int columna, fila;
    double mapaX,mapaY;
    Vertice sig, ant;
    Arco inicioArcos, finArcos;

    public Vertice(int id, int columna, int fila) {
        this.id = id;
        this.nombre = "V" + id;
        this.columna = columna;
        this.fila = fila;
        mapaX=columna;mapaY=fila;
        this.sig = this.ant = null;
        this.inicioArcos = this.finArcos = null;
    }
}
