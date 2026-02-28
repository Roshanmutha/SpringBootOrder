-- sql
CREATE TABLE `users` (
  `username` VARCHAR(50) NOT NULL,
  `password` VARCHAR(255) NOT NULL,
  `enabled` TINYINT(1) NOT NULL,
  PRIMARY KEY (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `authorities` (
  `username` VARCHAR(50) NOT NULL,
  `authority` VARCHAR(50) NOT NULL,
  CONSTRAINT `fk_authorities_users` FOREIGN KEY (`username`) REFERENCES `users`(`username`) ON DELETE CASCADE,
  CONSTRAINT `uk_authorities_username_authority` UNIQUE (`username`, `authority`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX `idx_authorities_username` ON `authorities` (`username`);

-- optional: table used by Spring's persistent token remember-me implementation
CREATE TABLE `persistent_logins` (
  `series` VARCHAR(64) NOT NULL,
  `username` VARCHAR(64) NOT NULL,
  `token` VARCHAR(64) NOT NULL,
  `last_used` TIMESTAMP NOT NULL,
  PRIMARY KEY (`series`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Example insert (use a bcrypt hash produced by your PasswordEncoder):
INSERT INTO `users` (`username`, `password`, `enabled`) VALUES ('user', '{bcrypt}$2a$10$REPLACE_WITH_HASH', 1);
INSERT INTO `authorities` (`username`, `authority`) VALUES ('user', 'ROLE_USER');

CREATE TABLE `orders` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `product` VARCHAR(255),
  `quantity` INT,
  `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
