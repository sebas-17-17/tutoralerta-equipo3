package controlador;

public class ControladorRiesgo {
    private static final double Asistencia_Minima = 70.0;
    private static final double Promedio_Minimo = 14.0;
    public String clasificarRiesgo(double porcentajeAsistencia, double promedio) {
        if (porcentajeAsistencia < Asistencia_Minima || promedio < Promedio_Minimo) {
            return "Alto";
        }
        return "Bajo";
    }
}