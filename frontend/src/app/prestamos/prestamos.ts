import { Component, OnInit, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { LibroService } from '../libros/libro.service';
import { Estudiante, Libro, Prestamo, mensajeDeError } from '../modelos';
import { EstudianteService, PrestamoService } from './prestamo.service';

/** Pantalla 2 · Registrar préstamo (ruta /prestamos) · RN-02, RN-03 y RN-04 */
@Component({
  selector: 'app-prestamos',
  imports: [ReactiveFormsModule],
  templateUrl: './prestamos.html',
  styleUrl: './prestamos.css',
})
export class Prestamos implements OnInit {
  private readonly prestamoService = inject(PrestamoService);
  private readonly estudianteService = inject(EstudianteService);
  private readonly libroService = inject(LibroService);
  private readonly fb = inject(NonNullableFormBuilder);

  readonly libros = signal<Libro[]>([]);
  readonly estudiantes = signal<Estudiante[]>([]);
  readonly prestamos = signal<Prestamo[]>([]);
  readonly mensaje = signal('');
  readonly esError = signal(false);

  readonly formEstudiante = this.fb.group({
    dni: ['', [Validators.required, Validators.pattern(/\S/)]],
    nombre: ['', [Validators.required, Validators.pattern(/\S/)]],
  });

  readonly formPrestamo = this.fb.group({
    estudianteId: [0, [Validators.required, Validators.min(1)]],
    libroId: [0, [Validators.required, Validators.min(1)]],
  });

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    this.libroService.listar().subscribe({ next: (l) => this.libros.set(l) });
    this.estudianteService.listar().subscribe({ next: (e) => this.estudiantes.set(e) });
    this.prestamoService.listar().subscribe({ next: (p) => this.prestamos.set(p) });
  }

  registrarEstudiante(): void {
    if (this.formEstudiante.invalid) {
      this.avisar('El DNI y el nombre son obligatorios', true);
      return;
    }
    this.estudianteService.registrar(this.formEstudiante.getRawValue()).subscribe({
      next: (e) => {
        this.avisar(`Estudiante ${e.nombre} registrado con ID ${e.id} (${e.estado})`, false);
        this.formEstudiante.reset();
        this.cargar();
      },
      error: (err) => this.avisar(mensajeDeError(err, 'No se pudo registrar el estudiante'), true),
    });
  }

  registrarPrestamo(): void {
    if (this.formPrestamo.invalid) {
      this.avisar('Seleccione un estudiante y un libro', true);
      return;
    }
    const { estudianteId, libroId } = this.formPrestamo.getRawValue();
    this.prestamoService.registrar(Number(estudianteId), Number(libroId)).subscribe({
      next: (p) => {
        this.avisar(`Préstamo ${p.id} registrado: "${p.libro.titulo}" para ${p.estudiante.nombre}`, false);
        this.cargar();
      },
      error: (err) => this.avisar(mensajeDeError(err, 'No se pudo registrar el préstamo'), true),
    });
  }

  devolver(prestamo: Prestamo): void {
    this.prestamoService.devolver(prestamo.id).subscribe({
      next: (p) => {
        this.avisar(`Préstamo ${p.id} devuelto`, false);
        this.cargar();
      },
      error: (err) => this.avisar(mensajeDeError(err, 'No se pudo devolver el libro'), true),
    });
  }

  private avisar(texto: string, error: boolean): void {
    this.mensaje.set(texto);
    this.esError.set(error);
  }
}
