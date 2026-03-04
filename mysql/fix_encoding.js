const fs = require('fs');

const sql = `DROP DATABASE IF EXISTS dingyi;
CREATE DATABASE dingyi CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE dingyi;
SET NAMES utf8mb4;

-- 科室表
CREATE TABLE IF NOT EXISTS departments (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL COMMENT '科室名称',
    leader VARCHAR(50) COMMENT '科室负责人',
    location VARCHAR(100) COMMENT '科室位置'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 医生表
CREATE TABLE IF NOT EXISTS doctors (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL COMMENT '医生姓名',
    dept_id INT NOT NULL COMMENT '科室ID',
    title VARCHAR(50) COMMENT '职称',
    specialty VARCHAR(100) COMMENT '擅长领域',
    FOREIGN KEY (dept_id) REFERENCES departments(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 患者表
CREATE TABLE IF NOT EXISTS patients (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL COMMENT '患者姓名',
    gender ENUM('男', '女') NOT NULL,
    age INT,
    id_card VARCHAR(18) UNIQUE,
    phone VARCHAR(20)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 手术表
CREATE TABLE IF NOT EXISTS surgeries (
    id INT AUTO_INCREMENT PRIMARY KEY,
    patient_id INT NOT NULL,
    doctor_id INT NOT NULL,
    surgery_name VARCHAR(100) NOT NULL COMMENT '手术名称',
    surgery_date DATE NOT NULL COMMENT '手术日期',
    status ENUM('已完成', '进行中', '待进行') DEFAULT '已完成',
    FOREIGN KEY (patient_id) REFERENCES patients(id),
    FOREIGN KEY (doctor_id) REFERENCES doctors(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 挂号记录表
CREATE TABLE IF NOT EXISTS appointments (
    id INT AUTO_INCREMENT PRIMARY KEY,
    patient_id INT NOT NULL,
    dept_id INT NOT NULL,
    doctor_id INT NOT NULL,
    appointment_date DATE NOT NULL,
    fee DECIMAL(10, 2) COMMENT '挂号费',
    FOREIGN KEY (patient_id) REFERENCES patients(id),
    FOREIGN KEY (dept_id) REFERENCES departments(id),
    FOREIGN KEY (doctor_id) REFERENCES doctors(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 用户表
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role ENUM('管理员', '操作员', '访客') DEFAULT '访客',
    status ENUM('启用', '禁用') DEFAULT '启用',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 审计日志表
CREATE TABLE IF NOT EXISTS audit_logs (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50),
    operation VARCHAR(100) NOT NULL,
    module VARCHAR(50),
    content TEXT,
    ip_address VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 问数日志表
CREATE TABLE IF NOT EXISTS query_logs (
    id INT AUTO_INCREMENT PRIMARY KEY,
    query_text TEXT NOT NULL,
    answer_text TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 插入示例数据 (Seeding)
INSERT INTO departments (name, leader, location) VALUES 
('内科', '张医生', '1号楼2层'),
('外科', '李医生', '1号楼3层'),
('骨科', '王医生', '2号楼1层'),
('儿科', '赵医生', '2号楼2层');

INSERT INTO doctors (name, dept_id, title, specialty) VALUES 
('张三', 1, '主任医师', '心血管内科'),
('李四', 2, '副主任医师', '普通外科'),
('王五', 3, '主任医师', '脊柱外科'),
('赵六', 4, '主治医师', '儿童免疫');

INSERT INTO patients (name, gender, age, id_card, phone) VALUES 
('王小明', '男', 25, '110101199801010011', '13800138001'),
('李华', '女', 45, '110101197805050022', '13800138002'),
('张红', '女', 8, '110101201509090033', '13800138003');

INSERT INTO surgeries (patient_id, doctor_id, surgery_name, surgery_date, status) VALUES 
(1, 2, '阑尾炎手术', '2023-05-10', '已完成'),
(2, 3, '脊柱矫正术', '2023-06-15', '已完成'),
(1, 2, '骨折固定术', '2024-01-20', '已完成');

INSERT INTO appointments (patient_id, dept_id, doctor_id, appointment_date, fee) VALUES 
(1, 1, 1, '2023-05-01', 50.00),
(2, 2, 2, '2023-06-01', 80.00),
(3, 4, 4, '2023-07-01', 30.00);

-- 默认管理员: admin / Admin@123
INSERT INTO users (username, password, role) VALUES 
('admin', 'Admin@123', '管理员'),
('operator', 'Operator@123', '操作员');
`;

fs.writeFileSync('/tmp/init.sql', sql, { encoding: 'utf8' });
console.log('Done');
