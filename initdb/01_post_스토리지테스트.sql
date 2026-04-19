CREATE DATABASE IF NOT EXISTS study;
USE study;

CREATE TABLE post (
                      id BIGINT AUTO_INCREMENT PRIMARY KEY,
                      title VARCHAR(200) NOT NULL,
                      content TEXT NOT NULL,
                      original_file_name VARCHAR(255),
                      stored_file_name VARCHAR(255),
                      created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);


CREATE USER 'mollang'@'%' IDENTIFIED BY '1234';
GRANT ALL PRIVILEGES ON *.* TO 'mollang'@'%' WITH GRANT OPTION;
FLUSH PRIVILEGES;