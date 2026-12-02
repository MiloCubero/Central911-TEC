package com.mycompany.simuladoremergencias;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
public class BotonTema extends JButton {
    private final Color fondo;
    public BotonTema(String nombre,Color fondo,Color texto){
        this(nombre, "", fondo, texto);
    }
    public BotonTema(String nombre,String etiqueta,Color fondo,Color texto){
        super(etiqueta);
        this.fondo=fondo;
        setForeground(texto);
        setFont(Tema.letra(Font.BOLD,13));
        boolean apilado = !etiqueta.isEmpty() && !nombre.equals("GENERAR EMERGENCIA");
        setIcon(Dibujos.icono(nombre,apilado ? 24 : 28,texto));
        setDisabledIcon(getIcon());
        if (apilado) {
            setHorizontalTextPosition(CENTER);
            setVerticalTextPosition(BOTTOM);
        }
        setIconTextGap(apilado ? 2 : 7);
        setToolTipText(nombre);
        getAccessibleContext().setAccessibleName(etiqueta.isEmpty() ? nombre : etiqueta);
        setContentAreaFilled(false);setBorderPainted(false);setFocusPainted(false);
        setBorder(new EmptyBorder(5,3,5,3));setRolloverEnabled(true);
    }
    @Override protected void paintComponent(Graphics grafico){
        Graphics2D g=(Graphics2D)grafico.create();Dibujos.preparar(g);
        Color superficie = fondo;
        if (!isEnabled()) superficie = Tema.TARJETA;
        else if (getModel().isPressed()) superficie = fondo.darker();
        else if (getModel().isRollover()) superficie = fondo.brighter();
        g.setColor(superficie);
        g.fillRoundRect(0,0,getWidth()-1,getHeight()-1,12,12);
        g.setColor(hasFocus()?Tema.TEXTO:Tema.BORDE);g.drawRoundRect(0,0,getWidth()-1,getHeight()-1,12,12);
        super.paintComponent(g);
        g.dispose();
    }
}
