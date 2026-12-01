-- Ejecutar con una cuenta administradora en MySQL Workbench.
CREATE DATABASE IF NOT EXISTS cine_usuarios CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER IF NOT EXISTS 'ct_usuarios'@'localhost' IDENTIFIED BY 'CambiarUsuarios123!';
GRANT ALL PRIVILEGES ON cine_usuarios.* TO 'ct_usuarios'@'localhost';
