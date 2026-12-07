package padronelectoral.benchmark;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Locale;
import java.util.Random;
import padronelectoral.estructura.ArbolB;
import padronelectoral.modelo.Ciudadano;
import padronelectoral.persistencia.ArchivoSecuencial;

public class Experimento {
    private int repeticiones;
    private int gradoMinimo;
    private int[] escalas;
    private String rutaDatos;
    private String rutaCsvDetalle;
    private String rutaCsvResumen;
    private String[] nombresBase;
    private String[] apellidosBase;
    private Random generador;

    public Experimento(int repeticiones, int gradoMinimo, String rutaDatos, String rutaCsvDetalle, String rutaCsvResumen) {
        this.repeticiones = repeticiones;
        this.gradoMinimo = gradoMinimo;
        this.rutaDatos = rutaDatos;
        this.rutaCsvDetalle = rutaCsvDetalle;
        this.rutaCsvResumen = rutaCsvResumen;

        this.escalas = new int[] { 10000, 100000, 1000000 };
        this.nombresBase = new String[] {
            "CARLOS", "MARIA", "JOSE", "ANA", "LUIS",
            "LUCIA", "JORGE", "ROSA", "MIGUEL", "ELENA",
            "PEDRO", "SOFIA", "DIEGO", "VALERIA", "ANGEL"
        };
        this.apellidosBase = new String[] {
            "GARCIA", "QUISPE", "MENDOZA", "TORRES", "FLORES",
            "RODRIGUEZ", "CHAVEZ", "SANCHEZ", "CASTILLO", "RAMIREZ",
            "SILVA", "CRUZ", "VARGAS", "PAREDES", "MORALES"
        };
        this.generador = new Random(2026);
    }

    public void ejecutarPruebasCompletas() {
        StringBuilder detalleCsv;
        StringBuilder resumenCsv;
        int i;

        i = 0;

        detalleCsv = new StringBuilder();
        resumenCsv = new StringBuilder();

        detalleCsv.append("escala,corrida,altura_arbol,insercion_ns,busqueda_arbolb_ns,busqueda_secuencial_ns,listado_arbolb_ns,listado_secuencial_ns\n");
        resumenCsv.append("escala,altura_arbol,prom_insercion_ns,prom_insercion_fmt,prom_busqueda_arbolb_ns,prom_busqueda_arbolb_fmt,prom_busqueda_secuencial_ns,prom_busqueda_secuencial_fmt,prom_listado_arbolb_ns,prom_listado_arbolb_fmt,prom_listado_secuencial_ns,prom_listado_secuencial_fmt\n");

        System.out.println("\nIniciando pruebas experimentales (" + repeticiones + " corridas por escala)...");

        for (i = 0; i < escalas.length; i++) {
            ejecutarEscala(escalas[i], detalleCsv, resumenCsv);
        }

        exportarArchivo(rutaCsvDetalle, detalleCsv.toString());
        exportarArchivo(rutaCsvResumen, resumenCsv.toString());

        System.out.println("\nPruebas finalizadas.");
        System.out.println("Detalle guardado en: " + rutaCsvDetalle);
        System.out.println("Resumen guardado en: " + rutaCsvResumen);
    }

