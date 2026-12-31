import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { Cierre, LineaCarrito, MedioDePago, Producto, Turno, Venta } from './modelos';

/** Habla con el backend. En desarrollo y en producción /api lo enruta el proxy hacia el backend. */
@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly http = inject(HttpClient);

  turnoActual(): Observable<Turno | null> {
    return this.http.get<Turno | null>('/api/caja/actual');
  }

  abrirCaja(cajero: string, baseInicial: number): Observable<Turno> {
    return this.http.post<Turno>('/api/caja/abrir', { cajero, baseInicial });
  }

  cerrarCaja(efectivoContado: number): Observable<Cierre> {
    return this.http.post<Cierre>('/api/caja/cerrar', { efectivoContado });
  }

  productos(): Observable<Producto[]> {
    return this.http.get<Producto[]>('/api/productos');
  }

  crearProducto(nombre: string, precio: number, categoria: string): Observable<Producto> {
    return this.http.post<Producto>('/api/productos', { nombre, precio, categoria });
  }

  registrarVenta(lineas: LineaCarrito[], medioDePago: MedioDePago, recibido: number): Observable<Venta> {
    return this.http.post<Venta>('/api/ventas', { lineas, medioDePago, recibido });
  }
}
