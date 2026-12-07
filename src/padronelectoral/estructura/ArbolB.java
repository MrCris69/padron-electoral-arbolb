package padronelectoral.estructura;

import padronelectoral.modelo.Ciudadano;
import padronelectoral.modelo.EntradaIndice;
import padronelectoral.persistencia.ArchivoSecuencial;

public class ArbolB {
    private Nodo raiz;
    private int gradoMinimo;

    public ArbolB(int gradoMinimo) {
        this.gradoMinimo = gradoMinimo;
        this.raiz = null;
    }

    public void insertar(int dni, long offset) {
        EntradaIndice entrada;
        Nodo nuevaRaiz;
        int i;

        nuevaRaiz = null;
        i = 0;

        entrada = new EntradaIndice(dni, offset);

        if (raiz == null) {
            raiz = new Nodo(gradoMinimo, true);
            raiz.getClaves()[0] = entrada;
            raiz.setNumClaves(1);
        } else {
            if (raiz.getNumClaves() == 2 * gradoMinimo - 1) {
                nuevaRaiz = new Nodo(gradoMinimo, false);
                nuevaRaiz.getHijos()[0] = raiz;
                dividirHijo(nuevaRaiz, 0, raiz);
                i = 0;
                if (nuevaRaiz.getClaves()[0].getDni() < entrada.getDni()) {
                    i = 1;
                }
                insertarNoLleno(nuevaRaiz.getHijos()[i], entrada);
                raiz = nuevaRaiz;
            } else {
                insertarNoLleno(raiz, entrada);
            }
        }
    }

    private void dividirHijo(Nodo padre, int indice, Nodo hijoLleno) {
        Nodo nuevoHijo;
        EntradaIndice claveMedia;
        int j;
        int t;

        claveMedia = null;
        j = 0;
        t = gradoMinimo;

        nuevoHijo = new Nodo(t, hijoLleno.isHoja());
        nuevoHijo.setNumClaves(t - 1);

        for (j = 0; j < t - 1; j++) {
            nuevoHijo.getClaves()[j] = hijoLleno.getClaves()[j + t];
            hijoLleno.getClaves()[j + t] = null;
        }

        if (!hijoLleno.isHoja()) {
            for (j = 0; j < t; j++) {
                nuevoHijo.getHijos()[j] = hijoLleno.getHijos()[j + t];
                hijoLleno.getHijos()[j + t] = null;
            }
        }

        claveMedia = hijoLleno.getClaves()[t - 1];
        hijoLleno.getClaves()[t - 1] = null;
        hijoLleno.setNumClaves(t - 1);

        for (j = padre.getNumClaves(); j >= indice + 1; j--) {
            padre.getHijos()[j + 1] = padre.getHijos()[j];
        }
        padre.getHijos()[indice + 1] = nuevoHijo;

        for (j = padre.getNumClaves() - 1; j >= indice; j--) {
            padre.getClaves()[j + 1] = padre.getClaves()[j];
        }
        padre.getClaves()[indice] = claveMedia;
        padre.setNumClaves(padre.getNumClaves() + 1);
    }

    private void insertarNoLleno(Nodo nodo, EntradaIndice entrada) {
        int i;

        i = nodo.getNumClaves() - 1;

        if (nodo.isHoja()) {
            while (i >= 0 && entrada.getDni() < nodo.getClaves()[i].getDni()) {
                nodo.getClaves()[i + 1] = nodo.getClaves()[i];
                i--;
            }
            nodo.getClaves()[i + 1] = entrada;
            nodo.setNumClaves(nodo.getNumClaves() + 1);
        } else {
            while (i >= 0 && entrada.getDni() < nodo.getClaves()[i].getDni()) {
                i--;
            }
            i++;
            if (nodo.getHijos()[i].getNumClaves() == 2 * gradoMinimo - 1) {
                dividirHijo(nodo, i, nodo.getHijos()[i]);
                if (entrada.getDni() > nodo.getClaves()[i].getDni()) {
                    i++;
                }
            }
            insertarNoLleno(nodo.getHijos()[i], entrada);
        }
    }

    public long buscar(int dni) {
        long offset;

        offset = -1;

        if (raiz != null) {
            offset = buscarEnNodo(raiz, dni);
        }

        return offset;
    }

    private long buscarEnNodo(Nodo nodo, int dni) {
        int izquierda;
        int derecha;
        int medio;
        int claveActual;
        boolean encontrado;
        long offset;

        izquierda = 0;
        derecha = nodo.getNumClaves() - 1;
        medio = 0;
        claveActual = 0;
        encontrado = false;
        offset = -1;

        while (izquierda <= derecha && !encontrado) {
            medio = (izquierda + derecha) / 2;
            claveActual = nodo.getClaves()[medio].getDni();
            if (dni == claveActual) {
                offset = nodo.getClaves()[medio].getOffset();
                encontrado = true;
            } else if (dni < claveActual) {
                derecha = medio - 1;
            } else {
                izquierda = medio + 1;
            }
        }

        if (!encontrado && !nodo.isHoja()) {
            offset = buscarEnNodo(nodo.getHijos()[izquierda], dni);
        }

        return offset;
    }

    public int listarRegistros(ArchivoSecuencial archivo, boolean imprimir) {
        int total;

        total = 0;

        if (raiz != null) {
            total = recorrerInOrden(raiz, archivo, imprimir);
        }

        return total;
    }

    private int recorrerInOrden(Nodo nodo, ArchivoSecuencial archivo, boolean imprimir) {
        int i;
        int total;
        Ciudadano ciudadano;

        i = 0;
        total = 0;
        ciudadano = null;

        for (i = 0; i < nodo.getNumClaves(); i++) {
            if (!nodo.isHoja()) {
                total = total + recorrerInOrden(nodo.getHijos()[i], archivo, imprimir);
            }
            ciudadano = archivo.leerRegistro(nodo.getClaves()[i].getOffset());
            if (ciudadano != null) {
                if (imprimir) {
                    ciudadano.mostrar();
                }
                total++;
            }
        }

        if (!nodo.isHoja()) {
            total = total + recorrerInOrden(nodo.getHijos()[i], archivo, imprimir);
        }

        return total;
    }

    public int obtenerAltura() {
        int altura;
        Nodo actual;

        altura = 0;
        actual = raiz;

        while (actual != null) {
            altura++;
            if (actual.isHoja()) {
                actual = null;
            } else {
                actual = actual.getHijos()[0];
            }
        }

        return altura;
    }

    public boolean estaVacio() {
        boolean vacio;

        vacio = (raiz == null);

        return vacio;
    }

    public void liberarMem() {
        liberarMem(raiz);
        raiz = null;
    }

    private void liberarMem(Nodo p) {
        int i;

        i = 0;

        if (p != null) {
            if (!p.isHoja()) {
                for (i = 0; i <= p.getNumClaves(); i++) {
                    liberarMem(p.getHijos()[i]);
                    p.getHijos()[i] = null;
                }
            }
            for (i = 0; i < p.getNumClaves(); i++) {
                p.getClaves()[i] = null;
            }
        }
    }
}