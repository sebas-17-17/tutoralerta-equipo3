package controlador;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import lectura.RutasDatos;
import lectura.FuenteDatos;
import modelo.Estudiante;
import java.util.ArrayList;
import java.util.List;

public class ControladorEstudiante {

    private final List<Estudiante> listaEstudiantes;

    public ControladorEstudiante() {
        this.listaEstudiantes = new ArrayList<>();
    }

    public void cargarDatosIniciales(FuenteDatos<Estudiante> fuenteEstudiantes) {
        listaEstudiantes.clear();
        listaEstudiantes.addAll(fuenteEstudiantes.leer());
    }

    public List<Estudiante> getListaEstudiantes() {
        return new ArrayList<>(listaEstudiantes);
    }

    public List<Estudiante> ordenPorApellido() {
        List<Estudiante> ordenados = new ArrayList<>(listaEstudiantes);
        for (int posActual = 0; posActual < ordenados.size() - 1; posActual++) {
            for (int posSiguiente = posActual + 1; posSiguiente < ordenados.size(); posSiguiente++) {
                Estudiante actual = ordenados.get(posActual);
                Estudiante siguiente = ordenados.get(posSiguiente);
                if (actual.apellidos().compareToIgnoreCase(siguiente.apellidos()) > 0) {
                    ordenados.set(posActual, siguiente);
                    ordenados.set(posSiguiente, actual);
                }
            }
        }
        return ordenados;
    }

    public void validarDatosEstudiante(String cedula, String nombres, String apellidos, String correo, boolean validarDuplicado) {
        List<String> camposVacios = new ArrayList<>();
        if (cedula == null || cedula.trim().isEmpty()) {
            camposVacios.add("Cédula");
        }
        if (nombres == null || nombres.trim().isEmpty()) {
            camposVacios.add("Nombres");
        }
        if (apellidos == null || apellidos.trim().isEmpty()) {
            camposVacios.add("Apellidos");
        }
        if (correo == null || correo.trim().isEmpty()) {
            camposVacios.add("Correo");
        }
        if (!camposVacios.isEmpty()) {
            throw new IllegalArgumentException(
                "Campos obligatorios incompletos: " + String.join(", ", camposVacios) + "."
            );
        }

        String cedulaLimpia = cedula.trim();
        if (!cedulaLimpia.matches("\\d+")) {
            throw new IllegalArgumentException(
                "La cédula '" + cedulaLimpia + "' contiene caracteres no numéricos. Ingrese solo 10 dígitos."
            );
        }
        if (cedulaLimpia.length() != 10) {
            throw new IllegalArgumentException(
                "La cédula debe tener exactamente 10 dígitos (ingresó " + cedulaLimpia.length() + ")."
            );
        }

        String nombresLimpios = nombres.trim();
        if (!nombresLimpios.matches("^[A-Za-zÁÉÍÓÚáéíóúÑñ ]+$")) {
            throw new IllegalArgumentException(
                "Los nombres solo deben contener letras y espacios (sin números ni símbolos)."
            );
        }

        String apellidosLimpios = apellidos.trim();
        if (!apellidosLimpios.matches("^[A-Za-zÁÉÍÓÚáéíóúÑñ ]+$")) {
            throw new IllegalArgumentException(
                "Los apellidos solo deben contener letras y espacios (sin números ni símbolos)."
            );
        }

        String correoLimpio = correo.trim();
        if (!esCorreoValido(correoLimpio)) {
            throw new IllegalArgumentException(
                "Correo inválido ('" + correoLimpio + "'). Debe pertenecer al dominio institucional (ej. nombre.apellido@epn.edu.ec)."
            );
        }

        if (validarDuplicado && existeCedula(cedulaLimpia)) {
            throw new IllegalArgumentException(
                "Ya existe un estudiante registrado con la cédula " + cedulaLimpia + "."
            );
        }
    }

    public void agregarEstudiante(Estudiante estudiante) {
        validarDatosEstudiante(
                estudiante.cedula(),
                estudiante.nombres(),
                estudiante.apellidos(),
                estudiante.correo(),
                true
        );

        Estudiante nuevoEstudiante = new Estudiante(
                estudiante.cedula().trim(),
                estudiante.nombres().trim(),
                estudiante.apellidos().trim(),
                estudiante.correo().trim()
        );

        listaEstudiantes.add(nuevoEstudiante);

        try {
            guardarEnCsv();
        } catch (RuntimeException ex) {
            listaEstudiantes.remove(nuevoEstudiante);
            throw ex;
        }
    }

    public boolean actualizarEstudiante(String cedula, String nuevoNombre,
            String nuevoApellido, String nuevoCorreo) {
        validarDatosEstudiante(cedula, nuevoNombre, nuevoApellido, nuevoCorreo, false);
        for (int i = 0; i < listaEstudiantes.size(); i++) {
            Estudiante e = listaEstudiantes.get(i);
            if (e.cedula().equals(cedula.trim())) {
                Estudiante actualizado = new Estudiante(
                        cedula.trim(),
                        nuevoNombre.trim(),
                        nuevoApellido.trim(),
                        nuevoCorreo.trim()
                );
                listaEstudiantes.set(i, actualizado);
                try {
                    guardarEnCsv();
                } catch (RuntimeException ex) {
                    listaEstudiantes.set(i, e);
                    throw ex;
                }
                return true;
            }
        }

        return false;
    }
    
        public void guardarEnCsv() {
        Path archivo = RutasDatos.obtenerArchivoEstudiantes();
        try {
            Path temporal = Files.createTempFile(
                    archivo.getParent(),
                    "estudiantes_", ".tmp");
            try {
                try (BufferedWriter bw = Files.newBufferedWriter(
                        temporal, StandardCharsets.UTF_8)) {
                    bw.write('\uFEFF');
                    bw.write("cedula;nombres;apellidos;correo");
                    bw.newLine();
                    for (Estudiante e : listaEstudiantes) {
                        bw.write(e.cedula() + ";"
                                + e.nombres() + ";"
                                + e.apellidos() + ";"
                                + e.correo());
                        bw.newLine();
                    }
                }
                Files.move(temporal, archivo,
                        StandardCopyOption.REPLACE_EXISTING);
            } finally {
                Files.deleteIfExists(temporal);
            }

        } catch (IOException ex) {
            throw new IllegalStateException(
                    "Error al guardar en el archivo CSV: "+ ex.getMessage(), ex);
        }
    }
        
    public boolean esCedulaValida(String cedula) {
        if (cedula == null) {
            return false;
        }
        return cedula.trim().matches("\\d{10}");
    }

    public boolean esCorreoValido(String correo) {
        if (correo == null) {
            return false;
        }
        return correo.trim().matches("^[A-Za-z0-9._%+-]+@epn\\.edu\\.ec$");
    }

    public boolean existeCedula(String cedula) {
        if (cedula == null) {
            return false;
        }
        String cedulaLimpia = cedula.trim();
        for (Estudiante e : listaEstudiantes) {
            if (e.cedula().equals(cedulaLimpia)) {
                return true;
            }
        }
        return false;
    }
}
