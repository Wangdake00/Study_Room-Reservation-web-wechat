CREATE DATABASE IF NOT EXISTS study_room DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE study_room;

CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'USER',
    points INT NOT NULL DEFAULT 10,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    INDEX idx_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS rooms (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    room_id VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    total_seats INT NOT NULL DEFAULT 40,
    description VARCHAR(500),
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    INDEX idx_room_id (room_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS seats (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    seat_number VARCHAR(20) NOT NULL,
    room_id BIGINT NOT NULL,
    table_num INT,
    side VARCHAR(10),
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    INDEX idx_room_id (room_id),
    FOREIGN KEY (room_id) REFERENCES rooms(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS reservations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    room_id BIGINT NOT NULL,
    seat_id BIGINT NOT NULL,
    date DATE NOT NULL,
    time_range VARCHAR(200) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'confirmed',
    check_in_time DATETIME,
    check_out_time DATETIME,
    violation BOOLEAN DEFAULT FALSE,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    INDEX idx_user_id (user_id),
    INDEX idx_room_id (room_id),
    INDEX idx_seat_id (seat_id),
    INDEX idx_date (date),
    INDEX idx_status (status),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (room_id) REFERENCES rooms(id) ON DELETE CASCADE,
    FOREIGN KEY (seat_id) REFERENCES seats(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS daily_checkins (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    date DATE NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_date (user_id, date),
    INDEX idx_user_id (user_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS point_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    points INT NOT NULL,
    type VARCHAR(20) NOT NULL,
    description VARCHAR(200) NOT NULL,
    created_at DATETIME NOT NULL,
    INDEX idx_user_id (user_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO users (username, password, role, points, created_at, updated_at) VALUES
('admin', 'admin123', 'ADMIN', 100, NOW(), NOW()),
('user', 'user123', 'USER', 10, NOW(), NOW());

INSERT INTO point_records (user_id, points, type, description, created_at) VALUES
(1, 100, 'EARN', '管理员初始化积分', NOW()),
(2, 10, 'EARN', '注册赠送10积分', NOW());

INSERT INTO rooms (room_id, name, total_seats, description, created_at, updated_at) VALUES
('roomA', '自习室A', 40, '安静舒适的自习环境', NOW(), NOW()),
('roomB', '自习室B', 40, '宽敞明亮的学习空间', NOW(), NOW());

INSERT INTO seats (seat_number, room_id, table_num, side, enabled, created_at, updated_at) VALUES
('1', 1, 1, 'top', TRUE, NOW(), NOW()),
('2', 1, 1, 'top', TRUE, NOW(), NOW()),
('3', 1, 1, 'top', TRUE, NOW(), NOW()),
('4', 1, 1, 'top', TRUE, NOW(), NOW()),
('5', 1, 1, 'bottom', TRUE, NOW(), NOW()),
('6', 1, 1, 'bottom', TRUE, NOW(), NOW()),
('7', 1, 1, 'bottom', TRUE, NOW(), NOW()),
('8', 1, 1, 'bottom', TRUE, NOW(), NOW()),
('9', 1, 2, 'top', TRUE, NOW(), NOW()),
('10', 1, 2, 'top', TRUE, NOW(), NOW()),
('11', 1, 2, 'top', TRUE, NOW(), NOW()),
('12', 1, 2, 'top', TRUE, NOW(), NOW()),
('13', 1, 2, 'bottom', TRUE, NOW(), NOW()),
('14', 1, 2, 'bottom', TRUE, NOW(), NOW()),
('15', 1, 2, 'bottom', TRUE, NOW(), NOW()),
('16', 1, 2, 'bottom', TRUE, NOW(), NOW()),
('17', 1, 3, 'top', TRUE, NOW(), NOW()),
('18', 1, 3, 'top', TRUE, NOW(), NOW()),
('19', 1, 3, 'top', TRUE, NOW(), NOW()),
('20', 1, 3, 'top', TRUE, NOW(), NOW()),
('21', 1, 3, 'bottom', TRUE, NOW(), NOW()),
('22', 1, 3, 'bottom', TRUE, NOW(), NOW()),
('23', 1, 3, 'bottom', TRUE, NOW(), NOW()),
('24', 1, 3, 'bottom', TRUE, NOW(), NOW()),
('25', 1, 4, 'top', TRUE, NOW(), NOW()),
('26', 1, 4, 'top', TRUE, NOW(), NOW()),
('27', 1, 4, 'top', TRUE, NOW(), NOW()),
('28', 1, 4, 'top', TRUE, NOW(), NOW()),
('29', 1, 4, 'bottom', TRUE, NOW(), NOW()),
('30', 1, 4, 'bottom', TRUE, NOW(), NOW()),
('31', 1, 4, 'bottom', TRUE, NOW(), NOW()),
('32', 1, 4, 'bottom', TRUE, NOW(), NOW()),
('33', 1, 5, 'top', TRUE, NOW(), NOW()),
('34', 1, 5, 'top', TRUE, NOW(), NOW()),
('35', 1, 5, 'top', TRUE, NOW(), NOW()),
('36', 1, 5, 'top', TRUE, NOW(), NOW()),
('37', 1, 5, 'bottom', TRUE, NOW(), NOW()),
('38', 1, 5, 'bottom', TRUE, NOW(), NOW()),
('39', 1, 5, 'bottom', TRUE, NOW(), NOW()),
('40', 1, 5, 'bottom', TRUE, NOW(), NOW()),
('1', 2, 1, 'top', TRUE, NOW(), NOW()),
('2', 2, 1, 'top', TRUE, NOW(), NOW()),
('3', 2, 1, 'top', TRUE, NOW(), NOW()),
('4', 2, 1, 'top', TRUE, NOW(), NOW()),
('5', 2, 1, 'bottom', TRUE, NOW(), NOW()),
('6', 2, 1, 'bottom', TRUE, NOW(), NOW()),
('7', 2, 1, 'bottom', TRUE, NOW(), NOW()),
('8', 2, 1, 'bottom', TRUE, NOW(), NOW()),
('9', 2, 2, 'top', TRUE, NOW(), NOW()),
('10', 2, 2, 'top', TRUE, NOW(), NOW()),
('11', 2, 2, 'top', TRUE, NOW(), NOW()),
('12', 2, 2, 'top', TRUE, NOW(), NOW()),
('13', 2, 2, 'bottom', TRUE, NOW(), NOW()),
('14', 2, 2, 'bottom', TRUE, NOW(), NOW()),
('15', 2, 2, 'bottom', TRUE, NOW(), NOW()),
('16', 2, 2, 'bottom', TRUE, NOW(), NOW()),
('17', 2, 3, 'top', TRUE, NOW(), NOW()),
('18', 2, 3, 'top', TRUE, NOW(), NOW()),
('19', 2, 3, 'top', TRUE, NOW(), NOW()),
('20', 2, 3, 'top', TRUE, NOW(), NOW()),
('21', 2, 3, 'bottom', TRUE, NOW(), NOW()),
('22', 2, 3, 'bottom', TRUE, NOW(), NOW()),
('23', 2, 3, 'bottom', TRUE, NOW(), NOW()),
('24', 2, 3, 'bottom', TRUE, NOW(), NOW()),
('25', 2, 4, 'top', TRUE, NOW(), NOW()),
('26', 2, 4, 'top', TRUE, NOW(), NOW()),
('27', 2, 4, 'top', TRUE, NOW(), NOW()),
('28', 2, 4, 'top', TRUE, NOW(), NOW()),
('29', 2, 4, 'bottom', TRUE, NOW(), NOW()),
('30', 2, 4, 'bottom', TRUE, NOW(), NOW()),
('31', 2, 4, 'bottom', TRUE, NOW(), NOW()),
('32', 2, 4, 'bottom', TRUE, NOW(), NOW()),
('33', 2, 5, 'top', TRUE, NOW(), NOW()),
('34', 2, 5, 'top', TRUE, NOW(), NOW()),
('35', 2, 5, 'top', TRUE, NOW(), NOW()),
('36', 2, 5, 'top', TRUE, NOW(), NOW()),
('37', 2, 5, 'bottom', TRUE, NOW(), NOW()),
('38', 2, 5, 'bottom', TRUE, NOW(), NOW()),
('39', 2, 5, 'bottom', TRUE, NOW(), NOW()),
('40', 2, 5, 'bottom', TRUE, NOW(), NOW());
