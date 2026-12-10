-- phpMyAdmin SQL Dump
-- version 5.2.1deb3
-- https://www.phpmyadmin.net/
--
-- Servidor: localhost:3306
-- Temps de generació: 28-10-2026 a les 11:56:59
-- Versió del servidor: 8.0.46-0ubuntu0.24.04.4
-- Versió de PHP: 8.4.20

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Base de dades: `padelinho`
--

-- --------------------------------------------------------

--
-- Estructura de la taula `FESTIVO`
--

CREATE TABLE `FESTIVO` (
  `fecha` date NOT NULL,
  `descripcion` varchar(100) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Bolcament de dades per a la taula `FESTIVO`
--

INSERT INTO `FESTIVO` (`fecha`, `descripcion`) VALUES
('2026-11-01', 'Todos los Santos'),
('2026-12-06', 'Día de la Constitución'),
('2026-12-08', 'Inmaculada Concepción'),
('2026-12-25', 'Navidad'),
('2026-12-26', 'San Esteban'),
('2027-01-01', 'Año Nuevo'),
('2027-01-06', 'Reyes');

-- --------------------------------------------------------

--
-- Estructura de la taula `HISTORIAL_RESERVA`
--

CREATE TABLE `HISTORIAL_RESERVA` (
  `idHistorial` int NOT NULL,
  `idReserva` int NOT NULL,
  `accion` enum('creada','cancelada','pagada','bloqueada') NOT NULL,
  `dniAutor` varchar(9) NOT NULL,
  `fechaHora` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `detalle` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Bolcament de dades per a la taula `HISTORIAL_RESERVA`
--

INSERT INTO `HISTORIAL_RESERVA` (`idHistorial`, `idReserva`, `accion`, `dniAutor`, `fechaHora`, `detalle`) VALUES
(1, 1, 'creada', '553270304', '2026-10-28 12:21:12', 'Reserva anterior a la migración'),
(2, 2, 'creada', '553270304', '2026-10-28 12:21:12', 'Reserva anterior a la migración');

-- --------------------------------------------------------

--
-- Estructura de la taula `HORARIO_APERTURA`
--

CREATE TABLE `HORARIO_APERTURA` (
  `tipoDia` enum('laborable','finde_festivo') NOT NULL,
  `horaApertura` time NOT NULL,
  `horaCierre` time NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Bolcament de dades per a la taula `HORARIO_APERTURA`
--

INSERT INTO `HORARIO_APERTURA` (`tipoDia`, `horaApertura`, `horaCierre`) VALUES
('laborable', '07:00:00', '22:00:00'),
('finde_festivo', '09:00:00', '21:00:00');

-- --------------------------------------------------------

--
-- Estructura de la taula `MANTENIMIENTO`
--

CREATE TABLE `MANTENIMIENTO` (
  `idMantenimiento` int NOT NULL,
  `fechaIni` datetime NOT NULL,
  `fechaFin` datetime NOT NULL,
  `motivo` varchar(255) DEFAULT NULL,
  `idPista` int NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Bolcament de dades per a la taula `MANTENIMIENTO`
--

INSERT INTO `MANTENIMIENTO` (`idMantenimiento`, `fechaIni`, `fechaFin`, `motivo`, `idPista`) VALUES
(1, '2026-10-20 07:00:00', '2026-10-20 09:00:00', 'Cambio de red', 3);

-- --------------------------------------------------------

--
-- Estructura de la taula `PAGO`
--

CREATE TABLE `PAGO` (
  `idPago` int NOT NULL,
  `idReserva` int NOT NULL,
  `importe` decimal(10,2) NOT NULL,
  `metodo` enum('efectivo','tarjeta') CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `fechaPago` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Bolcament de dades per a la taula `PAGO`
--

INSERT INTO `PAGO` (`idPago`, `idReserva`, `importe`, `metodo`, `fechaPago`) VALUES
(1, 1, 22.00, 'efectivo', '2026-10-20 08:00:00');

-- --------------------------------------------------------

--
-- Estructura de la taula `PISTA`
--

CREATE TABLE `PISTA` (
  `idPista` int NOT NULL,
  `tipo` enum('exterior','interior') NOT NULL,
  `estado` enum('activa','baja') NOT NULL,
  `precioLaborable` decimal(10,2) NOT NULL,
  `precioFinde` decimal(10,2) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Bolcament de dades per a la taula `PISTA`
--

INSERT INTO `PISTA` (`idPista`, `tipo`, `estado`, `precioLaborable`, `precioFinde`) VALUES
(1, 'interior', 'activa', 22.00, 24.00),
(2, 'exterior', 'activa', 20.00, 24.00),
(3, 'exterior', 'activa', 20.00, 24.00),
(4, 'exterior', 'activa', 20.00, 24.00),
(5, 'interior', 'activa', 28.00, 32.00),
(6, 'interior', 'activa', 28.00, 32.00),
(7, 'interior', 'activa', 22.00, 25.00);

-- --------------------------------------------------------

--
-- Estructura de la taula `RESERVA`
--

CREATE TABLE `RESERVA` (
  `idReserva` int NOT NULL,
  `fechaReserva` date NOT NULL,
  `horaInicio` time NOT NULL,
  `horaFin` time NOT NULL,
  `pagada` tinyint(1) NOT NULL,
  `estado` enum('confirmada','cancelada') NOT NULL,
  `importe` decimal(10,2) NOT NULL,
  `dni` varchar(9) NOT NULL,
  `idPista` int NOT NULL,
  `fechaCreacion` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `fechaCancelacion` datetime DEFAULT NULL,
  `motivoCancelacion` varchar(255) DEFAULT NULL,
  `horaInicioActiva` time GENERATED ALWAYS AS (if((`estado` = _utf8mb4'confirmada'),`horaInicio`,NULL)) STORED
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Bolcament de dades per a la taula `RESERVA`
--

INSERT INTO `RESERVA` (`idReserva`, `fechaReserva`, `horaInicio`, `horaFin`, `pagada`, `estado`, `importe`, `dni`, `idPista`, `fechaCreacion`, `fechaCancelacion`, `motivoCancelacion`) VALUES
(1, '2026-10-20', '08:00:00', '09:00:00', 1, 'confirmada', 22.00, '553270304', 1, '2026-10-28 12:21:12', NULL, NULL),
(2, '2026-10-20', '10:00:00', '12:00:00', 0, 'confirmada', 40.00, '553270304', 2, '2026-10-28 12:21:12', NULL, NULL);

-- --------------------------------------------------------

--
-- Estructura de la taula `SESION_WEB`
--

CREATE TABLE `SESION_WEB` (
  `token` varchar(64) NOT NULL,
  `dni` varchar(9) NOT NULL,
  `fechaCreacion` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `fechaExpira` datetime NOT NULL,
  `activa` tinyint(1) NOT NULL DEFAULT '1'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- --------------------------------------------------------

--
-- Estructura de la taula `TARIFA`
--

CREATE TABLE `TARIFA` (
  `idTarifa` int NOT NULL,
  `idPista` int NOT NULL,
  `tipoDia` enum('laborable','finde_festivo') NOT NULL,
  `precioHora` decimal(10,2) NOT NULL,
  `vigenteDesde` date NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Bolcament de dades per a la taula `TARIFA`
--

INSERT INTO `TARIFA` (`idTarifa`, `idPista`, `tipoDia`, `precioHora`, `vigenteDesde`) VALUES
(1, 1, 'laborable', 22.00, '2026-01-01'),
(2, 2, 'laborable', 20.00, '2026-01-01'),
(3, 3, 'laborable', 20.00, '2026-01-01'),
(4, 4, 'laborable', 20.00, '2026-01-01'),
(5, 5, 'laborable', 28.00, '2026-01-01'),
(6, 6, 'laborable', 28.00, '2026-01-01'),
(7, 7, 'laborable', 22.00, '2026-01-01'),
(8, 1, 'finde_festivo', 24.00, '2026-01-01'),
(9, 2, 'finde_festivo', 24.00, '2026-01-01'),
(10, 3, 'finde_festivo', 24.00, '2026-01-01'),
(11, 4, 'finde_festivo', 24.00, '2026-01-01'),
(12, 5, 'finde_festivo', 32.00, '2026-01-01'),
(13, 6, 'finde_festivo', 32.00, '2026-01-01'),
(14, 7, 'finde_festivo', 25.00, '2026-01-01');

-- --------------------------------------------------------

--
-- Estructura de la taula `USUARIO`
--

CREATE TABLE `USUARIO` (
  `dni` varchar(9) NOT NULL,
  `nombre` varchar(50) NOT NULL,
  `apellido` varchar(50) NOT NULL,
  `telefono` varchar(15) DEFAULT NULL,
  `email` varchar(100) NOT NULL,
  `contrasena` varchar(100) NOT NULL,
  `rol` enum('admin','cliente') NOT NULL,
  `estadoUsu` enum('pendiente','activa','baja') NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Bolcament de dades per a la taula `USUARIO`
--

INSERT INTO `USUARIO` (`dni`, `nombre`, `apellido`, `telefono`, `email`, `contrasena`, `rol`, `estadoUsu`) VALUES
('12345678A', 'Luis', 'Admin', '600000000', 'admin@padelinho.com', 'ef797c8118f02dfb649607dd5d3f8c7623048c9c063d532cc95c5ed7a898a64f', 'admin', 'activa'),
('45646541J', 'Ana', 'Perez', '622222222', 'ana@gmail.com', 'ef797c8118f02dfb649607dd5d3f8c7623048c9c063d532cc95c5ed7a898a64f', 'cliente', 'activa'),
('54846461F', 'Juan', 'Miguel', '633333333', 'juan@gmail.com', 'ef797c8118f02dfb649607dd5d3f8c7623048c9c063d532cc95c5ed7a898a64f', 'cliente', 'baja'),
('553270304', 'Luis', 'Santiago', '6776777677', 'luis@gmail.com', '89b19b1c791103a8089e463d3dd48ebb431c232d1d26a2b5f4618743b61f0542', 'cliente', 'baja'),
('87446541H', 'Younes', 'Baddou', '611111111', 'younes@gmail.com', 'ef797c8118f02dfb649607dd5d3f8c7623048c9c063d532cc95c5ed7a898a64f', 'cliente', 'activa');

--
-- Índexs per a les taules bolcades
--

--
-- Índexs per a la taula `FESTIVO`
--
ALTER TABLE `FESTIVO`
  ADD PRIMARY KEY (`fecha`);

--
-- Índexs per a la taula `HISTORIAL_RESERVA`
--
ALTER TABLE `HISTORIAL_RESERVA`
  ADD PRIMARY KEY (`idHistorial`),
  ADD KEY `idReserva` (`idReserva`),
  ADD KEY `dniAutor` (`dniAutor`);

--
-- Índexs per a la taula `HORARIO_APERTURA`
--
ALTER TABLE `HORARIO_APERTURA`
  ADD PRIMARY KEY (`tipoDia`);

--
-- Índexs per a la taula `MANTENIMIENTO`
--
ALTER TABLE `MANTENIMIENTO`
  ADD PRIMARY KEY (`idMantenimiento`),
  ADD KEY `idPista` (`idPista`);

--
-- Índexs per a la taula `PAGO`
--
ALTER TABLE `PAGO`
  ADD PRIMARY KEY (`idPago`),
  ADD KEY `idReserva` (`idReserva`);

--
-- Índexs per a la taula `PISTA`
--
ALTER TABLE `PISTA`
  ADD PRIMARY KEY (`idPista`);

--
-- Índexs per a la taula `RESERVA`
--
ALTER TABLE `RESERVA`
  ADD PRIMARY KEY (`idReserva`),
  ADD UNIQUE KEY `uq_reserva_activa` (`idPista`,`fechaReserva`,`horaInicioActiva`),
  ADD KEY `dni` (`dni`),
  ADD KEY `idx_reserva_pista_fecha` (`idPista`,`fechaReserva`);

--
-- Índexs per a la taula `SESION_WEB`
--
ALTER TABLE `SESION_WEB`
  ADD PRIMARY KEY (`token`),
  ADD KEY `dni` (`dni`);

--
-- Índexs per a la taula `TARIFA`
--
ALTER TABLE `TARIFA`
  ADD PRIMARY KEY (`idTarifa`),
  ADD UNIQUE KEY `uq_tarifa` (`idPista`,`tipoDia`,`vigenteDesde`);

--
-- Índexs per a la taula `USUARIO`
--
ALTER TABLE `USUARIO`
  ADD PRIMARY KEY (`dni`),
  ADD UNIQUE KEY `email` (`email`);

--
-- AUTO_INCREMENT per les taules bolcades
--

--
-- AUTO_INCREMENT per la taula `HISTORIAL_RESERVA`
--
ALTER TABLE `HISTORIAL_RESERVA`
  MODIFY `idHistorial` int NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT per la taula `MANTENIMIENTO`
--
ALTER TABLE `MANTENIMIENTO`
  MODIFY `idMantenimiento` int NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT per la taula `PAGO`
--
ALTER TABLE `PAGO`
  MODIFY `idPago` int NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT per la taula `PISTA`
--
ALTER TABLE `PISTA`
  MODIFY `idPista` int NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=8;

--
-- AUTO_INCREMENT per la taula `RESERVA`
--
ALTER TABLE `RESERVA`
  MODIFY `idReserva` int NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT per la taula `TARIFA`
--
ALTER TABLE `TARIFA`
  MODIFY `idTarifa` int NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=15;

--
-- Restriccions per a les taules bolcades
--

--
-- Restriccions per a la taula `HISTORIAL_RESERVA`
--
ALTER TABLE `HISTORIAL_RESERVA`
  ADD CONSTRAINT `HISTORIAL_ibfk_1` FOREIGN KEY (`idReserva`) REFERENCES `RESERVA` (`idReserva`),
  ADD CONSTRAINT `HISTORIAL_ibfk_2` FOREIGN KEY (`dniAutor`) REFERENCES `USUARIO` (`dni`);

--
-- Restriccions per a la taula `MANTENIMIENTO`
--
ALTER TABLE `MANTENIMIENTO`
  ADD CONSTRAINT `MANTENIMIENTO_ibfk_1` FOREIGN KEY (`idPista`) REFERENCES `PISTA` (`idPista`);

--
-- Restriccions per a la taula `PAGO`
--
ALTER TABLE `PAGO`
  ADD CONSTRAINT `PAGO_ibfk_1` FOREIGN KEY (`idReserva`) REFERENCES `RESERVA` (`idReserva`);

--
-- Restriccions per a la taula `RESERVA`
--
ALTER TABLE `RESERVA`
  ADD CONSTRAINT `RESERVA_ibfk_1` FOREIGN KEY (`dni`) REFERENCES `USUARIO` (`dni`),
  ADD CONSTRAINT `RESERVA_ibfk_2` FOREIGN KEY (`idPista`) REFERENCES `PISTA` (`idPista`);

--
-- Restriccions per a la taula `SESION_WEB`
--
ALTER TABLE `SESION_WEB`
  ADD CONSTRAINT `SESION_WEB_ibfk_1` FOREIGN KEY (`dni`) REFERENCES `USUARIO` (`dni`);

--
-- Restriccions per a la taula `TARIFA`
--
ALTER TABLE `TARIFA`
  ADD CONSTRAINT `TARIFA_ibfk_1` FOREIGN KEY (`idPista`) REFERENCES `PISTA` (`idPista`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
