package com.mycompany.simuladoremergencias;

import java.util.Random;

public class Grafo {
    static final int COLUMNAS = 8, FILAS = 6, LADO = 116;
    Vertice inicio, fin;
    Vertice[] vertices = new Vertice[COLUMNAS * FILAS];
    int cantidad = 0;

    public Vertice agregarVertice(int columna, int fila) {
        if (cantidad == vertices.length) {
            throw new IllegalStateException("Se alcanzo el maximo de vertices.");
        }
        Vertice nuevo = new Vertice(cantidad + 1, columna, fila);
        if (inicio == null) {
            inicio = fin = nuevo;
        } else {
            fin.sig = nuevo;
            nuevo.ant = fin;
            fin = nuevo;
        }
        vertices[cantidad] = nuevo;
        cantidad++;
        return nuevo;
    }

    public void conectarDirigido(Vertice origen, Vertice destino, int peso, boolean soloIda) {
        if (origen == null || destino == null || peso < 0 || arcoEntre(origen, destino) != null) {
            throw new IllegalArgumentException("Arco invalido o repetido.");
        }
        Arco nuevo = new Arco(destino, peso, soloIda);
        if (origen.inicioArcos == null) {
            origen.inicioArcos = origen.finArcos = nuevo;
        } else {
            origen.finArcos.sig = nuevo;
            nuevo.ant = origen.finArcos;
            origen.finArcos = nuevo;
        }
    }

    public void conectarDosSentidos(Vertice a, Vertice b, int pesoAB, int pesoBA) {
        conectarDirigido(a, b, pesoAB, false);
        conectarDirigido(b, a, pesoBA, false);
    }

    public Arco arcoEntre(Vertice origen, Vertice destino) {
        if (origen == null || destino == null) {
            return null;
        }
        Arco aux = origen.inicioArcos;
        while (aux != null) {
            if (aux.destino == destino) {
                return aux;
            }
            aux = aux.sig;
        }
        return null;
    }

    // Dijkstra sin bibliotecas externas de grafos: arreglos, ciclos y referencias.
    public Ruta caminoMinimo(Vertice origen, Vertice destino) {
        if (origen == null || destino == null || cantidad == 0) {
            return Ruta.noExiste();
        }
        int[] distancia = new int[cantidad];
        boolean[] visitado = new boolean[cantidad];
        int[] anterior = new int[cantidad];
        final int INFINITO = Integer.MAX_VALUE / 4;

        for (int i = 0; i < cantidad; i++) {
            distancia[i] = INFINITO;
            anterior[i] = -1;
        }
        int inicioId = origen.id - 1;
        int destinoId = destino.id - 1;
        distancia[inicioId] = 0;

        for (int paso = 0; paso < cantidad; paso++) {
            int mejor = -1;
            int menorCosto = INFINITO;
            for (int i = 0; i < cantidad; i++) {
                if (!visitado[i] && distancia[i] < menorCosto) {
                    menorCosto = distancia[i];
                    mejor = i;
                }
            }
            if (mejor == -1) {
                break;
            }
            visitado[mejor] = true;
            if (mejor == destinoId) {
                break;
            }
            Arco aux = vertices[mejor].inicioArcos;
            while (aux != null) {
                int vecino = aux.destino.id - 1;
                int nueva = distancia[mejor] + aux.peso;
                if (!visitado[vecino] && nueva < distancia[vecino]) {
                    distancia[vecino] = nueva;
                    anterior[vecino] = mejor;
                }
                aux = aux.sig;
            }
        }

        if (distancia[destinoId] == INFINITO) {
            return Ruta.noExiste();
        }
        int longitud = 0;
        for (int i = destinoId; i != -1; i = anterior[i]) {
            longitud++;
        }
        Vertice[] camino = new Vertice[longitud];
        int i = destinoId;
        for (int pos = longitud - 1; pos >= 0; pos--) {
            camino[pos] = vertices[i];
            i = anterior[i];
        }
        return new Ruta(camino, distancia[destinoId], true);
    }

    // Las mismas coordenadas sirven al mapa y a la animación de las unidades.
    public static Grafo crearCiudad(Random random) {
        Grafo ciudad = new Grafo();
        Vertice[][] esquinas = new Vertice[FILAS][COLUMNAS];
        for (int fila = 0; fila < FILAS; fila++) {
            for (int columna = 0; columna < COLUMNAS; columna++) {
                Vertice esquina = ciudad.agregarVertice(columna, fila);
                esquina.mapaX = 52 + columna * LADO;
                esquina.mapaY = 86 + fila * LADO;
                esquinas[fila][columna] = esquina;
            }
        }
        for (int fila = 0; fila < FILAS; fila++) {
            for (int columna = 0; columna < COLUMNAS; columna++) {
                Vertice esquina = esquinas[fila][columna];
                if (columna + 1 < COLUMNAS) {
                    Vertice este = esquinas[fila][columna + 1];
                    if (fila == 0 || fila == FILAS - 1) ciudad.calle(esquina, este, true, random);
                    else if (fila % 2 == 1) ciudad.calle(esquina, este, false, random);
                    else ciudad.calle(este, esquina, false, random);
                }
                if (fila + 1 < FILAS) {
                    Vertice sur = esquinas[fila + 1][columna];
                    if (columna == 0 || columna == 4 || columna == COLUMNAS - 1) ciudad.calle(esquina, sur, true, random);
                    else if (columna % 2 == 1) ciudad.calle(sur, esquina, false, random);
                    else ciudad.calle(esquina, sur, false, random);
                }
            }
        }
        ciudad.calle(esquinas[0][1], esquinas[1][2], true, random);
        ciudad.calle(esquinas[1][6], esquinas[2][5], false, random);
        ciudad.calle(esquinas[3][2], esquinas[4][1], false, random);
        ciudad.calle(esquinas[4][5], esquinas[5][6], true, random);
        return ciudad;
    }

    private void calle(Vertice a, Vertice b, boolean doble, Random random) {
        int peso = 1 + random.nextInt(10);
        if (doble) conectarDosSentidos(a, b, peso, 1 + random.nextInt(10));
        else conectarDirigido(a, b, peso, true);
    }
}