    private void ejecutarEscala(int cantidadRegistros, StringBuilder detalleCsv, StringBuilder resumenCsv) {
        ArchivoSecuencial archivoBench;
        ArbolB arbolBench;
        int[] dnis;
        int altura;
        int corrida;
        int dniObjetivo;
        long tInicio;
        long tFin;
        long tInsercion;
        long tBusquedaB;
        long tBusquedaSec;
        long tListadoB;
        long tListadoSec;
        long sumaInsercion;
        long sumaBusquedaB;
        long sumaBusquedaSec;
        long sumaListadoB;
        long sumaListadoSec;
        long offsetNuevo;
        long offsetBuscado;
        double promInsercion;
        double promBusquedaB;
        double promBusquedaSec;
        double promListadoB;
        double promListadoSec;
        Ciudadano nuevoCiudadano;
        Ciudadano resultadoB;
        Ciudadano resultadoSec;

        dnis = null;
        altura = 0;
        corrida = 0;
        dniObjetivo = 0;
        tInicio = 0;
        tFin = 0;
        tInsercion = 0;
        tBusquedaB = 0;
        tBusquedaSec = 0;
        tListadoB = 0;
        tListadoSec = 0;
        sumaInsercion = 0;
        sumaBusquedaB = 0;
        sumaBusquedaSec = 0;
        sumaListadoB = 0;
        sumaListadoSec = 0;
        offsetNuevo = -1;
        offsetBuscado = -1;
        promInsercion = 0;
        promBusquedaB = 0;
        promBusquedaSec = 0;
        promListadoB = 0;
        promListadoSec = 0;
        nuevoCiudadano = null;
        resultadoB = null;
        resultadoSec = null;

        archivoBench = new ArchivoSecuencial(rutaDatos);
        arbolBench = new ArbolB(gradoMinimo);

        System.out.println("\nPreparando escala N = " + cantidadRegistros + " registros...");
        archivoBench.abrir();
        archivoBench.limpiar();

        dnis = generarDnisAleatorios(cantidadRegistros);
        poblarArchivoYArbol(archivoBench, arbolBench, dnis);
        altura = arbolBench.obtenerAltura();

        System.out.println("Archivo y Arbol B cargados. Altura del arbol: " + altura);

        for (corrida = 1; corrida <= repeticiones; corrida++) {
            nuevoCiudadano = generarCiudadanoAleatorio(90000000 + corrida);

            tInicio = System.nanoTime();
            offsetNuevo = archivoBench.escribirRegistro(nuevoCiudadano);
            arbolBench.insertar(nuevoCiudadano.getDni(), offsetNuevo);
            tFin = System.nanoTime();
            tInsercion = tFin - tInicio;

            dniObjetivo = dnis[generador.nextInt(cantidadRegistros)];

            tInicio = System.nanoTime();
            offsetBuscado = arbolBench.buscar(dniObjetivo);
            resultadoB = archivoBench.leerRegistro(offsetBuscado);
            tFin = System.nanoTime();
            tBusquedaB = tFin - tInicio;

            tInicio = System.nanoTime();
            resultadoSec = archivoBench.buscarSecuencial(dniObjetivo);
            tFin = System.nanoTime();
            tBusquedaSec = tFin - tInicio;

            tInicio = System.nanoTime();
            arbolBench.listarRegistros(archivoBench, false);
            tFin = System.nanoTime();
            tListadoB = tFin - tInicio;

            tInicio = System.nanoTime();
            archivoBench.listarSecuencial(false);
            tFin = System.nanoTime();
            tListadoSec = tFin - tInicio;

            if (resultadoB != null && resultadoSec != null) {
                sumaInsercion = sumaInsercion + tInsercion;
                sumaBusquedaB = sumaBusquedaB + tBusquedaB;
                sumaBusquedaSec = sumaBusquedaSec + tBusquedaSec;
                sumaListadoB = sumaListadoB + tListadoB;
                sumaListadoSec = sumaListadoSec + tListadoSec;
            }

            detalleCsv.append(cantidadRegistros).append(",")
                .append(corrida).append(",")
                .append(altura).append(",")
                .append(tInsercion).append(",")
                .append(tBusquedaB).append(",")
                .append(tBusquedaSec).append(",")
                .append(tListadoB).append(",")
                .append(tListadoSec).append("\n");

            if (corrida % 10 == 0) {
                System.out.println("  Escala " + cantidadRegistros + " -> Corrida " + corrida + "/" + repeticiones + " completada.");
            }
        }

        promInsercion = (double) sumaInsercion / repeticiones;
        promBusquedaB = (double) sumaBusquedaB / repeticiones;
        promBusquedaSec = (double) sumaBusquedaSec / repeticiones;
        promListadoB = (double) sumaListadoB / repeticiones;
        promListadoSec = (double) sumaListadoSec / repeticiones;

        resumenCsv.append(cantidadRegistros).append(",")
            .append(altura).append(",")
            .append(String.format(Locale.US, "%.2f", promInsercion)).append(",")
            .append(formatearTiempo(promInsercion)).append(",")
            .append(String.format(Locale.US, "%.2f", promBusquedaB)).append(",")
            .append(formatearTiempo(promBusquedaB)).append(",")
            .append(String.format(Locale.US, "%.2f", promBusquedaSec)).append(",")
            .append(formatearTiempo(promBusquedaSec)).append(",")
            .append(String.format(Locale.US, "%.2f", promListadoB)).append(",")
            .append(formatearTiempo(promListadoB)).append(",")
            .append(String.format(Locale.US, "%.2f", promListadoSec)).append(",")
            .append(formatearTiempo(promListadoSec)).append("\n");

        imprimirResumenEscala(cantidadRegistros, altura, promInsercion, promBusquedaB, promBusquedaSec, promListadoB, promListadoSec);

        arbolBench.liberarMem();
        archivoBench.limpiar();
        archivoBench.cerrar();
    }

