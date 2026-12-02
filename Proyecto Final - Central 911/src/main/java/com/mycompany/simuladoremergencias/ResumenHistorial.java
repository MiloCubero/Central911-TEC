package com.mycompany.simuladoremergencias;

import java.awt.*;
import java.util.function.IntConsumer;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;

// Muestra los casos en el mismo orden en que entraron en la lista circular.
class ResumenHistorial extends JPanel {
    private final CardLayout vistas = new CardLayout();
    private final DefaultTableModel filas = new DefaultTableModel(
            new String[]{"Incidente", "Lugar", "Unidad", "Salió de", "Regresó a", "Resultado"}, 0) {
        @Override public boolean isCellEditable(int fila, int columna) { return false; }
    };
    private final JTable tabla = new JTable(filas);
    private Historial historial;
    private boolean actualizando;

    ResumenHistorial(IntConsumer seleccionar) {
        setLayout(vistas);
        setOpaque(false);
        JLabel vacio = new JLabel("Cuando termine una emergencia, su recorrido aparecerá aquí.", SwingConstants.CENTER);
        vacio.setForeground(Tema.SECUNDARIO);
        add(vacio, "vacio");

        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setRowHeight(23);
        tabla.setBackground(Tema.TARJETA);
        tabla.setForeground(Tema.TEXTO);
        tabla.setSelectionBackground(Tema.AZUL_PROFUNDO);
        tabla.setSelectionForeground(Tema.TEXTO);
        tabla.setShowVerticalLines(false);
        tabla.setGridColor(Tema.BORDE);
        tabla.setFont(Tema.letra(Font.PLAIN, 13));
        tabla.getTableHeader().setReorderingAllowed(false);
        DefaultTableCellRenderer encabezado = new DefaultTableCellRenderer();
        encabezado.setBackground(Tema.AZUL_NOCHE);
        encabezado.setForeground(Tema.SECUNDARIO);
        encabezado.setBorder(BorderFactory.createEmptyBorder(2, 5, 2, 0));
        tabla.getTableHeader().setDefaultRenderer(encabezado);
        tabla.getAccessibleContext().setAccessibleName("Historial de incidentes por orden de finalización");
        tabla.setPreferredScrollableViewportSize(new Dimension(600, tabla.getRowHeight() * 3));
        tabla.getSelectionModel().addListSelectionListener(evento -> {
            int fila = tabla.getSelectedRow();
            if (!actualizando && !evento.getValueIsAdjusting() && fila >= 0) seleccionar.accept(fila);
        });
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Tema.TARJETA);
        add(scroll, "lista");
    }

    void mostrar(Historial h) {
        actualizando = true;
        if (historial != h) {
            historial = h;
            filas.setRowCount(0);
        }
        if (filas.getRowCount() < h.cantidad) {
            Emergencia e = h.fin;
            filas.addRow(new Object[]{e.nombreTipo() + " #" + e.id, "Esquina " + e.ubicacion.id,
                    e.unidad(), Emergencia.nombreSede(e.sedeSalida), Emergencia.nombreSede(e.sedeRegreso),
                    e.estadoLegible()});
        }
        if (h.actual == null) {
            vistas.show(this, "vacio");
        } else {
            vistas.show(this, "lista");
            int fila = h.posicion - 1;
            tabla.setRowSelectionInterval(fila, fila);
            tabla.scrollRectToVisible(tabla.getCellRect(fila, 0, true));
        }
        actualizando = false;
    }
}
