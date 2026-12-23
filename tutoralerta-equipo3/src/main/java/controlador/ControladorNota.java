package controlador;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lectura.LectoresCsv.LectorNotasCsv;
import modelo.Estudiante;
import modelo.Evaluacion;
import modelo.Nota;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashSet;
import java.util.Set;

public class ControladorNota {

    private static final double NOTA_MIN = 0.0;
    private static final double NOTA_MAX = 20.0;
    private final ControladorEstudiante controladorEstudiante;
    private final ControladorEvaluacion controladorEvaluacion;

    public ControladorNota(ControladorEstudiante controladorEstudiante) {
        this.controladorEstudiante = controladorEstudiante;
        this.controladorEvaluacion = new ControladorEvaluacion();
    }

    public String validarNombreEvaluacion(String nombreEvaluacion) {
        return controladorEvaluacion.validarNombreEvaluacion(nombreEvaluacion);
    }

    public LocalDate validarFecha(String textoFecha) {
        return controladorEvaluacion.validarFecha(textoFecha);
    }

    private void validarRelacionEstudiante(String cedula) {
        if (cedula == null || !cedula.matches("\\d{10}")) {
            throw new IllegalArgumentException(
                    "La cédula del estudiante debe contener exactamente 10 dígitos.");
        }
        if (!controladorEstudiante.existeCedula(cedula)) {
            throw new IllegalArgumentException(
                    "No existe un estudiante registrado con la cédula " + cedula + ".");
        }
    }
    
    public List<Nota> obtenerNotasEvaluacion(int id_Evaluacion)
            throws IOException {

        Path archivo = controladorEvaluacion.obtenerArchivoNotas(id_Evaluacion);

        if (Files.notExists(archivo)) {
            return new ArrayList<>();
        }

        if (!Files.isRegularFile(archivo)) {
            throw new IOException(
                    "No se puede acceder al archivo " + archivo);
        }
        LectorNotasCsv lector = new LectorNotasCsv(archivo);
        List<Nota> notas = lector.leer();
        for (Nota nota : notas) {
            validarRelacionEstudiante(nota.cedulaEstudiante());
            if (nota.id_Evaluacion() != id_Evaluacion) {
                throw new IllegalArgumentException("La nota con ID " + nota.id_Nota()
                        + " no pertenece a la evaluación "+ id_Evaluacion + ".");
            }
        }
        return notas;
    }
    
