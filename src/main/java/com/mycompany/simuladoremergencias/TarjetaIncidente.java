package com.mycompany.simuladoremergencias;
import java.awt.*;
import java.awt.event.MouseEvent;
import javax.swing.*;
public class TarjetaIncidente extends JTextArea {
    Emergencia emergencia;
    public TarjetaIncidente(){setEditable(false);setOpaque(false);}
    @Override public String getToolTipText(MouseEvent evento){return emergencia==null?"Disponible": "E-"+emergencia.id+" / "+emergencia.tipo+" / "+emergencia.estado+" (doble clic: detalle)";}
    @Override protected void paintComponent(Graphics grafico){
        Graphics2D g=(Graphics2D)grafico.create();Dibujos.preparar(g);int w=getWidth(),h=getHeight();
        g.setColor(Tema.TARJETA);g.fillRoundRect(0,0,w-1,h-1,14,14);
        Emergencia e=emergencia;
        g.setColor(e==null?Tema.BORDE:Sede.color(e.tipo));g.drawRoundRect(1,1,w-3,h-3,14,14);
        if(e==null){
            g.setColor(Tema.BORDE);g.drawOval(w/2-12,h/2-12,24,24);g.drawLine(w/2-6,h/2,w/2+6,h/2);g.dispose();return;
        }
        int y=Math.max(27,h/2-8);
        Dibujos.incidente(g,e.tipo,32,y);
        Dibujos.vehiculo(g,e,w/2,y);
        Color c="ATENDIENDO".equals(e.estado)?Tema.AMARILLO:Sede.color(e.tipo);
        Dibujos.estado(g,e.estado,w-34,y,c);
        g.setFont(new Font("SansSerif",Font.BOLD,12));g.setColor(Tema.SECUNDARIO);g.drawString("#"+e.id,14,17);
        g.setColor(Tema.AZUL_NOCHE);g.fillRoundRect(16,h-18,w-32,6,6,6);
        g.setColor(c);g.fillRoundRect(16,h-18,(int)((w-32)*Math.max(0,Math.min(1,e.progreso))),6,6,6);
        g.dispose();
    }
}
