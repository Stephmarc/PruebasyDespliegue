package upeu.bibliotech_v2.service;

import upeu.bibliotech_v2.exception.ReglaNegocioException;
import upeu.bibliotech_v2.model.Estudiante;
import upeu.bibliotech_v2.model.Libro;

/**
 * Validaciones de formato de RN-01 y RN-02 (sin base de datos).
 * La unicidad de ISBN y DNI se comprueba en los servicios, porque necesita el repositorio.
 */
public final class ValidadorReglas {

    private ValidadorReglas() {
    }

    /** RN-01: ISBN, título y autor obligatorios; ejemplares >= 0. */
    public static void validarLibro(Libro libro) {
        if (libro == null) {
            throw new ReglaNegocioException("Los datos del libro son obligatorios");
        }
        if (estaVacio(libro.getIsbn())) {
            throw new ReglaNegocioException("El ISBN es obligatorio");
        }
        if (estaVacio(libro.getTitulo())) {
            throw new ReglaNegocioException("El título es obligatorio");
        }
        if (estaVacio(libro.getAutor())) {
            throw new ReglaNegocioException("El autor es obligatorio");
        }
        if (libro.getEjemplaresDisponibles() < 0) {
            throw new ReglaNegocioException("Los ejemplares no pueden ser negativos");
        }
    }

    /** RN-02: DNI y nombre obligatorios. */
    public static void validarEstudiante(Estudiante estudiante) {
        if (estudiante == null) {
            throw new ReglaNegocioException("Los datos del estudiante son obligatorios");
        }
        if (estaVacio(estudiante.getDni())) {
            throw new ReglaNegocioException("El DNI es obligatorio");
        }
        if (estaVacio(estudiante.getNombre())) {
            throw new ReglaNegocioException("El nombre es obligatorio");
        }
    }

    private static boolean estaVacio(String valor) {
        return valor == null || valor.isBlank();
    }
}
