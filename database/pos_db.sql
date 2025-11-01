-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: localhost:3307
-- Generation Time: Nov 01, 2025 at 08:46 PM
-- Server version: 10.4.32-MariaDB
-- PHP Version: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `pos_db`
--

-- --------------------------------------------------------

--
-- Table structure for table `categories`
--

CREATE TABLE `categories` (
  `id` int(11) NOT NULL,
  `name` varchar(100) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `categories`
--

INSERT INTO `categories` (`id`, `name`) VALUES
(2, 'Beverage'),
(4, 'Electronics'),
(1, 'General'),
(3, 'Grocery');

-- --------------------------------------------------------

--
-- Table structure for table `invoices`
--

CREATE TABLE `invoices` (
  `id` int(11) NOT NULL,
  `invoice_number` varchar(50) NOT NULL,
  `invoice_date` timestamp NOT NULL DEFAULT current_timestamp(),
  `billing_type` varchar(20) NOT NULL,
  `subtotal` double NOT NULL,
  `discount` double DEFAULT 0,
  `grand_total` double NOT NULL,
  `status` enum('ACTIVE','CANCELED') DEFAULT 'ACTIVE'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `invoices`
--

INSERT INTO `invoices` (`id`, `invoice_number`, `invoice_date`, `billing_type`, `subtotal`, `discount`, `grand_total`, `status`) VALUES
(2, '0deda938', '2025-11-01 06:10:05', 'RETAIL', 5200, 0, 5200, 'ACTIVE'),
(3, '61f79f64', '2025-11-01 06:11:39', 'WHOLESALE', 500, 0, 500, 'ACTIVE'),
(4, '6eaa39d5', '2025-11-01 06:17:06', 'WHOLESALE', 102, 2, 100, 'ACTIVE'),
(5, '18be8e78', '2025-11-01 06:30:38', 'WHOLESALE', 240, 0, 240, 'CANCELED'),
(6, 'd5d47b95', '2025-11-01 06:51:17', 'RETAIL', 260, 0, 260, 'ACTIVE'),
(7, 'a246ad66', '2025-11-01 07:54:09', 'WHOLESALE', 275, 0, 275, 'CANCELED'),
(8, '2f66ed3e', '2025-11-01 08:16:21', 'RETAIL', 1000, 102, 898, 'ACTIVE'),
(9, 'df11ee0c', '2025-11-01 08:31:11', 'RETAIL', 1000, 200, 800, 'CANCELED'),
(10, 'c30227dd', '2025-11-01 15:35:37', 'RETAIL', 13620, 0, 13620, 'CANCELED'),
(11, '838bb293', '2025-11-01 17:42:41', 'RETAIL', 255, 0, 255, 'ACTIVE'),
(12, '105ae7a4', '2025-11-01 17:43:34', 'RETAIL', 100, 0, 100, 'ACTIVE'),
(13, 'a0894814', '2025-11-01 19:43:05', 'RETAIL', 4960, 248, 4712, 'CANCELED');

-- --------------------------------------------------------

--
-- Table structure for table `invoice_items`
--

CREATE TABLE `invoice_items` (
  `id` int(11) NOT NULL,
  `invoice_id` int(11) NOT NULL,
  `item_id` int(11) NOT NULL,
  `quantity` int(11) NOT NULL,
  `price` double NOT NULL,
  `total` double NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `invoice_items`
--

INSERT INTO `invoice_items` (`id`, `invoice_id`, `item_id`, `quantity`, `price`, `total`) VALUES
(4, 2, 28, 2, 2600, 5200),
(5, 3, 1, 5, 100, 500),
(6, 4, 1, 1, 102, 102),
(7, 5, 1, 1, 100, 100),
(8, 5, 7, 1, 140, 140),
(9, 6, 1, 1, 100, 100),
(10, 6, 7, 1, 160, 160),
(11, 7, 7, 1, 140, 140),
(12, 7, 8, 1, 135, 135),
(13, 8, 1, 10, 100, 1000),
(14, 9, 1, 10, 100, 1000),
(15, 10, 15, 2, 1000, 2000),
(16, 10, 27, 3, 2100, 6300),
(17, 10, 28, 1, 2600, 2600),
(18, 10, 8, 4, 155, 620),
(19, 10, 26, 1, 2100, 2100),
(20, 11, 1, 1, 100, 100),
(21, 11, 8, 1, 155, 155),
(22, 12, 1, 1, 100, 100),
(23, 13, 7, 2, 160, 320),
(24, 13, 9, 3, 80, 240),
(25, 13, 19, 4, 1100, 4400);

-- --------------------------------------------------------

--
-- Table structure for table `items`
--

CREATE TABLE `items` (
  `id` int(11) NOT NULL,
  `item_name` varchar(100) NOT NULL,
  `item_code` varchar(50) NOT NULL,
  `image_path` varchar(255) DEFAULT NULL,
  `cost` double NOT NULL,
  `wholesale_price` double NOT NULL,
  `retail_price` double NOT NULL,
  `label_price` double DEFAULT NULL,
  `credit_price` double DEFAULT NULL,
  `category_id` int(11) DEFAULT NULL,
  `status` enum('ACTIVE','INACTIVE') DEFAULT 'ACTIVE',
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `is_deleted` tinyint(1) DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `items`
--

INSERT INTO `items` (`id`, `item_name`, `item_code`, `image_path`, `cost`, `wholesale_price`, `retail_price`, `label_price`, `credit_price`, `category_id`, `status`, `created_at`, `is_deleted`) VALUES
(1, 'Coffe', 'BVG001', 'C:\\Users\\kena1.LAN\\OneDrive - eBuilder Sweden AB\\Pictures\\Screenshots\\Screenshot 2025-06-30 104015.png', 102, 102, 100, 100, 100, 2, 'INACTIVE', '2025-11-01 19:07:09', 1),
(7, 'Coca Cola 20L', 'ITM001', 'F:\\home\\JavaTest\\InvoiceManagementSystem\\images\\cocacola1l.jpg', 120, 140, 160, 165, 170, 2, 'ACTIVE', '2025-11-01 19:40:44', 1),
(8, 'Pepsi 1L', 'ITM002', 'images/pepsi1l.jpg', 115, 135, 155, 160, 165, 2, 'ACTIVE', '2025-10-31 13:50:55', 0),
(9, 'Sunlight Soap 100g', 'ITM003', 'images/sunlight.jpg', 60, 70, 80, 85, 90, 3, 'ACTIVE', '2025-10-31 13:50:55', 0),
(10, 'Anchor Milk Powder 400g', 'ITM004', 'images/anchor400g.jpg', 400, 430, 460, 470, 480, 3, 'ACTIVE', '2025-10-31 13:50:55', 0),
(11, 'Kist Mango Juice 1L', 'ITM005', 'images/kistmango.jpg', 250, 270, 300, 310, 320, 2, 'ACTIVE', '2025-10-31 13:50:55', 0),
(12, 'Dettol Hand Wash 200ml', 'ITM006', 'images/dettolhandwash.jpg', 230, 260, 290, 295, 300, 3, 'ACTIVE', '2025-10-31 13:50:55', 0),
(13, 'Basmathi Rice 5Kg', 'ITM007', 'images/basmathi5kg.jpg', 1750, 1800, 1900, 1950, 2000, 3, 'ACTIVE', '2025-10-31 13:50:55', 0),
(15, 'Samsung Earphones', 'ITM009', 'images/samsungearphones.jpg', 800, 900, 1000, 1020, 1050, 4, 'ACTIVE', '2025-10-31 13:50:55', 0),
(16, 'LG Smart TV 42\"', 'ITM010', 'images/lg42tv.jpg', 120000, 122000, 125000, 126000, 128000, 4, 'ACTIVE', '2025-10-31 13:50:55', 0),
(17, 'Rice Cooker 1.8L', 'ITM011', 'images/ricecooker.jpg', 6800, 7000, 7500, 7600, 7700, 4, 'ACTIVE', '2025-10-31 13:50:55', 0),
(18, 'Nescafe 200g', 'ITM012', 'images/nescafe.jpg', 1450, 1500, 1600, 1620, 1650, 2, 'ACTIVE', '2025-10-31 13:50:55', 0),
(19, 'Milo 400g', 'ITM013', 'images/milo400g.jpg', 980, 1000, 1100, 1110, 1150, 2, 'ACTIVE', '2025-10-31 13:50:55', 0),
(22, 'Shampoo Sunsilk 180ml', 'ITM016', 'images/sunsilk.jpg', 450, 470, 500, 505, 510, 3, 'ACTIVE', '2025-10-31 13:50:55', 0),
(23, 'Bread Loaf 400g', 'ITM017', 'images/breadloaf.jpg', 180, 190, 220, 230, 240, 3, 'ACTIVE', '2025-10-31 13:50:55', 0),
(25, 'Casual T-shirt Large', 'ITM019', 'images/tshirtL.jpg', 950, 1000, 1200, 1220, 1250, 1, 'ACTIVE', '2025-10-31 13:50:55', 0),
(26, 'Formal Shirt White', 'ITM020', 'images/formalshirt.jpg', 1800, 1900, 2100, 2150, 2200, 1, 'ACTIVE', '2025-10-31 13:50:55', 0),
(27, 'Wireless Mouse Logitech', 'ITM021', 'images/mouse.jpg', 1800, 1900, 2100, 2150, 2200, 4, 'ACTIVE', '2025-10-31 13:50:55', 0),
(28, 'Keyboard HP USB', 'ITM022', 'images/keyboardhp.jpg', 2300, 2400, 2600, 2650, 2700, 4, 'ACTIVE', '2025-10-31 13:50:55', 0),
(33, 'Sprite', 'BVG007', 'C:\\Users\\kena1.LAN\\OneDrive - eBuilder Sweden AB\\Pictures\\Screenshots\\Screenshot 2025-10-13 155144.png', 150, 140, 150, 160, 170, 2, 'ACTIVE', '2025-11-01 19:42:15', 0);

-- --------------------------------------------------------

--
-- Table structure for table `users`
--

CREATE TABLE `users` (
  `id` int(11) NOT NULL,
  `username` varchar(50) NOT NULL,
  `name` varchar(100) NOT NULL,
  `password` varchar(100) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `users`
--

INSERT INTO `users` (`id`, `username`, `name`, `password`) VALUES
(1, 'admin', 'Administrator', 'admin123');

--
-- Indexes for dumped tables
--

--
-- Indexes for table `categories`
--
ALTER TABLE `categories`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `name` (`name`);

--
-- Indexes for table `invoices`
--
ALTER TABLE `invoices`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `invoice_number` (`invoice_number`);

--
-- Indexes for table `invoice_items`
--
ALTER TABLE `invoice_items`
  ADD PRIMARY KEY (`id`),
  ADD KEY `invoice_id` (`invoice_id`),
  ADD KEY `item_id` (`item_id`);

--
-- Indexes for table `items`
--
ALTER TABLE `items`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `item_code` (`item_code`),
  ADD KEY `category_id` (`category_id`);

--
-- Indexes for table `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `username` (`username`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `categories`
--
ALTER TABLE `categories`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- AUTO_INCREMENT for table `invoices`
--
ALTER TABLE `invoices`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=14;

--
-- AUTO_INCREMENT for table `invoice_items`
--
ALTER TABLE `invoice_items`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=26;

--
-- AUTO_INCREMENT for table `items`
--
ALTER TABLE `items`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=34;

--
-- AUTO_INCREMENT for table `users`
--
ALTER TABLE `users`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `invoice_items`
--
ALTER TABLE `invoice_items`
  ADD CONSTRAINT `invoice_items_ibfk_1` FOREIGN KEY (`invoice_id`) REFERENCES `invoices` (`id`) ON DELETE CASCADE,
  ADD CONSTRAINT `invoice_items_ibfk_2` FOREIGN KEY (`item_id`) REFERENCES `items` (`id`);

--
-- Constraints for table `items`
--
ALTER TABLE `items`
  ADD CONSTRAINT `items_ibfk_1` FOREIGN KEY (`category_id`) REFERENCES `categories` (`id`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
