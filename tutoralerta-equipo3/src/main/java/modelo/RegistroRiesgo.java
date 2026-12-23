
package modelo;

public record RegistroRiesgo(
        String cedula,
        String apellido,
        String nombre,
        Double porcentajeAsistencia,
        Double promedio
) {}