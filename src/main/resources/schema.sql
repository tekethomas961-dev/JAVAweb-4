CREATE DATABASE IF NOT EXISTS order_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE order_db;

CREATE TABLE IF NOT EXISTS `orders` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `order_no` VARCHAR(32) NOT NULL UNIQUE,
  `product_id` INT NOT NULL,
  `quantity` INT NOT NULL,
  `user_id` INT NOT NULL,
  `status` VARCHAR(20) DEFAULT 'PENDING',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS `product_stock` (
  `product_id` INT PRIMARY KEY,
  `stock` INT NOT NULL,
  `version` INT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS `points_record` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `order_no` VARCHAR(32) NOT NULL UNIQUE,
  `user_id` INT NOT NULL,
  `points` INT NOT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS `processed_stock_order` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `order_no` VARCHAR(32) NOT NULL UNIQUE,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO `product_stock` (`product_id`, `stock`, `version`)
VALUES (1, 100, 0)
ON DUPLICATE KEY UPDATE `stock` = VALUES(`stock`);
