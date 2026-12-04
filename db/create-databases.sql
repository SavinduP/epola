-- ePola: one database per microservice.
-- Run once in phpMyAdmin (XAMPP). The services also create their own database on
-- start-up (createDatabaseIfNotExist=true), so this script is only a safety net.

CREATE DATABASE IF NOT EXISTS user_db     CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS seller_db   CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS listing_db  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS matching_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS price_db    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
