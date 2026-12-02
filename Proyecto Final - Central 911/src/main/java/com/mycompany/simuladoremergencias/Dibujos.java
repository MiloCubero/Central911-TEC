package com.mycompany.simuladoremergencias;
import java.awt.*;
import javax.swing.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import javax.imageio.ImageIO;

// Las sedes y los avisos son dibujos propios. Las unidades usan sus PNG de Twemoji.
public class Dibujos {
    // Las mismas imagenes Twemoji y licencias del proyecto original.
    static final BufferedImage AMBULANCIA = cargarVehiculo("1f691");
    static final BufferedImage CAMION = cargarVehiculo("1f692");
    static final BufferedImage PATRULLA = cargarVehiculo("1f693");

    private static BufferedImage cargarVehiculo(String codigo) {
        URL recurso = Dibujos.class.getResource("/twemoji/" + codigo + ".png");
        if (recurso == null) throw new IllegalStateException("Falta el emoji " + codigo);
        try {
            return ImageIO.read(recurso);
        } catch (IOException ex) {
            throw new IllegalStateException("No se pudo leer el emoji " + codigo, ex);
        }
    }

    static void preparar(Graphics2D g){g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);g.setStroke(new BasicStroke(2,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));}
    static void cruz(Graphics2D g,int x,int y,Color c){g.setColor(c);g.fillRoundRect(x-3,y-10,6,20,2,2);g.fillRoundRect(x-10,y-3,20,6,2,2);}
    private static void caja(Graphics2D g, int color, int x, int y, int ancho, int alto, int radio) {
        g.setColor(new Color(color));
        g.fillRoundRect(x, y, ancho, alto, radio, radio);
    }

    private static void silueta(Graphics2D g, int color, int... puntos) {
        Polygon forma = new Polygon();
        for (int i = 0; i < puntos.length; i += 2) forma.addPoint(puntos[i], puntos[i + 1]);
        g.setColor(new Color(color));
        g.fillPolygon(forma);
    }

    public static void incidente(Graphics2D g, String tipo, int x, int y) {
        Graphics2D p = (Graphics2D) g.create();
        preparar(p);
        p.translate(x, y);
        Color borde = "ACCIDENTE".equals(tipo) ? Tema.AMARILLO : Sede.color(tipo);
        p.setColor(Tema.AZUL_NOCHE);
        p.fillRoundRect(-18, -18, 36, 36, 13, 13);
        p.setColor(borde);
        p.drawRoundRect(-18, -18, 36, 36, 13, 13);
        switch (tipo) {
            case "ACCIDENTE":
                // Auto inclinado y estrella de impacto.
                silueta(p, 0xffd063, 8,-3, 6,-9, 10,-7, 11,-14, 13,-8, 17,-10, 14,-4, 17,-2);
                p.rotate(-0.12);
                silueta(p, 0xff9759, -14,2, -11,0, -7,-7, 1,-7, 6,-1, 10,1, 10,7, -14,7);
                silueta(p, 0xbeeef4, -8,0, -5,-5, 0,-5, 4,0);
                caja(p, 0xffc58a, -13,1,22,3,2);
                caja(p, 0x526172, -11,5,6,7,5);
                caja(p, 0x526172, 2,5,6,7,5);
                break;
            case "INCENDIO":
                // Una casa afectada distingue el aviso de la estación.
                caja(p, 0xffc9a2, -11,1,21,13,2);
                silueta(p, 0xde6459, -15,2, -1,-10, 13,2);
                caja(p, 0x78536a, -7,6,5,8,1);
                silueta(p, 0xff7c32, 1,10, -1,5, 3,-2, 4,0, 6,-14, 10,-8, 10,-4, 13,-7, 15,1, 14,7, 10,12, 5,13);
                silueta(p, 0xffdf63, 5,10, 5,5, 8,-2, 9,3, 11,1, 12,7, 9,11);
                break;
            default:
                // Persona con antifaz y bolsa de botín.
                caja(p, 0x7197bc, -14,5,20,11,8);
                caja(p, 0xecc4a5, -11,-11,16,17,9);
                caja(p, 0x394e64, -12,-15,17,8,7);
                caja(p, 0x8aabba, -13,-9,19,3,3);
                caja(p, 0x202d43, -11,-5,16,6,4);
                caja(p, 0xffe9d0, -8,-3,3,2,1);
                caja(p, 0xffe9d0, -1,-3,3,2,1);
                silueta(p, 0xffcf66, 5,3, 3,-2, 8,-1, 13,-3, 11,3, 15,9, 15,12, 12,15, 4,15, 1,12, 2,8);
                caja(p, 0xad743c, 4,3,8,2,2);
                break;
        }
        p.dispose();
    }

    public static void base(Graphics2D g, Sede sede) {
        Graphics2D p = (Graphics2D) g.create();
        preparar(p);
        p.translate(sede.ubicacion.mapaX, sede.ubicacion.mapaY);
        p.setColor(Tema.AZUL_NOCHE);
        p.fillRoundRect(-32, -65, 64, 59, 15, 15);
        p.setColor(Sede.color(sede.tipo));
        p.drawRoundRect(-32, -65, 64, 59, 15, 15);
        p.fillPolygon(new int[]{-7, 7, 0}, new int[]{-7, -7, 0}, 3);
        p.fillOval(-3, -3, 6, 6);
        // Fachada en un lienzo local de 56 × 52, justo encima del nodo.
        p.translate(-28, -62);
        switch (sede.tipo) {
            case Sede.HOSPITAL: hospital(p); break;
            case Sede.BOMBEROS: cuartel(p); break;
            default: comisaria(p); break;
        }
        // El número identifica la sede dentro de su servicio, igual que en el historial.
        p.setColor(Tema.AZUL_NOCHE);
        p.fillRoundRect(42, -10, 26, 26, 9, 9);
        p.setColor(Sede.color(sede.tipo));
        p.drawRoundRect(42, -10, 26, 26, 9, 9);
        p.setFont(Tema.letra(Font.BOLD, 21));
        p.setColor(Tema.TEXTO);
        String numero = String.valueOf(sede.id);
        p.drawString(numero, 55 - p.getFontMetrics().stringWidth(numero) / 2, 10);
        p.dispose();
    }

    private static void hospital(Graphics2D g) {
        caja(g, 0xa9d8d4, 1,25,54,25,3);
        caja(g, 0x4fa499, 0,23,56,5,3);
        for (int x : new int[]{4, 12, 39, 47}) {
            caja(g, 0x47899c, x,31,5,7,1);
            caja(g, 0x63a9b5, x,41,5,6,1);
        }
        caja(g, 0xf6f6df, 18,9,20,42,3);
        caja(g, 0xb4d8cb, 17,7,22,5,3);
        caja(g, 0x239d77, 25,14,6,17,2);
        caja(g, 0x239d77, 20,19,16,6,2);
        caja(g, 0x46828f, 22,38,12,13,2);
        caja(g, 0x8be0db, 24,40,4,9,1);
        caja(g, 0x8be0db, 29,40,3,9,1);
        caja(g, 0xdce8d8, 0,49,56,3,2);
    }

    private static void cuartel(Graphics2D g) {
        caja(g, 0xf28267, 2,23,53,27,3);
        caja(g, 0xf5b186, 3,9,14,42,2);
        silueta(g, 0xeb5d52, 0,11, 4,4, 15,4, 20,11);
        caja(g, 0x7b4846, 7,15,6,10,5);
        caja(g, 0x914f48, 7,32,5,15,2);
        caja(g, 0xbb463d, 16,21,40,6,3);
        for (int x : new int[]{19, 37}) {
            caja(g, 0x893e3d, x,30,15,20,3);
            caja(g, 0xffdfaf, x+1,31,13,5,2);
            caja(g, 0xd65449, x+2,38,11,3,1);
            caja(g, 0xd65449, x+2,43,11,3,1);
        }
        caja(g, 0xffb68d, 1,49,54,3,2);
        // Distintivo del cuartel: casco amarillo sobre placa granate.
        caja(g, 0xffc896, 24,6,23,21,10);
        caja(g, 0x963e40, 26,8,19,17,7);
        caja(g, 0xf1a632, 29,12,13,10,8);
        caja(g, 0xffdb69, 34,10,3,10,3);
        caja(g, 0xffdc75, 28,19,15,3,3);
    }

    private static void comisaria(Graphics2D g) {
        caja(g, 0xbcd1dd, 3,23,50,27,3);
        silueta(g, 0x668cbd, 0,23, 28,7, 56,23, 54,26, 2,26);
        caja(g, 0x3e648e, 3,25,50,4,1);
        for (int x : new int[]{6, 39}) {
            caja(g, 0x648ba7, x,31,11,9,1);
            caja(g, 0x94cce3, x+1,32,9,3,1);
        }
        caja(g, 0x3f627f, 21,31,14,18,5);
        caja(g, 0xeff1d9, 16,30,4,18,2);
        caja(g, 0xeff1d9, 36,30,4,18,2);
        caja(g, 0x8cabbc, 2,48,52,4,2);
        silueta(g, 0xf6be4e, 20,12, 28,9, 36,12, 35,21, 28,27, 21,21);
        silueta(g, 0x416aa3, 23,14, 28,12, 33,14, 32,20, 28,23, 24,20);
        silueta(g, 0xffdf83, 28,13, 30,16, 33,16, 31,19, 31,21, 28,20, 25,21, 25,18, 23,16, 27,16);
    }

    public static void vehiculo(Graphics2D g, Emergencia e, int x, int y) {
        Image imagen = PATRULLA;
        if ("ACCIDENTE".equals(e.tipo)) imagen = AMBULANCIA;
        if ("INCENDIO".equals(e.tipo)) imagen = CAMION;
        // Los tres originales miran a la izquierda. El reflejo mantiene las ruedas abajo.
        boolean derecha = Math.cos(e.angulo) > 0.01;
        int ancho = 50;
        g.drawImage(imagen, derecha ? x + ancho / 2 : x - ancho / 2, y - ancho / 2,
                derecha ? -ancho : ancho, ancho, null);
    }
    public static void estado(Graphics2D g,String estado,int x,int y,Color c){
        estado=estado.toUpperCase();
        Graphics2D p=(Graphics2D)g.create();preparar(p);p.setColor(c);
        if("DESPACHANDO".equals(estado)){
            p.drawOval(x-12,y-12,24,24);p.drawLine(x,y,x,y-8);p.drawLine(x,y,x+6,y+3);
        }else if("ATENDIENDO".equals(estado)){
            cruz(p,x,y,c);p.drawOval(x-16,y-16,32,32);
        }else if("EN BASE".equals(estado)||estado.startsWith("ATENDIDA")){
            p.drawLine(x-10,y,x-3,y+7);p.drawLine(x-3,y+7,x+11,y-9);
        }else if(estado.contains("SIN RUTA")||estado.contains("ERROR")||estado.startsWith("NO ")||estado.equals("INTERRUMPIDA")){
            p.drawLine(x-8,y-8,x+8,y+8);p.drawLine(x+8,y-8,x-8,y+8);
        }else{
            int sentido="REGRESANDO".equals(estado)?-1:1;
            p.drawLine(x-12*sentido,y,x+12*sentido,y);p.drawLine(x+12*sentido,y,x+4*sentido,y-8);p.drawLine(x+12*sentido,y,x+4*sentido,y+8);
        }
        p.dispose();
    }
    public static Icon icono(String nombre,int tamano,Color color){
        return new Icon(){
            public int getIconWidth(){return tamano;}public int getIconHeight(){return tamano;}
            public void paintIcon(Component c,Graphics gr,int x,int y){
                Graphics2D p=(Graphics2D)gr.create();preparar(p);p.translate(x+tamano/2,y+tamano/2);p.scale(tamano/40.0,tamano/40.0);p.setColor(color);
                if(nombre.equals("Aleatoria")) {
                    p.drawRoundRect(-13,-13,26,26,5,5);p.fillOval(-8,-8,4,4);p.fillOval(-2,-2,4,4);p.fillOval(4,4,4,4);
                }else if(nombre.equals("Accidente")||nombre.equals("Incendio")||nombre.equals("Asalto")) {
                    incidente(p,nombre.equals("Accidente")?"ACCIDENTE":nombre.equals("Incendio")?"INCENDIO":"ASALTO",0,0);
                }else if(nombre.contains("GENERAR")){p.setStroke(new BasicStroke(5));p.drawLine(-12,0,12,0);p.drawLine(0,-12,0,12);}
                else if(nombre.contains("NUEVA")){
                    caja(p, 0x88b5cf, -13,-3,9,16,2);
                    caja(p, 0xc3d9e2, -3,-10,10,23,2);
                    caja(p, 0x7292b1, 8,1,6,12,2);
                    caja(p, 0x3c637f, 0,-6,3,4,1);
                    caja(p, 0x3c637f, 0,1,3,4,1);
                    p.setColor(Tema.VERDE);p.drawArc(-15,-15,26,19,65,115);
                    silueta(p, 0x42d5a2, -15,-2, -17,-8, -10,-6);
                }
                else if(nombre.contains("PRIMERA")||nombre.contains("ANTERIOR")||nombre.contains("SIGUIENTE")||nombre.contains("ULTIMA")){
                    boolean izquierda=nombre.contains("PRIMERA")||nombre.contains("ANTERIOR");int d=izquierda?-1:1;
                    p.drawLine(-8*d,-10,5*d,0);p.drawLine(5*d,0,-8*d,10);
                    if(nombre.contains("PRIMERA")||nombre.contains("ULTIMA"))p.drawLine(12*d,-11,12*d,11);
                }else if(nombre.equals("GRAFO")){
                    silueta(p, 0x76ab9b, -16,-11, -6,-15, -6,11, -16,15);
                    silueta(p, 0xaccfbd, -6,-15, 5,-10, 5,15, -6,11);
                    silueta(p, 0x74a8ae, 5,-10, 16,-14, 16,11, 5,15);
                    p.setColor(Tema.AZUL_NOCHE);
                    p.drawLine(-11,6,-3,-3);p.drawLine(-3,-3,3,2);p.drawLine(3,2,11,-6);
                    p.fillOval(8,-9,6,6);
                }else if(nombre.contains("BITACORA")){
                    caja(p, 0xbb8b53, -12,-13,24,28,4);
                    caja(p, 0xf8e4bb, -9,-10,18,22,2);
                    caja(p, 0x83a2ae, -6,-16,12,7,3);
                    p.setColor(new Color(0x806f5d));
                    p.drawLine(-5,0,5,0);p.drawLine(-5,5,4,5);
                }else{p.drawRoundRect(-13,-15,26,30,4,4);for(int yy=-8;yy<=8;yy+=8)p.drawLine(-7,yy,7,yy);}
                p.dispose();
            }
        };
    }
}
