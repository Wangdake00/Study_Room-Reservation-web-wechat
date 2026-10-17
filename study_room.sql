/*
 Navicat Premium Data Transfer

 Source Server         : bs
 Source Server Type    : MySQL
 Source Server Version : 80044 (8.0.44)
 Source Host           : localhost:3306
 Source Schema         : study_room

 Target Server Type    : MySQL
 Target Server Version : 80044 (8.0.44)
 File Encoding         : 65001

 Date: 14/06/2026 15:52:27
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for daily_checkins
-- ----------------------------
DROP TABLE IF EXISTS `daily_checkins`;
CREATE TABLE `daily_checkins`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `date` date NOT NULL,
  `user_id` bigint NOT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `UKgm3wopivjs8b3vhm3ab2064ox`(`user_id` ASC, `date` ASC) USING BTREE,
  CONSTRAINT `FKmi5uo39gywhi6xuca1lnxy4c9` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of daily_checkins
-- ----------------------------
INSERT INTO `daily_checkins` VALUES (1, '2026-05-19', 2);
INSERT INTO `daily_checkins` VALUES (6, '2026-05-27', 2);
INSERT INTO `daily_checkins` VALUES (7, '2026-06-01', 2);
INSERT INTO `daily_checkins` VALUES (5, '2026-05-26', 8);

-- ----------------------------
-- Table structure for point_records
-- ----------------------------
DROP TABLE IF EXISTS `point_records`;
CREATE TABLE `point_records`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `points` int NOT NULL,
  `type` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `description` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `created_at` datetime NOT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  CONSTRAINT `point_records_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 38 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of point_records
-- ----------------------------
INSERT INTO `point_records` VALUES (1, 2, 2, 'EARN', '每日签到奖励', '2026-05-19 00:55:57');
INSERT INTO `point_records` VALUES (2, 2, 10, 'EARN', '注册赠送10积分', '2026-05-08 19:37:17');
INSERT INTO `point_records` VALUES (3, 1, 10, 'EARN', '注册赠送10积分', '2026-05-19 01:06:11');
INSERT INTO `point_records` VALUES (7, 2, -1, 'SPEND', '预约座位消费', '2026-05-26 12:38:41');
INSERT INTO `point_records` VALUES (9, 2, 2, 'EARN', '预约签到奖励', '2026-05-26 13:54:17');
INSERT INTO `point_records` VALUES (10, 2, 2, 'EARN', '预约签到奖励', '2026-05-26 13:54:26');
INSERT INTO `point_records` VALUES (11, 5, -1, 'SPEND', '预约座位消费', '2026-05-26 13:58:27');
INSERT INTO `point_records` VALUES (12, 5, -1, 'SPEND', '预约座位消费', '2026-05-26 13:58:38');
INSERT INTO `point_records` VALUES (13, 5, -1, 'SPEND', '预约座位消费', '2026-05-26 13:58:46');
INSERT INTO `point_records` VALUES (14, 5, -1, 'SPEND', '预约座位消费', '2026-05-26 13:58:53');
INSERT INTO `point_records` VALUES (15, 5, -1, 'SPEND', '预约座位消费', '2026-05-26 13:59:21');
INSERT INTO `point_records` VALUES (16, 5, -1, 'SPEND', '预约座位消费', '2026-05-26 13:59:35');
INSERT INTO `point_records` VALUES (17, 5, 2, 'EARN', '预约签到奖励', '2026-05-26 14:00:23');
INSERT INTO `point_records` VALUES (18, 5, 10, 'EARN', '注册赠送10积分', '2026-05-26 14:00:34');
INSERT INTO `point_records` VALUES (19, 7, 10, 'EARN', '注册赠送10积分', '2026-05-26 14:20:57');
INSERT INTO `point_records` VALUES (20, 8, 10, 'EARN', '注册赠送10积分', '2026-05-26 14:21:08');
INSERT INTO `point_records` VALUES (21, 8, 2, 'EARN', '每日签到奖励', '2026-05-26 14:21:09');
INSERT INTO `point_records` VALUES (22, 6, 10, 'EARN', '注册赠送10积分', '2026-05-26 14:22:03');
INSERT INTO `point_records` VALUES (23, 2, -3, 'SPEND', '未签退违规扣除', '2026-05-26 17:21:08');
INSERT INTO `point_records` VALUES (24, 5, -3, 'SPEND', '未签退违规扣除', '2026-05-26 17:21:08');
INSERT INTO `point_records` VALUES (25, 5, -3, 'SPEND', '未签到违规扣除', '2026-05-27 00:20:53');
INSERT INTO `point_records` VALUES (26, 11, 10, 'EARN', '注册赠送10积分', '2026-05-27 00:21:35');
INSERT INTO `point_records` VALUES (27, 2, -1, 'SPEND', '预约座位消费', '2026-05-27 00:22:23');
INSERT INTO `point_records` VALUES (28, 2, 2, 'EARN', '每日签到奖励', '2026-05-27 00:22:58');
INSERT INTO `point_records` VALUES (29, 5, -3, 'SPEND', '未签到违规扣除', '2026-06-01 00:35:12');
INSERT INTO `point_records` VALUES (30, 5, -3, 'SPEND', '未签到违规扣除', '2026-06-01 00:35:13');
INSERT INTO `point_records` VALUES (31, 5, -3, 'SPEND', '未签到违规扣除', '2026-06-01 00:35:13');
INSERT INTO `point_records` VALUES (32, 5, -3, 'SPEND', '未签到违规扣除', '2026-06-01 00:35:13');
INSERT INTO `point_records` VALUES (33, 2, -3, 'SPEND', '未签到违规扣除', '2026-06-01 00:35:13');
INSERT INTO `point_records` VALUES (34, 2, -1, 'SPEND', '预约座位扣除', '2026-06-01 09:50:06');
INSERT INTO `point_records` VALUES (35, 2, 2, 'EARN', '预约签到奖励', '2026-06-01 09:50:15');
INSERT INTO `point_records` VALUES (37, 3, 10, 'EARN', '注册赠送10积分', '2026-06-01 09:56:31');

-- ----------------------------
-- Table structure for reservations
-- ----------------------------
DROP TABLE IF EXISTS `reservations`;
CREATE TABLE `reservations`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `room_id` bigint NOT NULL,
  `seat_id` bigint NOT NULL,
  `date` date NOT NULL,
  `time_range` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `status` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `check_in_time` datetime NULL DEFAULT NULL,
  `check_out_time` datetime NULL DEFAULT NULL,
  `violation` tinyint(1) NULL DEFAULT 0,
  `created_at` datetime NOT NULL,
  `updated_at` datetime NOT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_room_id`(`room_id` ASC) USING BTREE,
  INDEX `idx_seat_id`(`seat_id` ASC) USING BTREE,
  INDEX `idx_date`(`date` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  CONSTRAINT `reservations_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `reservations_ibfk_2` FOREIGN KEY (`room_id`) REFERENCES `rooms` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `reservations_ibfk_3` FOREIGN KEY (`seat_id`) REFERENCES `seats` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 21 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of reservations
-- ----------------------------
INSERT INTO `reservations` VALUES (1, 2, 2, 42, '2026-05-19', '08:00-12:00', 'cancelled', NULL, NULL, 0, '2026-05-19 00:58:20', '2026-05-19 00:59:21');
INSERT INTO `reservations` VALUES (11, 2, 1, 1, '2026-05-26', '13:00-17:00', 'completed', '2026-05-26 13:54:26', NULL, 1, '2026-05-26 12:38:41', '2026-05-26 17:21:08');
INSERT INTO `reservations` VALUES (12, 2, 1, 2, '2026-05-26', '13:00-17:00', 'completed', '2026-05-26 13:54:17', '2026-05-26 13:57:23', 0, '2026-05-26 12:38:55', '2026-05-26 13:57:23');
INSERT INTO `reservations` VALUES (13, 5, 1, 13, '2026-05-28', '08:00-12:00', 'completed', NULL, NULL, 1, '2026-05-26 13:58:27', '2026-06-01 00:35:13');
INSERT INTO `reservations` VALUES (14, 5, 1, 29, '2026-05-27', '18:00-22:00', 'completed', NULL, NULL, 1, '2026-05-26 13:58:38', '2026-06-01 00:35:13');
INSERT INTO `reservations` VALUES (15, 5, 1, 37, '2026-05-30', '13:00-17:00', 'completed', NULL, NULL, 1, '2026-05-26 13:58:46', '2026-06-01 00:35:13');
INSERT INTO `reservations` VALUES (16, 5, 2, 77, '2026-05-31', '18:00-22:00', 'completed', NULL, NULL, 1, '2026-05-26 13:58:53', '2026-06-01 00:35:13');
INSERT INTO `reservations` VALUES (17, 5, 1, 17, '2026-05-26', '18:00-22:00', 'completed', NULL, NULL, 1, '2026-05-26 13:59:21', '2026-05-27 00:20:53');
INSERT INTO `reservations` VALUES (18, 5, 1, 4, '2026-05-26', '13:00-17:00', 'completed', '2026-05-26 14:00:23', NULL, 1, '2026-05-26 13:59:35', '2026-05-26 17:21:08');
INSERT INTO `reservations` VALUES (19, 2, 1, 10, '2026-05-27', '08:00-12:00', 'completed', NULL, NULL, 1, '2026-05-27 00:22:23', '2026-06-01 00:35:13');
INSERT INTO `reservations` VALUES (20, 2, 1, 2, '2026-06-01', '08:00-12:00', 'completed', '2026-06-01 09:50:15', '2026-06-01 09:50:22', 0, '2026-06-01 09:50:06', '2026-06-01 09:50:22');

-- ----------------------------
-- Table structure for rooms
-- ----------------------------
DROP TABLE IF EXISTS `rooms`;
CREATE TABLE `rooms`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `room_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `total_seats` int NOT NULL DEFAULT 40,
  `description` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `created_at` datetime NOT NULL,
  `updated_at` datetime NOT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `room_id`(`room_id` ASC) USING BTREE,
  INDEX `idx_room_id`(`room_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of rooms
-- ----------------------------
INSERT INTO `rooms` VALUES (1, 'roomA', '自习室A', 40, '安静舒适的自习环境', '2026-05-08 19:37:17', '2026-05-08 19:37:17');
INSERT INTO `rooms` VALUES (2, 'roomB', '自习室B', 40, '宽敞明亮的学习空间', '2026-05-08 19:37:17', '2026-05-08 19:37:17');

-- ----------------------------
-- Table structure for seats
-- ----------------------------
DROP TABLE IF EXISTS `seats`;
CREATE TABLE `seats`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `seat_number` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `room_id` bigint NOT NULL,
  `table_num` int NULL DEFAULT NULL,
  `side` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `enabled` tinyint(1) NOT NULL DEFAULT 1,
  `created_at` datetime NOT NULL,
  `updated_at` datetime NOT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_room_id`(`room_id` ASC) USING BTREE,
  CONSTRAINT `seats_ibfk_1` FOREIGN KEY (`room_id`) REFERENCES `rooms` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 81 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of seats
-- ----------------------------
INSERT INTO `seats` VALUES (1, '1', 1, 1, 'top', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (2, '2', 1, 1, 'top', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (3, '3', 1, 1, 'top', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (4, '4', 1, 1, 'top', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (5, '5', 1, 1, 'bottom', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (6, '6', 1, 1, 'bottom', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (7, '7', 1, 1, 'bottom', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (8, '8', 1, 1, 'bottom', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (9, '9', 1, 2, 'top', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (10, '10', 1, 2, 'top', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (11, '11', 1, 2, 'top', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (12, '12', 1, 2, 'top', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (13, '13', 1, 2, 'bottom', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (14, '14', 1, 2, 'bottom', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (15, '15', 1, 2, 'bottom', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (16, '16', 1, 2, 'bottom', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (17, '17', 1, 3, 'top', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (18, '18', 1, 3, 'top', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (19, '19', 1, 3, 'top', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (20, '20', 1, 3, 'top', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (21, '21', 1, 3, 'bottom', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (22, '22', 1, 3, 'bottom', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (23, '23', 1, 3, 'bottom', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (24, '24', 1, 3, 'bottom', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (25, '25', 1, 4, 'top', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (26, '26', 1, 4, 'top', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (27, '27', 1, 4, 'top', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (28, '28', 1, 4, 'top', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (29, '29', 1, 4, 'bottom', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (30, '30', 1, 4, 'bottom', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (31, '31', 1, 4, 'bottom', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (32, '32', 1, 4, 'bottom', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (33, '33', 1, 5, 'top', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (34, '34', 1, 5, 'top', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (35, '35', 1, 5, 'top', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (36, '36', 1, 5, 'top', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (37, '37', 1, 5, 'bottom', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (38, '38', 1, 5, 'bottom', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (39, '39', 1, 5, 'bottom', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (40, '40', 1, 5, 'bottom', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (41, '1', 2, 1, 'top', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (42, '2', 2, 1, 'top', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (43, '3', 2, 1, 'top', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (44, '4', 2, 1, 'top', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (45, '5', 2, 1, 'bottom', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (46, '6', 2, 1, 'bottom', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (47, '7', 2, 1, 'bottom', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (48, '8', 2, 1, 'bottom', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (49, '9', 2, 2, 'top', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (50, '10', 2, 2, 'top', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (51, '11', 2, 2, 'top', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (52, '12', 2, 2, 'top', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (53, '13', 2, 2, 'bottom', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (54, '14', 2, 2, 'bottom', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (55, '15', 2, 2, 'bottom', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (56, '16', 2, 2, 'bottom', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (57, '17', 2, 3, 'top', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (58, '18', 2, 3, 'top', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (59, '19', 2, 3, 'top', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (60, '20', 2, 3, 'top', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (61, '21', 2, 3, 'bottom', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (62, '22', 2, 3, 'bottom', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (63, '23', 2, 3, 'bottom', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (64, '24', 2, 3, 'bottom', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (65, '25', 2, 4, 'top', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (66, '26', 2, 4, 'top', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (67, '27', 2, 4, 'top', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (68, '28', 2, 4, 'top', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (69, '29', 2, 4, 'bottom', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (70, '30', 2, 4, 'bottom', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (71, '31', 2, 4, 'bottom', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (72, '32', 2, 4, 'bottom', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (73, '33', 2, 5, 'top', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (74, '34', 2, 5, 'top', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (75, '35', 2, 5, 'top', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (76, '36', 2, 5, 'top', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (77, '37', 2, 5, 'bottom', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (78, '38', 2, 5, 'bottom', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (79, '39', 2, 5, 'bottom', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');
INSERT INTO `seats` VALUES (80, '40', 2, 5, 'bottom', 1, '2026-05-08 19:37:18', '2026-05-08 19:37:18');

-- ----------------------------
-- Table structure for users
-- ----------------------------
DROP TABLE IF EXISTS `users`;
CREATE TABLE `users`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `username` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `role` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `points` int NOT NULL DEFAULT 10,
  `created_at` datetime NOT NULL,
  `updated_at` datetime NOT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `username`(`username` ASC) USING BTREE,
  INDEX `idx_username`(`username` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 12 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of users
-- ----------------------------
INSERT INTO `users` VALUES (1, 'admin', 'admin123', 'ADMIN', 10, '2026-05-08 19:37:17', '2026-05-19 01:07:17');
INSERT INTO `users` VALUES (2, 'user', 'user123', 'USER', 5, '2026-05-08 19:37:17', '2026-06-01 09:52:24');
INSERT INTO `users` VALUES (3, 'user1', 'user123', 'USER', 10, '2026-05-26 12:47:45', '2026-05-26 12:47:45');
INSERT INTO `users` VALUES (4, 'admin1', 'admin123', 'ADMIN', 10, '2026-05-26 12:48:17', '2026-05-26 12:48:17');
INSERT INTO `users` VALUES (5, 'user2', 'user123', 'USER', -12, '2026-05-26 13:56:18', '2026-06-01 09:56:24');
INSERT INTO `users` VALUES (6, 'user3', 'user123', 'USER', 10, '2026-05-26 13:56:18', '2026-05-26 13:56:18');
INSERT INTO `users` VALUES (7, 'user4', 'user123', 'USER', 10, '2026-05-26 13:56:18', '2026-05-26 13:56:18');
INSERT INTO `users` VALUES (8, 'user5', 'user123', 'USER', 12, '2026-05-26 13:00:38', '2026-05-26 14:21:09');
INSERT INTO `users` VALUES (11, 'user9', 'user123', 'USER', 10, '2026-05-27 00:21:35', '2026-05-27 00:21:35');

SET FOREIGN_KEY_CHECKS = 1;
