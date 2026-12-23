CREATE DATABASE IF NOT EXISTS todo_db;
USE todo_db;

CREATE TABLE IF NOT EXISTS tugas (
    id      INT AUTO_INCREMENT PRIMARY KEY,
    nama    VARCHAR(255) NOT NULL,
    selesai TINYINT DEFAULT 0
);

INSERT INTO tugas (nama, selesai) VALUES
    ('Mengerjakan tugas Java Thread dan Database', 0),
    ('Belajar JDBC dan DAO', 1),
    ('Membuat README di GitHub', 0);

SELECT * FROM tugas;
