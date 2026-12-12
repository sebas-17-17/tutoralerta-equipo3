package controlador;

public class ControladorRiesgo {

    public String clasificarRiesgo(double porcentajeAsistencia, double promedio) {
        if (porcentajeAsistencia < 70.0) {
            return "Alto";
        }
        return "Bajo";
    }
}