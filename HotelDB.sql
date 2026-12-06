CREATE DATABASE HotelDB;
GO
USE HotelDB;
GO

-- 1. Usuarios del sistema y control de roles
CREATE TABLE Usuarios (
    id_usuario INT IDENTITY(1,1) PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    usuario VARCHAR(50) UNIQUE NOT NULL,
    clave VARCHAR(100) NOT NULL,
    rol VARCHAR(20) NOT NULL CHECK (rol IN ('ADMIN', 'RECEPCION', 'MANTENIMIENTO'))
);

-- 2. Inventario de habitaciones y estados operativos
CREATE TABLE Habitaciones (
    id_habitacion INT IDENTITY(1,1) PRIMARY KEY,
    numero VARCHAR(10) UNIQUE NOT NULL,
    piso INT NOT NULL,
    tipo VARCHAR(30) NOT NULL, -- 'SENCILLA', 'DOBLE', 'SUITE'
    precio_noche DECIMAL(10,2) NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'DISPONIBLE' 
        CHECK (estado IN ('DISPONIBLE', 'OCUPADA', 'RESERVADA', 'LIMPIEZA', 'MANTENIMIENTO'))
);

-- 3. Directorio de huéspedes
CREATE TABLE Huespedes (
    id_huesped INT IDENTITY(1,1) PRIMARY KEY,
    documento VARCHAR(30) UNIQUE NOT NULL, -- Cédula o Pasaporte
    nombre_completo VARCHAR(120) NOT NULL,
    telefono VARCHAR(20),
    correo VARCHAR(100),
    categoria VARCHAR(20) DEFAULT 'REGULAR' CHECK (categoria IN ('REGULAR', 'VIP'))
);

-- 4. Reservas y estadías activas
CREATE TABLE Reservas (
    id_reserva INT IDENTITY(1,1) PRIMARY KEY,
    id_huesped INT NOT NULL FOREIGN KEY REFERENCES Huespedes(id_huesped),
    id_habitacion INT NOT NULL FOREIGN KEY REFERENCES Habitaciones(id_habitacion),
    fecha_entrada DATE NOT NULL,
    fecha_salida DATE NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE' 
        CHECK (estado IN ('PENDIENTE', 'ACTIVA', 'FINALIZADA', 'CANCELADA')),
    total_hospedaje DECIMAL(10,2) DEFAULT 0
);

-- 5. Consumos extra cargados durante la estadía
CREATE TABLE Consumos (
    id_consumo INT IDENTITY(1,1) PRIMARY KEY,
    id_reserva INT NOT NULL FOREIGN KEY REFERENCES Reservas(id_reserva),
    descripcion VARCHAR(100) NOT NULL,
    cantidad INT NOT NULL DEFAULT 1,
    precio_unitario DECIMAL(10,2) NOT NULL,
    fecha_registro DATETIME DEFAULT GETDATE()
);

-- 6. Tickets de mantenimiento y limpieza (estilo reporte)
CREATE TABLE Reportes (
    id_reporte INT IDENTITY(1,1) PRIMARY KEY,
    id_habitacion INT NOT NULL FOREIGN KEY REFERENCES Habitaciones(id_habitacion),
    tipo VARCHAR(20) NOT NULL CHECK (tipo IN ('LIMPIEZA', 'AVERIA')),
    prioridad VARCHAR(15) NOT NULL DEFAULT 'MEDIA' CHECK (prioridad IN ('BAJA', 'MEDIA', 'ALTA')),
    descripcion VARCHAR(255) NOT NULL,
    observacion_cierre VARCHAR(255),
    estado VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE' CHECK (estado IN ('PENDIENTE', 'RESUELTO')),
    fecha_creacion DATETIME DEFAULT GETDATE(),
    fecha_cierre DATETIME NULL
);
GO

-- Datos iniciales de prueba
INSERT INTO Usuarios (nombre, usuario, clave, rol) VALUES 
('Administrador General', 'admin', '1234', 'ADMIN'),
('Recepcionista Turno Día', 'recepcion', '1234', 'RECEPCION'),
('Encargado Mantenimiento', 'soporte', '1234', 'MANTENIMIENTO');

INSERT INTO Habitaciones (numero, piso, tipo, precio_noche, estado) VALUES
('101', 1, 'SENCILLA', 2500.00, 'DISPONIBLE'),
('102', 1, 'SENCILLA', 2500.00, 'LIMPIEZA'),
('103', 1, 'DOBLE', 3800.00, 'DISPONIBLE'),
('201', 2, 'DOBLE', 3800.00, 'OCUPADA'),
('202', 2, 'SUITE', 6500.00, 'DISPONIBLE'),
('203', 2, 'SUITE', 6500.00, 'MANTENIMIENTO');

INSERT INTO Huespedes (documento, nombre_completo, telefono, correo, categoria) VALUES
('402-1234567-8', 'Carlos Martínez', '809-555-0101', 'carlos@mail.com', 'REGULAR'),
('001-9876543-2', 'Ana Sofía Gómez', '829-555-0202', 'ana.vip@mail.com', 'VIP');
GO

SELECT 
    r.id_reporte AS Ticket,
    h.numero AS Habitacion,
    r.prioridad AS Prioridad,
    r.descripcion AS Detalle,
    DATEDIFF(MINUTE, r.fecha_creacion, GETDATE()) AS Minutos_Transcurridos
FROM Reportes r
INNER JOIN Habitaciones h ON r.id_habitacion = h.id_habitacion
WHERE r.estado = 'PENDIENTE'
ORDER BY r.fecha_creacion ASC;