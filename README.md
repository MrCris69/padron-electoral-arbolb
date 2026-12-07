# Padrón Electoral Indexado con Árbol B en Java

Trabajo Final del curso **Estructuras de Datos (SI2418)** — Facultad de Ingeniería Industrial, Escuela Profesional de Ingeniería Informática, **Universidad Nacional de Piura (UNP)**, Ciclo 2026-II.

## Descripción
Aplicación en Java que almacena registros de ciudadanos de un padrón electoral en un archivo binario de organización secuencial (`data/padron.dat`, registros de longitud fija de 48 bytes) e indexa las claves `DNI` mediante un **Árbol B** en memoria (grado mínimo `t = 32`), permitiendo acceso directo a cualquier registro por su `byteOffset` mediante `RandomAccessFile`.

## Estructura del Proyecto
- `padronelectoral.modelo`: Entidades `Ciudadano` y `EntradaIndice`.
- `padronelectoral.estructura`: Implementación del Árbol B (`Nodo`, `ArbolB`) con inserción, división de nodos, búsqueda binaria interna, recorrido inorden y liberación recursiva de memoria.
- `padronelectoral.persistencia`: Manejador de archivo secuencial binario (`ArchivoSecuencial`).
- `padronelectoral.benchmark`: Ejecutor experimental (`Experimento`) para 30 corridas en escalas de $10^4$, $10^5$ y $10^6$ registros con exportación a CSV.
- `padronelectoral.app`: Clase principal `Aplicacion` con menú interactivo.

## Ejecución en NetBeans (Java with Ant)
1. Abrir el proyecto en NetBeans.
2. Verificar en **Properties → Run → Main Class** que la clase principal sea `padronelectoral.app.Aplicacion`.
3. Ejecutar el proyecto (`F6`).
4. Seleccionar la opción **6** del menú para correr las 30 repeticiones en $10^4$, $10^5$ y $10^6$ registros. Los resultados tabulados se generan en:
   - `resultados/tiempos_detalle.csv`
   - `resultados/tiempos_resumen.csv`