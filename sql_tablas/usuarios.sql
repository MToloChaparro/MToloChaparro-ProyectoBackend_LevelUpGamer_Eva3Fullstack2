-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Servidor: 127.0.0.1
-- Tiempo de generación: 01-12-2026 a las 07:26:39
-- Versión del servidor: 10.4.32-MariaDB
-- Versión de PHP: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Base de datos: `tienda_gamer`
--

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `usuarios`
--

CREATE TABLE `usuarios` (
  `id` bigint(20) NOT NULL,
  `activo` bit(1) NOT NULL,
  `apellidos` varchar(100) NOT NULL,
  `comuna` varchar(100) DEFAULT NULL,
  `correo` varchar(100) NOT NULL,
  `direccion` varchar(300) NOT NULL,
  `fecha_nacimiento` date DEFAULT NULL,
  `nombre` varchar(50) NOT NULL,
  `password` varchar(255) NOT NULL,
  `region` varchar(100) DEFAULT NULL,
  `rol` enum('ADMINISTRADOR','CLIENTE','VENDEDOR') NOT NULL,
  `run` varchar(9) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `usuarios`
--

INSERT INTO `usuarios` (`id`, `activo`, `apellidos`, `comuna`, `correo`, `direccion`, `fecha_nacimiento`, `nombre`, `password`, `region`, `rol`, `run`) VALUES
(1, b'1', 'Tienda', NULL, 'admin@duoc.cl', 'Sin dirección', NULL, 'Admin', '$2a$10$SXabrwV/5rAwZgpCKW0JcOtiHDGPh9ima.buxdwcK1dQaj9kWHCFe', NULL, 'ADMINISTRADOR', '111111111'),
(2, b'1', 'Tienda', NULL, 'vendedor@duoc.cl', 'Sin dirección', NULL, 'Vendedor', '$2a$10$qdL8X.jNU4sskTgMWKTXAuUmHXJDjI.ya/KSshbAiArNmTcoxBfK.', NULL, 'VENDEDOR', '222222222'),
(3, b'1', 'Soto', 'Maipú', 'ana.soto@gmail.com', 'Calle 123', NULL, 'Ana', '$2a$10$ueqOOoZz6omNQU2N4yGRAubBXUWYC9IwyBrcZLMApLQ.XVy4UeKDW', 'Región Metropolitana de Santiago', 'CLIENTE', '123456785');

--
-- Índices para tablas volcadas
--

--
-- Indices de la tabla `usuarios`
--
ALTER TABLE `usuarios`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `UKcdmw5hxlfj78uf4997i3qyyw5` (`correo`),
  ADD UNIQUE KEY `UKksyidfr5g3rl0b04glr24fxjn` (`run`);

--
-- AUTO_INCREMENT de las tablas volcadas
--

--
-- AUTO_INCREMENT de la tabla `usuarios`
--
ALTER TABLE `usuarios`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
