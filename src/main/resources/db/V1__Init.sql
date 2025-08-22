DROP TABLE IF EXISTS `session_eligible_drivers`;
DROP TABLE IF EXISTS `tickets`;
DROP TABLE IF EXISTS `assignments`;
DROP TABLE IF EXISTS `booking_sessions`;
DROP TABLE IF EXISTS `users`;

CREATE TABLE `users` (
                         `id` INT AUTO_INCREMENT PRIMARY KEY,
                         `username` VARCHAR(100) NOT NULL UNIQUE,
                         `password_hash` VARCHAR(255) NOT NULL,
                         `role` VARCHAR(20) NOT NULL
);

CREATE TABLE `assignments` (
                               `id` INT AUTO_INCREMENT PRIMARY KEY,
                               `zone` VARCHAR(50) NOT NULL,
                               `target_date` DATE NOT NULL,
                               `route_details` TEXT,
                               `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE `booking_sessions` (
                                    `id` INT AUTO_INCREMENT PRIMARY KEY,
                                    `name` VARCHAR(255) NOT NULL,
                                    `region_code` VARCHAR(50) NOT NULL,
                                    `target_date` DATE NOT NULL,
                                    `start_booking_time` TIMESTAMP NOT NULL,
                                    `end_booking_time` TIMESTAMP NOT NULL,
                                    `latest_cancellation_time` TIMESTAMP NOT NULL,
                                    `max_tickets_per_driver` INT NOT NULL DEFAULT 1,
                                    `status` VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
                                    `created_by_user_id` INT,
                                    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                    FOREIGN KEY (`created_by_user_id`) REFERENCES `users`(`id`) ON DELETE SET NULL
);

CREATE TABLE `tickets` (
                           `id` INT AUTO_INCREMENT PRIMARY KEY,
                           `session_id` INT NOT NULL,
                           `zone` VARCHAR(50) NOT NULL,
                           `target_date` DATE NOT NULL,
                           `status` VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE',
                           `user_id` INT NULL,
                           `booked_at` TIMESTAMP NULL,
                           `assignment_id` INT NULL,

                           UNIQUE KEY `uniq_assignment_id` (`assignment_id`),

                           FOREIGN KEY (`session_id`) REFERENCES `booking_sessions`(`id`) ON DELETE CASCADE,
                           FOREIGN KEY (`user_id`) REFERENCES `users`(`id`) ON DELETE SET NULL,
                           FOREIGN KEY (`assignment_id`) REFERENCES `assignments`(`id`) ON DELETE SET NULL
);
CREATE TABLE `session_eligible_drivers` (
                                            `session_id` INT NOT NULL,
                                            `user_id` INT NOT NULL,

                                            PRIMARY KEY (`session_id`, `user_id`),

                                            FOREIGN KEY (`session_id`) REFERENCES `booking_sessions`(`id`) ON DELETE CASCADE,
                                            FOREIGN KEY (`user_id`) REFERENCES `users`(`id`) ON DELETE CASCADE
);

CREATE INDEX `idx_sessions_lookup` ON `booking_sessions` (`region_code`, `target_date`, `status`);
CREATE INDEX `idx_tickets_lookup` ON `tickets` (`session_id`, `status`);
CREATE INDEX `idx_assignments_lookup` ON `assignments` (`zone`, `target_date`);