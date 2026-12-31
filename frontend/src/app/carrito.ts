import { LineaCarrito, Producto } from './modelos';

/** Agrega una unidad del producto; si ya está en el carrito, le suma uno a la cantidad. */
export function agregar(lineas: LineaCarrito[], producto: Pick<Producto, 'nombre' | 'precio'>): LineaCarrito[] {
  const existe = lineas.some((l) => l.descripcion === producto.nombre);
  if (existe) {
    return lineas.map((l) => (l.descripcion === producto.nombre ? { ...l, cantidad: l.cantidad + 1 } : l));
  }
  return [...lineas, { descripcion: producto.nombre, precioUnitario: producto.precio, cantidad: 1 }];
}

/** Suma o resta unidades; si la cantidad llega a cero, la línea sale del carrito. */
export function cambiarCantidad(lineas: LineaCarrito[], descripcion: string, delta: number): LineaCarrito[] {
  return lineas
    .map((l) => (l.descripcion === descripcion ? { ...l, cantidad: l.cantidad + delta } : l))
    .filter((l) => l.cantidad > 0);
}

export function totalDe(lineas: LineaCarrito[]): number {
  return lineas.reduce((suma, l) => suma + l.cantidad * l.precioUnitario, 0);
}

/** Agrupa los productos por categoría, en el orden en que llegan. */
export function porCategoria(productos: Producto[]): { categoria: string; productos: Producto[] }[] {
  const grupos = new Map<string, Producto[]>();
  for (const producto of productos) {
    grupos.set(producto.categoria, [...(grupos.get(producto.categoria) ?? []), producto]);
  }
  return [...grupos.entries()].map(([categoria, items]) => ({ categoria, productos: items }));
}
