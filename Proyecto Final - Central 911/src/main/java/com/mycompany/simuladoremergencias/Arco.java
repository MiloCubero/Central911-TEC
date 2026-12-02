package com.mycompany.simuladoremergencias;

public class Arco {
    Vertice destino;
    int peso;
    boolean soloIda;
    Arco sig, ant;

    public Arco(Vertice destino, int peso, boolean soloIda) {
        this.destino = destino;
        this.peso = peso;
        this.soloIda = soloIda;
        this.sig = this.ant = null;
    }
}
