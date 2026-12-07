package padronelectoral.persistencia;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import padronelectoral.estructura.ArbolB;
import padronelectoral.modelo.Ciudadano;

public class ArchivoSecuencial {
    private String rutaArchivo;
    private RandomAccessFile archivo;
    private int longitudNombre;
    private int tamanoRegistro;

    public ArchivoSecuencial(String rutaArchivo) {
        this.rutaArchivo = rutaArchivo;
        this.archivo = null;
        this.longitudNombre = 35;
        this.tamanoRegistro = 48;
    }

    public void abrir() {
        File fichero;
        File carpetaPadre;

        fichero = null;
        carpetaPadre = null;

        fichero = new File(rutaArchivo);
        carpetaPadre = fichero.getParentFile();

        if (carpetaPadre != null && !carpetaPadre.exists()) {
            carpetaPadre.mkdirs();
        }

        try {
            archivo = new RandomAccessFile(fichero, "rw");
        } catch (IOException e) {
            System.out.println("Error al abrir el archivo: " + e.getMessage());
        }
    }

    public void cerrar() {
        if (archivo != null) {
            try {
                archivo.close();
                archivo = null;
            } catch (IOException e) {
                System.out.println("Error al cerrar el archivo: " + e.getMessage());
            }
        }
    }

    public void limpiar() {
        if (archivo != null) {
            try {
                archivo.setLength(0);
                archivo.seek(0);
            } catch (IOException e) {
                System.out.println("Error al limpiar el archivo: " + e.getMessage());
            }
        }
    }

    public long escribirRegistro(Ciudadano ciudadano) {
        long offset;
        byte[] datos;

        offset = -1;

        datos = new byte[tamanoRegistro];

        if (archivo != null && ciudadano != null) {
            try {
                offset = archivo.length();
                archivo.seek(offset);
                serializarCiudadano(ciudadano, datos, 0);
                archivo.write(datos);
            } catch (IOException e) {
                offset = -1;
                System.out.println("Error al escribir registro: " + e.getMessage());
            }
        }

        return offset;
    }

    public long escribirLote(Ciudadano[] lote, int cantidad) {
        long offsetInicial;
        byte[] bloque;
        int i;

        offsetInicial = -1;
        i = 0;

        bloque = new byte[tamanoRegistro * cantidad];

        if (archivo != null && lote != null && cantidad > 0) {
            try {
                offsetInicial = archivo.length();
                archivo.seek(offsetInicial);
                for (i = 0; i < cantidad; i++) {
                    serializarCiudadano(lote[i], bloque, i * tamanoRegistro);
                }
                archivo.write(bloque);
            } catch (IOException e) {
                offsetInicial = -1;
                System.out.println("Error al escribir lote: " + e.getMessage());
            }
        }

        return offsetInicial;
    }

    public Ciudadano leerRegistro(long offset) {
        Ciudadano ciudadano;
        byte[] datos;

        ciudadano = null;

        datos = new byte[tamanoRegistro];

        if (archivo != null && offset >= 0) {
            try {
                archivo.seek(offset);
                archivo.readFully(datos);
                ciudadano = deserializarCiudadano(datos, 0);
            } catch (IOException e) {
                ciudadano = null;
                System.out.println("Error al leer registro: " + e.getMessage());
            }
        }

        return ciudadano;
    }

    public Ciudadano buscarSecuencial(int dniBuscado) {
        Ciudadano encontrado;
        byte[] bloque;
        int bytesLeidos;
        int registrosEnBloque;
        int i;
        int pos;
        int dniActual;
        ByteBuffer buffer;

        encontrado = null;
        bytesLeidos = 0;
        registrosEnBloque = 0;
        i = 0;
        pos = 0;
        dniActual = 0;
        buffer = null;

        bloque = new byte[tamanoRegistro * 4096];

        if (archivo != null) {
            try {
                archivo.seek(0);
                bytesLeidos = archivo.read(bloque);
                while (bytesLeidos > 0 && encontrado == null) {
                    registrosEnBloque = bytesLeidos / tamanoRegistro;
                    i = 0;
                    while (i < registrosEnBloque && encontrado == null) {
                        pos = i * tamanoRegistro;
                        buffer = ByteBuffer.wrap(bloque, pos, tamanoRegistro);
                        dniActual = buffer.getInt();
                        if (dniActual == dniBuscado) {
                            encontrado = deserializarCiudadano(bloque, pos);
                        }
                        i++;
                    }
                    if (encontrado == null) {
                        bytesLeidos = archivo.read(bloque);
                    }
                }
            } catch (IOException e) {
                System.out.println("Error en busqueda secuencial: " + e.getMessage());
            }
        }

        return encontrado;
    }

