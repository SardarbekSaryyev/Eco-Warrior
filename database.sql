CREATE DATABASE IF NOT EXISTS db_ecowarrior;
USE db_ecowarrior;

CREATE TABLE IF NOT EXISTS tachievement (
    username VARCHAR(50) NOT NULL,
    destroyer INT NOT NULL DEFAULT 0,
    fire INT NOT NULL DEFAULT 0,
    achievement INT NOT NULL DEFAULT 0
);

INSERT INTO tachievement (username, destroyer, fire, achievement) VALUES
('SaveTheTree', 3000, 100, 1000),
('SaveTheCountry', 1000, 80, 800),
('SaveTheEcosystem', 7000, 40, 700);
