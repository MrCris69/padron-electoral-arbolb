package padronelectoral.estructura;

import padronelectoral.modelo.EntradaIndice;

public class Nodo {
    private int gradoMinimo;
    private int numClaves;
    private boolean hoja;
    private EntradaIndice[] claves;
    private Nodo[] hijos;

    public Nodo(int gradoMinimo, boolean hoja) {
        this.gradoMinimo = gradoMinimo;
        this.hoja = hoja;
        this.numClaves = 0;

        this.claves = new EntradaIndice[2 * gradoMinimo - 1];
        this.hijos = new Nodo[2 * gradoMinimo];
    }

    public int getGradoMinimo() {
        return gradoMinimo;
    }

    public int getNumClaves() {
        return numClaves;
    }

    public void setNumClaves(int numClaves) {
        this.numClaves = numClaves;
    }

    public boolean isHoja() {
        return hoja;
    }

    public EntradaIndice[] getClaves() {
        return claves;
    }

    public Nodo[] getHijos() {
        return hijos;
    }
}
