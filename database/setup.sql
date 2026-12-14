-- Execute locally as a MySQL administrator. Change the demo password before use.
CREATE DATABASE IF NOT EXISTS online_voting CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER IF NOT EXISTS 'voting_app'@'localhost' IDENTIFIED BY 'LocalVotingDemo!2026';
GRANT ALL PRIVILEGES ON online_voting.* TO 'voting_app'@'localhost';
-- Spring Boot/Hibernate creates the tables automatically. See schema.sql for reference.
