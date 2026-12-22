

-- 01/10/2025 Koy : add 'work_type' column to 'work_hour' table
ALTER TABLE `work_hours` ADD `work_type` CHAR(1) NULL DEFAULT NULL AFTER `work_hours_time_work`;

-- 01/10/2025 Koy : update work_type, onsite_num in all user
UPDATE `user` SET `work_type`='1',`onsite_num`='3'

-- INIT PROD -- 2025 Nov 10

-- 16/12/2025 fluke(Intern): add 'type_text' column to 'equipment_type' table --
ALTER TABLE `equipment_type` ADD `type_text` VARCHAR(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL AFTER `time_update`;

-- 24/12/2025 fluke(Intern): add 'color_2' column to 'equipment_status' table --
ALTER TABLE `equipment_status` ADD `color_2` VARCHAR(45) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL AFTER `color`;

-- 25/12/2025 fluke(Intern): modify 'status' column in 'equipment' table from VARCHAR(1) to VARCHAR(3) --
ALTER TABLE `equipment` MODIFY COLUMN `status` VARCHAR(3);

-- 5/1/2026 fluke(Intern): Populate 'color_2' column in 'equipment_status' table --
UPDATE `equipment_status` SET `color_2` = 'success' WHERE `status` = 'A';
UPDATE `equipment_status` SET `color_2` = 'primary' WHERE `status` = 'B';
UPDATE `equipment_status` SET `color_2` = 'danger' WHERE `status` = 'C';
UPDATE `equipment_status` SET `color_2` = 'cyan' WHERE `status` = 'F';
UPDATE `equipment_status` SET `color_2` = 'dark' WHERE `status` = 'L';
UPDATE `equipment_status` SET `color_2` = 'info' WHERE `status` = 'S';
UPDATE `equipment_status` SET `color_2` = 'warning' WHERE `status` = 'W';
UPDATE `equipment_status` SET `color_2` = 'secondary' WHERE `status` = 'Z';

-- 6/01/2026 fluk(Intern): Populate 'type_text' column in 'equipment_type' table --
UPDATE `equipment_type` SET `type_text` = 'ki-solid ki-laptop' WHERE `Type` = 'c';
UPDATE `equipment_type` SET `type_text` = 'ki-solid ki-keyboard' WHERE `Type` = 'in';
UPDATE `equipment_type` SET `type_text` = 'ki-solid ki-verify' WHERE `Type` = 'L';
UPDATE `equipment_type` SET `type_text` = 'ki-solid ki-phone' WHERE `Type` = 'Mob';
UPDATE `equipment_type` SET `type_text` = 'ki-solid ki-dots-square' WHERE `Type` = 'o';
UPDATE `equipment_type` SET `type_text` = 'ki-solid ki-wifi-square' WHERE `Type` = 'p';
UPDATE `equipment_type` SET `type_text` = 'ki-solid ki-verify' WHERE `Type` = 'sl';

-- PROD 2026 JAN 06

-- 07/01/2026 Koy : change length of 'head' in holiday
ALTER TABLE `holiday` CHANGE `head` `head` VARCHAR(256) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL;

-- 7/01/2026 max(Intern): Modify 'description' column in 'job_site' table to support Thai characters --
ALTER TABLE job_site MODIFY description VARCHAR(1024) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- PROD 2026 JAN 08
-- PROD 2026 JAN 16

-- 16/01/2026 max(Intern): Add 'highlight' column to 'announcement' table --
ALTER TABLE announcement ADD COLUMN highlight VARCHAR(1) DEFAULT NULL;

-- PROD 2026 FEB 19

-- 23/02/2026 max(Intern): create 'overtime_status' table --
CREATE TABLE `overtime_status` (
  `status` VARCHAR(2) NOT NULL,
  `description` VARCHAR(100) NOT NULL,
  `color` VARCHAR(50) DEFAULT NULL,
  PRIMARY KEY (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 23/02/2026 max(Intern): insert initial status data (W, A, C, R) --
INSERT INTO `overtime_status` (status, description, color) VALUES ('W', 'Wait for approve', 'warning');
INSERT INTO `overtime_status` (status, description, color) VALUES ('A', 'Approved', 'success');
INSERT INTO `overtime_status` (status, description, color) VALUES ('C', 'Cancelled', 'dark');
INSERT INTO `overtime_status` (status, description, color) VALUES ('R', 'Rejected', 'danger');

-- 23/02/2026 max(Intern): create 'overtime' table with updated description and user fields --
CREATE TABLE `overtime` (
  `ot_id` INT UNSIGNED NOT NULL AUTO_INCREMENT,
  `ot_date` DATE NOT NULL,
  `start_time` DATETIME DEFAULT NULL, 
  `end_time` DATETIME DEFAULT NULL,
  `req_hours` DECIMAL(5,2) DEFAULT '0.00',
   `appr_hours` DECIMAL(5,2) DEFAULT '0.00',
  `type_of_ot` DECIMAL(3,1) DEFAULT NULL,
  `description` VARCHAR(1024) DEFAULT NULL,
  `description_appr` VARCHAR(1024) DEFAULT NULL,
  `status` VARCHAR(2) NOT NULL,
  `user_id` VARCHAR(45) DEFAULT NULL,
  `appr_user_id` VARCHAR(45) DEFAULT NULL,
  `approved_at` TIMESTAMP NULL DEFAULT NULL,
  `user_create` VARCHAR(45) NOT NULL,
  `time_create` TIMESTAMP NULL DEFAULT NULL,
  `user_update` VARCHAR(45) DEFAULT NULL,
  `time_update` TIMESTAMP NULL DEFAULT NULL,
  PRIMARY KEY (`ot_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


-- PROD 2026 FEB 25

-- 26/02/2026 jang(Intern): create 'expense_detail' table --
CREATE TABLE expense_detail (
  `expense_detail_id` bigint(20) NOT NULL,
  `expense_id` bigint(20) NOT NULL,
  `go_by` bigint(1) NOT NULL,
  `total` decimal(10,2) DEFAULT NULL,
  `description` varchar(255) DEFAULT NULL,
  `user_create` varchar(32) DEFAULT NULL,
  `user_update` varchar(32) DEFAULT NULL,
  `time_create` timestamp NULL DEFAULT NULL,
  `time_update` timestamp NULL DEFAULT NULL,
  `kilometers` decimal(10,2) DEFAULT NULL
) ENGINE=MyISAM DEFAULT CHARSET=utf8;

-- 26/02/2026 jang(Intern): add 'requested_by','requested_at','received_by','received_at' column to 'expense_group' table --
ALTER TABLE `expense_group`
  ADD COLUMN `requested_by` VARCHAR(32) NULL AFTER paid_year,
  ADD COLUMN `requested_at`    DATETIME    NULL AFTER requested_by,
  ADD COLUMN `received_by`  VARCHAR(32) NULL AFTER requested_at,
  ADD COLUMN `received_at`     DATETIME    NULL AFTER received_by;
  
  -- PROD 2026 MAR 17
  
-- 17/03/2026 Eric: ALTER TABLE authorized_object and SET active
ALTER TABLE `authorized_object` ADD `active` VARCHAR(1) NULL AFTER `description`;
UPDATE `authorized_object` SET active = "1";

-- 17/03/2026 Eric: script add new authorized_object_id for work_log
INSERT INTO `authorized_object` (`authorized_object_id`, `name`, `description`, `active`, `time_create`, `time_update`, `authorized_object_group_id`) 
VALUES ('worklog.view', 'worklog.view', 'สามารถดู work log ได้', '1', '2026-03-12 09:15:03', '2026-03-12 09:15:03', '2');
INSERT INTO `authorized_object` (`authorized_object_id`, `name`, `description`, `active`, `time_create`, `time_update`, `authorized_object_group_id`) 
VALUES ('worklog.edit', 'worklog.edit', 'สามารถแก้ไข work log ได้', '1', '2026-03-12 09:15:03', '2026-03-12 09:15:03', '2');
-- 25/02/2026 june(Intern): add 'path_signature' column to 'user' table --
ALTER TABLE user ADD COLUMN path_signature VARCHAR(1024) DEFAULT NULL;
  
# PROD 17 MAR 2026

-- 17/03/2026 Koy : add 'daily monitor' permission   

# PROD 8 APR 2026

-- 24/04/2026 ochi(Intern): add 'description_appr / approved_at / appr_user_id' column to 'expense_group' table -- 
ALTER TABLE expense_group ADD COLUMN description_appr VARCHAR(1024) DEFAULT NULL;
ALTER TABLE expense_group ADD COLUMN approved_at timestamp DEFAULT NULL;
ALTER TABLE expense_group ADD COLUMN appr_user_id varchar(45) DEFAULT NULL;

-- PROD 28 APR 2026

-- 28/04/2026 Eric: Delete tag, article_tag
DELETE FROM `tag`;
DELETE FROM `article_tag`

-- PROD 29 APR 2026

-- 06/05/2026 boom(Intern): add new tables for Help & Support menu -- 
-- 1. Table: support_menu
CREATE TABLE support_menu (
    support_menu_id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    menu_name VARCHAR(32) NULL,
    description VARCHAR(1024),
    user_create VARCHAR(32) NULL,
    user_update VARCHAR(32) NULL,
    time_create TIMESTAMP NULL,
    time_update TIMESTAMP NULL
);

-- add menu options for help & support
INSERT INTO support_menu (
    menu_name, 
    description, 
    user_create, 
    user_update
) VALUES 
('Check In / Check Out', NULL, 'cft.admin', 'cft.admin'),
('Calendar and Check List', NULL, 'cft.admin', 'cft.admin'),
('My Leave', NULL, 'cft.admin', 'cft.admin'),
('Overtime Request', NULL, 'cft.admin', 'cft.admin'),
('My Travel', NULL, 'cft.admin', 'cft.admin'),
('Equipment', NULL, 'cft.admin', 'cft.admin'),
('Borrow', NULL, 'cft.admin', 'cft.admin'),
('Master', NULL, 'cft.admin', 'cft.admin'),
('Other', NULL, 'cft.admin', 'cft.admin');

-- 2. Table: support
CREATE TABLE support (
    support_id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    user_id VARCHAR(32) NULL,
    issue_date DATE NULL,
    categorized VARCHAR(32) NULL,
    support_menu_id VARCHAR(32) NULL,
    status VARCHAR(32) NULL,
    description VARCHAR(1024),
    user_create VARCHAR(32) NULL,
    user_update VARCHAR(32) NULL,
    time_create TIMESTAMP NULL,
    time_update TIMESTAMP NULL
);

-- 3. Table: support_detail
CREATE TABLE support_detail (
    support_detail_id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    support_id VARCHAR(32) NULL,
    message VARCHAR(1024) NULL,
    status VARCHAR(32) NULL,
    description VARCHAR(1024),
    user_create VARCHAR(32) NULL,
    user_update VARCHAR(32) NULL,
    time_create TIMESTAMP NULL,
    time_update TIMESTAMP NULL
);

-- Add permissions for Help & Support --
INSERT INTO authorized_object (authorized_object_id, name, description, active, authorized_object_group_id) 
VALUES ('helpsupport.view', 'helpsupport.view', 'เมนู Help & Support', '1', '1');
INSERT INTO authorized_object (authorized_object_id, name, description, active, authorized_object_group_id) 
VALUES ('helpsupport.manage', 'helpsupport.manage', 'จัดการ Help & Support (Admin)', '1', '1');

-- PROD 6 May 2026

-- 07/05/2026 boom(Intern): modify Help & Support table for Thai Language support -- 
-- แปลง Character Set ของตาราง support_menu
ALTER TABLE support_menu 
CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- แปลง Character Set ของตาราง support
ALTER TABLE support 
CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- แปลง Character Set ของตาราง support_detail
ALTER TABLE support_detail 
CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;


-- 08/05/2026 boom(Intern): Modify 'announcement' table for viewer logs --
ALTER TABLE announcement 
ADD COLUMN viewer_logs LONGTEXT NULL,
ADD COLUMN unique_readcount INT DEFAULT 0;

-- PROD 12 MAY 2026

-- 13/05/2026 boom(Intern) : Update categorized field in support table to use numeric values -- 
UPDATE support SET categorized = '1' WHERE categorized = 'Technical Issue';
UPDATE support SET categorized = '2' WHERE categorized = 'Inquiry / Question';
UPDATE support SET categorized = '3' WHERE categorized = 'Feature Request';

-- 15/05/2026 Eric: CREATE TABLE log_action
CREATE TABLE `log_action` (
`log_action_id` BIGINT(20) NOT NULL PRIMARY KEY, 
`log_data` TEXT NULL , 
`user_create` VARCHAR(32) NULL , 
`user_update` VARCHAR(32) NULL , 
`time_create` TIMESTAMP NULL , 
`time_update` TIMESTAMP NULL ) ENGINE = InnoDB;

-- 15/05/2026 Koy: Add permission 'announcement.read' in 'authorized_object' table.
INSERT INTO `authorized_object` (`authorized_object_id`, `name`, `description`, `active`, `time_create`, `time_update`, `authorized_object_group_id`) VALUES 
('announcement.read', 'announcement.read', 'อ่าน announcement ได้', '1', '2026-05-12 14:56:43', '2026-05-12 14:56:43', '1');

# PROD 15 MAY 2026

-- 20/05/2026 boom(Intern) : Add column employee_status in user table -- 
ALTER TABLE `user`
ADD `employee_status` VARCHAR(1) COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1'

-- 21/05/2026 June: add delivery / return columns to 'borrow' table --
ALTER TABLE `borrow`
ADD COLUMN `user_delivery` VARCHAR(32) NULL DEFAULT NULL,
ADD COLUMN `time_delivery` TIMESTAMP NULL DEFAULT NULL,
ADD COLUMN `user_receive` VARCHAR(32) NULL DEFAULT NULL,
ADD COLUMN `time_receive` TIMESTAMP NULL DEFAULT NULL,
ADD COLUMN `user_return` VARCHAR(32) NULL DEFAULT NULL,
ADD COLUMN `time_return` TIMESTAMP NULL DEFAULT NULL,
ADD COLUMN `user_return_receive` VARCHAR(32) NULL DEFAULT NULL,
ADD COLUMN `time_return_receive` TIMESTAMP NULL DEFAULT NULL;

# PROD 22 MAY 2026


-- 22/05/2026 ochi(Intern) : Add column active in exp_travel_type table -- 
ALTER TABLE `exp_travel_type`
ADD `active` VARCHAR(1) COLLATE utf8mb3_general_ci NOT NULL DEFAULT '1';

# PROD 27 MAY 2026


-- 27/05/2026 Got(Intern) : Add permissions File Management in authorized_object table --
INSERT INTO `authorized_object` (`authorized_object_id`, `name`, `description`, `active`, `time_create`, `time_update`, `authorized_object_group_id`) 
VALUES 
('file.view', 'file.view', 'ดูและจัดการไฟล์ของตนเอง (File Management)', '1', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, '1'),
('file.viewall', 'file.viewall', 'ดูและจัดการไฟล์ทั้งหมดในระบบ (File Management)', '1', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, '1');

-- Add permissions for File Management to admin role in role_authorized_object table --
INSERT INTO `role_authorized_object` (`role_id`, `authorized_object_id`, `time_create`, `time_update`) 
VALUES 
('admin', 'file.view', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('admin', 'file.viewall',CURRENT_TIMESTAMP,CURRENT_TIMESTAMP);

# PROD 27 MAY 2026 #2




-- 27/05/2026 June: Update borrow records created before 22 May 2026 --
-- Update records with status = 'B' --
UPDATE borrow
SET 
    user_delivery = user_create,
    user_receive  = user_borrowid,
    time_delivery = time_create,
    time_receive  = time_create
WHERE 
    status = 'B'
    AND time_create < '2026-05-22 00:00:00'
    AND user_delivery IS NULL   
    AND user_receive  IS NULL
    AND time_delivery IS NULL
    AND time_receive  IS NULL;

-- Update records with status = 'R' --
UPDATE borrow
SET 
    user_delivery        = user_create,
    user_receive         = user_borrowid,
    time_delivery        = time_create,
    time_receive         = time_create,
    user_return          = user_borrowid,
    user_return_receive  = user_update,
    time_return          = time_update,
    time_return_receive  = time_update
WHERE 
    status = 'R'
    AND time_create < '2026-05-22 00:00:00'
    AND user_delivery       IS NULL
    AND user_receive        IS NULL
    AND time_delivery       IS NULL
    AND time_receive        IS NULL
    AND user_return         IS NULL
    AND user_return_receive IS NULL
    AND time_return         IS NULL
    AND time_return_receive IS NULL;

-- 28/05/2026 team(Intern) : Add permission 'careers.view' in 'authorized_object' table.
INSERT INTO `authorized_object` (`authorized_object_id`, `name`, `description`, `active`, `time_create`, `time_update`, `authorized_object_group_id`) 
VALUES ('careers.view', 'careers.view', 'จัดการ careers ได้', '1', '2026-05-18 15:37:00', '2026-05-18 15:37:00', '1');

-- PROD 15 JUNE 2026

-- 15/06/2026 team(Intern) : Add column 'changepass_code' in 'user' table.
ALTER TABLE user ADD COLUMN changepass_code VARCHAR(6) DEFAULT NULL;

-- PROD 29 JUNE 2026

-- 23/06/2026 June: Add permission 'pageurl.view','pageurl.edit','worklocation.view' in 'authorized_object' table.
INSERT INTO `authorized_object` (`authorized_object_id`, `name`, `description`, `active`, `time_create`, `time_update`, `authorized_object_group_id`) 
VALUES ('pageurl.view', 'pageurl.view', 'สามารถดูรายการ page url ได้', '1', '2026-06-18 11:57:00', '2026-06-18 11:57:00', '6'),
('pageurl.edit', 'pageurl.edit', 'สามารถแก้ไขรายการ page url ได้', '1', '2026-06-18 11:57:00', '2026-06-18 11:57:00', '6'),
('worklocation.view', 'worklocation.view', 'สามารถดูรายการ work location ได้', '1', '2026-06-18 11:57:00', '2026-06-18 11:57:00', '100');

--  PROD 1 JULY 2026 12:30

-- 07/03/2026 ochi(Intern) : Add permissions Footer in authorized_object table.
INSERT INTO `authorized_object` (`authorized_object_id`, `name`, `description`, `active`, `time_create`, `time_update`, `authorized_object_group_id`) 
VALUES 
('footer.view', 'footer.view', 'ดูแลจัดการ footer ของ เว็บ CubeSoftTech', '1', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, '1');


--  PROD 6 JULY 2026 10:00

-- 07/07/2026 Eric : Add column uid_line_oa in user TABLE
ALTER TABLE `user` ADD COLUMN uid_line_oa VARCHAR(64) DEFAULT NULL AFTER line_id;

-- PROD 14 JULY 2026 13:10


-- 07/07/2026 Eric : Add column uid_line_oa in user TABLE
ALTER TABLE `user` ADD COLUMN uid_line_oa VARCHAR(64) DEFAULT NULL AFTER line_id;

-- PROD 10 JULY 2026 10:40



-- 14/07/2026 Best(Intern) : Create company, contact, address tables

CREATE TABLE company (
    company_id BIGINT(32) NOT NULL PRIMARY KEY AUTO_INCREMENT,
    file_id VARCHAR(32),
    industry_id VARCHAR(32) NOT NULL,
    company_code VARCHAR(32) NOT NULL UNIQUE,
    tax_number VARCHAR(13) NOT NULL,
    company_en VARCHAR(128) NOT NULL,
    company_th VARCHAR(128) NOT NULL,
    is_active VARCHAR(1) DEFAULT true,
    user_create VARCHAR(32),
    user_update VARCHAR(32),
    time_create TIMESTAMP NULL,
    time_update TIMESTAMP NULL
) ENGINE=InnoDB
DEFAULT CHARSET=utf8mb4
COLLATE=utf8mb4_unicode_ci;

CREATE TABLE company_address (
    company_address_id BIGINT NOT NULL PRIMARY KEY AUTO_INCREMENT,
    company_id VARCHAR(32) NOT NULL,
    address_name VARCHAR(64) NOT NULL,
    address VARCHAR(1024) NOT NULL,
    google_map VARCHAR(1024),
    user_create VARCHAR(32),
    user_update VARCHAR(32),
    time_create TIMESTAMP NULL,
    time_update TIMESTAMP NULL
) ENGINE=InnoDB
DEFAULT CHARSET=utf8mb4
COLLATE=utf8mb4_unicode_ci;

CREATE TABLE company_contact (
    company_contact_id BIGINT NOT NULL PRIMARY KEY AUTO_INCREMENT,
    company_id VARCHAR(32),
    file_id VARCHAR(32),
    company_address_id VARCHAR(32),
    title_name_en VARCHAR(32) NOT NULL,
    contact_name VARCHAR(256) NOT NULL,
    title_name_th VARCHAR(32) NOT NULL,
    contact_name_th VARCHAR(256) NOT NULL,
    position VARCHAR(64) NOT NULL,
    phone VARCHAR(64) NOT NULL,
    email VARCHAR(256) NOT NULL,
    is_active VARCHAR(1) ,
    user_create VARCHAR(32),
    user_update VARCHAR(32),
    time_create TIMESTAMP NULL,
    time_update TIMESTAMP NULL
) ENGINE=InnoDB
DEFAULT CHARSET=utf8mb4
COLLATE=utf8mb4_unicode_ci;

-- 17/07/2026 June: CREATE TABLE catalog_equipment and catalog_consumables
CREATE TABLE catalog_equipment (
	catalog_equipment_id BIGINT(11) NOT NULL, 
	equipment_name 		VARCHAR(64)  NOT NULL,
	items_type			VARCHAR(32)  NULL,
    active              VARCHAR(8)   NOT NULL,
    user_create         VARCHAR(32)  NULL,
    user_update         VARCHAR(32)  NULL,
    time_create         TIMESTAMP    NULL,
    time_update         TIMESTAMP    NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
INSERT INTO `catalog_equipment` (`catalog_equipment_id`, `equipment_name`, `items_type`, `active`, `user_create`, `user_update`, `time_create`, `time_update`) VALUES
(1, 'Adapter Lan', '1', '1', 'cft.admin', 'cft.admin', '2026-07-21 06:23:09', '2026-07-21 06:23:09'),
(2, 'Computer', '1', '0', 'cft.admin', 'cft.admin', '2026-07-21 06:23:52', '2026-07-21 06:23:56');

CREATE TABLE catalog_consumables (
	catalog_consumables_id BIGINT(11) NOT NULL,
	product_id 			BIGINT(11)  NOT NULL,
	parent_product_id 	VARCHAR(32) NOT NULL,
	items_type			VARCHAR(32) NULL,
	sub_product_active 	VARCHAR(8)  NOT NULL,
    active              VARCHAR(8)   NOT NULL,
    user_create         VARCHAR(32)  NULL,
    user_update         VARCHAR(32)  NULL,
    time_create         TIMESTAMP    NULL,
    time_update         TIMESTAMP    NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
INSERT INTO `catalog_consumables` (`catalog_consumables_id`, `product_id`, `parent_product_id`, `items_type`, `sub_product_active`, `active`, `user_create`, `user_update`, `time_create`, `time_update`) VALUES
(1, 1, 0, '2', '1', '1', 'cft.admin', 'cft.admin', '2026-07-21 08:17:30', '2026-07-23 03:01:01'),
(2, 2, 0, '2', '0', '0', 'cft.admin', 'cft.admin', '2026-07-21 08:17:30', '2026-07-21 08:17:30');

-- 22/07/2026 Best(Intern): CREATE TABLE company_industry 
CREATE TABLE company_industry (
    industry_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    industry_name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(1024),
    user_create VARCHAR(32),
    user_update VARCHAR(32),
    time_create TIMESTAMP NULL,
    time_update TIMESTAMP NULL 
) ENGINE=InnoDB
DEFAULT CHARSET=utf8mb4
COLLATE=utf8mb4_unicode_ci;

-- 21/07/2026 Koy: create table 'product' and insert mockup data
CREATE TABLE `product` (
  `product_id` int(11) NOT NULL,
  `sequence` int(11) DEFAULT NULL,
  `product_no` varchar(256) COLLATE utf8mb4_unicode_ci NOT NULL,
  `product_name` varchar(256) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `product_type` varchar(32) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `parent_product_id` varchar(32) COLLATE utf8mb4_unicode_ci NOT NULL,
  `description` text COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `user_create` varchar(32) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `user_update` varchar(32) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `time_create` timestamp NULL DEFAULT NULL,
  `time_update` timestamp NULL DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO `product` (`product_id`, `sequence`, `product_no`, `product_name`, `product_type`, `parent_product_id`, `description`, `user_create`, `user_update`, `time_create`, `time_update`) VALUES
(1, 1, 'Item-Shirt2026-Black', 'เสื้อบริษัท 2026 (สีดำ)', '2', '0', 'เสื้อบริษัท 2026 (สีดำ)', 'cft.admin', NULL, NULL, NULL),
(2, 2, 'Item-Trash', 'ถุงขยะ', '2', '0', 'ถุงขยะ', 'cft.admin', NULL, NULL, NULL),
(3, 1, 'Item-Shirt2026-Black-S', 'S', '2', '1', 'อก 32', 'cft.admin', NULL, NULL, NULL),
(4, 3, 'Item-Shirt2026-Black-L', 'L', '2', '1', 'อก 36', 'cft.admin', NULL, NULL, NULL),
(5, 2, 'Item-Shirt2026-Black-M', 'M', '2', '1', 'อก 34', 'cft.admin', NULL, NULL, NULL),
(6, 4, 'Item-Shirt2026-Black-XL', 'XL', '2', '1', 'อก 38', 'cft.admin', NULL, NULL, NULL),
(7, 5, 'Item-Shirt2026-Black-2XL', '2XL', '2', '1', 'อก 40', 'cft.admin', NULL, NULL, NULL);

-- 27/07/2026 Best(Intern): create table warehouse
CREATE TABLE warehouse (
    warehouse_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    warehouse_name VARCHAR(64) NOT NULL,
    parent BIGINT NOT NULL DEFAULT 0,
    description VARCHAR(1024),
    user_create VARCHAR(32),
    user_update VARCHAR(32),
    time_create TIMESTAMP NULL DEFAULT NULL,
    time_update TIMESTAMP NULL DEFAULT NULL
) ENGINE=InnoDB
DEFAULT CHARSET=utf8mb4
COLLATE=utf8mb4_unicode_ci;

-- PROD 24 JUL 2026

-- 27/07/2026 Koy: add column 'sub_product_active' and 'active' in table product.
ALTER TABLE `product` ADD `sub_product_active` VARCHAR(8) DEFAULT NULL AFTER `description`, ADD `active` VARCHAR(8) DEFAULT NULL AFTER `sub_product_active`;

-- 30/07/2026 June: Delete Table Catalog_consumables.
DROP TABLE catalog_consumables;

-- 30/07/2026 June: Update Product Table Information.
UPDATE product SET active ='0', sub_product_active ='0' WHERE user_create='cft.admin';

-- PROD 31 Jul 2026

-- 04/08/2026 Chaiwit: Create table mr and doc_status for material request system
CREATE TABLE `mr` (
  `mr_id` varchar(16) NOT NULL,
  `catalog_items_id` varchar(8) NOT NULL,
  `item_type` varchar(32) DEFAULT NULL,
  `item_sub_id` varchar(32) DEFAULT NULL,
  `amount` double DEFAULT NULL,
  `status_id` varchar(8) DEFAULT NULL,
  `request_user` varchar(50) DEFAULT NULL,
  `request_date` date DEFAULT NULL,
  `approve_user` varchar(32) DEFAULT NULL,
  `approve_date` date DEFAULT NULL,
  `receive_user` varchar(32) DEFAULT NULL,
  `receive_date` date DEFAULT NULL,
  `description` text DEFAULT NULL,
  `url_ref` text DEFAULT NULL,
  `user_update` timestamp NULL DEFAULT NULL,
  `time_create` varchar(32) DEFAULT NULL,
  `time_update` timestamp NULL DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `doc_status` (
  `doc_status_id` VARCHAR(32) NOT NULL,
  `status_code` VARCHAR(32) NOT NULL,
  `status_name` VARCHAR(200) DEFAULT NULL,
  `group` VARCHAR(200) DEFAULT NULL,
  `decscription` VARCHAR(1024) NOT NULL,
  `user_create` VARCHAR(32) DEFAULT NULL,
  `user_update` VARCHAR(32) DEFAULT NULL,
  `time_create` TIMESTAMP NULL DEFAULT NULL,
  `time_update` TIMESTAMP NULL DEFAULT NULL,
  PRIMARY KEY (`doc_status_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 04/08/2026 Koy: create table and add auto_increment to unit_id in table unit_of_measure.
CREATE TABLE `unit_of_measure` (
    `unit_id` int(11) NOT NULL AUTO_INCREMENT,
    `product_id` varchar(32) NOT NULL,
    `sequence` varchar(32) DEFAULT NULL,
    `unit_name` varchar(32) DEFAULT NULL,
    `conversion_rate` int(11) DEFAULT NULL,
    `description` text DEFAULT NULL,
    `user_create` varchar(32) DEFAULT NULL,
    `user_update` varchar(32) DEFAULT NULL,
    `time_create` timestamp NULL DEFAULT NULL,
    `time_update` timestamp NULL DEFAULT NULL,
    PRIMARY KEY (`unit_id`)
) ENGINE = InnoDB AUTO_INCREMENT = 10 DEFAULT CHARSET = utf8mb4

ALTER TABLE `unit_of_measure` CHANGE `unit_id` `unit_id` INT(11) NOT NULL AUTO_INCREMENT, add PRIMARY KEY (`unit_id`);

-- 05/08/2026 Koy: add column 'warehouse_id' in table stock.
CREATE TABLE `stock` (
    `stock_id` varchar(16) NOT NULL,
    `product_id` varchar(16) DEFAULT NULL,
    `action_type` varchar(32) DEFAULT NULL COMMENT 'gr_issue, mr_issue, direct_issue',
    `action_ref` varchar(32) DEFAULT NULL,
    `unit` varchar(32) DEFAULT NULL COMMENT 'unit ที่ใช้ใน action_type',
    `amount_unit` double DEFAULT NULL COMMENT 'จำนวนตาม action_type',
    `amount_convert` double DEFAULT NULL COMMENT 'จำนวนตาม Unit หลัก',
    `reconcile` double DEFAULT NULL COMMENT 'ผลรวมกระทบยอด',
    `warehouse_id` varchar(16) DEFAULT NULL,
    `description` text DEFAULT NULL,
    `user_create` varchar(32) DEFAULT NULL,
    `user_update` varchar(32) DEFAULT NULL,
    `time_create` timestamp NOT NULL DEFAULT current_timestamp(),
    `time_update` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
    PRIMARY KEY (`stock_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4

-- 05/08/2026 Koy: create table good_receipt, good_receipt_detail and unit_of_measure.
CREATE TABLE `good_receipt` (
    `good_receipt_id` int(11) NOT NULL AUTO_INCREMENT,
    `gr_ref` varchar(256) DEFAULT NULL,
    `receive_date` datetime DEFAULT NULL,
    `recipient_user` varchar(32) DEFAULT NULL COMMENT 'ผู้รับ',
    `warehouse_id` varchar(32) DEFAULT NULL,
    `description` text DEFAULT NULL,
    `user_create` varchar(32) DEFAULT NULL,
    `user_update` varchar(32) DEFAULT NULL,
    `time_create` timestamp NULL DEFAULT NULL,
    `time_update` timestamp NULL DEFAULT NULL,
    PRIMARY KEY (`good_receipt_id`)
) ENGINE = InnoDB AUTO_INCREMENT = 2 DEFAULT CHARSET = utf8mb4

CREATE TABLE `good_receipt_detail` (
    `good_receipt_detail_id` int(11) NOT NULL AUTO_INCREMENT,
    `good_receipt_id` varchar(32) DEFAULT NULL,
    `po_id` varchar(32) DEFAULT NULL,
    `product_id` varchar(32) DEFAULT NULL,
    `parent` varchar(32) DEFAULT NULL COMMENT 'sub product',
    `amount` double DEFAULT NULL,
    `unit` varchar(32) DEFAULT NULL,
    `warehouse_id` varchar(32) DEFAULT NULL,
    `description` text DEFAULT NULL,
    `user_create` varchar(32) DEFAULT NULL,
    `user_update` varchar(32) DEFAULT NULL,
    `time_create` timestamp NULL DEFAULT NULL,
    `time_update` timestamp NULL DEFAULT NULL,
    PRIMARY KEY (`good_receipt_detail_id`)
) ENGINE = InnoDB AUTO_INCREMENT = 2 DEFAULT CHARSET = utf8mb4

-- PROD 10 AUG 2026 9:50
ALTER TABLE mr MODIFY COLUMN request_date TIMESTAMP;

-- 10/08/2026 Koy: add column to link equipment -> product
ALTER TABLE `equipment`
  ADD COLUMN `product_id` VARCHAR(32) DEFAULT NULL COMMENT 'FK -> product.product_id' AFTER `type`;

-- 10/08/2026 Koy: add primary key to product table.
ALTER TABLE `product` CHANGE `product_id` `product_id` INT(11) NOT NULL AUTO_INCREMENT, ADD PRIMARY KEY (`product_id`);

-- PROD 13 AUG 2026

-- 13/08/2026 Krit: CREATE TABLE notification --
CREATE TABLE `notification` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `title` VARCHAR(255) DEFAULT NULL,
  `message` TEXT,
  `description` TEXT,
  `is_read` TINYINT(1) NOT NULL DEFAULT 0,
  `user_id` VARCHAR(32) DEFAULT NULL,
  `user_create` VARCHAR(32) DEFAULT NULL,
  `user_update` VARCHAR(32) DEFAULT NULL,
  `time_create` TIMESTAMP NULL DEFAULT NULL,
  `time_update` TIMESTAMP NULL DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 13/08/2026 Krit: insert mockup data into 'notification' table for admin user (message as JSON text, title left blank) --
INSERT INTO `notification` (`title`, `message`, `description`, `is_read`, `user_id`, `user_create`, `user_update`, `time_create`, `time_update`) VALUES
('leave', '{"leaveId":11098,"leaveTypeId":"1","leaveTypeName":"ลาพักร้อน","status":"Approve","startDate":"2026-07-31","endDate":"2026-07-31"}', 'อนุมัติคำขอลาพักร้อนเรียบร้อยแล้ว', 0, 'cft.admin', 'cft.admin', 'cft.admin', NOW() - INTERVAL 40 MINUTE, NOW() - INTERVAL 40 MINUTE),
('leave', '{"leaveId":11099,"leaveTypeId":"2","leaveTypeName":"ลากิจ","status":"Reject","startDate":"2026-08-02","endDate":"2026-08-03"}', 'ปฏิเสธคำขอลากิจ', 0, 'cft.admin', 'cft.admin', 'cft.admin', NOW() - INTERVAL 3 HOUR, NOW() - INTERVAL 3 HOUR),
('leave', '{"leaveId":11100,"leaveTypeId":"3","leaveTypeName":"ลาป่วย","status":"Approve","startDate":"2026-08-05","endDate":"2026-08-05"}', 'อนุมัติคำขอลาป่วยเรียบร้อยแล้ว', 1, 'cft.admin', 'cft.admin', 'cft.admin', NOW() - INTERVAL 1 DAY, NOW() - INTERVAL 1 DAY),
('leave', '{"leaveId":11101,"leaveTypeId":"6","leaveTypeName":"ลาพักร้อนที่เหลือจากปีก่อน","status":"Reject","startDate":"2026-06-10","endDate":"2026-06-12"}', 'ปฏิเสธคำขอลาพักร้อนที่เหลือจากปีก่อน', 0, 'cft.admin', 'cft.admin', 'cft.admin', NOW() - INTERVAL 9 DAY, NOW() - INTERVAL 9 DAY),
('leave', '{"leaveId":11102,"leaveTypeId":"5","leaveTypeName":"ลาโดยไม่รับค่าจ้าง","status":"Approve","startDate":"2026-07-01","endDate":"2026-07-02"}', 'อนุมัติคำขอลาโดยไม่รับค่าจ้างเรียบร้อยแล้ว', 0, 'cft.admin', 'cft.admin', 'cft.admin', NOW() - INTERVAL 15 DAY, NOW() - INTERVAL 15 DAY);

-- 17/08/2026 June: CREATE TABLE po, po_detail and po_parent
CREATE TABLE `po` (
  `po_id` varchar(16) NOT NULL,
  `ref_no` varchar(256) NOT NULL,
  `ref_date` datetime NOT NULL,
  `company_id` bigint(32) NOT NULL,
  `company_location` bigint(32) NOT NULL,
  `contact_id` bigint(32) NOT NULL,
  `description` text DEFAULT NULL,
  `description_vendor` text DEFAULT NULL,
  `user_create` varchar(32) NOT NULL,
  `user_update` varchar(32) DEFAULT NULL,
  `time_create` timestamp NULL DEFAULT NULL,
  `time_update` timestamp NULL DEFAULT NULL,
  `sign_user` varchar(32) DEFAULT NULL,
  `sign_date` datetime DEFAULT NULL,
  `approve_user` varchar(32) DEFAULT NULL,
  `approve_date` datetime DEFAULT NULL,
  `po_total` double NOT NULL,
  `status` varchar(32) NOT NULL,
  `reason` varchar(1024) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `po_detail` (
  `po_detail_id` varchar(16) NOT NULL,
  `po_id` varchar(16) NOT NULL,
  `product_id` varchar(16) DEFAULT NULL,
  `parent_id` varchar(32) DEFAULT NULL,
  `amount_total` double NOT NULL,
  `unit` varchar(32) NOT NULL,
  `unit_price` varchar(32) NOT NULL,
  `price_total` decimal(10,2) NOT NULL,
  `description` text DEFAULT NULL,
  `user_create` varchar(32) NOT NULL,
  `user_update` varchar(32) DEFAULT NULL,
  `time_create` timestamp NULL DEFAULT NULL,
  `time_update` timestamp NULL DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `po_parent` (
  `po_parent_id` varchar(16) NOT NULL,
  `po_detail_id` varchar(16) NOT NULL,
  `pr_id` varchar(16) DEFAULT NULL,
  `product_id` varchar(16) DEFAULT NULL,
  `parent_id` varchar(32) DEFAULT NULL,
  `amount` double NOT NULL,
  `unit` varchar(32) NOT NULL,
  `description` text DEFAULT NULL,
  `user_create` varchar(32) NOT NULL,
  `user_update` varchar(32) DEFAULT NULL,
  `time_create` timestamp NULL DEFAULT NULL,
  `time_update` timestamp NULL DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
ALTER TABLE mr MODIFY COLUMN request_date DATETIME DEFAULT CURRENT_TIMESTAMP;
 

-- 18/08/2026 Koy: add column equipment_type to product (ref to equipment_type.Type)
ALTER TABLE `product` ADD COLUMN `equipment_type` VARCHAR(32) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'ref -> equipment_type.Type (เฉพาะ product_type = 1)' AFTER `product_type`;

-- 19/08/2026 June: Fix typo in doc_status table column name from 'decscription' to 'description'
ALTER TABLE `doc_status` CHANGE `decscription` `description` VARCHAR(1024) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL;
-- 19/08/2026 June: Insert initial document status master data for PO groups
INSERT INTO `doc_status` (`doc_status_id`, `status_code`, `status_name`, `group`, `description`, `user_create`, `user_update`, `time_create`, `time_update`) VALUES 
('1', '1', 'Draft', 'po', NULL, 'cft.admin', 'cft.admin', '2026-08-19 09:54:00', '2026-08-19 09:54:00'),
('2', '2', 'Pending', 'po', NULL, 'cft.admin', 'cft.admin', '2026-08-19 09:54:00', '2026-08-19 09:54:00'),
('3', '3', 'Approved', 'po', NULL, 'cft.admin', 'cft.admin', '2026-08-19 09:54:00', '2026-08-19 09:54:00'),
('4', '4', 'Return', 'po', NULL, 'cft.admin', 'cft.admin', '2026-08-19 09:54:00', '2026-08-19 09:54:00'),
('5', '5', 'Rejected', 'po', NULL, 'cft.admin', 'cft.admin', '2026-08-19 09:54:00', '2026-08-19 09:54:00'),
('6', '6', 'Cancel', 'po', NULL, 'cft.admin', 'cft.admin', '2026-08-19 09:54:00', '2026-08-19 09:54:00'),
('7', '7', 'In-Progress', 'po', NULL, 'cft.admin', 'cft.admin', '2026-08-19 09:54:00', '2026-08-19 09:54:00');

-- 19/08/2026 June: Delete Table Catalog_consumables.
DROP TABLE catalog_equipment;

-- 20/08/2026 Phone: (www redesign) Add 'view_count' column to 'article' table for per-article view counter
ALTER TABLE `article` ADD COLUMN `view_count` INT NOT NULL DEFAULT 0 AFTER `time_post`;

-- 20/08/2026 Phone: (www redesign) Fix footer 'Software Development' link pointing at a blog post instead of the real service page
UPDATE `footer` SET `footer_url` = 'https://www.cubesofttech.com/software-development'
WHERE `footer_id` = 28 AND `footer_name` = 'Software Development';

-- 24/08/2026 June: Add 'color' column and rename 'group' to 'status_group' in 'doc_status' table
ALTER TABLE `doc_status`
    ADD `color` VARCHAR(50) NULL AFTER `description`,
    CHANGE `group` `status_group` VARCHAR(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL;

-- 24/08/2026 June: Insert initial document status master data for PR and MR groups
INSERT INTO `doc_status` (`doc_status_id`, `status_code`, `status_name`, `status_group`, `description`, `color`, `user_create`, `user_update`, `time_create`, `time_update`) VALUES
('8', '1', 'Draft', 'mr', 'ร่าง', 'secondary', 'cft.admin', 'cft.admin', '2026-08-19 02:54:05', '2026-08-19 02:54:05'),
('9', '2', 'Pending', 'mr', 'รอดำเนินการ', 'warning', 'cft.admin', 'cft.admin', '2026-08-19 02:54:05', '2026-08-19 02:54:05'),
('10', '3', 'Approved', 'mr', 'อนุมัติ', 'success', 'cft.admin', 'cft.admin', '2026-08-19 02:54:05', '2026-08-19 02:54:05'),
('11', '4', 'Delivered', 'mr', NULL, 'cyan', 'cft.admin', 'cft.admin', '2026-08-19 02:54:05', '2026-08-19 02:54:05'),
('12', '5', 'Rejected', 'mr', NULL, 'danger', 'cft.admin', 'cft.admin', '2026-08-19 02:54:05', '2026-08-19 02:54:05'),
('13', '6', 'Cancel', 'mr', NULL, 'dark', 'cft.admin', 'cft.admin', '2026-08-19 02:54:05', '2026-08-19 02:54:05'),
('14', '1', 'Draft', 'pr', 'ร่าง', 'secondary', 'cft.admin', 'cft.admin', '2026-08-19 02:54:15', '2026-08-19 02:54:15'),
('15', '2', 'Pending', 'pr', 'รอดำเนินการ', 'warning', 'cft.admin', 'cft.admin', '2026-08-19 02:54:15', '2026-08-19 02:54:15'),
('16', '3', 'Approved', 'pr', 'อนุมัติ', 'success', 'cft.admin', 'cft.admin', '2026-08-19 02:54:15', '2026-08-19 02:54:15'),
('17', '4', 'Return', 'pr', NULL, 'info', 'cft.admin', 'cft.admin', '2026-08-19 02:54:15', '2026-08-19 02:54:15'),
('18', '5', 'Rejected', 'pr', NULL, 'danger', 'cft.admin', 'cft.admin', '2026-08-19 02:54:15', '2026-08-19 02:54:15'),
('19', '6', 'Cancel', 'pr', NULL, 'dark', 'cft.admin', 'cft.admin', '2026-08-19 02:54:15', '2026-08-19 02:54:15'),
('20', '7', 'In-Progress', 'pr', NULL, 'cyan', 'cft.admin', 'cft.admin', '2026-08-19 02:54:15', '2026-08-19 02:54:15');
-- 25/08/2026 Chaiwit: Create table delivered_detail
CREATE TABLE delivered_detail (
    delivered_detail_id INT NOT NULL AUTO_INCREMENT,
    mr_id varchar(16) DEFAULT NULL,
    product_id varchar(32) DEFAULT NULL,
    product_sub_id varchar(32) DEFAULT NULL,
    amount double DEFAULT NULL,
    unit varchar(16) DEFAULT NULL,
    product_type varchar(32) DEFAULT NULL,
    description text DEFAULT NULL,
    user_create varchar(32) DEFAULT NULL,
    user_update varchar(32) DEFAULT NULL,
    time_create timestamp NULL DEFAULT NULL,
    time_update timestamp NULL DEFAULT NULL,
    type varchar(32) DEFAULT NULL,
    equipment_id varchar(32) DEFAULT NULL,
    PRIMARY KEY (delivered_detail_id)
);

-- 25/08/2026 June: Rename 'status_group' to 'page' in 'doc_status' table
ALTER TABLE `doc_status` CHANGE `status_group` `page` VARCHAR(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL;

-- PROD 

-- 31/08/2026 Best(Intern): Add tables related to the Cube Token module.
CREATE TABLE `token_action_type` (
  `action_type_id` int(11) NOT NULL,
  `action_type_name` varchar(32) COLLATE utf8mb4_unicode_ci NOT NULL,
  `active_status` char(1) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'N',
  `description` varchar(1024) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `user_create` varchar(32) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `user_update` varchar(32) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `time_create` timestamp NULL DEFAULT NULL,
  `time_update` timestamp NULL DEFAULT NULL,
  PRIMARY KEY (`action_type_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

INSERT INTO token_action_type
(
    action_type_id,
    action_type_name,
    active_status,
    description,
    user_create,
    user_update,
    time_create,
    time_update
)
VALUES
(1, 'Gift',     'N', 'ให้รายเดือน',       'cft.admin', 'cft.admin', NOW(), NOW()),
(2, 'Deduct',   'N', 'หัก token',         'cft.admin', 'cft.admin', NOW(), NOW()),
(3, 'Return',   'Y', 'คืน token',         'cft.admin', 'cft.admin', NOW(), NOW()),
(4, 'Reward',   'Y', 'ให้รางวัลเป็น token',      'cft.admin', 'cft.admin', NOW(), NOW()),
(5, 'Add In Reconcile',   'Y', 'สะสมสิ้นเดือน',       'cft.admin', 'cft.admin', NOW(), NOW()),
(6, 'Exchange',   'Y', 'หักสะสมมาเพิ่มรายเดือน',       'cft.admin', 'cft.admin', NOW(), NOW()),
(7, 'Redeem', 'Y', 'หักสะสมไปแลกของรางวัล',         'cft.admin', 'cft.admin', NOW(), NOW()),
(8, 'Void',   'Y', 'โมฆะ trancsaction นั้น',       'cft.admin', 'cft.admin', NOW(), NOW());

CREATE TABLE `token_action_point` (
  `action_point_id` int(11) NOT NULL AUTO_INCREMENT,
  `action_type_id` int(11) NOT NULL,
  `action_point_type` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `point` double NOT NULL DEFAULT '0',
  `action_point_name_th` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `active_status` char(1) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'N',
  `description` varchar(1024) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `user_create` varchar(32) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `user_update` varchar(32) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `time_create` timestamp NULL DEFAULT NULL,
  `time_update` timestamp NULL DEFAULT NULL,
  PRIMARY KEY (`action_point_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

INSERT INTO token_action_point
(
    action_type_id,
    action_point_type,
    point,
    action_point_name_th,
    active_status,
    description,
    user_create,
    user_update,
    time_create,
    time_update
)
VALUES
-- =========================================
-- Gift (1)
-- =========================================
(1, 'Permanent Employee', 0, 'พนักงานประจำ',
 'N', 'Token สำหรับพนักงานประจำ',
 'cft.admin', 'cft.admin', NOW(), NOW()),

(1, 'Contract Employee', 0, 'พนักงานสัญญาจ้าง',
 'N', 'Token สำหรับพนักงานสัญญาจ้าง',
 'cft.admin', 'cft.admin', NOW(), NOW()),

(1, 'Intern', 0, 'นักศึกษาฝึกงาน',
 'N', 'Token สำหรับนักศึกษาฝึกงาน',
 'cft.admin', 'cft.admin', NOW(), NOW()),


-- =========================================
-- Deduct (2)
-- =========================================
(2, 'Late', 0, 'เข้างานสาย',
 'N', 'หัก Token กรณีเข้างานสาย',
 'cft.admin', 'cft.admin', NOW(), NOW()),

(2, 'Early Out', 0, 'ออกก่อนเวลา',
 'N', 'หัก Token กรณีออกก่อนเวลา',
 'cft.admin', 'cft.admin', NOW(), NOW()),

(2, 'Leave', 0, 'ลา',
 'N', 'หัก Token กรณีลา',
 'cft.admin', 'cft.admin', NOW(), NOW()),

(2, 'Backdate', 0, 'ย้อนหลัง',
 'N', 'หัก Token กรณีทำรายการย้อนหลัง',
 'cft.admin', 'cft.admin', NOW(), NOW()),
  
(2, 'No Record', 0, 'ไม่ลงเวลา',
 'N', 'หัก Token กรณีลืมลงเวลา',
 'cft.admin', 'cft.admin', NOW(), NOW());

-- Token Setting 
CREATE TABLE `token_setting` (
  `setting_id` int(11) NOT NULL AUTO_INCREMENT,
  `type` char(32) COLLATE utf8mb4_unicode_ci NOT NULL,
  `type_name` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `status` varchar(10) COLLATE utf8mb4_unicode_ci NOT NULL,
  `description` varchar(1024) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `user_create` varchar(32) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `user_update` varchar(32) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `time_create` timestamp NULL DEFAULT NULL,
  `time_update` timestamp NULL DEFAULT NULL,
  PRIMARY KEY (`setting_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

INSERT INTO `token_setting` (`type`,`type_name`,`status`,`description`,`user_create`,`user_update`,`time_create`,`time_update`) VALUES ('user_status','Active','Disable','For Active Employee','cft.admin',NULL, current_timestamp(),NULL);
INSERT INTO `token_setting` (`type`,`type_name`,`status`,`description`,`user_create`,`user_update`,`time_create`,`time_update`) VALUES ('user_status','Probation','Disable','For Probation Employee','cft.admin',NULL,current_timestamp(),NULL);
INSERT INTO `token_setting` (`type`,`type_name`,`status`,`description`,`user_create`,`user_update`,`time_create`,`time_update`) VALUES ('user_status','Excluded','Disable','For Excluded Employee','cft.admin',NULL,current_timestamp(),NULL);
INSERT INTO `token_setting` (`type`,`type_name`,`status`,`description`,`user_create`,`user_update`,`time_create`,`time_update`) VALUES ('user_status','Intern','Disable','For Status Intern Employee','cft.admin',NULL,current_timestamp(),NULL);
INSERT INTO `token_setting` (`type`,`type_name`,`status`,`description`,`user_create`,`user_update`,`time_create`,`time_update`) VALUES ('system_status','Enable','Disable','For Enable Employee','cft.admin',NULL,current_timestamp(),NULL);
INSERT INTO `token_setting` (`type`,`type_name`,`status`,`description`,`user_create`,`user_update`,`time_create`,`time_update`) VALUES ('system_status','Disable','Disable','For Disable Employee','cft.admin',NULL,current_timestamp(),NULL);
INSERT INTO `token_setting` (`type`,`type_name`,`status`,`description`,`user_create`,`user_update`,`time_create`,`time_update`) VALUES ('activate_date','Day','1','Activate Monthly Token Date','cft.admin',NULL,current_timestamp(),NULL);

CREATE TABLE `token_usage` (
  `token_usage_id` int(11) NOT NULL AUTO_INCREMENT,
  `user_id` varchar(32) COLLATE utf8mb4_unicode_ci NOT NULL,
  `action_type_id` int(11) NOT NULL,
  `action_point_id` int(11) DEFAULT NULL,
  `value` double DEFAULT NULL,
  `reconcile` double DEFAULT NULL,
  `re_flag` char(1) COLLATE utf8mb4_unicode_ci DEFAULT 'N',
  `description` varchar(1024) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `user_create` varchar(32) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `user_update` varchar(32) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `time_create` timestamp NULL DEFAULT NULL,
  `time_update` timestamp NULL DEFAULT NULL,
  PRIMARY KEY (`token_usage_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

-- PROD

-- 02/09/2026 Best(Intern)
ALTER TABLE `token_usage`
MODIFY `description` TEXT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL;

-- PROD 4 SEP 2026

-- 07/09/2026 Best(Intern) Add permission | Create table usage_summary, item_privilege 
insert into `role_authorized_object` (`authorized_object_id`, `role_id`, `time_create`, `time_update`) 
values ('cubetoken.history.viewall', 'admin', NOW(), NOW());

CREATE TABLE `usage_summary` (
  `usage_summary_id` int(11) NOT NULL AUTO_INCREMENT,
  `user_id` varchar(32) COLLATE utf8mb4_unicode_ci NOT NULL,
  `action_type_id` int(11) NOT NULL,
  `year` varchar(5) COLLATE utf8mb4_unicode_ci NOT NULL,
  `month` varchar(5) COLLATE utf8mb4_unicode_ci NOT NULL,
  `token` double NOT NULL,
  `reconcile` double NOT NULL,
  `description` varchar(1024) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `user_create` varchar(32) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `user_update` varchar(32) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `time_create` timestamp NULL DEFAULT NULL,
  `time_update` timestamp NULL DEFAULT NULL,
  PRIMARY KEY (`usage_summary_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE `item_privilege` (
  `item_id` int(11) NOT NULL AUTO_INCREMENT,
  `item_name` varchar(128) COLLATE utf8mb4_unicode_ci NOT NULL,
  `details` varchar(1024) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `token` double NOT NULL DEFAULT '0',
  `quantity` int(11) NOT NULL DEFAULT '0',
  `added_money` double NULL,
  `start_date` date NOT NULL,
  `end_date` date NOT NULL,
  `cover_path` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `img_path` text COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `active_flag` char(1) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'Y',
  `description` varchar(1024) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `user_create` varchar(32) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `user_update` varchar(32) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `time_create` timestamp NULL DEFAULT NULL,
  `time_update` timestamp NULL DEFAULT NULL,
  PRIMARY KEY (`item_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

-- PROD 8 SEP 2026

-- 08/09/2026 Claude: add column file_id to product
ALTER TABLE `product` ADD COLUMN `file_id` VARCHAR(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL AFTER `equipment_type`;

-- 09/09/2026 Eric: Add column
ALTER TABLE `notification` ADD `function_id` VARCHAR(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL AFTER `title`;

-- PROD 10 SEP 2026

-- Phone, 10 Sep 2026
-- [www] Log every contact-form submission (SUCCESS or FAILED).
CREATE TABLE `contact_message` (
    `contact_message_id` BIGINT       NOT NULL AUTO_INCREMENT,
    `first_name`         VARCHAR(128) NOT NULL,
    `last_name`          VARCHAR(128) NOT NULL,
    `email`              VARCHAR(256) NOT NULL,
    `tel`                VARCHAR(64),
    `message`            TEXT         NOT NULL,
    `email_from`         VARCHAR(256),
    `email_to`           VARCHAR(512),
    `email_status`       VARCHAR(16)  NOT NULL,
    `email_error`        VARCHAR(512),
    `time_create`        TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`contact_message_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;


-- Phone, 10 Sep 2026
-- [www] Careers-form submission log. Resume file -> <webappRoot>/upload/email/, name/path/size kept here.
CREATE TABLE `job_application` (
    `job_application_id` BIGINT       NOT NULL AUTO_INCREMENT,
    `position`           VARCHAR(255) NOT NULL,
    `name`               VARCHAR(256) NOT NULL,
    `email`              VARCHAR(256) NOT NULL,
    `tel`                VARCHAR(64),
    `message`            TEXT         NOT NULL,
    `resume_filename`    VARCHAR(255),
    `resume_path`        VARCHAR(1024),
    `resume_size_bytes`  BIGINT,
    `email_from`         VARCHAR(256),
    `email_to`           VARCHAR(512),
    `email_status`       VARCHAR(16)  NOT NULL,
    `email_error`        VARCHAR(512),
    `time_create`        TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`job_application_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

-- 14/09/2026 Best(Intern) แก้ token_usage ให้เก็บเดือน ปี แยก

ALTER TABLE token_usage
ADD COLUMN `year` SMALLINT UNSIGNED NULL AFTER `reconcile`,
ADD COLUMN `month` TINYINT UNSIGNED NULL AFTER `year`;

UPDATE token_usage
SET
    `year` = YEAR(time_create),
    `month` = MONTH(time_create)
WHERE time_create IS NOT NULL;

ALTER TABLE token_usage
MODIFY COLUMN `year` SMALLINT UNSIGNED NOT NULL,
MODIFY COLUMN `month` TINYINT UNSIGNED NOT NULL;

-- 15/09/2026 June: CREATE TABLE pr, pr_detail and pr_parent
CREATE TABLE `pr` (
  `pr_id` varchar(16) NOT NULL,
  `description` text DEFAULT NULL,
  `sign_user` varchar(32) DEFAULT NULL,
  `sign_date` datetime DEFAULT NULL,
  `approve_user` varchar(32) DEFAULT NULL,
  `approve_date` datetime DEFAULT NULL,
  `status` varchar(32) NOT NULL,
  `reason` varchar(1024) DEFAULT NULL,
  `user_create` varchar(32) NOT NULL,
  `user_update` varchar(32) DEFAULT NULL,
  `time_create` timestamp NULL DEFAULT NULL,
  `time_update` timestamp NULL DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `pr_detail` (
  `pr_detail_id` varchar(16) NOT NULL,
  `pr_id` varchar(16) NOT NULL,
  `product_id` varchar(16) DEFAULT NULL,
  `parent_id` varchar(32) DEFAULT NULL,
  `amount_total` double NOT NULL,
  `unit` varchar(32) NOT NULL,
  `description` text DEFAULT NULL,
  `ref_link` text DEFAULT NULL,
  `status` varchar(8) DEFAULT '0',
  `user_create` varchar(32) NOT NULL,
  `user_update` varchar(32) DEFAULT NULL,
  `time_create` timestamp NULL DEFAULT NULL,
  `time_update` timestamp NULL DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `pr_parent` (
  `pr_parent_id` varchar(16) NOT NULL,
  `pr_detail_id` varchar(16) NOT NULL,
  `mr_id` varchar(16) DEFAULT NULL,
  `product_id` varchar(16) DEFAULT NULL,
  `parent_id` varchar(32) DEFAULT NULL,
  `amount` double NOT NULL,
  `unit` varchar(32) NOT NULL,
  `description` text DEFAULT NULL,
  `user_create` varchar(32) NOT NULL,
  `user_update` varchar(32) DEFAULT NULL,
  `time_create` timestamp NULL DEFAULT NULL,
  `time_update` timestamp NULL DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- PROD 15 SEP 2026 14:30

-- 15/09/2026 June: CREATE TABLE pr, pr_detail and pr_parent
CREATE TABLE `pr` (
  `pr_id` varchar(16) NOT NULL,
  `description` text DEFAULT NULL,
  `sign_user` varchar(32) DEFAULT NULL,
  `sign_date` datetime DEFAULT NULL,
  `approve_user` varchar(32) DEFAULT NULL,
  `approve_date` datetime DEFAULT NULL,
  `status` varchar(32) NOT NULL,
  `reason` varchar(1024) DEFAULT NULL,
  `user_create` varchar(32) NOT NULL,
  `user_update` varchar(32) DEFAULT NULL,
  `time_create` timestamp NULL DEFAULT NULL,
  `time_update` timestamp NULL DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `pr_detail` (
  `pr_detail_id` varchar(16) NOT NULL,
  `pr_id` varchar(16) NOT NULL,
  `product_id` varchar(16) DEFAULT NULL,
  `parent_id` varchar(32) DEFAULT NULL,
  `amount_total` double NOT NULL,
  `unit` varchar(32) NOT NULL,
  `description` text DEFAULT NULL,
  `ref_link` text DEFAULT NULL,
  `status` varchar(8) DEFAULT '0',
  `user_create` varchar(32) NOT NULL,
  `user_update` varchar(32) DEFAULT NULL,
  `time_create` timestamp NULL DEFAULT NULL,
  `time_update` timestamp NULL DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `pr_parent` (
  `pr_parent_id` varchar(16) NOT NULL,
  `pr_detail_id` varchar(16) NOT NULL,
  `mr_id` varchar(16) DEFAULT NULL,
  `product_id` varchar(16) DEFAULT NULL,
  `parent_id` varchar(32) DEFAULT NULL,
  `amount` double NOT NULL,
  `unit` varchar(32) NOT NULL,
  `description` text DEFAULT NULL,
  `user_create` varchar(32) NOT NULL,
  `user_update` varchar(32) DEFAULT NULL,
  `time_create` timestamp NULL DEFAULT NULL,
  `time_update` timestamp NULL DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- PROD 15 SEP 2026 14:30

-- 18/09/2026 Best(Intern) เพิ่ม table สําหรับเก็บข้อมูลการกดถูกใจของรางวัล
CREATE TABLE `user_favorite` (
  `user_favorite_id` int(10) unsigned NOT NULL AUTO_INCREMENT,
  `user_id` varchar(32) COLLATE utf8mb4_unicode_ci NOT NULL,
  `item_id` int(11) NOT NULL,
  `description` varchar(1024) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `user_create` varchar(32) COLLATE utf8mb4_unicode_ci NOT NULL,
  `user_update` varchar(32) COLLATE utf8mb4_unicode_ci NOT NULL,
  `time_create` timestamp NULL DEFAULT NULL,
  `time_update` timestamp NULL DEFAULT NULL,
  PRIMARY KEY (`user_favorite_id`),
  UNIQUE KEY `uk_user_favorite_user_item` (`user_id`, `item_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

-- เพิ่ม table สําหรับเก็บประวัติการแลกของรางวัล
CREATE TABLE `user_redeem` (
  `user_redeem_id` int(11) NOT NULL AUTO_INCREMENT,
  `user_id` varchar(32) COLLATE utf8mb4_unicode_ci NOT NULL,
  `item_id` int(11) NOT NULL,
  `token` double DEFAULT NULL,
  `cash` double DEFAULT NULL,
  `redeem_status` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `description` varchar(1024) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `user_create` varchar(32) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `user_update` varchar(32) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `time_create` timestamp NULL DEFAULT NULL,
  `time_update` timestamp NULL DEFAULT NULL,
  PRIMARY KEY (`user_redeem_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

-- 22/09/2026 Koy: add unit_master table + unit_of_measure.unit_master_id
CREATE TABLE `unit_master` (
    `unit_master_id` INT(11) NOT NULL AUTO_INCREMENT,
    `unit_name` VARCHAR(32) NOT NULL,
    `user_create` VARCHAR(32) NOT NULL,
    `user_update` varchar(32) DEFAULT NULL,
    `time_create` timestamp NULL NOT NULL,
    `time_update` timestamp NULL DEFAULT NULL,
    PRIMARY KEY (`unit_master_id`),
    UNIQUE KEY `uq_unit_master_name` (`unit_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO unit_master (unit_name, user_create, time_create)
SELECT DISTINCT unit_name, 'system', NOW() FROM unit_of_measure WHERE unit_name IS NOT NULL AND TRIM(unit_name) <> '';

ALTER TABLE unit_of_measure ADD COLUMN unit_master_id INT(11) NULL AFTER product_id;

UPDATE unit_of_measure uom
JOIN unit_master um ON um.unit_name = uom.unit_name
SET uom.unit_master_id = um.unit_master_id;

# PROD 25 SEP 2026

-- 28/09/2026 Koy: add column 'warehouse_id' to 'equipment' table to link equipment to warehouse
ALTER TABLE equipment ADD COLUMN warehouse_id BIGINT NULL, ADD INDEX idx_equipment_warehouse_id (warehouse_id);

-- 29/09/2026 Koy: เลื่อน sequence ของ sub product เก่าให้เริ่มที่ 1 (เฉพาะกลุ่มที่ยังมี sequence = 0, ตัวแม่ไม่แตะ, รันซ้ำได้)
UPDATE product p
JOIN (SELECT parent_product_id
      FROM product
      WHERE parent_product_id <> '0'
        AND sequence REGEXP '^[0-9]+$'
        AND CAST(sequence AS UNSIGNED) = 0
      GROUP BY parent_product_id) g ON g.parent_product_id = p.parent_product_id
SET p.sequence = CAST(CAST(p.sequence AS UNSIGNED) + 1 AS CHAR)
WHERE p.parent_product_id <> '0' AND p.sequence REGEXP '^[0-9]+$';

#PROD 30 SEP 2026

-- 02/10/2026 June: Alter 'mr' table: rename product/parent columns, change date types, add 'reason' and 'user_create', drop 'item_type'
  ALTER TABLE `mr`
  CHANGE COLUMN `catalog_items_id` `product_id` VARCHAR(16)
      CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  CHANGE COLUMN `item_sub_id` `parent_id` VARCHAR(32)
      CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  MODIFY COLUMN `request_date` TIMESTAMP NULL DEFAULT NULL,
  MODIFY COLUMN `approve_date` TIMESTAMP NULL DEFAULT NULL,
  MODIFY COLUMN `receive_date` TIMESTAMP NULL DEFAULT NULL,
  ADD COLUMN `reason` varchar(1024)
      CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL AFTER `description`,
  ADD COLUMN `user_create` VARCHAR(32)
      CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL AFTER `url_ref`,
  MODIFY COLUMN `user_update` VARCHAR(32)
      CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  MODIFY COLUMN `time_create` TIMESTAMP NULL DEFAULT NULL,
  DROP COLUMN `item_type`;
  
  -- PROD 15 OCT 2026

-- 16/10/2026 Koy: add permission 'session.timeout.extended' in 'authorized_object' table
INSERT INTO `authorized_object` (`authorized_object_id`, `name`, `description`, `active`, `time_create`, `time_update`, `authorized_object_group_id`)
VALUES
('session.timeout.extended', 'session.timeout.extended', 'ขยาย session timeout เป็น 60 นาที (ค่าปกติ 30 นาที)', '1', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, '2');

-- 16/10/2026 Koy: add permission 'session.timeout.extended' to 'HR' role in 'role_authorized_object' table  
INSERT INTO `role_authorized_object` (`role_id`, `authorized_object_id`, `time_create`, `time_update`)
VALUES ('HR', 'session.timeout.extended', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 21/10/2026 Eric: Add column send_to, type_sending in 'notification' table
ALTER TABLE `notification` ADD `send_to` VARCHAR(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL AFTER `is_read`;
ALTER TABLE `notification` ADD `type_sending` VARCHAR(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL AFTER `user_id`;

-- PROD 22 OCT 2026

-- 26/10/2026: add 'submit_channel', 'request_uri', 'request_referer' columns to 'work_hours' table
ALTER TABLE `work_hours`
	ADD `submit_channel` VARCHAR(20) NULL DEFAULT NULL AFTER `ip_address`,
	ADD `request_uri` VARCHAR(255) NULL DEFAULT NULL AFTER `submit_channel`,
	ADD `request_referer` VARCHAR(255) NULL DEFAULT NULL AFTER `request_uri`;

-- 26/10/2026 Koy: add 'click_token_status' column to 'work_hours' table
ALTER TABLE `work_hours`
	ADD `click_token_status` VARCHAR(20) NULL DEFAULT NULL AFTER `request_referer`;
	
-- PROD 27 OCT 2026	


-- 28/10/2026 Best(Intern): Alter table 'usage_summary', 'user_redeem'
-- Create table 'token_monthly_log', 'token_monthly_log_detail'
-- Add permission 'redeem.edit' to admin role
insert into `token_action_point` (`action_point_id`, `action_point_name_th`, `action_point_type`, `action_type_id`, `active_status`, `description`, `point`, `time_create`, `time_update`, `user_create`, `user_update`) 
values (9, '+ Allow Location', 'GPS Check-In/Out', 1, 'Y', 'ให้ Token กรณีเช็คอิน/เอาท์มี GPS', 0.5, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'cft.admin', 'cft.admin');

ALTER TABLE `usage_summary`
    MODIFY COLUMN `year` SMALLINT(5) UNSIGNED NOT NULL,
    MODIFY COLUMN `month` TINYINT(3) UNSIGNED NOT NULL;

ALTER TABLE `item_privilege`
    ADD COLUMN `product_id` INT(11) DEFAULT NULL
        AFTER `item_id`;

ALTER TABLE `user_redeem`
    ADD COLUMN `status_log` TEXT COLLATE utf8mb4_unicode_ci
        AFTER `redeem_status`,
    ADD COLUMN `user_approve` VARCHAR(32)
        COLLATE utf8mb4_unicode_ci DEFAULT NULL
        AFTER `time_update`,
    ADD COLUMN `time_approve` TIMESTAMP NULL DEFAULT NULL
        AFTER `user_approve`,
    ADD COLUMN `user_deliver` VARCHAR(32)
        COLLATE utf8mb4_unicode_ci DEFAULT NULL
        AFTER `time_approve`,
    ADD COLUMN `time_deliver` TIMESTAMP NULL DEFAULT NULL
        AFTER `user_deliver`,
    ADD COLUMN `time_receive` TIMESTAMP NULL DEFAULT NULL
        AFTER `time_deliver`,
    ADD COLUMN `user_receive` VARCHAR(32)
        COLLATE utf8mb4_unicode_ci DEFAULT NULL
        AFTER `time_receive`;


INSERT INTO `role_authorized_object` (`authorized_object_id`, `role_id`, `time_create`, `time_update`) 
VALUES ('redeem.edit', 'admin', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

CREATE TABLE `token_monthly_log` (
  `monitor_log_id` int(11) NOT NULL AUTO_INCREMENT,
  `date_time` datetime NOT NULL,
  `success_case` int(11) NOT NULL DEFAULT '0',
  `fail_case` int(11) NOT NULL DEFAULT '0',
  `description` varchar(1024) DEFAULT NULL,
  `user_create` varchar(32) DEFAULT NULL,
  `user_update` varchar(32) DEFAULT NULL,
  `time_create` timestamp NULL DEFAULT NULL,
  `time_update` timestamp NULL DEFAULT NULL,
  PRIMARY KEY (`monitor_log_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE `token_monthly_log_detail` (
  `token_log_id` int(11) NOT NULL AUTO_INCREMENT,
  `monitor_log_id` int(11) NOT NULL,
  `user_id` varchar(32) NOT NULL,
  `date_time` datetime DEFAULT NULL,
  `value` double DEFAULT NULL,
  `status` varchar(32) DEFAULT NULL,
  `description` varchar(1024) DEFAULT NULL,
  `user_create` varchar(32) DEFAULT NULL,
  `user_update` varchar(32) DEFAULT NULL,
  `time_create` timestamp NULL DEFAULT NULL,
  `time_update` timestamp NULL DEFAULT NULL,
  PRIMARY KEY (`token_log_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

-- PROD 3 NOV 2026

-- 28/10/2026 Best(Intern): Add document status for redeem approval module
INSERT INTO `doc_status` (`color`, `description`, `doc_status_id`, `page`, `status_code`, `status_name`, `time_create`, `time_update`, `user_create`, `user_update`)
VALUES
('warning', 'รออนุมัติ', '21', 'cube token', '1', 'Pending', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'cft.admin', 'cft.admin'),
('primary', 'อนุมัติ', '22', 'cube token', '2', 'Approved', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'cft.admin', 'cft.admin'),
('cyan', '', '23', 'cube token', '3', 'Received', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'cft.admin', 'cft.admin'),
('dark', 'ยกเลิก', '24', 'cube token', '5', 'Cancel', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'cft.admin', 'cft.admin'),
('success', '', '25', 'cube token', '4', 'Completed', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'cft.admin', 'cft.admin');

-- Add new action type for performing carry over 
INSERT INTO `token_action_type` (`action_type_id`, `action_type_name`, `active_status`, `description`, `time_create`, `time_update`, `user_create`, `user_update`)
VALUES
(9, 'Carry Over', 'Y', 'ยกยอดสะสมจากปีก่อน', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'cft.admin', 'cft.admin'),
(10, 'Spend Carry Over', 'Y', 'หักจากแต้มที่ยกยอดมาจากปีก่อน', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'cft.admin', 'cft.admin'),
(11, 'Spend Current Year', 'Y', 'หักจากแต้มสะสมปีปัจจุบัน', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'cft.admin', 'cft.admin');

-- PROD 5 NOV 2026
	
-- 12/11/2026 Koy: set warehouse_id = 0 for equipment with status 'B' (borrowed) that still point to a real warehouse
--                 (0 = borrowed / not in any warehouse) so Stock By Location does not count borrowed items in the old warehouse
UPDATE equipment SET warehouse_id = 0 WHERE status = 'B' AND warehouse_id IS NOT NULL AND warehouse_id <> 0;

-- 12/11/2026: add permission 'stock.qr.view' in 'authorized_object' table
INSERT INTO `authorized_object` (`authorized_object_id`, `name`, `description`, `active`, `time_create`, `time_update`, `authorized_object_group_id`)
VALUES ('stock.qr.view', 'stock.qr.view', 'ดูข้อมูลเต็มจากการสแกน QR และเห็นไอคอนสแกนบนแถบบน', '1', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, '2');


-- 16/11/2026 Best(Intern): Update token_usage table (fix transaction with 0 value in year or month fileds)
UPDATE token_usage
SET
    `year` = YEAR(time_create),
    `month` = MONTH(time_create)
WHERE (`year` = 0 OR `month` = 0) AND time_create IS NOT NULL;




UPDATE token_usage
SET
    `year` = YEAR(time_create),
    `month` = MONTH(time_create)
WHERE (`year` IS NULL OR `month` IS NULL) AND time_create IS NOT NULL;

-- PROD 20 NOV 2026

-- 25/11/2026 Phone: add permission LINE LIFF menu (line.*.view) in 'authorized_object' table, group 10 'LINE LIFF'
INSERT INTO `authorized_object` (`authorized_object_id`, `name`, `description`, `active`, `time_create`, `time_update`, `authorized_object_group_id`)
VALUES
('line.checkin.view', 'line.checkin.view', 'เห็นเมนู IN/OUT ใน LINE LIFF', '1', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, '10'),
('line.checklist.view', 'line.checklist.view', 'เห็นเมนู Check List ใน LINE LIFF', '1', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, '10'),
('line.home.view', 'line.home.view', 'เห็นเมนู Home ใน LINE LIFF', '1', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, '10'),
('line.leave.view', 'line.leave.view', 'เห็นเมนู Leave ใน LINE LIFF', '1', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, '10'),
('line.travel.view', 'line.travel.view', 'เห็นเมนู Travel ใน LINE LIFF', '1', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, '10');

-- 19/11/2026 Koy: create table 'asset' (เมนู Assets แทน Office Supplies - เก็บรายชิ้น แยกจากตาราง equipment)
--   item_no      สร้างอัตโนมัติ AST0001, AST0002, ...
--   product_id   รุ่นในเมนู Product (product_type '4') ไม่บังคับ - int ตรงกับ product.product_id
--   warehouse_id ที่อยู่ปัจจุบัน (ตาราง warehouse) NULL = ยังไม่ระบุ
--   status       U = ใช้งานอยู่, S = เก็บไว้, D = ชำรุด
CREATE TABLE `asset` (
    `asset_id` INT NOT NULL AUTO_INCREMENT,
    `item_no` VARCHAR(20) NOT NULL,
    `name` VARCHAR(255) NOT NULL,
    `product_id` INT NULL,
    `serial_no` VARCHAR(100) NULL,
    `warehouse_id` BIGINT NULL,
    `status` VARCHAR(1) NOT NULL DEFAULT 'U',
    `purchase_date` DATE NULL,
    `price` DECIMAL(12,2) NULL,
    `image` VARCHAR(255) NULL,
    `note` VARCHAR(1000) NULL,
    `user_create` VARCHAR(32) NULL,
    `time_create` TIMESTAMP NULL DEFAULT NULL,
    `user_update` VARCHAR(32) NULL,
    `time_update` TIMESTAMP NULL DEFAULT NULL,
    PRIMARY KEY (`asset_id`),
    UNIQUE KEY `uk_asset_item_no` (`item_no`),
    KEY `idx_asset_product_id` (`product_id`),
    KEY `idx_asset_warehouse_id` (`warehouse_id`)
) ENGINE=InnoDB
DEFAULT CHARSET=utf8mb4
COLLATE=utf8mb4_unicode_ci;

-- 19/11/2026 Koy: add permission 'assetlist.view' in 'authorized_object' table (เห็นเมนู Assets + เพิ่ม/แก้ไข/ลบ/ย้ายที่)
INSERT INTO `authorized_object` (`authorized_object_id`, `name`, `description`, `active`, `time_create`, `time_update`, `authorized_object_group_id`)
VALUES ('assetlist.view', 'assetlist.view', 'เห็นเมนู Assets และเพิ่ม แก้ไข ลบ ย้ายที่ Asset ได้', '1', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, '2');

-- 25/11/2026: create table 'asset_log' (ประวัติการย้ายที่ของ Asset - 1 แถว = ย้าย 1 ชิ้น 1 ครั้ง)
--   from_warehouse_id ที่เดิม (NULL = ก่อนหน้านั้นยังไม่เคยระบุที่อยู่) / to_warehouse_id ที่ใหม่ / description หมายเหตุการย้าย
--   ชิ้นที่มีแถวในตารางนี้แล้วลบไม่ได้ (ฝั่งโปรแกรมเช็คให้) ต้องเปลี่ยนสถานะแทน
CREATE TABLE `asset_log` (
    `log_id` INT NOT NULL AUTO_INCREMENT,
    `asset_id` INT NOT NULL,
    `from_warehouse_id` BIGINT NULL,
    `to_warehouse_id` BIGINT NOT NULL,
    `description` VARCHAR(500) NULL,
    `user_create` VARCHAR(32) NULL,
    `time_create` TIMESTAMP NULL DEFAULT NULL,
    `user_update` VARCHAR(32) NULL,
    `time_update` TIMESTAMP NULL DEFAULT NULL,
    PRIMARY KEY (`log_id`),
    KEY `idx_asset_log_asset_id` (`asset_id`)
) ENGINE=InnoDB
DEFAULT CHARSET=utf8mb4
COLLATE=utf8mb4_unicode_ci;

-- 03/12/2026: create table 'intern_review' (Intern Review in CMS; shown on www careers page)
--   user_id = user.id of the intern, position_id = position.position_id, file_id = file.file_id (photo)
--   active '1' = show on www, '0' = hide
CREATE TABLE `intern_review` (
    `intern_review_id` BIGINT NOT NULL,
    `user_id` VARCHAR(32) DEFAULT NULL,
    `public_date` DATE DEFAULT NULL,
    `display_name` VARCHAR(32) DEFAULT NULL,
    `position_id` VARCHAR(8) DEFAULT NULL,
    `university` VARCHAR(64) DEFAULT NULL,
    `major` VARCHAR(64) DEFAULT NULL,
    `active` VARCHAR(45) DEFAULT '1',
    `review` TEXT,
    `description` VARCHAR(1024) DEFAULT NULL,
    `user_create` VARCHAR(32) DEFAULT NULL,
    `user_update` VARCHAR(32) DEFAULT NULL,
    `time_create` TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
    `time_update` TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
    `file_id` VARCHAR(32) DEFAULT NULL,
    PRIMARY KEY (`intern_review_id`)
) ENGINE=InnoDB
DEFAULT CHARSET=utf8mb4
COLLATE=utf8mb4_unicode_ci;

-- 03/12/2026: add column 'direction' in table stock (IN = รับเข้า, OUT = เบิกออก)
--   จำนวน (amount_unit, amount_convert) เก็บเป็นบวกเสมอ ทิศทางดูจากคอลัมน์นี้ - แถวเดิมทั้งหมดมาจาก Add Stock จึงเป็น 'IN'
ALTER TABLE `stock`
    ADD COLUMN `direction` VARCHAR(3) NOT NULL DEFAULT 'IN' COMMENT 'IN = รับเข้า, OUT = เบิกออก' AFTER `action_type`,
    ADD KEY `idx_stock_product_direction` (`product_id`, `direction`);
    
-- PROD 14 DEC 2026

-- 15/12/2026 Phone: add permission LINE LIFF Home cards (line.cubetoken.view, line.ranking.view) in 'authorized_object' table, group 10 'LINE LIFF'
INSERT INTO `authorized_object` (`authorized_object_id`, `name`, `description`, `active`, `time_create`, `time_update`, `authorized_object_group_id`)
VALUES
('line.cubetoken.view', 'line.cubetoken.view', 'เห็นการ์ด My Cube Token หน้า Home ใน LINE LIFF', '1', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, '10'),
('line.ranking.view', 'line.ranking.view', 'เห็น My rank และการ์ด Cube Token Ranking หน้า Home ใน LINE LIFF', '1', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, '10');

-- PROD 18 DEC 2026

-- 18/12/2026 Max: rename Deduction Rate "Leave" (token_action_point id 6) from 'ลา' to 'ลาป่วย, ลาล่วงหน้า < 5 วัน' in 'token_action_point' table
UPDATE `token_action_point`
SET `action_point_name_th` = 'ลาป่วย, ลาล่วงหน้า < 5 วัน', `time_update` = NOW()
WHERE `action_point_id` = 6;

-- PROD 22 DEC 2026

