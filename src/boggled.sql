-- Create and Use the boggled database
DROP DATABASE IF EXISTS boggled;
CREATE DATABASE IF NOT EXISTS boggled;
USE boggled;

-- Table for player
CREATE TABLE `player` (
    `player_id` INT AUTO_INCREMENT PRIMARY KEY,
    `username` VARCHAR(255) NOT NULL UNIQUE,
    `password` VARCHAR(255) NOT NULL,
    `status` VARCHAR(255) NOT NULL,
    `isBanned` BOOLEAN DEFAULT FALSE,
    `numOfWins` INT NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

-- Table for leaderboard
CREATE TABLE `leaderboard` (
    `player_id` INT PRIMARY KEY,
    `longest_word` VARCHAR(255),
    FOREIGN KEY (player_id) REFERENCES player(player_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Table for game
CREATE TABLE `game` (
    `game_id` INT AUTO_INCREMENT PRIMARY KEY,
    `start_time` DATETIME NOT NULL,
    `end_time` DATETIME,
    `num_rounds` INT NOT NULL DEFAULT 0,
    `game_status` VARCHAR(20) DEFAULT 'FINDING',
    `game_winner` VARCHAR(20) NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Table for round
CREATE TABLE `round` (
    `player_id` INT,
    `game_id` INT,
    `round_wins` INT NOT NULL DEFAULT 0,
    `longest_word` VARCHAR(255),
    PRIMARY KEY (player_id, game_id),
    FOREIGN KEY (player_id) REFERENCES player(player_id),
    FOREIGN KEY (game_id) REFERENCES game(game_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `word` (
  `game_id` INT NOT NULL,
  `round_number` INT NOT NULL,
  `player_id` INT NOT NULL,
  `word` VARCHAR(45) NOT NULL,
  `score` INT NOT NULL,
  PRIMARY KEY (`game_id`, `round_number`, `word`),
  CONSTRAINT `fk1`
    FOREIGN KEY (`game_id`)
    REFERENCES `boggled`.`game` (`game_id`)
    ON DELETE CASCADE
    ON UPDATE CASCADE,
  CONSTRAINT `fk2`
    FOREIGN KEY (`player_id`)
    REFERENCES `boggled`.`player` (`player_id`)
    ON DELETE CASCADE
    ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;