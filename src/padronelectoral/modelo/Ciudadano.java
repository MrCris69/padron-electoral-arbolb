package padronelectoral.modelo;

public class Ciudadano {
    private int dni;
    private int ubigeo;
    private int mesaVotacion;
    private boolean haVotado;
    private String nombres;

    public Ciudadano(int dni, int ubigeo, int mesaVotacion, boolean haVotado, String nombres) {
        this.dni = dni;
        this.ubigeo = ubigeo;
        this.mesaVotacion = mesaVotacion;
        this.haVotado = haVotado;
        this.nombres = nombres;
    }

    public int getDni() {
        return dni;
    }

    public int getUbigeo() {
        return ubigeo;
    }

    public int getMesaVotacion() {
        return mesaVotacion;
    }

    public boolean isHaVotado() {
        return haVotado;
    }

    public String getNombres() {
        return nombres;
    }

    public void mostrar() {
        String estadoVoto;

        estadoVoto = "No";

        if (haVotado) {
            estadoVoto = "Si";
        }

        System.out.println("DNI: " + dni + " | Nombres: " + nombres + " | Ubigeo: " + ubigeo + " | Mesa: " + mesaVotacion + " | Voto: " + estadoVoto);
    }
}