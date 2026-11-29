import { Component, OnInit, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Libro, mensajeDeError } from '../modelos';
import { LibroService } from './libro.service';

const NO_EN_BLANCO = Validators.pattern(/\S/);

/** Pantalla 1 · Catálogo de libros (ruta /libros) · RN-01 */
@Component({
  selector: 'app-libros',
  imports: [ReactiveFormsModule],
  templateUrl: './libros.html',
  styleUrl: './libros.css',
})
export class Libros implements OnInit {
  private readonly libroService = inject(LibroService);
  private readonly fb = inject(NonNullableFormBuilder);

  readonly libros = signal<Libro[]>([]);
  readonly mensaje = signal('');
  readonly esError = signal(false);
  readonly enviado = signal(false);

  readonly form = this.fb.group({
    isbn: ['', [Validators.required, NO_EN_BLANCO]],
    titulo: ['', [Validators.required, NO_EN_BLANCO]],
    autor: ['', [Validators.required, NO_EN_BLANCO]],
    ejemplaresDisponibles: [1, [Validators.required, Validators.min(0)]],
  });

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    this.libroService.listar().subscribe({
      next: (libros) => this.libros.set(libros),
      error: () => this.avisar('No se pudo cargar el catálogo', true),
    });
  }

  registrar(): void {
    this.enviado.set(true);
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.libroService.registrar(this.form.getRawValue()).subscribe({
      next: (libro) => {
        this.avisar(`Libro "${libro.titulo}" registrado`, false);
        this.form.reset();
        this.enviado.set(false);
        this.cargar();
      },
      error: (e) => this.avisar(mensajeDeError(e, 'No se pudo registrar el libro'), true),
    });
  }

  invalido(campo: 'isbn' | 'titulo' | 'autor' | 'ejemplaresDisponibles'): boolean {
    const control = this.form.controls[campo];
    return control.invalid && (control.touched || this.enviado());
  }

  private avisar(texto: string, error: boolean): void {
    this.mensaje.set(texto);
    this.esError.set(error);
  }
}
