-- Crear el esquema local de Gestor de Gastos.
-- Las tablas se generan al iniciar Spring Boot (spring.jpa.hibernate.ddl-auto=update).

CREATE DATABASE IF NOT EXISTS gestor_gastos
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE gestor_gastos;

SELECT DATABASE() AS base_seleccionada;
