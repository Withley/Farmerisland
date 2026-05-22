-- Run in MySQL Workbench or: mysql -u root -p < scripts/reset-mysql.sql
-- Resets database so Flyway can recreate schema + demo data on next app start

DROP DATABASE IF EXISTS farmerisland;
CREATE DATABASE farmerisland CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
GRANT ALL PRIVILEGES ON farmerisland.* TO 'root'@'localhost';
FLUSH PRIVILEGES;
