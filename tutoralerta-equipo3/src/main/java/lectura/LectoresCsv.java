package lectura;

import java.io.IOException;
import java.time.LocalDate;
import java.util.Set;
import java.util.HashSet;
import modelo.Evaluacion;
import modelo.Asistencia;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import modelo.Estudiante;
import modelo.Nota;

public class LectoresCsv {

    // LECTOR DE NOTAS
    public static class LectorNotasCsv implements FuenteDatos<Nota> {

        private final Path rutaArchivo;

        public LectorNotasCsv(Path rutaArchivo) {
            this.rutaArchivo = rutaArchivo;
        }

        @Override
        public List<Nota> leer() {
            List<Nota> notas = new ArrayList<>();
            Set<Integer> identificadores = new HashSet<>();
            Set<String> relaciones = new HashSet<>();

            if (!Files.exists(rutaArchivo)) {
                System.out.println("Aviso: No se encontró " + rutaArchivo);
                return notas;
            }

            try {
                List<String> lineas = Files.readAllLines(rutaArchivo, StandardCharsets.UTF_8);

                for (int i = 0; i < lineas.size(); i++) {
                    String linea = lineas.get(i).replace("\uFEFF", "").trim();

                    if (linea.isEmpty()) {
                        continue;
                    }
                    
                    if (i == 0 && linea.replace(',', ';').equalsIgnoreCase("id_nota;cedula;id_evaluacion;calificacion")) 
                    {
                        continue;
                    }

                    String separador = linea.contains(";") ? ";" : ",";
                    String[] partes = linea.split(separador, -1);

                    if (partes.length == 4) {
                        try {
                            int id_Nota = Integer.parseInt(partes[0].trim());
                            String cedula = partes[1].trim();
                            int id_Evaluacion = Integer.parseInt(partes[2].trim());
                            double calificacion = Double.parseDouble(partes[3].trim().replace(',', '.'));

                            if (id_Nota <= 0 || id_Evaluacion <= 0 || !cedula.matches("\\d{10}")
                                    || !Double.isFinite(calificacion)
                                    || calificacion < 0 || calificacion > 20) {
                                throw new IllegalArgumentException(
                                        "Registro inválido en línea " + (i + 1));
                            }
                            
                            if (!identificadores.add(id_Nota)) {
                                throw new IllegalArgumentException("ID de nota duplicado: " + id_Nota);
                            }
                            
                            String relacion = cedula + ";" + id_Evaluacion;
                            if (!relaciones.add(relacion)) {
                                throw new IllegalArgumentException(
                                        "Nota duplicada para el estudiante " + cedula);
                            }
                            
                            notas.add(new Nota(
                                    id_Nota,
                                    cedula,
                                    id_Evaluacion,
                                    calificacion
                            ));
                                
                        } catch (NumberFormatException e) {
                            System.out.println("Registro inválido en línea " + (i + 1));
                            throw e;
                        }
                    } else {
                        throw new IllegalArgumentException(
                                "Registro inválido en línea " + (i + 1));
                    }
                }

            } catch (IOException e) {
                System.out.println("Error al leer notas.csv: " + e.getMessage());
                throw new IllegalStateException("Error al leer notas.csv", e);
            }
            
            return notas;
        }
    }

    // LECTOR DE ESTUDIANTES
    public static class LectorEstudiantesCsv implements FuenteDatos<Estudiante> {

        private final Path rutaArchivo;
        Set<String> cedulas = new HashSet<>();
        public LectorEstudiantesCsv(Path rutaArchivo) {
            this.rutaArchivo = rutaArchivo;
        }

        @Override
        public List<Estudiante> leer() {
            List<Estudiante> estudiantes = new ArrayList<>();

            if (!Files.exists(rutaArchivo)) {
                System.out.println("Aviso: No se encontró " + rutaArchivo);
                throw new IllegalStateException("No se encontró " + rutaArchivo);
            }

            try {
                List<String> lineas = Files.readAllLines(rutaArchivo, StandardCharsets.UTF_8);

                for (int i = 0; i < lineas.size(); i++) {
                    String linea = lineas.get(i).replace("\uFEFF", "").trim();

                    if (linea.isEmpty()) {
                        continue;
                    }

                    if (i == 0 && linea.toLowerCase().startsWith("cedula")) {
                        continue;
                    }

                    String separador = linea.contains(";") ? ";" : ",";
                    String[] partes = linea.split(separador, -1);

                    if (partes.length == 4) {
                        String cedula = partes[0].trim();
                        String nombres = partes[1].trim();
                        String apellidos = partes[2].trim();
                        String correo = partes[3].trim();
                        if (!cedula.matches("\\d{10}")) {
                            throw new IllegalArgumentException(
                                    "Cédula inválida en línea " + (i + 1));
                        }

                        if (!cedulas.add(cedula)) {
                            throw new IllegalArgumentException(
                                    "Cédula duplicada: " + cedula);
                        }
                        
                        estudiantes.add(new Estudiante(
                                cedula,
                                nombres,
                                apellidos,
                                correo
                        ));
                    } else {
                        throw new IllegalArgumentException(
                                "Registro inválido en línea " + (i + 1));
                    }
                }

            } catch (Exception e) {
                System.out.println("Error al leer estudiantes.csv: " + e.getMessage());
                throw new IllegalStateException("Error al leer estudiantes.csv", e);
            }

            return estudiantes;
        }
    }
    
