CREATE TABLE producto (
    id         UUID PRIMARY KEY,
    nombre     VARCHAR(120) NOT NULL,
    precio     BIGINT       NOT NULL CHECK (precio >= 0),
    categoria  VARCHAR(60)  NOT NULL,
    activo     BOOLEAN      NOT NULL DEFAULT TRUE,
    creado_en  TIMESTAMPTZ  NOT NULL DEFAULT now()
);
CREATE UNIQUE INDEX uq_producto_nombre ON producto (lower(nombre));

CREATE TABLE turno (
    id                UUID PRIMARY KEY,
    cajero            VARCHAR(80) NOT NULL,
    base_inicial      BIGINT      NOT NULL CHECK (base_inicial >= 0),
    abierto_en        TIMESTAMPTZ NOT NULL,
    cerrado_en        TIMESTAMPTZ,
    efectivo_contado  BIGINT,
    efectivo_esperado BIGINT,
    estado            VARCHAR(10) NOT NULL CHECK (estado IN ('ABIERTO', 'CERRADO'))
);
-- Solo puede haber una caja abierta a la vez.
CREATE UNIQUE INDEX uq_un_solo_turno_abierto ON turno (estado) WHERE estado = 'ABIERTO';

CREATE TABLE venta (
    id         UUID PRIMARY KEY,
    numero     BIGINT GENERATED ALWAYS AS IDENTITY UNIQUE,
    turno_id   UUID         NOT NULL REFERENCES turno (id),
    cajero     VARCHAR(80)  NOT NULL,
    fecha      TIMESTAMPTZ  NOT NULL,
    medio_pago VARCHAR(15)  NOT NULL CHECK (medio_pago IN ('EFECTIVO', 'TRANSFERENCIA')),
    recibido   BIGINT       NOT NULL CHECK (recibido >= 0),
    total      BIGINT       NOT NULL CHECK (total >= 0),
    vueltas    BIGINT       NOT NULL CHECK (vueltas >= 0),
    estado     VARCHAR(10)  NOT NULL DEFAULT 'COMPLETADA' CHECK (estado IN ('COMPLETADA', 'ANULADA'))
);
CREATE INDEX ix_venta_turno ON venta (turno_id);

CREATE TABLE venta_linea (
    venta_id        UUID         NOT NULL REFERENCES venta (id),
    posicion        INT          NOT NULL,
    descripcion     VARCHAR(120) NOT NULL,
    cantidad        INT          NOT NULL CHECK (cantidad > 0),
    precio_unitario BIGINT       NOT NULL CHECK (precio_unitario >= 0),
    PRIMARY KEY (venta_id, posicion)
);
