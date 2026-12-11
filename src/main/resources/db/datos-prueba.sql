USE madera_viva;

INSERT INTO comprador (codigo, nombre, correo)
SELECT 'ENT-0001', 'Carlos Muñoz', 'carlos.munoz@ejemplo.cl'
WHERE NOT EXISTS (SELECT 1 FROM comprador WHERE codigo = 'ENT-0001');

INSERT INTO comprador (codigo, nombre, correo)
SELECT 'ENT-0002', 'María González', 'maria.gonzalez@ejemplo.cl'
WHERE NOT EXISTS (SELECT 1 FROM comprador WHERE codigo = 'ENT-0002');

INSERT INTO comprador (codigo, nombre, correo)
SELECT 'ENT-0003', 'Pedro Rojas', 'pedro.rojas@ejemplo.cl'
WHERE NOT EXISTS (SELECT 1 FROM comprador WHERE codigo = 'ENT-0003');

INSERT INTO orden_fabricacion
    (codigo, descripcion, cantidad, estado, tipo, comprador_codigo)
SELECT 'MAD-0001', 'Repisa para dormitorio', 2, 'Pendiente', 'REPISA', 'ENT-0001'
WHERE NOT EXISTS (SELECT 1 FROM orden_fabricacion WHERE codigo = 'MAD-0001');

INSERT INTO orden_fabricacion
    (codigo, descripcion, cantidad, estado, tipo, comprador_codigo)
SELECT 'MAD-0002', 'Caja organizadora', 3, 'Pendiente', 'CAJA', 'ENT-0002'
WHERE NOT EXISTS (SELECT 1 FROM orden_fabricacion WHERE codigo = 'MAD-0002');

INSERT INTO orden_fabricacion
    (codigo, descripcion, cantidad, estado, tipo, comprador_codigo)
SELECT 'MAD-0003', 'Repisa para cocina', 4, 'Pendiente', 'REPISA', 'ENT-0003'
WHERE NOT EXISTS (SELECT 1 FROM orden_fabricacion WHERE codigo = 'MAD-0003');

INSERT INTO detalle_repisa (orden_codigo, largo, madera)
SELECT 'MAD-0001', 100, 'roble'
WHERE EXISTS (
    SELECT 1 FROM orden_fabricacion
    WHERE codigo = 'MAD-0001' AND tipo = 'REPISA'
)
AND NOT EXISTS (
    SELECT 1 FROM detalle_repisa WHERE orden_codigo = 'MAD-0001'
);

INSERT INTO detalle_repisa (orden_codigo, largo, madera)
SELECT 'MAD-0003', 80, 'pino'
WHERE EXISTS (
    SELECT 1 FROM orden_fabricacion
    WHERE codigo = 'MAD-0003' AND tipo = 'REPISA'
)
AND NOT EXISTS (
    SELECT 1 FROM detalle_repisa WHERE orden_codigo = 'MAD-0003'
);

INSERT INTO detalle_caja (orden_codigo, tamano, acabado)
SELECT 'MAD-0002', 'grande', 'barnizado'
WHERE EXISTS (
    SELECT 1 FROM orden_fabricacion
    WHERE codigo = 'MAD-0002' AND tipo = 'CAJA'
)
AND NOT EXISTS (
    SELECT 1 FROM detalle_caja WHERE orden_codigo = 'MAD-0002'
);
