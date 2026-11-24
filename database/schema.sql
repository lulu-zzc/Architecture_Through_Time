-- Architecture Through Time
-- Schema only. No seed data or application records.
-- Run against a new, empty MySQL 8+ database.
--
-- Table and column names follow the current backend mappings.
-- Some IDs are assigned by application code and therefore do not use AUTO_INCREMENT.
-- The current database has no foreign key constraints.

CREATE DATABASE IF NOT EXISTS `architecture-history-map`
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_0900_ai_ci;

USE `architecture-history-map`;

CREATE TABLE `achievement` (
  `id` int NOT NULL,
  `id_arch` int unsigned NOT NULL,
  `achievement` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `architecture` (
  `id` int NOT NULL COMMENT 'architecture ID',
  `name` varchar(150) NOT NULL COMMENT 'architecture name',
  `year` int unsigned NOT NULL COMMENT 'built year',
  `style` int unsigned NOT NULL COMMENT 'architecture style',
  `longitude` decimal(9,6) NOT NULL,
  `latitude` decimal(9,6) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci
  COMMENT='basic architecture information for map';

CREATE TABLE `comment` (
  `id` int NOT NULL AUTO_INCREMENT,
  `id_arch` int unsigned NOT NULL,
  `id_user` int unsigned NOT NULL,
  `comment` varchar(1000) NOT NULL,
  `create_time` datetime NOT NULL,
  `update_time` datetime NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `country` (
  `id` int NOT NULL AUTO_INCREMENT,
  `name` varchar(50) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `detail` (
  `id` int NOT NULL,
  `id_arch` int unsigned NOT NULL,
  `location` varchar(200) NOT NULL,
  `summary` varchar(1000) NOT NULL,
  `height` varchar(100) DEFAULT NULL,
  `construction_period` varchar(20) DEFAULT NULL,
  `visitor_status` int DEFAULT NULL,
  `preservation_status` int DEFAULT NULL,
  `preservation_condition` varchar(300) DEFAULT NULL,
  `famous_for` varchar(1000) DEFAULT NULL,
  `main_image` varchar(1000) DEFAULT NULL,
  `uploader_id` int unsigned DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `id_arch` (`id_arch`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci
  COMMENT='detailed architecture information for information card';

CREATE TABLE `gallery` (
  `id` int NOT NULL AUTO_INCREMENT,
  `id_arch` int unsigned NOT NULL,
  `image` varchar(1000) NOT NULL,
  `caption` varchar(100) DEFAULT NULL,
  `likes` int unsigned DEFAULT '0',
  `uploader_id` int unsigned DEFAULT NULL,
  `upload_time` datetime DEFAULT NULL,
  `source` varchar(300) DEFAULT NULL,
  `state` int DEFAULT '1' COMMENT '1: normal; 0: banned',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `historicalContext` (
  `id` int NOT NULL,
  `id_arch` int unsigned NOT NULL,
  `historical_context` varchar(1000) DEFAULT NULL,
  `year` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `influence` (
  `id` int NOT NULL,
  `id_arch` int unsigned NOT NULL,
  `influence` varchar(1000) DEFAULT NULL,
  `image` varchar(400) DEFAULT NULL,
  `description` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `likedImage` (
  `id` int NOT NULL AUTO_INCREMENT,
  `id_gallery` int unsigned NOT NULL,
  `id_user` int unsigned NOT NULL,
  `like_time` datetime NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `pendingEmailChange` (
  `challenge_id` char(36) NOT NULL,
  `user_id` int unsigned NOT NULL,
  `old_email` varchar(100) NOT NULL,
  `new_email` varchar(100) NOT NULL,
  `code_mac` char(64) NOT NULL,
  `expires_time` datetime(6) NOT NULL,
  `resend_after` datetime(6) NOT NULL,
  `attempts` int NOT NULL DEFAULT '0',
  `created_time` datetime(6) NOT NULL,
  PRIMARY KEY (`challenge_id`),
  UNIQUE KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `pendingEmailLogin` (
  `challenge_id` char(36) NOT NULL,
  `email` varchar(100) NOT NULL,
  `user_id` int unsigned DEFAULT NULL,
  `code_mac` char(64) NOT NULL,
  `expires_time` datetime(6) NOT NULL,
  `resend_after` datetime(6) NOT NULL,
  `attempts` int NOT NULL DEFAULT '0',
  `created_time` datetime(6) NOT NULL,
  PRIMARY KEY (`challenge_id`),
  UNIQUE KEY `email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `pendingOssDelete` (
  `id_gallery` int unsigned NOT NULL,
  `image_url` varchar(500) NOT NULL,
  `created_time` datetime(6) NOT NULL,
  PRIMARY KEY (`id_gallery`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `pendingPasswordChange` (
  `challenge_id` char(36) NOT NULL,
  `user_id` int unsigned NOT NULL,
  `email` varchar(100) NOT NULL,
  `code_mac` char(64) NOT NULL,
  `expires_time` datetime(6) NOT NULL,
  `resend_after` datetime(6) NOT NULL,
  `attempts` int NOT NULL DEFAULT '0',
  `created_time` datetime(6) NOT NULL,
  PRIMARY KEY (`challenge_id`),
  UNIQUE KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `pendingSignup` (
  `challenge_id` char(36) NOT NULL,
  `email` varchar(100) NOT NULL,
  `username` varchar(20) NOT NULL,
  `password_hash` varchar(255) NOT NULL,
  `bio` varchar(300) DEFAULT NULL,
  `country` int DEFAULT NULL,
  `city` varchar(100) DEFAULT NULL,
  `code_mac` char(64) NOT NULL,
  `expires_time` datetime(6) NOT NULL,
  `resend_after` datetime(6) NOT NULL,
  `attempts` int NOT NULL DEFAULT '0',
  `created_time` datetime(6) NOT NULL,
  PRIMARY KEY (`challenge_id`),
  UNIQUE KEY `email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `relation` (
  `id` int NOT NULL,
  `id_arch` int unsigned NOT NULL,
  `id_related` int unsigned NOT NULL,
  `category` varchar(50) NOT NULL
    COMMENT 'style; historical period; location; architectural features',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `reportedImage` (
  `id` int NOT NULL AUTO_INCREMENT,
  `id_gallery` int unsigned NOT NULL,
  `report_time` datetime NOT NULL,
  `reason` int DEFAULT NULL,
  `note` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `savedArchitecture` (
  `id` int NOT NULL AUTO_INCREMENT,
  `id_arch` int unsigned NOT NULL,
  `id_user` int unsigned NOT NULL,
  `save_time` datetime NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `style` (
  `id` int NOT NULL AUTO_INCREMENT,
  `name` varchar(50) DEFAULT NULL,
  `color` varchar(8) DEFAULT NULL,
  `border_image` varchar(1000) DEFAULT NULL,
  `style_order` int unsigned NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `style_order` (`style_order`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `temporaryArchitecture` (
  `id` int NOT NULL AUTO_INCREMENT,
  `id_user` int unsigned NOT NULL,
  `name` varchar(150) NOT NULL,
  `city` varchar(100) NOT NULL,
  `country` int NOT NULL,
  `time` int DEFAULT NULL,
  `style` int DEFAULT NULL,
  `image` varchar(400) DEFAULT NULL,
  `comment` varchar(1000) DEFAULT NULL,
  `create_time` datetime NOT NULL,
  `state` int DEFAULT '0' COMMENT '0: pending; 1: approved; -1: rejected',
  `id_arch` int DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `user` (
  `id` int NOT NULL AUTO_INCREMENT,
  `username` varchar(20) NOT NULL,
  `password` varchar(255) NOT NULL,
  `email` varchar(100) NOT NULL,
  `create_time` datetime NOT NULL,
  `update_time` datetime NOT NULL,
  `avatar` varchar(400) NOT NULL
    DEFAULT 'https://architecture-history-map-web.oss-us-west-1.aliyuncs.com/src/blank%20user%20avatar.webp',
  `bio` varchar(300) DEFAULT NULL,
  `country` int DEFAULT NULL,
  `city` varchar(100) DEFAULT NULL,
  `email_verified_time` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `username` (`username`),
  UNIQUE KEY `email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;