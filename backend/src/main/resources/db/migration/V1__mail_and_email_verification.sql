-- Flyway migration: create mail and email_verification_token tables and user columns if missing

-- mail table
CREATE TABLE IF NOT EXISTS `mail` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `sender` varchar(100) NOT NULL,
  `recipient` varchar(100) NOT NULL,
  `type` varchar(50) NOT NULL,
  `status` varchar(30) NOT NULL,
  `created_at` datetime NOT NULL,
  `sent_at` datetime DEFAULT NULL,
  `registration_id` bigint(20) unsigned DEFAULT NULL,
  `email_verification_token_id` bigint(20) unsigned DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `registration_id` (`registration_id`),
  KEY `status_created_at` (`status`,`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- email_verification_token table
CREATE TABLE IF NOT EXISTS `email_verification_token` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `token` varchar(100) NOT NULL,
  `user_id` bigint(20) unsigned NOT NULL,
  `expires_at` datetime NOT NULL,
  `used` tinyint(1) NOT NULL DEFAULT 0,
  `used_at` datetime DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `token` (`token`),
  KEY `user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ensure user table has email_verified and active columns
ALTER TABLE `user`
  ADD COLUMN IF NOT EXISTS `email_verified` tinyint(1) NOT NULL DEFAULT 0,
  ADD COLUMN IF NOT EXISTS `active` tinyint(1) NOT NULL DEFAULT 0;

-- Note: Adding FK constraints conditionally is DB-specific; attempt to add if possible.
ALTER TABLE `email_verification_token` 
  ADD CONSTRAINT IF NOT EXISTS `email_verification_token_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`);

ALTER TABLE `mail`
  ADD CONSTRAINT IF NOT EXISTS `mail_ibfk_2` FOREIGN KEY (`email_verification_token_id`) REFERENCES `email_verification_token` (`id`);
