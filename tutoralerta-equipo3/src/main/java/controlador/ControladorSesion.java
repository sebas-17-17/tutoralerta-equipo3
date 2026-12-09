package controlador;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import modelo.Estudiante;

public class ControladorSesion {

    private final ControladorEstudiante controladorEstudiante;
    private static final String CARPETA_ASISTENCIAS = "asistencias";

    public ControladorSesion(ControladorEstudiante controladorEstudiante) {
        this.controladorEstudiante = controladorEstudiante;
        obtenerCarpetaAsistencias();
    }

    private File obtenerCarpetaAsistencias() {
        File directorio = new File(CARPETA_ASISTENCIAS);
        if (!directorio.exists()) {
            directorio.mkdir();
        }
        return directorio;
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

    public boolean existeSesionFecha(String textoFecha) {
        LocalDate fechaSeleccionada = validarFecha(textoFecha);
        File archivoDia = new File(obtenerCarpetaAsistencias(), "asistencia_" + fechaSeleccionada + ".csv");
        return archivoDia.exists();
    }

    public List<Object[]> cargarListaPresentes(String textoFecha) {
        LocalDate fechaSeleccionada = validarFecha(textoFecha);
        File archivoDia = new File(obtenerCarpetaAsistencias(), "asistencia_" + fechaSeleccionada + ".csv");

        List<Object[]> filas = new ArrayList<>();

        if (archivoDia.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(archivoDia, StandardCharsets.UTF_8))) {
                String linea;
                boolean esPrimeraLinea = true;
                while ((linea = br.readLine()) != null) {
                    linea = linea.replace("\uFEFF", "");
                    if (esPrimeraLinea) {
                        esPrimeraLinea = false;
                        continue;
                    }
                    String[] partes = linea.split(";", -1);
                    if (partes.length >= 5) {
                        filas.add(new Object[]{
                            partes[0],
                            partes[1],
                            Boolean.parseBoolean(partes[2]),
                            Boolean.parseBoolean(partes[3]),
                            partes[4]
                        });
                    }
                }
            } catch (IOException e) {
                throw new RuntimeException("No se pudo leer el archivo de asistencia para la fecha " + fechaSeleccionada + ": " + e.getMessage(), e);
            }
            return filas;
        }

        List<Estudiante> estudiantes = controladorEstudiante.ordenPorApellido();
        for (Estudiante est : estudiantes) {
            filas.add(new Object[]{
                est.cedula(),
                est.apellidos() + " " + est.nombres(),
                false,
                true,
                ""
            });
        }
        return filas;
    }

    public void desmarcarAusente(Object[] filaEstudiante) {
        if (filaEstudiante != null && filaEstudiante.length >= 5) {
            filaEstudiante[2] = true;
            filaEstudiante[3] = false;
            filaEstudiante[4] = "";
        }
    }
    
    

    public void validarFilasAsistencia(List<Object[]> datosTabla) {
        if (datosTabla == null || datosTabla.isEmpty()) {
            throw new IllegalArgumentException("No hay estudiantes cargados en la tabla. Presione 'Cargar Lista' antes de guardar.");
        }
        for (Object[] fila : datosTabla) {
            String nombre = String.valueOf(fila[1]).trim();
            boolean presente = Boolean.TRUE.equals(fila[2]);
            boolean ausente = Boolean.TRUE.equals(fila[3]);
            String observacion = fila[4] != null ? String.valueOf(fila[4]).trim() : "";

            if (!presente && !ausente) {
                throw new IllegalArgumentException(
                    "El estudiante " + nombre + " no tiene estado marcado. Seleccione 'Presente' o 'Ausente'."
                );
            }
            if (presente && ausente) {
                throw new IllegalArgumentException(
                    "El estudiante " + nombre + " no puede estar marcado como 'Presente' y 'Ausente' al mismo tiempo."
                );
            }
            if (observacion.contains(";")) {
                throw new IllegalArgumentException(
                    "La observación de " + nombre + " no puede contener punto y coma (;)."
                );
            }
        }
    }

    public void guardarAsistencia(String textoFecha, List<Object[]> datosTabla) {
        LocalDate fechaSeleccionada = validarFecha(textoFecha);
        validarFilasAsistencia(datosTabla);
        File archivoDia = new File(obtenerCarpetaAsistencias(), "asistencia_" + fechaSeleccionada + ".csv");

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(archivoDia, StandardCharsets.UTF_8))) {
            bw.write('\uFEFF');
            bw.write("cedula;estudiante;presente;ausente;observacion");
            bw.newLine();
            for (Object[] fila : datosTabla) {
                String cedula = String.valueOf(fila[0]);
                String estudiante = String.valueOf(fila[1]);
                boolean presente = (Boolean) fila[2];
                boolean ausente = (Boolean) fila[3];
                Object obsObj = fila[4];
                String observacion = (obsObj != null) ? String.valueOf(obsObj).trim() : "";
                bw.write(cedula + ";" + estudiante + ";" + presente + ";" + ausente + ";" + observacion);
                bw.newLine();
            }
        } catch (IOException e) {
            throw new RuntimeException("Error al guardar el archivo CSV de asistencia: " + e.getMessage(), e);
        }
    }
}
