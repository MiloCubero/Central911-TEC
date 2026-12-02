package com.mycompany.simuladoremergencias;

import java.util.Random;

public class SimuladorCiudad {
    Grafo grafo;
    Sede[] sedes;
    Random random;


    public SimuladorCiudad(Random random) {
        this.random = random;
        this.grafo = Grafo.crearCiudad(random);
        generarSedes();
    }

    // Constructor adicional usado en las pruebas de rutas.
    public SimuladorCiudad(Grafo grafo, Sede[] sedes, Random random) {
        this.grafo = grafo;
        this.sedes = sedes;
        this.random = random;
    }

    public void generarSedes() {
        int sedesPorTipo = 3;
        String[] tipos = {Sede.HOSPITAL, Sede.BOMBEROS, Sede.POLICIA};
        sedes = new Sede[tipos.length * sedesPorTipo];
        boolean[] ocupado = new boolean[grafo.cantidad];
        int posicion = 0;
        for (int t = 0; t < tipos.length; t++) {
            for (int i = 1; i <= sedesPorTipo; i++) {
                int v;
                do {
                    v = random.nextInt(grafo.cantidad);
                } while (ocupado[v]);
                ocupado[v] = true;
                sedes[posicion] = new Sede(i, tipos[t], grafo.vertices[v]);
                posicion++;
            }
        }
    }

    public Vertice puntoEmergencia(Emergencia[] anteriores, int cantidadAnteriores) {
        boolean[] ocupado = new boolean[grafo.cantidad];
        for (Sede sede : sedes) {
            ocupado[sede.ubicacion.id - 1] = true;
        }
        for (int i = 0; i < cantidadAnteriores; i++) {
            if (anteriores[i] != null) {
                ocupado[anteriores[i].ubicacion.id - 1] = true;
            }
        }
        int opciones = 0;
        for (int i = 0; i < ocupado.length; i++) {
            if (!ocupado[i]) opciones++;
        }
        if (opciones == 0) return null;
        int elegido = random.nextInt(opciones);
        for (int i = 0; i < ocupado.length; i++) {
            if (!ocupado[i]) {
                if (elegido == 0) return grafo.vertices[i];
                elegido--;
            }
        }
        return null;
    }

    public String tipoEmergencia() {
        String[] tipos = {"ACCIDENTE", "INCENDIO", "ASALTO"};
        return tipos[random.nextInt(tipos.length)];
    }

    // Ruta calculada desde cada sede compatible HASTA la emergencia.
    public SeleccionSede buscarSalida(String tipoEmergencia, Vertice incidente) {
        String compatible = Sede.tipoServicio(tipoEmergencia);
        SeleccionSede mejor = null;
        for (Sede sede : sedes) {
            if (sede.tipo.equals(compatible)) {
                Ruta ruta = grafo.caminoMinimo(sede.ubicacion, incidente);
                if (ruta.existe && (mejor == null || ruta.costo < mejor.ruta.costo)) {
                    mejor = new SeleccionSede(sede, ruta);
                }
            }
        }
        return mejor;
    }

    // Ruta recalculada desde la emergencia HASTA cada sede compatible.
    public SeleccionSede buscarRegreso(String tipoEmergencia, Vertice incidente) {
        String compatible = Sede.tipoServicio(tipoEmergencia);
        SeleccionSede mejor = null;
        for (Sede sede : sedes) {
            if (sede.tipo.equals(compatible)) {
                Ruta ruta = grafo.caminoMinimo(incidente, sede.ubicacion);
                if (ruta.existe && (mejor == null || ruta.costo < mejor.ruta.costo)) {
                    mejor = new SeleccionSede(sede, ruta);
                }
            }
        }
        return mejor;
    }
}
