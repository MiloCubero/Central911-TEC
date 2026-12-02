package com.mycompany.simuladoremergencias;
import java.awt.*;
import java.awt.geom.Line2D;
import javax.swing.*;

// Mapa del mismo grafo de la ciudad. Ningun nodo adicional ni imagen de fondo.
public class MapaPanel extends JPanel {
    static final int ANCHO = 104 + (Grafo.COLUMNAS - 1) * Grafo.LADO;
    static final int ALTO = 120 + (Grafo.FILAS - 1) * Grafo.LADO;
    SimuladorCiudad simulador;
    Emergencia[] emergencias;
    int totalEmergencias;
    boolean verVertices,verPesos;
    int destacada=-1;
    Emergencia[] finalizadas=new Emergencia[3];
    long[] finales=new long[3];int proxima;
    public MapaPanel() {
        setBackground(Tema.FONDO);
    }
    public void configurar(SimuladorCiudad s,Emergencia[] es,int cantidad){
        if (simulador != s) {
            simulador = s;
            finalizadas = new Emergencia[3];
        }
        emergencias = es;
        totalEmergencias = cantidad;
        repaint();
    }
    double edad(Emergencia e){return (System.nanoTime()-e.creadaNanos)/1000000000.0;}
    float entrada(Emergencia e){return (float)Math.min(1,edad(e)/0.45);}
    Sede sede(Vertice v) {
        for (int i = 0; i < simulador.sedes.length; i++) {
            Sede estacion = simulador.sedes[i];
            if (estacion.ubicacion == v) return estacion;
        }
        return null;
    }
    public void completarVisual(Emergencia e) {
        finalizadas[proxima] = e;
        finales[proxima] = System.nanoTime();
        proxima = (proxima + 1) % finalizadas.length;
    }
    @Override protected void paintComponent(Graphics grafico){
        super.paintComponent(grafico);if(simulador==null)return;
        Graphics2D g=(Graphics2D)grafico.create();Dibujos.preparar(g);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        double escala=Math.min(getWidth()/(double)ANCHO,getHeight()/(double)ALTO);
        g.translate((getWidth()-ANCHO*escala)/2,(getHeight()-ALTO*escala)/2);g.scale(escala,escala);
        manzanas(g);calles(g);
        rutas(g);
        for(Vertice v=simulador.grafo.inicio;v!=null;v=v.sig){
            int x=(int)v.mapaX,y=(int)v.mapaY;
            if(sede(v)==null){g.setColor(Tema.SECUNDARIO);g.fillOval(x-5,y-5,10,10);}
        }
        for(Sede s:simulador.sedes)Dibujos.base(g,s);
        avisos(g);tecnico(g);g.dispose();
    }
    private void manzanas(Graphics2D g) {
        Grafo grafo = simulador.grafo;
        int lado = Grafo.LADO;
        int acera = 15;
        for (Vertice esquina = grafo.inicio; esquina != null; esquina = esquina.sig) {
            if (esquina.fila == Grafo.FILAS - 1 || esquina.columna == Grafo.COLUMNAS - 1) continue;
            int x = (int)esquina.mapaX;
            int y = (int)esquina.mapaY;
            int variante = (esquina.columna + 3 * esquina.fila) % 5;
            boolean parque = variante == 0 || variante == 3;
            g.setColor(parque ? new Color(29, 57, 52) : new Color(27, 45, 55));
            g.fillRoundRect(x + acera, y + acera, lado - 2 * acera, lado - 2 * acera, 9, 9);
            if (tieneDiagonal(grafo, esquina)) continue;
            x += lado / 2;
            y += lado / 2;
            if (parque) {
                g.setColor(new Color(47, 80, 66));
                g.fillOval(x - 19, y - 6, 15, 15);
                g.fillOval(x - 3, y - 16, 18, 18);
                g.fillOval(x + 7, y + 3, 13, 13);
            } else {
                g.setColor(new Color(38, 57, 69));
                g.fillRoundRect(x - 22, y - 16, 26, 32, 4, 4);
                g.fillRoundRect(x + 9, y - 15, 13, 19, 4, 4);
            }
        }
    }

    private boolean tieneDiagonal(Grafo grafo, Vertice esquina) {
        int i = esquina.id - 1;
        Vertice este = grafo.vertices[i + 1];
        Vertice sur = grafo.vertices[i + Grafo.COLUMNAS];
        Vertice opuesta = grafo.vertices[i + Grafo.COLUMNAS + 1];
        return grafo.arcoEntre(esquina, opuesta) != null || grafo.arcoEntre(opuesta, esquina) != null
                || grafo.arcoEntre(este, sur) != null || grafo.arcoEntre(sur, este) != null;
    }

