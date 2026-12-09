
package lectura;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class RutasDatos {
    private static final Path DIRECTORIO_DATOS = localizarDirectorioDatos();
    private RutasDatos() {
    }

    private static Path localizarDirectorioDatos() {
        Path directorio = Paths.get("dist").toAbsolutePath().normalize();

        if (estructuraValida(directorio)) {
            return directorio;
        }
        directorio = Paths.get("").toAbsolutePath().normalize();
        if (estructuraValida(directorio)) {
            return directorio;
        }
        throw new IllegalStateException(
                "No se encontró el directorio de almacenamiento de TutorAlerta.");
    }

    private static boolean estructuraValida(Path directorio) {
        return Files.isRegularFile(directorio.resolve("estudiantes.csv"))
                && Files.isDirectory(directorio.resolve("notas"))
                && Files.isDirectory(directorio.resolve("asistencias"));
    }

    public static Path obtenerArchivoEstudiantes() {
        return DIRECTORIO_DATOS.resolve("estudiantes.csv");
    }

    public static Path obtenerCarpetaNotas() {
        return DIRECTORIO_DATOS.resolve("notas");
    }

    public static Path obtenerCarpetaAsistencias() {
        return DIRECTORIO_DATOS.resolve("asistencias");
    }
}
