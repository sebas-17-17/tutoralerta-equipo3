package controlador;

public class ControladorRiesgo {

    public String clasificarRiesgo(double porcentajeAsistencia, double promedio) {
        if (porcentajeAsistencia < 70.0 || promedio < 14) {
            return "Alto";
        }
        return "Bajo";
    }
}