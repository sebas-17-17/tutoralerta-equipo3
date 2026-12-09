
package controlador;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import lectura.RutasDatos;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import lectura.LectoresCsv.LectorEvaluacionesCsv;
import modelo.Evaluacion;

public class ControladorEvaluacion {    
        private static final String ARCHIVO_EVALUACIONES = "evaluaciones.csv";
    
    private String formatearNombreArchivo(String nombreEvaluacion) {
        String nombre = nombreEvaluacion.trim();

        nombre = nombre.replaceAll("[\\\\/:*?\"<>|]", "_");
        nombre = nombre.replaceAll("\\s+", "_");
        nombre = nombre.replaceAll("_+", "_");
        nombre = nombre.replaceAll("^[._]+|[._]+$", "");

        if (nombre.isEmpty()) {
            nombre = "Evaluacion";
        }

        return nombre;
    }
    
    private Path obtenerCarpetaNotas() throws IOException {
        return RutasDatos.obtenerCarpetaNotas();
    }
    
    private Path obtenerArchivoEvaluaciones() throws IOException {
        return obtenerCarpetaNotas().resolve(ARCHIVO_EVALUACIONES);
    }
    
    private int generarIdEvaluacion(List<Evaluacion> evaluaciones) {
        int id_Mayor = 0;
        for (Evaluacion evaluacion : evaluaciones) {
            if (evaluacion.id_Evaluacion() > id_Mayor) {
                id_Mayor = evaluacion.id_Evaluacion();
            }
        }
        return Math.addExact(id_Mayor, 1);
    }
    
    private void guardarEvaluaciones(List<Evaluacion> evaluaciones)
            throws IOException {
        Path archivo = obtenerArchivoEvaluaciones();
        Path temporal = Files.createTempFile(
                obtenerCarpetaNotas(), "evaluaciones_", ".tmp");
        try {
            try (BufferedWriter bw = Files.newBufferedWriter(
                    temporal, StandardCharsets.UTF_8)) {
                bw.write('\uFEFF');
                bw.write("id_evaluacion;nombre_evaluacion;fecha");
                bw.newLine();
                for (Evaluacion evaluacion : evaluaciones) {
                    bw.write(evaluacion.id_Evaluacion() + ";"
                            + evaluacion.nombre() + ";"
                            + evaluacion.fecha());

                    bw.newLine();
                }
            }
            Files.move(temporal, archivo,
                    StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temporal);
        }
    }
    
    public String validarNombreEvaluacion(String nombreEvaluacion) {
        if (nombreEvaluacion == null || nombreEvaluacion.trim().isEmpty()) {
            throw new IllegalArgumentException("El campo Evaluación está vacío. Escriba el nombre de la evaluación (ej. Parcial 1, Taller 2).");
        }

        String limpia = nombreEvaluacion.trim();
        if (limpia.contains(";")) {
            throw new IllegalArgumentException("El nombre de la evaluación no puede contener el carácter punto y coma (;).");
        }
        if (limpia.contains("\n") || limpia.contains("\r")) {
            throw new IllegalArgumentException("El nombre de la evaluación no puede contener saltos de línea.");
        }
        return limpia;
    }
    
    public LocalDate validarFecha(String textoFecha) {
        if (textoFecha == null || textoFecha.trim().isEmpty()) {
            throw new IllegalArgumentException("El campo Fecha está vacío. Ingrese una fecha en formato AAAA-MM-DD (ej. 2026-12-08).");
        }
        String limpia = textoFecha.trim();
        if (!limpia.matches("\\d{4}-\\d{2}-\\d{2}")) {
            throw new IllegalArgumentException("Formato de fecha inválido ('" + limpia + "'). Use exactamente AAAA-MM-DD (ej. 2026-12-08).");
        }
        
        try {
            return LocalDate.parse(limpia);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("La fecha '" + limpia + "' no existe en el calendario. Verifique el mes y el día.");
        }
    }
    
    public List<Evaluacion> obtenerEvaluaciones() throws IOException {
        Path archivo = obtenerArchivoEvaluaciones();

        if (!Files.isRegularFile(archivo)) {
            throw new IOException("No se encontró el archivo evaluaciones.csv.");
        }

        LectorEvaluacionesCsv lector = new LectorEvaluacionesCsv(archivo);
        return lector.leer();
    }
    
    public Evaluacion buscarEvaluacion(String nombreEvaluacion, LocalDate fecha)
            throws IOException {

        String nombre = validarNombreEvaluacion(nombreEvaluacion);

        if (fecha == null) {
            throw new IllegalArgumentException("La fecha de la evaluación es obligatoria.");
        }

        for (Evaluacion evaluacion : obtenerEvaluaciones()) {
            if (evaluacion.nombre().equalsIgnoreCase(nombre)
                    && evaluacion.fecha().equals(fecha)) {
                return evaluacion;
            }
        }

        return null;
    }
    
    public Evaluacion buscarEvaluacion(int id_Evaluacion) throws IOException {
        for (Evaluacion evaluacion : obtenerEvaluaciones()) {
            if (evaluacion.id_Evaluacion() == id_Evaluacion) {
                return evaluacion;
            }
        }
        return null;
    }
    
    public Evaluacion obtenerOCrearEvaluacion(String nombreEvaluacion, String textoFecha) 
            throws IOException {
        String nombre = validarNombreEvaluacion(nombreEvaluacion);
        LocalDate fecha = validarFecha(textoFecha);
        List<Evaluacion> evaluaciones = obtenerEvaluaciones();
        for (Evaluacion evaluacion : evaluaciones) {
            if (evaluacion.nombre().equalsIgnoreCase(nombre)
                    && evaluacion.fecha().equals(fecha)) {
                return evaluacion;
            }
        }
        int id_Evaluacion = generarIdEvaluacion(evaluaciones);

        Evaluacion nuevaEvaluacion = new Evaluacion(
                id_Evaluacion,
                nombre,
                fecha
        );
        evaluaciones.add(nuevaEvaluacion);
        guardarEvaluaciones(evaluaciones);
        return nuevaEvaluacion;
    }
    
    public Path obtenerArchivoNotas(int id_Evaluacion) throws IOException {
        Evaluacion evaluacion = buscarEvaluacion(id_Evaluacion);

        if (evaluacion == null) {
            throw new IllegalArgumentException(
                    "No existe una evaluación con el ID " + id_Evaluacion);
        }

        String nombreArchivo = formatearNombreArchivo(
                evaluacion.nombre());

        return obtenerCarpetaNotas().resolve(
                "notas_" + id_Evaluacion + "_" + nombreArchivo + ".csv");
    }
    
}
