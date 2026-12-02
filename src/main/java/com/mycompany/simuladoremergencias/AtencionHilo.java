package com.mycompany.simuladoremergencias;

// Cada emergencia usa una instancia de Thread independiente.
public class AtencionHilo extends Thread {
    private final Emergencia emergencia;
    private final SimuladorCiudad simulador;
    private final Interfaz interfaz;

    public AtencionHilo(Emergencia emergencia, SimuladorCiudad simulador, Interfaz interfaz) {
        super("Emergencia-" + emergencia.id);
        this.emergencia = emergencia;
        this.simulador = simulador;
        this.interfaz = interfaz;
    }

    @Override
    public void run() {
        String resultado = "No atendida";
        try {
            if (emergencia.rutaIda == null || !emergencia.rutaIda.existe) {
                resultado = "NO ATENDIDA: sin ruta de ida";
                return;
            }

            // La espera ocurre en este Thread, nunca en el hilo de la ventana.
            interfaz.actualizarEspera(emergencia, 1);
            Thread.sleep(1000);
            interfaz.cambiarEstado(emergencia,"EN CAMINO","La unidad sale de "+Emergencia.nombreSede(emergencia.sedeSalida)+".");
            mover(emergencia.rutaIda);
            interfaz.cambiarEstado(emergencia, "ATENDIENDO", "La unidad llegó a la esquina " + emergencia.ubicacion.id + ".");
            Thread.sleep(700);

            // La ruta de regreso se recalcula DESPUES de atender.
            // No se invierte el camino de ida: puede haber calles de una sola via.
            SeleccionSede seleccion = simulador.buscarRegreso(emergencia.tipo, emergencia.ubicacion);
            if (seleccion == null) {
                resultado = "ATENDIDA: sin ruta de regreso";
                return;
            }
            interfaz.prepararRegreso(emergencia, seleccion);
            mover(seleccion.ruta);
            interfaz.cambiarEstado(emergencia,"EN BASE","La unidad llegó a "+Emergencia.nombreSede(seleccion.sede)+".");
            Thread.sleep(850);
            resultado = "ATENDIDA: unidad regreso a " + seleccion.sede.nombre;
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            resultado = "INTERRUMPIDA";
        } catch (RuntimeException ex) {
            resultado = "ERROR: " + ex.getClass().getSimpleName();
        } finally {
            interfaz.finalizarEmergencia(emergencia, resultado);
        }
    }

    private void mover(Ruta ruta) throws InterruptedException {
        for (int i = 0; i < ruta.puntos.length - 1; i++) {
            Vertice desde = ruta.puntos[i];
            Vertice hasta = ruta.puntos[i + 1];
            int cuadros = 28;
            for (int paso = 1; paso <= cuadros; paso++) {
                if (Thread.currentThread().isInterrupted()) throw new InterruptedException();
                double parte = (double) paso / cuadros;
                double x = desde.mapaX + (hasta.mapaX - desde.mapaX) * parte;
                double y = desde.mapaY + (hasta.mapaY - desde.mapaY) * parte;
                interfaz.actualizarPosicion(emergencia, x, y);
                interfaz.actualizarProgreso(emergencia,(i+parte)/(ruta.puntos.length-1));
                Thread.sleep(18);
            }
        }
    }
}
