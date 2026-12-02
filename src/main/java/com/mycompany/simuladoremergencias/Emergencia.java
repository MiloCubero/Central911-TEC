package com.mycompany.simuladoremergencias;

public class Emergencia {
    int id;
    String tipo;
    Vertice ubicacion;
    Sede sedeSalida;
    Sede sedeRegreso;
    Ruta rutaIda;
    Ruta rutaRegreso;
    String estado;
    double posX, posY;
    double progreso;
    double angulo; // Orientacion de la unidad, incluidas las diagonales.
    boolean mostrarUnidad;
    long llegadaBaseNanos;
    long creadaNanos=System.nanoTime();
    int segundosParaSalir; // Cuenta regresiva visible durante el despacho.
    Emergencia sig, ant;

    public Emergencia(int id, String tipo, Vertice ubicacion) {
        this.id = id;
        this.tipo = tipo;
        this.ubicacion = ubicacion;
        this.estado = "GENERADA";
        this.posX = ubicacion.mapaX;
        this.posY = ubicacion.mapaY;
        this.sig = this.ant = null;
    }

    String nombreTipo() {
        return tipo.charAt(0) + tipo.substring(1).toLowerCase(java.util.Locale.ROOT);
    }

    String unidad() {
        return Sede.nombreUnidad(tipo);
    }

    static String nombreSede(Sede sede) {
        if (sede == null) return "Sin asignar";
        if (sede.tipo.equals(Sede.HOSPITAL)) return "Hospital " + sede.id;
        if (sede.tipo.equals(Sede.BOMBEROS)) return "Bomberos " + sede.id;
        return "Comisaría " + sede.id;
    }

    String estadoLegible() {
        if (estado.startsWith("ATENDIDA")) {
            return sedeRegreso == null ? "Atendida · sin retorno" : "Atendida";
        }
        if (estado.startsWith("NO ATENDIDA") || estado.startsWith("SIN RUTA")) return "Sin ruta de ida";
        if (estado.startsWith("ERROR")) return "Error de atención";
        if (estado.equals("DESPACHANDO") || estado.equals("GENERADA")) return "Preparando la salida";
        if (estado.equals("EN CAMINO")) return "En camino";
        if (estado.equals("ATENDIENDO")) return "Atendiendo el incidente";
        if (estado.equals("REGRESANDO")) return "Regresando a la sede";
        if (estado.equals("EN BASE")) return "En la sede";
        if (estado.equals("INTERRUMPIDA")) return "Atención interrumpida";
        return estado;
    }

    public String detalle() {
        StringBuilder texto = new StringBuilder();
        texto.append(nombreTipo()).append(" #").append(id).append("  ·  Esquina ").append(ubicacion.id)
                .append("\n").append(unidad()).append("  ·  ").append(estadoLegible()).append("\n\n");
        texto.append("IDA\n");
        if (sedeSalida == null) {
            texto.append("Ninguna sede tiene una ruta hasta el incidente.");
        } else {
            texto.append(nombreSede(sedeSalida)).append(" → Incidente en la esquina ").append(ubicacion.id);
            agregarRuta(texto, rutaIda);
        }
        texto.append("\n\nREGRESO\n");
        if (sedeRegreso != null) {
            texto.append("Esquina ").append(ubicacion.id).append(" → ").append(nombreSede(sedeRegreso));
            agregarRuta(texto, rutaRegreso);
        } else if (estado.startsWith("ATENDIDA")) {
            texto.append("La unidad atendió el incidente, pero no encontró ruta de regreso.");
        } else if (estado.startsWith("NO ATENDIDA") || estado.startsWith("SIN RUTA")
                || estado.startsWith("ERROR") || estado.equals("INTERRUMPIDA")) {
            texto.append("No se registró un regreso.");
        } else {
            texto.append("La sede de regreso se elige al terminar la atención.");
        }
        return texto.toString();
    }

    private void agregarRuta(StringBuilder texto, Ruta ruta) {
        if (ruta == null || !ruta.existe) return;
        int calles = ruta.puntos.length - 1;
        texto.append("\n").append(calles).append(calles == 1 ? " calle" : " calles")
                .append("  ·  Costo de la ruta: ").append(ruta.costo).append("\nEsquinas: ");
        for (int i = 0; i < ruta.puntos.length; i++) {
            if (i > 0) texto.append(" → ");
            texto.append(ruta.puntos[i].id);
        }
    }
}
