CREATE TABLE IF NOT EXISTS users (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(50) NOT NULL UNIQUE,
  password VARCHAR(255) NOT NULL,
  real_name VARCHAR(50) NOT NULL,
  student_no VARCHAR(30),
  phone VARCHAR(20),
  email VARCHAR(100),
  status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS seats (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  seat_code VARCHAR(30) NOT NULL UNIQUE,
  floor INT NOT NULL,
  area_zone VARCHAR(50) NOT NULL,
  seat_type VARCHAR(30) NOT NULL,
  has_window BOOLEAN NOT NULL DEFAULT FALSE,
  has_power BOOLEAN NOT NULL DEFAULT FALSE,
  position_x INT NOT NULL,
  position_y INT NOT NULL,
  width INT NOT NULL DEFAULT 40,
  height INT NOT NULL DEFAULT 40,
  status VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE',
  description VARCHAR(200),
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_floor (floor),
  INDEX idx_floor_type (floor, seat_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS reservations (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  seat_id BIGINT NOT NULL,
  reserve_date DATE NOT NULL,
  start_time TIME NOT NULL,
  end_time TIME NOT NULL,
  status VARCHAR(30) NOT NULL DEFAULT 'RESERVED',
  check_in_time DATETIME,
  check_out_time DATETIME,
  qr_code VARCHAR(100),
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_user_id (user_id),
  INDEX idx_seat_id (seat_id),
  INDEX idx_date_time (reserve_date, start_time, end_time),
  CONSTRAINT fk_reservation_user FOREIGN KEY (user_id) REFERENCES users(id),
  CONSTRAINT fk_reservation_seat FOREIGN KEY (seat_id) REFERENCES seats(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS user_preferences (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL UNIQUE,
  preferred_floor INT,
  preferred_seat_type VARCHAR(30),
  preferred_area VARCHAR(50),
  prefer_window BOOLEAN,
  prefer_power BOOLEAN,
  floor_stats TEXT,
  seat_type_stats TEXT,
  area_stats TEXT,
  total_reservations INT NOT NULL DEFAULT 0,
  last_updated TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_user_id (user_id),
  CONSTRAINT fk_preference_user FOREIGN KEY (user_id) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS operation_records (
  id INT AUTO_INCREMENT PRIMARY KEY,
  module_name VARCHAR(120) NOT NULL,
  owner_name VARCHAR(80) NOT NULL,
  status VARCHAR(40) NOT NULL,
  metric VARCHAR(40) NOT NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO users (username, password, real_name, student_no, phone, email) VALUES
('student001', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '张三', '2024001', '13800138001', 'zhangsan@library.edu'),
('student002', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '李四', '2024002', '13800138002', 'lisi@library.edu'),
('student003', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '王五', '2024003', '13800138003', 'wangwu@library.edu');

INSERT INTO seats (seat_code, floor, area_zone, seat_type, has_window, has_power, position_x, position_y, description) VALUES
('F1-A01', 1, 'A区', 'STUDY', true, true, 60, 80, '靠窗学习位'),
('F1-A02', 1, 'A区', 'STUDY', true, true, 120, 80, '靠窗学习位'),
('F1-A03', 1, 'A区', 'STUDY', false, true, 180, 80, '普通学习位'),
('F1-A04', 1, 'A区', 'STUDY', false, true, 240, 80, '普通学习位'),
('F1-B01', 1, 'B区', 'STUDY', false, true, 60, 160, '靠走廊学习位'),
('F1-B02', 1, 'B区', 'STUDY', false, true, 120, 160, '靠走廊学习位'),
('F1-B03', 1, 'B区', 'STUDY', false, false, 180, 160, '普通学习位'),
('F1-B04', 1, 'B区', 'STUDY', false, false, 240, 160, '普通学习位'),
('F1-C01', 1, 'C区', 'SOFA', false, true, 60, 240, '沙发休闲区'),
('F1-C02', 1, 'C区', 'SOFA', false, true, 140, 240, '沙发休闲区'),
('F2-A01', 2, 'A区', 'STUDY', true, true, 60, 80, '二楼靠窗学习位'),
('F2-A02', 2, 'A区', 'STUDY', true, true, 120, 80, '二楼靠窗学习位'),
('F2-A03', 2, 'A区', 'STUDY', false, true, 180, 80, '二楼安静区'),
('F2-A04', 2, 'A区', 'STUDY', false, true, 240, 80, '二楼安静区'),
('F2-B01', 2, 'B区', 'STUDY', false, true, 60, 160, '二楼学习位'),
('F2-B02', 2, 'B区', 'STUDY', false, true, 120, 160, '二楼学习位'),
('F2-B03', 2, 'B区', 'STUDY', false, false, 180, 160, '二楼学习位'),
('F2-B04', 2, 'B区', 'STUDY', false, false, 240, 160, '二楼学习位'),
('F3-A01', 3, 'A区', 'STUDY', true, true, 60, 80, '三楼靠窗观景位'),
('F3-A02', 3, 'A区', 'STUDY', true, true, 120, 80, '三楼靠窗观景位'),
('F3-A03', 3, 'A区', 'STUDY', false, true, 180, 80, '三楼学习位'),
('F3-A04', 3, 'A区', 'STUDY', false, true, 240, 80, '三楼学习位'),
('F3-B01', 3, 'B区', 'DISCUSSION', false, true, 60, 160, '研讨区'),
('F3-B02', 3, 'B区', 'DISCUSSION', false, true, 140, 160, '研讨区'),
('F3-C01', 3, 'C区', 'SILENT', false, true, 60, 240, '静音区'),
('F3-C02', 3, 'C区', 'SILENT', false, true, 140, 240, '静音区');

INSERT INTO reservations (user_id, seat_id, reserve_date, start_time, end_time, status, check_in_time) VALUES
(1, 11, '2026-06-01', '08:00:00', '10:00:00', 'COMPLETED', '2026-06-01 08:05:00'),
(1, 12, '2026-06-02', '08:00:00', '10:00:00', 'COMPLETED', '2026-06-02 08:03:00'),
(1, 13, '2026-06-03', '08:00:00', '10:00:00', 'COMPLETED', '2026-06-03 08:07:00'),
(1, 14, '2026-06-04', '09:00:00', '11:00:00', 'COMPLETED', '2026-06-04 09:02:00'),
(1, 11, '2026-06-05', '08:00:00', '12:00:00', 'COMPLETED', '2026-06-05 08:01:00'),
(1, 19, '2026-06-06', '08:00:00', '10:00:00', 'COMPLETED', '2026-06-06 08:04:00'),
(2, 1, '2026-06-03', '14:00:00', '17:00:00', 'COMPLETED', '2026-06-03 14:05:00'),
(2, 2, '2026-06-04', '14:00:00', '17:00:00', 'COMPLETED', '2026-06-04 14:03:00'),
(2, 1, '2026-06-05', '09:00:00', '12:00:00', 'COMPLETED', '2026-06-05 09:02:00');

INSERT INTO operation_records (module_name, owner_name, status, metric) VALUES
('楼层座位图可视化', '运营组', 'ready', '100%'),
('按时段预约与选座', '产品组', 'ready', '100%'),
('扫码签到与违规释放', '技术组', 'ready', '100%'),
('座位偏好记忆', '算法组', 'ready', '100%'),
('学习小组研讨间预约', '运营组', 'ready', '100%');