    public List<Object[]> obtenerListaEstudiantesNotas(
            String nombreEvaluacion, String textoFecha) {
        String nombre = validarNombreEvaluacion(nombreEvaluacion);
        LocalDate fecha = validarFecha(textoFecha);
        List<Object[]> filas = new ArrayList<>();
        Map<String, String> calificaciones = new HashMap<>();

        try {
            Evaluacion evaluacion = controladorEvaluacion.buscarEvaluacion(
                    nombre, fecha);
            if (evaluacion != null) {
                List<Nota> notasGuardadas = obtenerNotasEvaluacion(
                        evaluacion.id_Evaluacion());
                for (Nota nota : notasGuardadas) {
                    calificaciones.put(
                            nota.cedulaEstudiante(),
                            String.valueOf(nota.calificacion())
                    );
                }
            }

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Error al recuperar las notas: " + e.getMessage(), e);
        }
        List<Estudiante> estudiantes = controladorEstudiante.ordenPorApellido();

        for (Estudiante est : estudiantes) {
            String calificacion = calificaciones.getOrDefault(
                    est.cedula(), "");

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

    private int generarIdNota() throws IOException {
        int id_Mayor = 0;
        Set<Integer> identificadores = new HashSet<>();

        List<Evaluacion> evaluaciones =
                controladorEvaluacion.obtenerEvaluaciones();

        for (Evaluacion evaluacion : evaluaciones) {
            List<Nota> notas = obtenerNotasEvaluacion(
                    evaluacion.id_Evaluacion());

            for (Nota nota : notas) {
                if (!identificadores.add(nota.id_Nota())) {
                    throw new IllegalArgumentException(
                            "ID de nota duplicado: " + nota.id_Nota());
                }

                if (nota.id_Nota() > id_Mayor) {
                    id_Mayor = nota.id_Nota();
                }
            }
        }

        return Math.addExact(id_Mayor, 1);
    }
    
    public List<Nota> validarYConstruirNotas(String nombreEvaluacion, String textoFecha,
            List<Object[]> filasTabla) throws IOException {

        String nombre = validarNombreEvaluacion(nombreEvaluacion);
        LocalDate fecha = validarFecha(textoFecha);

        if (filasTabla == null || filasTabla.isEmpty()) {
            throw new IllegalArgumentException(
                    "No hay estudiantes cargados en la tabla. Presione 'Cargar Lista' antes de guardar.");
        }

        List<String> cedulas = new ArrayList<>();
        Map<String, Double> calificaciones = new HashMap<>();

        for (Object[] fila : filasTabla) {
            String cedula = String.valueOf(fila[0]).trim();
            String estudiante = String.valueOf(fila[1]).trim();

            validarRelacionEstudiante(cedula);

            double calificacion = validarCalificacion(
                    fila[2], estudiante);

            if (calificaciones.containsKey(cedula)) {
                throw new IllegalArgumentException(
                        "Nota duplicada para el estudiante " + cedula);
            }

            cedulas.add(cedula);
            calificaciones.put(cedula, calificacion);
        }

        int siguienteId = generarIdNota();

        Evaluacion evaluacion =
                controladorEvaluacion.obtenerOCrearEvaluacion(
                        nombre, fecha.toString());

        int id_Evaluacion = evaluacion.id_Evaluacion();

        List<Nota> notasAnteriores =
                obtenerNotasEvaluacion(id_Evaluacion);

        Map<String, Integer> identificadores = new HashMap<>();

        for (Nota nota : notasAnteriores) {
            identificadores.put(
                    nota.cedulaEstudiante(), nota.id_Nota());
        }

        List<Nota> notasValidas = new ArrayList<>();

        for (String cedula : cedulas) {
            int id_Nota;

            if (identificadores.containsKey(cedula)) {
                id_Nota = identificadores.get(cedula);
            } else {
                id_Nota = siguienteId;
                siguienteId = Math.addExact(siguienteId, 1);
            }

            notasValidas.add(new Nota(
                    id_Nota,
                    cedula,
                    id_Evaluacion,
                    calificaciones.get(cedula)
            ));
        }

        return notasValidas;
    }

    public void guardarNotas(List<Nota> nuevasNotas,
            String textoFecha) throws IOException {

        if (nuevasNotas == null || nuevasNotas.isEmpty()) {
            throw new IllegalArgumentException(
                    "No hay notas válidas para guardar.");
        }

        LocalDate fecha = validarFecha(textoFecha);
        int id_Evaluacion = nuevasNotas.get(0).id_Evaluacion();

        Evaluacion evaluacion =
                controladorEvaluacion.buscarEvaluacion(id_Evaluacion);

        if (evaluacion == null) {
            throw new IllegalArgumentException(
                    "No existe una evaluación con el ID "
                    + id_Evaluacion);
        }

        if (!evaluacion.fecha().equals(fecha)) {
            throw new IllegalArgumentException(
                    "La fecha no corresponde a la evaluación registrada.");
        }

        Map<Integer, Nota> identificadores = new HashMap<>();

        for (Evaluacion registrada :
                controladorEvaluacion.obtenerEvaluaciones()) {

            for (Nota nota :
                    obtenerNotasEvaluacion(registrada.id_Evaluacion())) {

                if (identificadores.putIfAbsent(
                        nota.id_Nota(), nota) != null) {

                    throw new IllegalArgumentException(
                            "ID de nota duplicado: " + nota.id_Nota());
                }
            }
        }

        Map<String, Nota> notasFinales = new HashMap<>();

        for (Nota nota : obtenerNotasEvaluacion(id_Evaluacion)) {
            notasFinales.put(nota.cedulaEstudiante(), nota);
        }

        Set<Integer> nuevosIdentificadores = new HashSet<>();
        Set<String> cedulas = new HashSet<>();

        for (Nota nota : nuevasNotas) {
            validarRelacionEstudiante(nota.cedulaEstudiante());

            if (nota.id_Evaluacion() != id_Evaluacion) {
                throw new IllegalArgumentException(
                        "La nota no pertenece a la evaluación seleccionada.");
            }

            if (nota.id_Nota() <= 0
                    || !nuevosIdentificadores.add(nota.id_Nota())) {
                throw new IllegalArgumentException(
                        "ID de nota inválido o duplicado: "
                        + nota.id_Nota());
            }

            if (!cedulas.add(nota.cedulaEstudiante())) {
                throw new IllegalArgumentException(
                        "Nota duplicada para el estudiante "
                        + nota.cedulaEstudiante());
            }

            if (!Double.isFinite(nota.calificacion())
                    || nota.calificacion() < NOTA_MIN
                    || nota.calificacion() > NOTA_MAX) {
                throw new IllegalArgumentException(
                        "Calificación fuera del rango permitido.");
            }

            Nota registrada = identificadores.get(nota.id_Nota());

            if (registrada != null
                    && (!registrada.cedulaEstudiante().equals(
                            nota.cedulaEstudiante())
                    || registrada.id_Evaluacion() != id_Evaluacion)) {

                throw new IllegalArgumentException(
                        "El ID de nota pertenece a otro registro.");
            }

            Nota anterior = notasFinales.get(
                    nota.cedulaEstudiante());

            if (anterior != null
                    && anterior.id_Nota() != nota.id_Nota()) {
                throw new IllegalArgumentException(
                        "No se puede modificar el ID de una nota existente.");
            }

            notasFinales.put(nota.cedulaEstudiante(), nota);
        }

        List<Nota> notasOrdenadas =
                new ArrayList<>(notasFinales.values());

        notasOrdenadas.sort(
                (a, b) -> Integer.compare(a.id_Nota(), b.id_Nota()));

        Path archivo = controladorEvaluacion.obtenerArchivoNotas(
                id_Evaluacion);

        Path temporal = Files.createTempFile(
                archivo.getParent(), "notas_", ".tmp");

        try {
            try (BufferedWriter bw = Files.newBufferedWriter(
                    temporal, StandardCharsets.UTF_8)) {

                bw.write('\uFEFF');
                bw.write("id_nota;cedula;id_evaluacion;calificacion");
                bw.newLine();

                for (Nota nota : notasOrdenadas) {
                    bw.write(nota.id_Nota() + ";"
                            + nota.cedulaEstudiante() + ";"
                            + nota.id_Evaluacion() + ";"
                            + nota.calificacion());

                    bw.newLine();
                }
            }

            Files.move(temporal, archivo,
                    StandardCopyOption.REPLACE_EXISTING);

        } finally {
            Files.deleteIfExists(temporal);
        }
    }
    public double calcularPromedio(List<Double> calificaciones) {
        if (calificaciones == null || calificaciones.isEmpty()) {
            throw new IllegalArgumentException(
                    "La lista de calificaciones no puede estar vacía.");
        }
        double suma = 0.0;
        for (Double cal : calificaciones) {
            if (cal == null || !Double.isFinite(cal) || cal < NOTA_MIN || cal > NOTA_MAX) {
                throw new IllegalArgumentException(
                        "Calificación inválida para calcular promedio: " + cal);
            }
            suma += cal;
        }
        return Math.round((suma / calificaciones.size()) * 100.0) / 100.0;
    }
    
    public String formatearPromedio(List<Double> calificaciones) {
        if (calificaciones == null || calificaciones.isEmpty()) {
            return "Sin notas";
        }
        double promedio = calcularPromedio(calificaciones);
        return String.format(java.util.Locale.US, "%.2f", promedio).replace('.', ',');
    }
    
    public List<Double> obtenerDetalleNotas(List<Double> calificaciones) {
    if (calificaciones == null) {
        return List.of();
    }
    return List.copyOf(calificaciones);
    }
}