    public int listarSecuencial(boolean imprimir) {
        int contador;
        byte[] bloque;
        int bytesLeidos;
        int registrosEnBloque;
        int i;
        Ciudadano ciudadano;

        contador = 0;
        bytesLeidos = 0;
        registrosEnBloque = 0;
        i = 0;
        ciudadano = null;

        bloque = new byte[tamanoRegistro * 4096];

        if (archivo != null) {
            try {
                archivo.seek(0);
                bytesLeidos = archivo.read(bloque);
                while (bytesLeidos > 0) {
                    registrosEnBloque = bytesLeidos / tamanoRegistro;
                    for (i = 0; i < registrosEnBloque; i++) {
                        ciudadano = deserializarCiudadano(bloque, i * tamanoRegistro);
                        if (imprimir) {
                            ciudadano.mostrar();
                        }
                        contador++;
                    }
                    bytesLeidos = archivo.read(bloque);
                }
            } catch (IOException e) {
                System.out.println("Error al listar archivo secuencial: " + e.getMessage());
            }
        }

        return contador;
    }

    public int reconstruirIndice(ArbolB arbol) {
        int contador;
        byte[] bloque;
        int bytesLeidos;
        int registrosEnBloque;
        int i;
        int pos;
        int dniActual;
        long offsetBloque;
        long offsetActual;
        ByteBuffer buffer;

        contador = 0;
        bytesLeidos = 0;
        registrosEnBloque = 0;
        i = 0;
        pos = 0;
        dniActual = 0;
        offsetBloque = 0;
        offsetActual = 0;
        buffer = null;

        bloque = new byte[tamanoRegistro * 4096];

        if (archivo != null && arbol != null) {
            try {
                archivo.seek(0);
                bytesLeidos = archivo.read(bloque);
                while (bytesLeidos > 0) {
                    registrosEnBloque = bytesLeidos / tamanoRegistro;
                    for (i = 0; i < registrosEnBloque; i++) {
                        pos = i * tamanoRegistro;
                        buffer = ByteBuffer.wrap(bloque, pos, tamanoRegistro);
                        dniActual = buffer.getInt();
                        offsetActual = offsetBloque + pos;
                        arbol.insertar(dniActual, offsetActual);
                        contador++;
                    }
                    offsetBloque = offsetBloque + bytesLeidos;
                    bytesLeidos = archivo.read(bloque);
                }
            } catch (IOException e) {
                System.out.println("Error al reconstruir indice: " + e.getMessage());
            }
        }

        return contador;
    }

    public long obtenerCantidadRegistros() {
        long cantidad;

        cantidad = 0;

        if (archivo != null) {
            try {
                cantidad = archivo.length() / tamanoRegistro;
            } catch (IOException e) {
                cantidad = 0;
            }
        }

        return cantidad;
    }

    public int getTamanoRegistro() {
        return tamanoRegistro;
    }

    private void serializarCiudadano(Ciudadano ciudadano, byte[] destino, int posicion) {
        ByteBuffer buffer;
        byte[] bytesNombre;
        byte flagVoto;
        int limite;
        int i;

        buffer = null;
        bytesNombre = null;
        flagVoto = 0;
        limite = 0;
        i = 0;

        buffer = ByteBuffer.wrap(destino, posicion, tamanoRegistro);
        buffer.putInt(ciudadano.getDni());
        buffer.putInt(ciudadano.getUbigeo());
        buffer.putInt(ciudadano.getMesaVotacion());

        if (ciudadano.isHaVotado()) {
            flagVoto = 1;
        }
        buffer.put(flagVoto);

        bytesNombre = ciudadano.getNombres().getBytes(StandardCharsets.ISO_8859_1);
        limite = bytesNombre.length;
        if (limite > longitudNombre) {
            limite = longitudNombre;
        }

        for (i = 0; i < limite; i++) {
            buffer.put(bytesNombre[i]);
        }
        for (i = limite; i < longitudNombre; i++) {
            buffer.put((byte) ' ');
        }
    }

    private Ciudadano deserializarCiudadano(byte[] origen, int posicion) {
        ByteBuffer buffer;
        int dni;
        int ubigeo;
        int mesaVotacion;
        boolean haVotado;
        byte[] bytesNombre;
        String nombres;
        Ciudadano ciudadano;

        buffer = null;
        dni = 0;
        ubigeo = 0;
        mesaVotacion = 0;
        haVotado = false;
        nombres = "";
        ciudadano = null;

        bytesNombre = new byte[longitudNombre];

        buffer = ByteBuffer.wrap(origen, posicion, tamanoRegistro);
        dni = buffer.getInt();
        ubigeo = buffer.getInt();
        mesaVotacion = buffer.getInt();
        haVotado = (buffer.get() == 1);
        buffer.get(bytesNombre);
        nombres = new String(bytesNombre, StandardCharsets.ISO_8859_1).trim();

        ciudadano = new Ciudadano(dni, ubigeo, mesaVotacion, haVotado, nombres);

        return ciudadano;
    }
}