    void calles(Graphics2D g){
        for(Vertice a=simulador.grafo.inicio;a!=null;a=a.sig)for(Arco r=a.inicioArcos;r!=null;r=r.sig){
            Vertice b=r.destino;boolean doble=simulador.grafo.arcoEntre(b,a)!=null;if(doble&&a.id>b.id)continue;
            g.setStroke(new BasicStroke(21,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
            g.setColor(new Color(57,72,85));g.draw(new Line2D.Double(a.mapaX,a.mapaY,b.mapaX,b.mapaY));
            flecha(g,a,b,0.5,doble?5:0,doble?Tema.SECUNDARIO:Tema.AMARILLO);
            if(doble)flecha(g,b,a,0.5,5,Tema.SECUNDARIO);
        }
        g.setStroke(new BasicStroke(2));
    }
    void flecha(Graphics2D g,Vertice a,Vertice b,double parte,int carril,Color color){
        Graphics2D p=(Graphics2D)g.create();
        p.translate(a.mapaX+(b.mapaX-a.mapaX)*parte,a.mapaY+(b.mapaY-a.mapaY)*parte);
        p.rotate(Math.atan2(b.mapaY-a.mapaY,b.mapaX-a.mapaX));p.translate(0,carril);
        p.setColor(color);p.fillPolygon(new int[]{6,-3,-3},new int[]{0,-4,4},3);p.dispose();
    }
    void rutas(Graphics2D g){
        if(emergencias==null)return;
        boolean haySeleccion=false;
        for(Emergencia e:emergencias)if(e!=null&&e.id==destacada)haySeleccion=true;
        for(Emergencia e:emergencias){
            if(e==null)continue;
            boolean vuelta="REGRESANDO".equals(e.estado)||"EN BASE".equals(e.estado);
            Ruta ruta=vuelta?e.rutaRegreso:e.rutaIda;if(ruta==null||!ruta.existe)continue;
            Color c=Sede.color(e.tipo);
            g.setColor(haySeleccion&&e.id!=destacada?new Color(c.getRed(),c.getGreen(),c.getBlue(),80):c);
            g.setStroke(vuelta?new BasicStroke(5,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND,1,new float[]{9,8},0):new BasicStroke(5,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
            for(int i=1;i<ruta.puntos.length;i++)g.draw(new Line2D.Double(ruta.puntos[i-1].mapaX,ruta.puntos[i-1].mapaY,ruta.puntos[i].mapaX,ruta.puntos[i].mapaY));
        }
    }
    void avisos(Graphics2D g){
        if(emergencias==null)return;
        for(Emergencia e:emergencias){
            if(e==null)continue;
            Color c=Sede.color(e.tipo);double t=edad(e);int x=(int)e.ubicacion.mapaX,y=(int)e.ubicacion.mapaY;
            Sede base=e.sedeRegreso==null?e.sedeSalida:e.sedeRegreso;
            if(base!=null){
                int bx=(int)base.ubicacion.mapaX,by=(int)base.ubicacion.mapaY;
                Graphics2D luz=(Graphics2D)g.create();luz.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,(float)(0.38+0.18*Math.sin(t*3))*entrada(e)));
                luz.setColor(c);luz.setStroke(new BasicStroke(6));luz.drawRoundRect(bx-39,by-67,78,76,12,12);
                luz.fillOval(bx-32,by-14,64,25);luz.dispose();
            }
            Graphics2D p=(Graphics2D)g.create();p.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,entrada(e)));
            p.setColor(new Color(c.getRed(),c.getGreen(),c.getBlue(),80));
            int r=(int)(27+6*Math.sin(t*2));p.fillOval(x-r,y-r,r*2,r*2);
            p.translate(x,y-52+Math.sin(t*2)*2);p.scale(1.45,1.45);Dibujos.incidente(p,e.tipo,0,0);p.dispose();
            if(e.mostrarUnidad){
                Graphics2D unidad=(Graphics2D)g.create();
                if("EN BASE".equals(e.estado))unidad.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,(float)Math.max(0,1-(System.nanoTime()-e.llegadaBaseNanos)/700000000.0)));
                Dibujos.vehiculo(unidad,e,(int)e.posX,(int)e.posY);unidad.dispose();
            }
        }
        for(int i=0;i<3;i++)if(finalizadas[i]!=null){
            double t=(System.nanoTime()-finales[i])/1000000000.0;
            if(t>1.2){finalizadas[i]=null;continue;}
            Graphics2D p=(Graphics2D)g.create();p.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,(float)(1-t/1.2)));
            Emergencia e=finalizadas[i];Dibujos.estado(p,"ATENDIDA",(int)e.ubicacion.mapaX,(int)e.ubicacion.mapaY-(int)(t*10),Tema.VERDE);p.dispose();
        }
    }
    void tecnico(Graphics2D g){
        g.setFont(new Font("SansSerif",Font.BOLD,12));g.setStroke(new BasicStroke(1));
        for(Vertice a=simulador.grafo.inicio;a!=null;a=a.sig){
            if(verVertices){g.setColor(Tema.TEXTO);g.drawString("V"+a.id,(int)a.mapaX+14,(int)a.mapaY+20);}
            for(Arco r=a.inicioArcos;r!=null;r=r.sig){
                Vertice b=r.destino;Arco vuelta=simulador.grafo.arcoEntre(b,a);if(vuelta!=null&&a.id>b.id)continue;
                if(verPesos){
                    String t=r.peso+(vuelta==null?"":"/"+vuelta.peso);
                    int x=(int)((a.mapaX+b.mapaX)/2),y=(int)((a.mapaY+b.mapaY)/2)-15;
                    g.setColor(Tema.FONDO);g.fillRoundRect(x-4,y-13,g.getFontMetrics().stringWidth(t)+8,18,4,4);
                    g.setColor(Tema.AMARILLO);g.drawString(t,x,y);
                }
            }
        }
    }
}
