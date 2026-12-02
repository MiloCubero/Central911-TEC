package com.mycompany.simuladoremergencias;

public class Historial {
    Emergencia inicio, fin, actual;
    int cantidad = 0;
    int posicion = 0;

    public void insertar(Emergencia nuevo) {
        if (nuevo == null) {
            throw new IllegalArgumentException("El registro no puede ser null.");
        }
        if (nuevo.sig != null || nuevo.ant != null) {
            throw new IllegalArgumentException("Este registro ya pertenece a una lista.");
        }
        boolean siguiendoUltimo = actual == fin;
        if (inicio == null) {
            inicio = nuevo;
            fin = nuevo;
            inicio.sig = inicio;
            inicio.ant = inicio;
        } else {
            nuevo.sig = inicio;
            inicio.ant = nuevo;
            fin.sig = nuevo;
            nuevo.ant = fin;
            fin = nuevo;
        }
        cantidad++;
        if (siguiendoUltimo) {
            actual = nuevo;
            posicion = cantidad;
        }
    }

    public Emergencia primero() {
        actual = inicio;
        posicion = cantidad == 0 ? 0 : 1;
        return actual;
    }

    public Emergencia ultimo() {
        actual = fin;
        posicion = cantidad;
        return actual;
    }

    public Emergencia siguiente() {
        if (actual == null) return primero();
        actual = actual.sig;
        posicion = actual == inicio ? 1 : posicion + 1;
        return actual;
    }

    public Emergencia anterior() {
        if (actual == null) return ultimo();
        actual = actual.ant;
        posicion = actual == fin ? cantidad : posicion - 1;
        return actual;
    }
}