    private int[] generarDnisAleatorios(int cantidad) {
        int[] dnis;
        int i;
        int j;
        int aux;

        i = 0;
        j = 0;
        aux = 0;

        dnis = new int[cantidad];

        for (i = 0; i < cantidad; i++) {
            dnis[i] = 10000000 + i;
        }

        for (i = cantidad - 1; i > 0; i--) {
            j = generador.nextInt(i + 1);
            aux = dnis[i];
            dnis[i] = dnis[j];
            dnis[j] = aux;
        }

        return dnis;
    }

    private void poblarArchivoYArbol(ArchivoSecuencial archivoBench, ArbolB arbolBench, int[] dnis) {
        int tamanoBloque;
        int total;
        int procesados;
        int cantidadActual;
        int i;
        long offsetInicial;
        long offsetRegistro;
        int tamanoRegistro;
        Ciudadano[] lote;

        tamanoBloque = 4096;
        total = dnis.length;
        procesados = 0;
        cantidadActual = 0;
        i = 0;
        offsetInicial = 0;
        offsetRegistro = 0;
        tamanoRegistro = archivoBench.getTamanoRegistro();

        lote = new Ciudadano[tamanoBloque];

        while (procesados < total) {
            cantidadActual = total - procesados;
            if (cantidadActual > tamanoBloque) {
                cantidadActual = tamanoBloque;
            }

            for (i = 0; i < cantidadActual; i++) {
                lote[i] = generarCiudadanoAleatorio(dnis[procesados + i]);
            }

            offsetInicial = archivoBench.escribirLote(lote, cantidadActual);

            for (i = 0; i < cantidadActual; i++) {
                offsetRegistro = offsetInicial + ((long) i * tamanoRegistro);
                arbolBench.insertar(lote[i].getDni(), offsetRegistro);
                lote[i] = null;
            }

            procesados = procesados + cantidadActual;
        }
    }

    public Ciudadano generarCiudadanoAleatorio(int dni) {
        int ubigeo;
        int mesaVotacion;
        boolean haVotado;
        String nombreCompleto;
        Ciudadano ciudadano;

        ubigeo = 200101 + generador.nextInt(60);
        mesaVotacion = 100000 + generador.nextInt(90000);
        haVotado = generador.nextBoolean();
        nombreCompleto = apellidosBase[generador.nextInt(apellidosBase.length)] + " "
            + apellidosBase[generador.nextInt(apellidosBase.length)] + " "
            + nombresBase[generador.nextInt(nombresBase.length)];

        ciudadano = new Ciudadano(dni, ubigeo, mesaVotacion, haVotado, nombreCompleto);

        return ciudadano;
    }

    public String formatearTiempo(double nanosegundos) {
        String resultado;

        resultado = "";

        if (nanosegundos < 1000.0) {
            resultado = String.format(Locale.US, "%.2f ns", nanosegundos);
        } else if (nanosegundos < 1000000.0) {
            resultado = String.format(Locale.US, "%.2f us", nanosegundos / 1000.0);
        } else if (nanosegundos < 1000000000.0) {
            resultado = String.format(Locale.US, "%.2f ms", nanosegundos / 1000000.0);
        } else {
            resultado = String.format(Locale.US, "%.3f s", nanosegundos / 1000000000.0);
        }

        return resultado;
    }

    private void imprimirResumenEscala(int n, int altura, double promIns, double promBusB, double promBusSec, double promLisB, double promLisSec) {
        System.out.println("  Resumen N = " + n + " (Altura Arbol B: " + altura + ")");
        System.out.println("    Insercion (nuevo registro):   " + formatearTiempo(promIns));
        System.out.println("    Busqueda Arbol B:             " + formatearTiempo(promBusB));
        System.out.println("    Busqueda Secuencial:          " + formatearTiempo(promBusSec));
        System.out.println("    Listado Arbol B (Inorden):    " + formatearTiempo(promLisB));
        System.out.println("    Listado Secuencial directo:   " + formatearTiempo(promLisSec));
    }

    private void exportarArchivo(String ruta, String contenido) {
        File fichero;
        File carpetaPadre;
        FileWriter escritorArchivo;
        PrintWriter impresor;

        fichero = null;
        carpetaPadre = null;
        escritorArchivo = null;
        impresor = null;

        fichero = new File(ruta);
        carpetaPadre = fichero.getParentFile();

        if (carpetaPadre != null && !carpetaPadre.exists()) {
            carpetaPadre.mkdirs();
        }

        try {
            escritorArchivo = new FileWriter(fichero);
            impresor = new PrintWriter(escritorArchivo);
            impresor.print(contenido);
            impresor.close();
        } catch (IOException e) {
            System.out.println("Error al exportar resultados: " + e.getMessage());
        }
    }
}
