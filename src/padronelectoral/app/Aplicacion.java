package padronelectoral.app;

import java.util.Scanner;
import padronelectoral.benchmark.Experimento;
import padronelectoral.estructura.ArbolB;
import padronelectoral.modelo.Ciudadano;
import padronelectoral.persistencia.ArchivoSecuencial;

public class Aplicacion {
    private ArbolB arbol;
    private ArchivoSecuencial archivo;
    private Experimento experimento;
    private Scanner lector;

    public Aplicacion() {
        this.arbol = new ArbolB(32);
        this.archivo = new ArchivoSecuencial("data/padron.dat");
        this.experimento = new Experimento(30, 32, "data/benchmark.dat", "resultados/tiempos_detalle.csv", "resultados/tiempos_resumen.csv");
        this.lector = new Scanner(System.in);
    }

    public static void main(String[] args) {
        Aplicacion ap;

        ap = new Aplicacion();

        ap.iniciarSistema();
        ap.ejecutarMenu();
        ap.liberarMemoria();
    }

    public void iniciarSistema() {
        int cargados;

        cargados = 0;

        archivo.abrir();
        cargados = archivo.reconstruirIndice(arbol);

        System.out.println("Sistema de Padron Electoral con Arbol B iniciado.");
        System.out.println("Registros indexados desde archivo secuencial: " + cargados);
    }

    public void ejecutarMenu() {
        int opcion;

        opcion = 0;

        do {
            mostrarOpciones();
            opcion = leerEntero(1, 7, "Seleccione una opcion: ");
            procesarOpcion(opcion);
        } while (opcion != 7);
    }

    private void mostrarOpciones() {
        System.out.println("\nMENU PRINCIPAL - PADRON ELECTORAL");
        System.out.println("1. Insertar nuevo ciudadano");
        System.out.println("2. Buscar ciudadano por DNI (Arbol B)");
        System.out.println("3. Buscar ciudadano por DNI (Secuencial)");
        System.out.println("4. Listar ciudadanos ordenados por DNI (Arbol B)");
        System.out.println("5. Listar ciudadanos en orden de llegada (Secuencial)");
        System.out.println("6. Ejecutar pruebas experimentales (30 corridas: 10^4, 10^5, 10^6)");
        System.out.println("7. Salir");
    }

    private void procesarOpcion(int opcion) {
        switch (opcion) {
            case 1:
                insertarCiudadano();
                break;
            case 2:
                buscarCiudadanoArbolB();
                break;
            case 3:
                buscarCiudadanoSecuencial();
                break;
            case 4:
                listarCiudadanosArbolB();
                break;
            case 5:
                listarCiudadanosSecuencial();
                break;
            case 6:
                ejecutarBenchmark();
                break;
            case 7:
                System.out.println("Cerrando sistema y liberando memoria...");
                break;
        }
    }

    private void insertarCiudadano() {
        int dni;
        int ubigeo;
        int mesaVotacion;
        boolean haVotado;
        String nombres;
        Ciudadano ciudadano;
        long offset;
        long tInicio;
        long tFin;

        dni = 0;
        ubigeo = 0;
        mesaVotacion = 0;
        haVotado = false;
        nombres = "";
        ciudadano = null;
        offset = -1;
        tInicio = 0;
        tFin = 0;

        dni = leerEntero(10000000, 99999999, "Ingrese DNI (8 digitos): ");

        if (arbol.buscar(dni) != -1) {
            System.out.println("El DNI ingresado ya se encuentra registrado.");
        } else {
            nombres = leerCadena("Ingrese apellidos y nombres: ");
            ubigeo = leerEntero(100000, 999999, "Ingrese ubigeo (6 digitos): ");
            mesaVotacion = leerEntero(100000, 999999, "Ingrese numero de mesa (6 digitos): ");
            haVotado = leerBooleano("Ha votado? (s/n): ");

            ciudadano = new Ciudadano(dni, ubigeo, mesaVotacion, haVotado, nombres);

            tInicio = System.nanoTime();
            offset = archivo.escribirRegistro(ciudadano);
            arbol.insertar(dni, offset);
            tFin = System.nanoTime();

            System.out.println("Ciudadano registrado en offset " + offset + " en " + experimento.formatearTiempo(tFin - tInicio) + ".");
        }
    }

