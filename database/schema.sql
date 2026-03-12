-- IssueFlow Database Schema
-- Run this first to create all tables

CREATE DATABASE IF NOT EXISTS issueflow_db;
USE issueflow_db;

CREATE TABLE IF NOT EXISTS users (
    user_id       INT AUTO_INCREMENT PRIMARY KEY,
    name          VARCHAR(100)  NOT NULL,
    email         VARCHAR(150)  NOT NULL UNIQUE,
    password      VARCHAR(255)  NOT NULL,
    role          ENUM('Admin','Developer','Tester') NOT NULL,
    created_date  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS projects (
    project_id    INT AUTO_INCREMENT PRIMARY KEY,
    project_name  VARCHAR(100) NOT NULL,
    description   TEXT,
    created_by    INT NOT NULL,
    status        ENUM('Active','Archived') DEFAULT 'Active',
    created_date  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (created_by) REFERENCES users(user_id)
);

CREATE TABLE IF NOT EXISTS project_users (
    project_id    INT NOT NULL,
    user_id       INT NOT NULL,
    PRIMARY KEY (project_id, user_id),
    FOREIGN KEY (project_id) REFERENCES projects(project_id),
    FOREIGN KEY (user_id)    REFERENCES users(user_id)
);

CREATE TABLE IF NOT EXISTS bugs (
    bug_id        INT AUTO_INCREMENT PRIMARY KEY,
    bug_code      VARCHAR(20)   NOT NULL UNIQUE,
    title         VARCHAR(255)  NOT NULL,
    description   TEXT,
    severity      ENUM('Critical','High','Medium','Low') NOT NULL,
    priority      ENUM('P1','P2','P3','P4') NOT NULL,
    status        ENUM('Open','In Progress','Resolved','Closed') DEFAULT 'Open',
    project_id    INT NOT NULL,
    assigned_to   INT,
    reported_by   INT NOT NULL,
    screenshot    VARCHAR(500),
    created_date  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_date  TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (project_id)  REFERENCES projects(project_id),
    FOREIGN KEY (assigned_to) REFERENCES users(user_id),
    FOREIGN KEY (reported_by) REFERENCES users(user_id)
);

CREATE TABLE IF NOT EXISTS comments (
    comment_id    INT AUTO_INCREMENT PRIMARY KEY,
    bug_id        INT NOT NULL,
    user_id       INT NOT NULL,
    comment_text  TEXT NOT NULL,
    created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (bug_id)  REFERENCES bugs(bug_id),
    FOREIGN KEY (user_id) REFERENCES users(user_id)
);

CREATE TABLE IF NOT EXISTS activity_logs (
    log_id        INT AUTO_INCREMENT PRIMARY KEY,
    bug_id        INT NOT NULL,
    user_id       INT NOT NULL,
    action        VARCHAR(255) NOT NULL,
    created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (bug_id)  REFERENCES bugs(bug_id),
    FOREIGN KEY (user_id) REFERENCES users(user_id)
);
