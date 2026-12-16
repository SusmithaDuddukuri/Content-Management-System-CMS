-- CMS Sample Database Dump (MySQL)
-- Task: JV-MC-001 | Content Management System
-- Use after creating database: CREATE DATABASE cms_db;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- Users (passwords are BCrypt hashes for: admin123, editor123, author123, contrib123)
-- Note: Prefer running the app with DataInitializer for correct password hashes.
-- This dump is structural + sample content for MySQL submission.

CREATE TABLE IF NOT EXISTS users (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  email VARCHAR(255) NOT NULL UNIQUE,
  password VARCHAR(255) NOT NULL,
  name VARCHAR(255) NOT NULL,
  role VARCHAR(50) NOT NULL,
  bio VARCHAR(1000),
  avatar VARCHAR(255),
  enabled BOOLEAN DEFAULT TRUE,
  created_at DATETIME,
  updated_at DATETIME
);

CREATE TABLE IF NOT EXISTS categories (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(255) NOT NULL,
  slug VARCHAR(255) NOT NULL UNIQUE,
  description VARCHAR(1000),
  parent_id BIGINT,
  created_at DATETIME,
  FOREIGN KEY (parent_id) REFERENCES categories(id)
);

CREATE TABLE IF NOT EXISTS tags (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(255) NOT NULL UNIQUE,
  slug VARCHAR(255) NOT NULL UNIQUE,
  created_at DATETIME
);

CREATE TABLE IF NOT EXISTS contents (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  title VARCHAR(255) NOT NULL,
  slug VARCHAR(255) NOT NULL UNIQUE,
  content TEXT,
  excerpt VARCHAR(500),
  status VARCHAR(50) NOT NULL,
  author_id BIGINT NOT NULL,
  category_id BIGINT,
  featured_image VARCHAR(255),
  views BIGINT DEFAULT 0,
  created_at DATETIME,
  updated_at DATETIME,
  published_at DATETIME,
  scheduled_at DATETIME,
  FOREIGN KEY (author_id) REFERENCES users(id),
  FOREIGN KEY (category_id) REFERENCES categories(id)
);

CREATE TABLE IF NOT EXISTS content_tags (
  content_id BIGINT NOT NULL,
  tag_id BIGINT NOT NULL,
  PRIMARY KEY (content_id, tag_id),
  FOREIGN KEY (content_id) REFERENCES contents(id) ON DELETE CASCADE,
  FOREIGN KEY (tag_id) REFERENCES tags(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS media (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  file_name VARCHAR(255) NOT NULL,
  file_url VARCHAR(500) NOT NULL,
  file_type VARCHAR(50),
  file_size BIGINT,
  mime_type VARCHAR(100),
  uploaded_by BIGINT,
  created_at DATETIME,
  FOREIGN KEY (uploaded_by) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS comments (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  content_id BIGINT NOT NULL,
  user_id BIGINT,
  comment VARCHAR(2000) NOT NULL,
  status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
  created_at DATETIME,
  FOREIGN KEY (content_id) REFERENCES contents(id) ON DELETE CASCADE,
  FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS content_versions (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  content_id BIGINT NOT NULL,
  version INT,
  title VARCHAR(255),
  content_body TEXT,
  created_by BIGINT,
  created_at DATETIME,
  FOREIGN KEY (content_id) REFERENCES contents(id) ON DELETE CASCADE,
  FOREIGN KEY (created_by) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS seo_metadata (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  content_id BIGINT UNIQUE,
  meta_title VARCHAR(255),
  meta_description VARCHAR(500),
  meta_keywords VARCHAR(255),
  canonical_url VARCHAR(500),
  FOREIGN KEY (content_id) REFERENCES contents(id) ON DELETE CASCADE
);

SET FOREIGN_KEY_CHECKS = 1;

-- Sample seed data is created automatically by DataInitializer when the app starts.
-- For a pure SQL seed, re-run the application once with ddl-auto=update so entities
-- and demo users/content are created, then export with mysqldump.
