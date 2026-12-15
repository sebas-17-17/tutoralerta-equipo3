package controlador;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.nio.file.Files;
import java.nio.file.Path;
import lectura.RutasDatos;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import lectura.LectoresCsv.LectorAsistenciasCsv;
import modelo.Asistencia;
import modelo.Estudiante;
import java.util.Comparator;

public class ControladorSesion {
    private final ControladorEstudiante controladorEstudiante;

    public ControladorSesion(ControladorEstudiante controladorEstudiante) {
        this.controladorEstudiante = controladorEstudiante;
    }

    private Path obtenerCarpetaAsistencias() {
        return RutasDatos.obtenerCarpetaAsistencias();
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

    private Path obtenerArchivoAsistencia(LocalDate fecha) {
        return obtenerCarpetaAsistencias().resolve(
                "asistencia_" + fecha + ".csv");
    }
    
    public boolean existeSesionFecha(String textoFecha) {
        LocalDate fechaSeleccionada = validarFecha(textoFecha);
        Path archivoDia = obtenerArchivoAsistencia(
                fechaSeleccionada);

        return Files.isRegularFile(archivoDia);
    }

    private void validarRelacionEstudiante(String cedula) {
        if (cedula == null || !cedula.matches("\\d{10}")) {
            throw new IllegalArgumentException(
                    "La cédula del estudiante debe contener exactamente 10 dígitos.");
        }

        if (!controladorEstudiante.existeCedula(cedula)) {
            throw new IllegalArgumentException("No existe un estudiante registrado con la cédula "
                    + cedula + ".");
        }
    }
    
    public List<Asistencia> obtenerAsistenciasFecha(LocalDate fecha) {
        Path archivo = obtenerArchivoAsistencia(fecha);

        if (Files.notExists(archivo)) {
            return new ArrayList<>();
        }

        if (!Files.isRegularFile(archivo)) {
            throw new IllegalStateException("No se puede acceder al archivo " + archivo);
        }

        LectorAsistenciasCsv lector =
                new LectorAsistenciasCsv(archivo);

        List<Asistencia> asistencias = lector.leer();

        for (Asistencia asistencia : asistencias) {
            validarRelacionEstudiante(
                    asistencia.cedulaEstudiante());
        }

        return asistencias;
    }
    
    public List<Object[]> cargarListaPresentes(String textoFecha) {
        LocalDate fechaSeleccionada = validarFecha(textoFecha);
        List<Object[]> filas = new ArrayList<>();
        Map<String, Asistencia> asistenciasGuardadas = new HashMap<>();

        for (Asistencia asistencia :
                obtenerAsistenciasFecha(fechaSeleccionada)) {asistenciasGuardadas.put(
                    asistencia.cedulaEstudiante(), asistencia);
        }

        boolean sesionExistente = existeSesionFecha(textoFecha);
        List<Estudiante> estudiantes = controladorEstudiante.ordenPorApellido();
        System.out.println("Ruta de asistencias: " + obtenerCarpetaAsistencias().toAbsolutePath());
        System.out.println("Estudiantes cargados: " + estudiantes.size());
        System.out.println("Asistencias recuperadas: " + asistenciasGuardadas.size());
        for (Estudiante est : estudiantes) {
            Asistencia asistencia = asistenciasGuardadas.get(est.cedula());
            boolean presente = asistencia != null ? asistencia.presente() : !sesionExistente;

            filas.add(new Object[]{
                est.cedula(),
                est.apellidos() + " " + est.nombres(),
                presente
            });
        }

        return filas;
    }
    
    public void validarFilasAsistencia(List<Object[]> datosTabla) {
        if (datosTabla == null || datosTabla.isEmpty()) {
            throw new IllegalArgumentException(
                    "No hay estudiantes cargados en la tabla. Presione 'Cargar Lista' antes de guardar.");
        }

        Set<String> cedulas = new HashSet<>();

        for (Object[] fila : datosTabla) {
            if (fila == null || fila.length != 3) {
                throw new IllegalArgumentException(
                        "Registro de asistencia inválido.");
            }

            String cedula = String.valueOf(fila[0]).trim();
            String nombre = String.valueOf(fila[1]).trim();

            validarRelacionEstudiante(cedula);

            if (!cedulas.add(cedula)) {
                throw new IllegalArgumentException(
                        "Asistencia duplicada para la cédula " + cedula);
            }

            if (!(fila[2] instanceof Boolean)) {
                throw new IllegalArgumentException(
                        "Estado de asistencia inválido para " + nombre);
            }
        }
    }
    
    public String formatearPorcentajeAsistencia(int sesionesPresentes, int sesionesRegistradas) {
        if (sesionesRegistradas < 0 || sesionesPresentes < 0 || sesionesPresentes > sesionesRegistradas) {
            throw new IllegalArgumentException(
                    "Valores de sesiones inválidos: presentes=" + sesionesPresentes
                    + ", registradas=" + sesionesRegistradas);
        }
        if (sesionesRegistradas == 0) {
            return "Sin datos";
        }
        double porcentaje = calcularPorcentajeAsistencia(sesionesPresentes, sesionesRegistradas);
        String formateado = String.format(java.util.Locale.US, "%.1f", porcentaje).replace('.', ',');
        return formateado + " %";
    }
    
    private int generarIdAsistencia() throws IOException {
        int id_Mayor = 0;
        Set<Integer> identificadores = new HashSet<>();
        try (Stream<Path> archivos = Files.list(obtenerCarpetaAsistencias())) {

            List<Path> archivosAsistencia = archivos.filter(archivo -> archivo.getFileName()
                            .toString().startsWith("asistencia_"))
                    .filter(archivo -> archivo.getFileName().toString().endsWith(".csv")).toList();

            for (Path archivo : archivosAsistencia) {
                if (!Files.isRegularFile(archivo)) {
                    throw new IOException("Archivo de asistencia inválido: " + archivo);
                }

                String nombreArchivo = archivo.getFileName().toString();

                String textoFecha = nombreArchivo.substring("asistencia_".length(),
                        nombreArchivo.length() - ".csv".length());
                LocalDate fecha = validarFecha(textoFecha);

                for (Asistencia asistencia : obtenerAsistenciasFecha(fecha)) {
                    if (!identificadores.add(asistencia.id_Asistencia())) {
                        throw new IllegalArgumentException("ID de asistencia duplicado: "
                                + asistencia.id_Asistencia());
                    }

                    if (asistencia.id_Asistencia() > id_Mayor) {
                        id_Mayor = asistencia.id_Asistencia();
                    }
                }
            }
        }

        return Math.addExact(id_Mayor, 1);
    }
    
    public void guardarAsistencia(String textoFecha, List<Object[]> datosTabla) {
        LocalDate fechaSeleccionada = validarFecha(textoFecha);
        validarFilasAsistencia(datosTabla);
        Path archivoDia = obtenerArchivoAsistencia(fechaSeleccionada);
        try {
            int siguienteId = generarIdAsistencia();
            Map<String, Asistencia> asistenciasFinales = new HashMap<>();

            for (Asistencia asistencia : obtenerAsistenciasFecha(fechaSeleccionada)) {
                asistenciasFinales.put(asistencia.cedulaEstudiante(), asistencia);
            }
            for (Object[] fila : datosTabla) {
                String cedula = String.valueOf(fila[0]).trim();
                boolean presente = Boolean.TRUE.equals(fila[2]);
                Asistencia anterior = asistenciasFinales.get(cedula);
                int id_Asistencia;
                if (anterior != null) {
                    id_Asistencia = anterior.id_Asistencia();
                } else {
                    id_Asistencia = siguienteId;
                    siguienteId = Math.addExact(siguienteId, 1);
                }
                asistenciasFinales.put(cedula,
                        new Asistencia(id_Asistencia,cedula,presente
                        )
                );
            }
            List<Asistencia> asistenciasOrdenadas =
                    new ArrayList<>(asistenciasFinales.values());
            asistenciasOrdenadas.sort(
                    (a, b) -> Integer.compare(a.id_Asistencia(), b.id_Asistencia()));

            Path temporal = Files.createTempFile(
                    archivoDia.getParent(),
                    "asistencia_", ".tmp");

            try {
                try (BufferedWriter bw = Files.newBufferedWriter(
                        temporal, StandardCharsets.UTF_8)) {
                    bw.write('\uFEFF');
                    bw.write("id_asistencia;cedula;presente");
                    bw.newLine();
                    for (Asistencia asistencia :
                            asistenciasOrdenadas) {
                        bw.write(asistencia.id_Asistencia() + ";"
                                + asistencia.cedulaEstudiante() + ";"
                                + asistencia.presente());
                        bw.newLine();
                    }
                }
                Files.move(temporal, archivoDia,
                        StandardCopyOption.REPLACE_EXISTING);
            } finally {
                Files.deleteIfExists(temporal);
            }
        } catch (IOException e) {
            throw new RuntimeException("Error al guardar el archivo CSV de asistencia: "
                    + e.getMessage(), e);
        }
    }
    public double calcularPorcentajeAsistencia(int sesionesPresentes, int sesionesRegistradas){
        if (sesionesRegistradas <= 0) {
            throw new IllegalArgumentException(
                    "El total de sesiones registradas debe ser mayor que cero.");
        }
        if (sesionesPresentes < 0 || sesionesPresentes > sesionesRegistradas) {
            throw new IllegalArgumentException(
                    "Las sesiones presentes deben estar entre 0 y " + sesionesRegistradas + ".");
        }
        return (sesionesPresentes * 100.0) / sesionesRegistradas;
    }
    public List<LocalDate> ordenarFechasInasistenciaDesc(List<LocalDate> fechasInasistencia) {
    if (fechasInasistencia == null || fechasInasistencia.isEmpty()) {
        return List.of();
    }
    List<LocalDate> ordenadas = new ArrayList<>(fechasInasistencia);
    ordenadas.sort(Comparator.reverseOrder());
    return List.copyOf(ordenadas);
    }
}
