package com.mycompany.simuladoremergencias;

public class ControlSimulacion {
    int activaciones = 0;
    int activas = 0;
    final int MAXIMO = 3;

    public boolean registrarActivacion() {
        if (!puedeGenerar()) return false;
        activaciones++;
        activas++;
        return true;
    }

    public void registrarFinalizacion() {
        if (activas <= 0) {
            throw new IllegalStateException("No hay emergencias activas para finalizar.");
        }
        activas--;
    }

    public boolean puedeGenerar() {
        return activas < MAXIMO;
    }
}