    private void buscarCiudadanoArbolB() {
        int dni;
        long offset;
        long tInicio;
        long tFin;
        Ciudadano ciudadano;

        dni = 0;
        offset = -1;
        tInicio = 0;
        tFin = 0;
        ciudadano = null;

        dni = leerEntero(10000000, 99999999, "Ingrese DNI a buscar: ");

        tInicio = System.nanoTime();
        offset = arbol.buscar(dni);
        if (offset != -1) {
            ciudadano = archivo.leerRegistro(offset);
        }
        tFin = System.nanoTime();

        if (ciudadano != null) {
            ciudadano.mostrar();
        } else {
            System.out.println("Ciudadano no encontrado en el indice.");
        }
        System.out.println("Tiempo de busqueda (Arbol B): " + experimento.formatearTiempo(tFin - tInicio));
    }

    private void buscarCiudadanoSecuencial() {
        int dni;
        long tInicio;
        long tFin;
        Ciudadano ciudadano;

        dni = 0;
        tInicio = 0;
        tFin = 0;
        ciudadano = null;

        dni = leerEntero(10000000, 99999999, "Ingrese DNI a buscar: ");

        tInicio = System.nanoTime();
        ciudadano = archivo.buscarSecuencial(dni);
        tFin = System.nanoTime();

        if (ciudadano != null) {
            ciudadano.mostrar();
        } else {
            System.out.println("Ciudadano no encontrado en el archivo.");
        }
        System.out.println("Tiempo de busqueda (Secuencial): " + experimento.formatearTiempo(tFin - tInicio));
    }

    private void listarCiudadanosArbolB() {
        int total;
        long tInicio;
        long tFin;

        total = 0;
        tInicio = 0;
        tFin = 0;

        if (arbol.estaVacio()) {
            System.out.println("No hay ciudadanos registrados.");
        } else {
            tInicio = System.nanoTime();
            total = arbol.listarRegistros(archivo, true);
            tFin = System.nanoTime();
            System.out.println("Total listados (Arbol B): " + total + " en " + experimento.formatearTiempo(tFin - tInicio));
        }
    }

    private void listarCiudadanosSecuencial() {
        int total;
        long tInicio;
        long tFin;

        total = 0;
        tInicio = 0;
        tFin = 0;

        if (archivo.obtenerCantidadRegistros() == 0) {
            System.out.println("No hay ciudadanos registrados.");
        } else {
            tInicio = System.nanoTime();
            total = archivo.listarSecuencial(true);
            tFin = System.nanoTime();
            System.out.println("Total listados (Secuencial): " + total + " en " + experimento.formatearTiempo(tFin - tInicio));
        }
    }

    private void ejecutarBenchmark() {
        experimento.ejecutarPruebasCompletas();
    }

    private int leerEntero(int limInf, int limSup, String mensaje) {
        int valor;
        boolean valido;
        String entrada;

        valor = 0;
        valido = false;
        entrada = "";

        do {
            System.out.print(mensaje);
            entrada = lector.nextLine().trim();
            try {
                valor = Integer.parseInt(entrada);
                valido = (valor >= limInf && valor <= limSup);
            } catch (NumberFormatException e) {
                valido = false;
            }
            if (!valido) {
                System.out.println("Ingrese un valor entero entre " + limInf + " y " + limSup + ".");
            }
        } while (!valido);

        return valor;
    }

    private String leerCadena(String mensaje) {
        String texto;

        texto = "";

        do {
            System.out.print(mensaje);
            texto = lector.nextLine().trim();
        } while (texto.isEmpty());

        return texto;
    }

    private boolean leerBooleano(String mensaje) {
        boolean resultado;
        String entrada;

        resultado = false;
        entrada = "";

        do {
            System.out.print(mensaje);
            entrada = lector.nextLine().trim().toLowerCase();
        } while (!entrada.equals("s") && !entrada.equals("n"));

        if (entrada.equals("s")) {
            resultado = true;
        }

        return resultado;
    }

    public void liberarMemoria() {
        arbol.liberarMem();
        archivo.cerrar();
    }
}
