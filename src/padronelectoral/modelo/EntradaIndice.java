package padronelectoral.modelo;

public class EntradaIndice {
    private int dni;
    private long offset;

    public EntradaIndice(int dni, long offset) {
        this.dni = dni;
        this.offset = offset;
    }

    public int getDni() {
        return dni;
    }

    public long getOffset() {
        return offset;
    }
}