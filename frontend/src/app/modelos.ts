export type MedioDePago = 'EFECTIVO' | 'TRANSFERENCIA';

export interface Turno {
  id: string;
  cajero: string;
  baseInicial: number;
  abiertoEn: string;
  estado: 'ABIERTO' | 'CERRADO';
}

export interface Producto {
  id: string;
  nombre: string;
  precio: number;
  categoria: string;
}

export interface LineaCarrito {
  descripcion: string;
  precioUnitario: number;
  cantidad: number;
}

export interface Venta {
  id: string;
  numero: number;
  cajero: string;
  total: number;
  recibido: number;
  vueltas: number;
  medioDePago: MedioDePago;
  impresa: boolean;
}

export interface Cierre {
  cajero: string;
  abiertoEn: string;
  cerradoEn: string;
  baseInicial: number;
  cantidadDeVentas: number;
  ventasEnEfectivo: number;
  ventasPorTransferencia: number;
  efectivoEsperado: number;
  efectivoContado: number;
  diferencia: number;
  impreso: boolean;
}