    // LECTOR DE EVALUACIONES
    public static class LectorEvaluacionesCsv implements FuenteDatos<Evaluacion> {

        private final Path rutaArchivo;

        public LectorEvaluacionesCsv(Path rutaArchivo) {
            this.rutaArchivo = rutaArchivo;
        }

        @Override
        public List<Evaluacion> leer() {
            List<Evaluacion> evaluaciones = new ArrayList<>();
            Set<Integer> identificadores = new HashSet<>();

            if (!Files.exists(rutaArchivo)) {
                System.out.println("Aviso: No se encontró " + rutaArchivo);
                return evaluaciones;
            }

            try {
                List<String> lineas = Files.readAllLines(rutaArchivo, StandardCharsets.UTF_8);

                for (int i = 0; i < lineas.size(); i++) {
                    String linea = lineas.get(i).replace("\uFEFF", "").trim();

                    if (linea.isEmpty()) {
                        continue;
                    }

                    if (i == 0 && linea.replace(',', ';').equalsIgnoreCase(
                            "id_evaluacion;nombre_evaluacion;fecha")) {
                        continue;
                    }
                    
                    String separador = linea.contains(";") ? ";" : ",";
                    String[] partes = linea.split(separador, -1);
                    
                    if (partes.length == 3) {
                        int id_Evaluacion = Integer.parseInt(partes[0].trim());
                        String nombre = partes[1].trim();
                        LocalDate fecha = LocalDate.parse(partes[2].trim());
                        if (id_Evaluacion <= 0 || nombre.isEmpty()) {
                            throw new IllegalArgumentException(
                                    "Registro inválido en línea " + (i + 1));
                        }
                        if (!identificadores.add(id_Evaluacion)) {
                            throw new IllegalArgumentException(
                                    "ID de evaluación duplicado: " + id_Evaluacion);
                        }
                        evaluaciones.add(new Evaluacion(
                                id_Evaluacion,
                                nombre,
                                fecha
                        ));
                    } else {
                        throw new IllegalArgumentException(
                                "Registro inválido en línea " + (i + 1));
                    }
                }
            } catch (IOException e) {
                System.out.println("Error al leer evaluaciones.csv: " + e.getMessage());
                throw new IllegalStateException(
                        "Error al leer evaluaciones.csv", e);
            }
            return evaluaciones;
        }
    }
    
    //LECTOR DE ASISTENCIAS
    public static class LectorAsistenciasCsv implements FuenteDatos<Asistencia> {

        private final Path rutaArchivo;

        public LectorAsistenciasCsv(Path rutaArchivo) {
            this.rutaArchivo = rutaArchivo;
        }

        @Override
        public List<Asistencia> leer() {
            List<Asistencia> asistencias = new ArrayList<>();
            Set<Integer> identificadores = new HashSet<>();
            Set<String> cedulas = new HashSet<>();

            if (!Files.exists(rutaArchivo)) {
                System.out.println("Aviso: No se encontró " + rutaArchivo);
                return asistencias;
            }
            try {
                List<String> lineas = Files.readAllLines(rutaArchivo, StandardCharsets.UTF_8);
                for (int i = 0; i < lineas.size(); i++) {
                    String linea = lineas.get(i).replace("\uFEFF", "").trim();
                    if (linea.isEmpty()) {
                        continue;
                    }

                    if (i == 0 && linea.replace(',', ';').equalsIgnoreCase(
                            "id_asistencia;cedula;presente")) {
                        continue;
                    }

                    String separador = linea.contains(";") ? ";" : ",";
                    String[] partes = linea.split(separador, -1);

                    if (partes.length == 3) {
                        int idAsistencia = Integer.parseInt(partes[0].trim());
                        String cedula = partes[1].trim();
                        String estado = partes[2].trim();

                        if (idAsistencia <= 0 || !cedula.matches("\\d{10}")) {
                            throw new IllegalArgumentException(
                                    "Registro inválido en línea " + (i + 1));
                        }

                        if (!estado.equalsIgnoreCase("true")
                                && !estado.equalsIgnoreCase("false")) {
                            throw new IllegalArgumentException(
                                    "Estado de asistencia inválido: " + estado);
                        }

                        boolean presente = Boolean.parseBoolean(estado);

                        if (!identificadores.add(idAsistencia)) {
                            throw new IllegalArgumentException(
                                    "ID de asistencia duplicado: " + idAsistencia);
                        }

                        if (!cedulas.add(cedula)) {
                            throw new IllegalArgumentException(
                                    "Asistencia duplicada para la cédula " + cedula);
                        }

                        asistencias.add(new Asistencia(
                                idAsistencia,
                                cedula,
                                presente
                        ));
                    } else {
                        throw new IllegalArgumentException(
                                "Registro inválido en línea " + (i + 1));
                    }
                }
            } catch (IOException e) {
                System.out.println("Error al leer " + rutaArchivo + ": " + e.getMessage());
                throw new IllegalStateException(
                        "Error al leer " + rutaArchivo, e);
            }
            return asistencias;
        }
    }
}