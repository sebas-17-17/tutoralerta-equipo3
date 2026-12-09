
package modelo;

import java.time.LocalDate;

public record Evaluacion(
    int id_Evaluacion,
    String nombre, 
    LocalDate fecha
) {}
