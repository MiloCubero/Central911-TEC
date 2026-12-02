package com.mycompany.simuladoremergencias;
import java.awt.*;
import javax.swing.*;
public class Tema {
    public static final Color FONDO=new Color(17,29,39),TARJETA=new Color(28,43,56);
    public static final Color AZUL_NOCHE=new Color(21,34,47),AZUL_PROFUNDO=new Color(43,65,84);
    public static final Color TEXTO=new Color(235,243,247),SECUNDARIO=new Color(155,177,193);
    public static final Color BORDE=new Color(66,88,106),AMARILLO=new Color(255,199,72);
    public static final Color VERDE=new Color(66,213,162),ROJO=new Color(255,113,108),AZUL=new Color(86,176,255);
    public static Font letra(int estilo,int tamano){return new Font("SansSerif",estilo,tamano);}
    public static void instalar() {
        try{UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());}catch(Exception ignored){}
        for(String k:new String[]{"Panel.background","OptionPane.background","ComboBox.background","List.background"})UIManager.put(k,TARJETA);
        for(String k:new String[]{"Label.foreground","OptionPane.messageForeground","ComboBox.foreground","List.foreground"})UIManager.put(k,TEXTO);
        UIManager.put("ComboBox.selectionBackground",AZUL_PROFUNDO);
        UIManager.put("ComboBox.selectionForeground",TEXTO);
        UIManager.put("Button.disabledText",SECUNDARIO);
        UIManager.put("OptionPane.okButtonText","Cerrar");
    }

    // Utilidades simples de paneles. Antes estaban en Paneles.java.
    public static javax.swing.border.Border borde(Color c) {
        return BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(c),
            BorderFactory.createEmptyBorder(4,4,4,4)
        );
    }

    public static class Superficie extends JPanel {
        @Override public void paint(Graphics g) {
            Graphics2D p = (Graphics2D) g.create();
            p.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            super.paint(p);
            p.dispose();
        }
    }

    public static void mensaje(JFrame padre, String texto) {
        JOptionPane.showMessageDialog(padre, texto);
    }
}
