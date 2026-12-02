package com.mycompany.simuladoremergencias;
import java.awt.*;
import java.util.Random;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

// Ventana Swing: los eventos llaman a los metodos del simulador.
public class Interfaz extends JFrame {
    private JPanel panelPrincipal;
    private MapaPanel panelMapa;
    private JButton btnGenerar,btnNuevaCiudad,btnPrimera,btnUltima,btnSiguiente,btnAnterior;
    private JComboBox<String> cmbTipoEmergencia;
    private JToggleButton[] tipos=new JToggleButton[4];
    private JLabel lblHistorial,estadoServicio;
    private JTextArea txtSedes,txtEventos;
    private ResumenHistorial resumen;
    private JButton btnDetalleRegistro;
    private TarjetaIncidente[] tarjetas=new TarjetaIncidente[3];
    private SimuladorCiudad simulador;
    private Historial historial;
    private ControlSimulacion control;
    private Emergencia[] generadas;
    private int enCurso;
    private javax.swing.Timer animacion;
    private final Random random=new Random();

    public Interfaz() {
        Tema.instalar();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setTitle("CENTRAL DE EMERGENCIAS");
        panelPrincipal=new Tema.Superficie();
        panelPrincipal.setLayout(new BorderLayout(8,8));
        panelPrincipal.setBackground(Tema.FONDO);
        panelPrincipal.setBorder(new EmptyBorder(8,8,8,8));
        setContentPane(panelPrincipal);
        armarInterfaz();nuevaCiudad();
        Rectangle r=GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setSize(Math.min(1600,r.width),Math.min(900,r.height));
        setMinimumSize(new Dimension(Math.min(1180,r.width),Math.min(680,r.height)));
        setLocationRelativeTo(null);
        animacion = new javax.swing.Timer(33, e -> {
            panelMapa.repaint();
            for (int i = 0; i < tarjetas.length; i++) {
                tarjetas[i].repaint();
            }
        });
        animacion.start();
    }
    @Override public void dispose() {if(animacion!=null)animacion.stop();super.dispose();}
    private JTextArea texto() {
        JTextArea a=new JTextArea();a.setEditable(false);a.setLineWrap(true);a.setWrapStyleWord(true);
        a.setFont(Tema.letra(Font.PLAIN,14));
        a.setBackground(Tema.TARJETA);a.setForeground(Tema.TEXTO);
        a.setBorder(new EmptyBorder(6,8,6,8));
        return a;
    }
    private JLabel etiqueta(String t) {
        JLabel l=new JLabel(t);l.setForeground(Tema.TEXTO);l.setFont(Tema.letra(Font.BOLD,14));return l;
    }
    private JPanel panel() {
        JPanel p=new JPanel();p.setBackground(Tema.TARJETA);
        p.setBorder(Tema.borde(Tema.BORDE));return p;
    }
    private void armarInterfaz() {
        JPanel cabecera=new JPanel(new BorderLayout());cabecera.setOpaque(false);
        JLabel titulo=etiqueta("CENTRAL 911");titulo.setFont(Tema.letra(Font.BOLD,20));cabecera.add(titulo,BorderLayout.WEST);
        estadoServicio=etiqueta("EN SERVICIO");estadoServicio.setForeground(Tema.VERDE);
        estadoServicio.setToolTipText("Emergencias activas / maximo simultaneo");cabecera.add(estadoServicio,BorderLayout.EAST);panelPrincipal.add(cabecera,BorderLayout.NORTH);
        panelMapa=new MapaPanel();
        panelMapa.setBorder(Tema.borde(Tema.BORDE));
        JPanel centro=new JPanel(new BorderLayout(6,6));centro.setOpaque(false);
        centro.add(panelMapa,BorderLayout.CENTER);
        panelPrincipal.add(centro,BorderLayout.CENTER);
        panelPrincipal.add(crearLateral(),BorderLayout.EAST);
        panelPrincipal.add(crearHistorial(),BorderLayout.SOUTH);
    }
    private JPanel crearLateral() {
        JPanel p=panel();p.setLayout(new BorderLayout(6,6));p.setPreferredSize(new Dimension(320,600));
        JPanel arriba=new JPanel();arriba.setOpaque(false);arriba.setLayout(new BoxLayout(arriba,BoxLayout.Y_AXIS));
        btnGenerar=new BotonTema("GENERAR EMERGENCIA","Generar emergencia",new Color(32,120,74),Tema.TEXTO);
        btnGenerar.setAlignmentX(Component.LEFT_ALIGNMENT);btnGenerar.setMaximumSize(new Dimension(320,46));
        btnGenerar.addActionListener(e->btnGenerarActionPerformed());
        cmbTipoEmergencia=new JComboBox<>(new String[]{"Aleatoria","Accidente","Incendio","Asalto"});
        cmbTipoEmergencia.setFont(Tema.letra(Font.PLAIN,14));
        cmbTipoEmergencia.setMaximumSize(new Dimension(300,34));cmbTipoEmergencia.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel tiposPanel=new JPanel(new GridLayout(1,4,5,0));tiposPanel.setOpaque(false);
        tiposPanel.setAlignmentX(Component.LEFT_ALIGNMENT);tiposPanel.setMaximumSize(new Dimension(320,62));
        ButtonGroup grupo=new ButtonGroup();
        for(int i=0;i<4;i++) {
            final int n=i;String nombre=cmbTipoEmergencia.getItemAt(i);
            JToggleButton b=new JToggleButton(nombre,Dibujos.icono(nombre,30,Tema.TEXTO)){
                @Override protected void paintComponent(Graphics gr){
                    Graphics2D g=(Graphics2D)gr.create();Dibujos.preparar(g);
                    g.setColor(isSelected()?Tema.AZUL_PROFUNDO:Tema.TARJETA);g.fillRoundRect(0,1,getWidth()-1,getHeight()-2,10,10);
                    g.setColor(hasFocus()?Tema.TEXTO:isSelected()?Tema.VERDE:Tema.BORDE);
                    g.drawRoundRect(0,1,getWidth()-1,getHeight()-2,10,10);
                    g.dispose();
                    super.paintComponent(gr);
                }
            };
            b.setToolTipText(nombre);b.getAccessibleContext().setAccessibleName(nombre);
            b.setContentAreaFilled(false);b.setOpaque(false);b.setFocusPainted(false);
            b.setForeground(Tema.TEXTO);b.setFont(Tema.letra(Font.BOLD,12));
            b.setHorizontalTextPosition(SwingConstants.CENTER);b.setVerticalTextPosition(SwingConstants.BOTTOM);
            b.setIconTextGap(2);b.setBorder(BorderFactory.createEmptyBorder(5,1,5,1));
            b.addActionListener(e->cmbTipoEmergencia.setSelectedIndex(n));
            tipos[i]=b;grupo.add(b);tiposPanel.add(b);
        }
        cmbTipoEmergencia.addActionListener(e->{tipos[cmbTipoEmergencia.getSelectedIndex()].setSelected(true);});
        tipos[0].setSelected(true);arriba.add(tiposPanel);
        arriba.add(Box.createVerticalStrut(5));arriba.add(btnGenerar);
        p.add(arriba,BorderLayout.NORTH);
        JPanel medio=new JPanel(new GridLayout(3,1,0,6));medio.setOpaque(false);
        for(int i=0;i<3;i++) {
            tarjetas[i]=new TarjetaIncidente();tarjetas[i].setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            tarjetas[i].setToolTipText("Un clic resalta origen y destino. Doble clic abre detalles.");tarjetas[i].setBorder(Tema.borde(Tema.BORDE));
            medio.add(tarjetas[i]);
            final int numero=i;
            tarjetas[i].addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseClicked(java.awt.event.MouseEvent e) {
                    if(generadas[numero]!=null) {
                        panelMapa.destacada=generadas[numero].id;panelMapa.repaint();
                        if(e.getClickCount()>=2)mostrarCaso(generadas[numero]);
                    }
                }
            });
        }
        p.add(medio,BorderLayout.CENTER);
        JPanel abajo=new JPanel();abajo.setOpaque(false);abajo.setLayout(new BoxLayout(abajo,BoxLayout.Y_AXIS));
        JPanel opciones=new JPanel(new GridLayout(1,2));opciones.setOpaque(false);
        String[] nombres={"Vértices","Pesos"};
        for(int i=0;i<2;i++) {
            JCheckBox c=new JCheckBox(nombres[i]);c.setOpaque(false);c.setForeground(Tema.TEXTO);
            c.setFont(new Font("Monospaced",Font.PLAIN,12));final int n=i;
            c.addActionListener(e->{
                if(n==0)panelMapa.verVertices=c.isSelected();if(n==1)panelMapa.verPesos=c.isSelected();
                panelMapa.repaint();
            });opciones.add(c);
        }
        opciones.setAlignmentX(Component.LEFT_ALIGNMENT);opciones.setMaximumSize(new Dimension(320,22));opciones.setVisible(false);
        JButton tecnico=new BotonTema("GRAFO","Ver grafo",Tema.AZUL_PROFUNDO,Tema.TEXTO);
        tecnico.setToolTipText("Mostrar u ocultar detalles del grafo");
        tecnico.addActionListener(e->{opciones.setVisible(!opciones.isVisible());abajo.revalidate();});

        btnNuevaCiudad=new BotonTema("NUEVA CIUDAD","Nueva ciudad",Tema.AZUL_PROFUNDO,Tema.TEXTO);
        btnNuevaCiudad.addActionListener(e->btnNuevaCiudadActionPerformed());
        JButton detalle=new BotonTema("BITACORA / SEDES","Bitácora",Tema.AZUL_PROFUNDO,Tema.TEXTO);
        detalle.setToolTipText("Ver las sedes y los eventos de la ciudad");
        detalle.addActionListener(e->mostrarBitacora());
        JPanel acciones=new JPanel(new GridLayout(1,3,6,0));acciones.setOpaque(false);
        acciones.add(tecnico);acciones.add(detalle);acciones.add(btnNuevaCiudad);
        abajo.add(acciones);abajo.add(opciones);
        p.add(abajo,BorderLayout.SOUTH);
        txtSedes=texto();txtSedes.setLineWrap(false);txtEventos=texto();
        return p;
    }
    private JPanel crearHistorial() {
        JPanel p = panel();
        p.setLayout(new BorderLayout(8, 4));
        p.setBorder(BorderFactory.createCompoundBorder(Tema.borde(Tema.BORDE), new EmptyBorder(4, 10, 4, 10)));
        JPanel encabezado = new JPanel(new BorderLayout(10, 0));
        encabezado.setOpaque(false);
        encabezado.add(etiqueta("Historial de incidentes"), BorderLayout.WEST);
        JPanel nav = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        nav.setOpaque(false);
        btnPrimera = botonHistorial("Primero");
        btnAnterior = botonHistorial("‹ Anterior");
        btnSiguiente = botonHistorial("Siguiente ›");
        btnUltima = botonHistorial("Último");
        lblHistorial = etiqueta("");
        lblHistorial.setForeground(Tema.SECUNDARIO);
        lblHistorial.setBorder(new EmptyBorder(0, 5, 0, 5));
        btnDetalleRegistro = botonHistorial("Ver caso");
        btnPrimera.addActionListener(e -> mostrarRegistro(historial.primero()));
        btnAnterior.addActionListener(e -> mostrarRegistro(historial.anterior()));
        btnSiguiente.addActionListener(e -> mostrarRegistro(historial.siguiente()));
        btnUltima.addActionListener(e -> mostrarRegistro(historial.ultimo()));
        btnDetalleRegistro.addActionListener(e -> mostrarCaso(historial.actual));
        nav.add(btnPrimera);
        nav.add(btnAnterior);
        nav.add(lblHistorial);
        nav.add(btnSiguiente);
        nav.add(btnUltima);
        nav.add(btnDetalleRegistro);
        encabezado.add(nav, BorderLayout.EAST);
        p.add(encabezado, BorderLayout.NORTH);
        resumen = new ResumenHistorial(fila -> {
            while (historial.posicion < fila + 1) historial.siguiente();
            while (historial.posicion > fila + 1) historial.anterior();
            mostrarRegistro(historial.actual);
        });
        p.add(resumen, BorderLayout.CENTER);
        return p;
    }

    private JButton botonHistorial(String texto) {
        JButton boton = new JButton(texto);
        boton.setFont(Tema.letra(Font.BOLD, 13));
        boton.setBackground(Tema.AZUL_PROFUNDO);
        boton.setForeground(Tema.TEXTO);
        boton.setFocusPainted(true);
        return boton;
    }
    private void mostrarCaso(Emergencia incidente) {
        JTextArea contenido = texto();
        contenido.setFont(Tema.letra(Font.PLAIN, 15));
        contenido.setText(incidente.detalle());
        contenido.setCaretPosition(0);
        contenido.setBorder(new EmptyBorder(12, 14, 12, 14));
        JScrollPane scroll = new JScrollPane(contenido);
        scroll.setPreferredSize(new Dimension(500, 270));
        JOptionPane.showMessageDialog(this, scroll, "Recorrido del caso #" + incidente.id, JOptionPane.PLAIN_MESSAGE);
    }

    private void mostrarBitacora() {
        JPanel sedes = new JPanel(new BorderLayout(0, 4));
        sedes.add(etiqueta("Sedes"), BorderLayout.NORTH);
        sedes.add(new JScrollPane(txtSedes), BorderLayout.CENTER);
        sedes.setPreferredSize(new Dimension(228, 258));
        JPanel actividad = new JPanel(new BorderLayout(0, 4));
        actividad.add(etiqueta("Actividad"), BorderLayout.NORTH);
        actividad.add(new JScrollPane(txtEventos), BorderLayout.CENTER);
        JPanel contenido = new JPanel(new BorderLayout(12, 0));
        contenido.add(sedes, BorderLayout.WEST);
        contenido.add(actividad, BorderLayout.CENTER);
        contenido.setPreferredSize(new Dimension(740, 258));
        JOptionPane.showMessageDialog(this, contenido, "Bitácora de la ciudad", JOptionPane.PLAIN_MESSAGE);
    }
    private String obtenerTipoParaGenerar() {
        int n=cmbTipoEmergencia.getSelectedIndex();
        if (n == 1) return "ACCIDENTE";
        if (n == 2) return "INCENDIO";
        if (n == 3) return "ASALTO";
        return simulador.tipoEmergencia();
    }
    private void btnNuevaCiudadActionPerformed() {
        if (enCurso > 0) {
            Tema.mensaje(this,
                    "Primero deben finalizar las emergencias activas.");
            return;
        }
        nuevaCiudad();
    }

    private void nuevaCiudad() {
        simulador = new SimuladorCiudad(random);
        historial = new Historial();
        control = new ControlSimulacion();
        cmbTipoEmergencia.setSelectedIndex(0);
        generadas = new Emergencia[3]; // Tres espacios reutilizables para emergencias ACTIVAS.
        enCurso = 0;
        txtEventos.setText("");
        escribirEvento("Simulación iniciada con " + simulador.grafo.cantidad + " esquinas y nueve sedes.");
        mostrarSedes();
        mostrarRegistro(null);
        actualizarVista();
    }

    private void btnGenerarActionPerformed() {
        if (!control.puedeGenerar()) {
            Tema.mensaje(this,
                    "Ya hay tres emergencias activas. Espere a que termine una.");
            return;
        }

        int espacioLibre = -1;
        for (int i = 0; i < generadas.length; i++) {
            if (generadas[i] == null) {
                espacioLibre = i;
                break;
            }
        }
        if (espacioLibre == -1) return;

        // Se evita repetir la ubicacion de las emergencias ACTIVAS.
        // Un lugar de una emergencia finalizada se puede volver a utilizar.
        Vertice vertice = simulador.puntoEmergencia(generadas, generadas.length);
        if (vertice == null) {
            Tema.mensaje(this, "No hay vertices libres para otra emergencia.");
            return;
        }
        if (!control.registrarActivacion()) return;

        String tipo = obtenerTipoParaGenerar();
        Emergencia emergencia = new Emergencia(control.activaciones, tipo, vertice);
        SeleccionSede seleccion = simulador.buscarSalida(tipo, vertice);
        if (seleccion != null) {
            emergencia.sedeSalida = seleccion.sede;
            emergencia.rutaIda = seleccion.ruta;
            emergencia.estado = "DESPACHANDO";
            emergencia.segundosParaSalir = 1;
            emergencia.posX = seleccion.sede.ubicacion.mapaX;
            emergencia.posY = seleccion.sede.ubicacion.mapaY;
            emergencia.mostrarUnidad = false;
            escribirEvento(emergencia.nombreTipo() + " #" + emergencia.id + " en la esquina " + vertice.id
                    + ". Se asignó la unidad de " + Emergencia.nombreSede(seleccion.sede) + ".");
            escribirEvento("#" + emergencia.id + " Ida por " + seleccion.ruta.describir()
                    + " (costo " + seleccion.ruta.costo + ").");
        } else {
            emergencia.rutaIda = Ruta.noExiste();
            emergencia.estado = "SIN RUTA DE IDA";
            escribirEvento("#" + emergencia.id + ": no hay sede "
                    + Sede.tipoServicio(tipo) + " con ruta hacia " + vertice.nombre + ".");
        }
        panelMapa.destacada=emergencia.id;
        generadas[espacioLibre] = emergencia;
        enCurso = control.activas;
        actualizarVista();
        new AtencionHilo(emergencia, simulador, this).start();
    }

    public void actualizarProgreso(Emergencia e,double progreso) {
        SwingUtilities.invokeLater(() -> e.progreso = progreso);
    }
    public void actualizarEspera(Emergencia e,int segundos) {
        SwingUtilities.invokeLater(() -> {
            e.segundosParaSalir = segundos;
            actualizarVista();
        });
    }
    public void actualizarPosicion(Emergencia e, double x, double y) {
        SwingUtilities.invokeLater(() -> {
            if(Math.abs(x-e.posX)+Math.abs(y-e.posY)>0.0001)e.angulo=Math.atan2(y-e.posY,x-e.posX);
            e.posX = x;
            e.posY = y;
            panelMapa.repaint();
        });
    }

    public void cambiarEstado(Emergencia e, String estado, String mensaje) {
        SwingUtilities.invokeLater(() -> {
            e.estado = estado;
            if("EN BASE".equals(estado))e.llegadaBaseNanos=System.nanoTime();
            if("EN CAMINO".equals(estado)) {e.mostrarUnidad=true;e.segundosParaSalir=0;}
            escribirEvento("#" + e.id + " " + mensaje);
            actualizarVista();
        });
    }

    public void prepararRegreso(Emergencia e, SeleccionSede seleccion) {
        SwingUtilities.invokeLater(() -> {
            e.sedeRegreso = seleccion.sede;
            e.rutaRegreso = seleccion.ruta;
            e.estado = "REGRESANDO";
            e.progreso = 0;
            escribirEvento("#" + e.id + " Regresa a " + Emergencia.nombreSede(seleccion.sede)
                    + " por " + seleccion.ruta.describir() + " (costo " + seleccion.ruta.costo + ").");
            actualizarVista();
        });
    }

    public void finalizarEmergencia(Emergencia e, String resultado) {
        SwingUtilities.invokeLater(() -> {
            e.estado = resultado;
            e.mostrarUnidad = false;
            // Retiramos SOLO la emergencia finalizada de los tres espacios activos.
            // Su objeto permanece guardado en el historial circular doble.
            int espacio = -1;
            for (int i = 0; i < generadas.length; i++) {
                if (generadas[i] == e) {
                    espacio = i;
                    break;
                }
            }
            if (espacio == -1) return;
            panelMapa.completarVisual(e);
            historial.insertar(e);
            generadas[espacio] = null;
            control.registrarFinalizacion();
            enCurso = control.activas;
            escribirEvento("#" + e.id + " Caso cerrado. Resultado: " + e.estadoLegible() + ".");
            mostrarRegistro(historial.actual);
            actualizarVista();
        });
    }

    private void mostrarSedes() {
        StringBuilder sb = new StringBuilder();
        for (Sede sede : simulador.sedes) {
            sb.append(Emergencia.nombreSede(sede)).append("  ·  Esquina ")
              .append(sede.ubicacion.id).append("\n");
        }
        txtSedes.setText(sb.toString());
        txtSedes.setCaretPosition(0);
    }

    private void mostrarRegistro(Emergencia e) {
        resumen.mostrar(historial);
        btnDetalleRegistro.setEnabled(e != null);
        boolean navegar = historial.cantidad > 1;
        btnPrimera.setEnabled(navegar);
        btnAnterior.setEnabled(navegar);
        btnSiguiente.setEnabled(navegar);
        btnUltima.setEnabled(navegar);
        lblHistorial.setText(e == null ? "0 registros" : historial.posicion + " de " + historial.cantidad);
    }
    private void escribirEvento(String texto) {
        txtEventos.append("• " + texto + "\n");
        txtEventos.setCaretPosition(txtEventos.getDocument().getLength());
    }

    private void actualizarVista() {
        btnGenerar.setEnabled(control.puedeGenerar());
        btnNuevaCiudad.setEnabled(enCurso==0);
        for(int i=0;i<3;i++) {
            Emergencia e=generadas[i];
            tarjetas[i].emergencia=e;
            tarjetas[i].getAccessibleContext().setAccessibleDescription(e==null?"Disponible":e.detalle());
            tarjetas[i].setForeground(e==null?Tema.SECUNDARIO:Sede.color(e.tipo));
        }
        btnGenerar.setToolTipText(control.puedeGenerar()?"Generar emergencia":"Tres activas: espera un cupo");
        estadoServicio.setText("Activas  "+enCurso+"/3");estadoServicio.setForeground(enCurso==0?Tema.VERDE:Tema.AMARILLO);
        estadoServicio.setToolTipText("Activas: "+enCurso+"/3 | Total: "+control.activaciones);
        panelMapa.configurar(simulador, generadas, generadas.length);
    }
}
