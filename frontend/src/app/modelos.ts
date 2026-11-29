export const API_URL = 'http://localhost:8080/api';

export interface Libro {
  id?: number;
  isbn: string;
  titulo: string;
  autor: string;
  ejemplaresDisponibles: number;
  estado?: 'DISPONIBLE' | 'NO DISPONIBLE';
}

export interface Estudiante {
  id?: number;
  dni: string;
  nombre: string;
  estado?: 'ACTIVO' | 'INACTIVO';
}

export interface Prestamo {
  id: number;
  fechaPrestamo: string;
  estado: 'ACTIVO' | 'DEVUELTO';
  estudiante: Estudiante;
  libro: Libro;
}

/** Extrae el mensaje que devuelve el backend ({ "mensaje": "..." }) o uno genérico. */
export function mensajeDeError(error: { error?: { mensaje?: string } } | null | undefined, porDefecto: string): string {
  return error?.error?.mensaje ?? porDefecto;
}
