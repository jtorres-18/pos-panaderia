import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, inject, signal } from '@angular/core';
import { ApiService } from './api';
import { agregar, cambiarCantidad, porCategoria, totalDe } from './carrito';
import { aNumero, hora, pesos } from './formato';
import { Cierre, LineaCarrito, MedioDePago, Producto, Turno, Venta } from './modelos';

@Component({
  selector: 'app-root',
  templateUrl: './app.html',
  styleUrl: './app.css',
})
export class App {
  private readonly api = inject(ApiService);

  protected readonly pesos = pesos;
  protected readonly hora = hora;
  protected readonly aNumero = aNumero;
  protected readonly atajosDeEfectivo = [5000, 10000, 20000, 50000];

  /** undefined = todavía cargando; null = caja cerrada. */
  protected readonly turno = signal<Turno | null | undefined>(undefined);
  protected readonly vista = signal<'venta' | 'cierre' | 'resumen'>('venta');
  protected readonly error = signal('');
  protected readonly ocupado = signal(false);

  // Abrir caja
  protected readonly cajeroNuevo = signal('');
  protected readonly baseNueva = signal('');

  // Venta
  protected readonly productos = signal<Producto[]>([]);
  protected readonly categorias = computed(() => porCategoria(this.productos()));
  protected readonly carrito = signal<LineaCarrito[]>([]);
  protected readonly total = computed(() => totalDe(this.carrito()));
  protected readonly medio = signal<MedioDePago>('EFECTIVO');
  protected readonly recibido = signal('');
  protected readonly recibidoNumero = computed(() => aNumero(this.recibido()));
  protected readonly vueltas = computed(() => this.recibidoNumero() - this.total());
  protected readonly puedeCobrar = computed(
    () =>
      this.carrito().length > 0 &&
      !this.ocupado() &&
      (this.medio() === 'TRANSFERENCIA' || this.recibidoNumero() >= this.total()),
  );
  protected readonly ultimaVenta = signal<Venta | null>(null);

  // Producto nuevo
  protected readonly nuevoNombre = signal('');
  protected readonly nuevoPrecio = signal('');
  protected readonly nuevaCategoria = signal('');

  // Cierre
  protected readonly contado = signal('');
  protected readonly cierre = signal<Cierre | null>(null);

  constructor() {
    this.cargarTurno();
  }

  protected valor(evento: Event): string {
    return (evento.target as HTMLInputElement).value;
  }

  private cargarTurno(): void {
    this.api.turnoActual().subscribe({
      next: (turno) => {
        this.turno.set(turno);
        if (turno) {
          this.cargarProductos();
        }
      },
      error: (e) => {
        this.turno.set(null);
        this.fallo(e);
      },
    });
  }

  private cargarProductos(): void {
    this.api.productos().subscribe({
      next: (productos) => this.productos.set(productos),
      error: (e) => this.fallo(e),
    });
  }

  private fallo(e: HttpErrorResponse): void {
    this.ocupado.set(false);
    this.error.set(e.error?.mensaje ?? 'No se pudo hablar con el servidor. Revisa que el POS esté prendido.');
  }

  // ---- Abrir caja ----

  protected abrirCaja(): void {
    this.error.set('');
    this.ocupado.set(true);
    this.api.abrirCaja(this.cajeroNuevo(), aNumero(this.baseNueva())).subscribe({
      next: (turno) => {
        this.ocupado.set(false);
        this.turno.set(turno);
        this.vista.set('venta');
        this.cierre.set(null);
        this.ultimaVenta.set(null);
        this.cargarProductos();
      },
      error: (e) => this.fallo(e),
    });
  }

  // ---- Vender ----

  protected agregarProducto(producto: Producto): void {
    this.ultimaVenta.set(null);
    this.carrito.update((lineas) => agregar(lineas, producto));
  }

  protected cambiarCantidad(linea: LineaCarrito, delta: number): void {
    this.carrito.update((lineas) => cambiarCantidad(lineas, linea.descripcion, delta));
  }

  protected vaciarCarrito(): void {
    this.carrito.set([]);
    this.recibido.set('');
  }

  protected recibirExacto(): void {
    this.recibido.set(String(this.total()));
  }

  protected cobrar(): void {
    this.error.set('');
    this.ocupado.set(true);
    const recibido = this.medio() === 'EFECTIVO' ? this.recibidoNumero() : 0;
    this.api.registrarVenta(this.carrito(), this.medio(), recibido).subscribe({
      next: (venta) => {
        this.ocupado.set(false);
        this.ultimaVenta.set(venta);
        this.carrito.set([]);
        this.recibido.set('');
      },
      error: (e) => this.fallo(e),
    });
  }

  // ---- Productos ----

  protected crearProducto(): void {
    this.error.set('');
    this.api.crearProducto(this.nuevoNombre(), aNumero(this.nuevoPrecio()), this.nuevaCategoria()).subscribe({
      next: () => {
        this.nuevoNombre.set('');
        this.nuevoPrecio.set('');
        this.cargarProductos();
      },
      error: (e) => this.fallo(e),
    });
  }

  // ---- Cerrar caja ----

  protected irACierre(): void {
    this.error.set('');
    this.contado.set('');
    this.vista.set('cierre');
  }

  protected volverAVender(): void {
    this.error.set('');
    this.vista.set('venta');
  }

  protected cerrarCaja(): void {
    this.error.set('');
    this.ocupado.set(true);
    this.api.cerrarCaja(aNumero(this.contado())).subscribe({
      next: (cierre) => {
        this.ocupado.set(false);
        this.cierre.set(cierre);
        this.turno.set(null);
        this.carrito.set([]);
        this.vista.set('resumen');
      },
      error: (e) => this.fallo(e),
    });
  }

  protected empezarOtraCaja(): void {
    this.cierre.set(null);
    this.cajeroNuevo.set('');
    this.baseNueva.set('');
    this.vista.set('venta');
  }
}
