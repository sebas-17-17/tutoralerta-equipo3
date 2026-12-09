package controlador;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lectura.LectoresCsv.LectorNotasCsv;
import modelo.Estudiante;
import modelo.Evaluacion;
import modelo.Nota;

public class ControladorNota {

    private static final double NOTA_MIN = 0.0;
    private static final double NOTA_MAX = 20.0;
    private static final String CARPETA_NOTAS = "notas";
    private final ControladorEstudiante controladorEstudiante;

    public ControladorNota(ControladorEstudiante controladorEstudiante) {
        this.controladorEstudiante = controladorEstudiante;
        obtenerCarpetaNotas();
    }

    private File obtenerCarpetaNotas() {
        File directorio = new File(CARPETA_NOTAS);
        if (!directorio.exists()) {
            directorio.mkdir();
        }
        return directorio;
    }

    public String validarNombreEvaluacion(String nombreEvaluacion) {
        if (nombreEvaluacion == null || nombreEvaluacion.trim().isEmpty()) {
            throw new IllegalArgumentException("El campo Evaluación está vacío. Escriba el nombre de la evaluación (ej. Parcial 1, Taller 2).");
        }
        String limpia = nombreEvaluacion.trim();
        if (limpia.contains(";")) {
            throw new IllegalArgumentException("El nombre de la evaluación no puede contener el carácter punto y coma (;).");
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

    public List<Object[]> obtenerListaEstudiantesNotas(
            String nombreEvaluacion, String textoFecha) {

        validarNombreEvaluacion(nombreEvaluacion);
        validarFecha(textoFecha);

        List<Object[]> filas = new ArrayList<>();

        File archivoNotas = new File(obtenerCarpetaNotas(), "notas.csv");
        LectorNotasCsv lector = new LectorNotasCsv(archivoNotas.toPath());
        List<Nota> notasGuardadas = lector.leer();

        Map<String, String> calificaciones = new HashMap<>();
        for (Nota nota : notasGuardadas) {
            if (nota.nombreEvaluacion().equalsIgnoreCase(nombreEvaluacion.trim())) {
                calificaciones.put(
                        nota.cedulaEstudiante(),
                        String.valueOf(nota.calificacion())
                );
            }
        }

        List<Estudiante> estudiantes = controladorEstudiante.ordenPorApellido();

        for (Estudiante est : estudiantes) {
            String calificacion = calificaciones.getOrDefault(est.cedula(), "");
            filas.add(new Object[]{
                est.cedula(),
                est.apellidos() + " " + est.nombres(),
                calificacion
            });
        }

        return filas;
    }

    public double validarCalificacion(Object valorCelda, String nombreEstudiante) {
        if (valorCelda == null || valorCelda.toString().trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Falta ingresar la calificación de " + nombreEstudiante + ". Complete todas las notas antes de guardar."
            );
        }

        String texto = valorCelda.toString().trim().replace(',', '.');

        if (texto.startsWith("-")) {
            throw new IllegalArgumentException(
                    "La calificación de " + nombreEstudiante + " ('" + texto + "') no puede ser negativa. Ingrese un valor entre 0.00 y 20.00."
            );
        }

        if (!texto.matches("\\d+(\\.\\d{1,2})?")) {
            throw new IllegalArgumentException(
                    "Calificación inválida para " + nombreEstudiante + ": '" + texto + "'. Ingrese solo números con hasta 2 decimales (ej. 15.50)."
            );
        }

        double nota = Double.parseDouble(texto);
        if (nota < NOTA_MIN || nota > NOTA_MAX) {
            throw new IllegalArgumentException(
                    "Calificación fuera de rango para " + nombreEstudiante + " (" + nota + "). La escala permitida es de 0.00 a 20.00."
            );
        }

        return nota;
    }

    public List<Nota> validarYConstruirNotas(String nombreEvaluacion, String textoFecha, List<Object[]> filasTabla) {
        String evalLimpia = validarNombreEvaluacion(nombreEvaluacion);
        validarFecha(textoFecha);

        if (filasTabla == null || filasTabla.isEmpty()) {
            throw new IllegalArgumentException("No hay estudiantes cargados en la tabla. Presione 'Cargar Lista' antes de guardar.");
        }

        List<Nota> notasValidas = new ArrayList<>();
        for (Object[] fila : filasTabla) {
            String cedula = String.valueOf(fila[0]).trim();
            String estudiante = String.valueOf(fila[1]).trim();
            double calificacion = validarCalificacion(fila[2], estudiante);
            notasValidas.add(new Nota(cedula, evalLimpia, calificacion));
        }
        return notasValidas;
    }

    public void guardarEvaluacion(Evaluacion evaluacion) throws IOException {
        File archivo = new File(obtenerCarpetaNotas(), "evaluaciones.csv");
        List<String> lineas = new ArrayList<>();
        lineas.add("evaluacion;fecha");

        if (archivo.exists()) {
            for (String linea : Files.readAllLines(archivo.toPath(), StandardCharsets.UTF_8)) {
                String limpia = linea.replace("\uFEFF", "").trim();
                if (limpia.isEmpty() || limpia.toLowerCase().startsWith("evaluacion")) {
                    continue;
                }
                String[] partes = limpia.split(";");
                if (partes.length >= 2 && !partes[0].equalsIgnoreCase(evaluacion.nombre())) {
                    lineas.add(partes[0] + ";" + partes[1]);
                }
            }
        }
        lineas.add(evaluacion.nombre() + ";" + evaluacion.fecha());

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(archivo, StandardCharsets.UTF_8))) {
            bw.write('\uFEFF');
            for (String l : lineas) {
                bw.write(l);
                bw.newLine();
            }
        }
    }

    public void guardarNotas(List<Nota> nuevasNotas, String textoFecha) throws IOException {
        if (nuevasNotas == null || nuevasNotas.isEmpty()) {
            throw new IllegalArgumentException("No hay notas válidas para guardar.");
        }

        String nombreEval = validarNombreEvaluacion(nuevasNotas.get(0).nombreEvaluacion());
        LocalDate fechaEval = validarFecha(textoFecha);

        guardarEvaluacion(new Evaluacion(nombreEval, fechaEval));

        File archivo = new File(obtenerCarpetaNotas(), "notas.csv");
        List<Nota> anteriores = new LectorNotasCsv(archivo.toPath()).leer();
        List<String> lineas = new ArrayList<>();
        lineas.add("cedula;evaluacion;calificacion");

        for (Nota n : anteriores) {
            if (!n.nombreEvaluacion().equalsIgnoreCase(nombreEval)) {
                lineas.add(n.cedulaEstudiante() + ";" + n.nombreEvaluacion() + ";" + n.calificacion());
            }
        }
        for (Nota n : nuevasNotas) {
            lineas.add(n.cedulaEstudiante() + ";" + n.nombreEvaluacion() + ";" + n.calificacion());
        }

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(archivo, StandardCharsets.UTF_8))) {
            bw.write('\uFEFF');
            for (String l : lineas) {
                bw.write(l);
                bw.newLine();
            }
        }
    }
}
