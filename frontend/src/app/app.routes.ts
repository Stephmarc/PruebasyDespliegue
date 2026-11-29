import { Routes } from '@angular/router';
import { Libros } from './libros/libros';
import { Prestamos } from './prestamos/prestamos';

export const routes: Routes = [
  { path: 'libros', component: Libros, title: 'BiblioTech · Catálogo' },
  { path: 'prestamos', component: Prestamos, title: 'BiblioTech · Préstamos' },
  { path: '', pathMatch: 'full', redirectTo: 'libros' },
  { path: '**', redirectTo: 'libros' },
];
