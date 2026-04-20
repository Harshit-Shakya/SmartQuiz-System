-- MySQL dump 10.13  Distrib 8.0.41, for Win64 (x86_64)
--
-- Host: localhost    Database: smartquiz
-- ------------------------------------------------------
-- Server version	8.0.41

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Current Database: `smartquiz`
--

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `smartquiz` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `smartquiz`;

--
-- Table structure for table `questions`
--

DROP TABLE IF EXISTS `questions`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `questions` (
  `id` int NOT NULL AUTO_INCREMENT,
  `question_text` varchar(500) NOT NULL,
  `option_a` varchar(255) NOT NULL,
  `option_b` varchar(255) NOT NULL,
  `option_c` varchar(255) NOT NULL,
  `option_d` varchar(255) NOT NULL,
  `correct_option` varchar(255) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=26 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `questions`
--

LOCK TABLES `questions` WRITE;
/*!40000 ALTER TABLE `questions` DISABLE KEYS */;
INSERT INTO `questions` VALUES (1,'What is the capital of India?','Mumbai','Delhi','Kolkata','Chennai','B'),(2,'Which language is used for Android development?','Python','Java','C','PHP','B'),(3,'2 + 5 = ?','5','6','7','8','C'),(4,'Who invented Java?','James Gosling','Dennis Ritchie','Guido van Rossum','Bjarne Stroustrup','A'),(5,'Which planet is known as Red Planet?','Earth','Mars','Venus','Jupiter','B'),(6,'Which device is used to point on screen?','Keyboard','Mouse','Monitor','Printer','B'),(7,'What is H2O?','Salt','Water','Oxygen','Hydrogen','B'),(8,'5 x 6 = ?','11','25','30','35','C'),(9,'Which company developed Java?','Microsoft','Sun Microsystems','Google','Apple','B'),(10,'Which gas do plants absorb?','Oxygen','Nitrogen','Carbon Dioxide','Helium','C'),(11,'Which is the largest ocean?','Atlantic','Indian','Pacific','Arctic','C'),(12,'What is square root of 81?','7','8','9','10','C'),(13,'CPU stands for?','Central Process Unit','Central Processing Unit','Computer Process Unit','Control Processing Unit','B'),(14,'Who wrote Ramayana?','Tulsidas','Valmiki','Kalidas','Vyas','B'),(15,'Which symbol is used for inheritance in Java?','extends','implements','import','package','A'),(16,'What is 15 / 3 ?','3','4','5','6','C'),(17,'Which country is famous for Eiffel Tower?','Italy','France','USA','Germany','B'),(18,'Which keyword creates object in Java?','class','new','this','create','B'),(19,'Which organ pumps blood?','Liver','Lungs','Heart','Kidney','C'),(20,'How many continents are there?','5','6','7','8','C'),(21,'Which is fastest land animal?','Tiger','Lion','Cheetah','Horse','C'),(22,'What is binary of decimal 2?','10','11','01','100','A'),(23,'Who is known as Father of Computer?','Newton','Charles Babbage','Einstein','Tesla','B'),(24,'Which planet has rings?','Mars','Saturn','Mercury','Venus','B'),(25,'Which collection class allows dynamic array in Java?','Array','ArrayList','HashMap','Stack','B');
/*!40000 ALTER TABLE `questions` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `questions_backup_20260420`
--

DROP TABLE IF EXISTS `questions_backup_20260420`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `questions_backup_20260420` (
  `id` int NOT NULL DEFAULT '0',
  `question` varchar(255) DEFAULT NULL,
  `option1` varchar(100) DEFAULT NULL,
  `option2` varchar(100) DEFAULT NULL,
  `option3` varchar(100) DEFAULT NULL,
  `option4` varchar(100) DEFAULT NULL,
  `answer` varchar(100) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `questions_backup_20260420`
--

LOCK TABLES `questions_backup_20260420` WRITE;
/*!40000 ALTER TABLE `questions_backup_20260420` DISABLE KEYS */;
INSERT INTO `questions_backup_20260420` VALUES (1,'What is the capital of India?','Mumbai','Delhi','Kolkata','Chennai','Delhi'),(2,'Which language is used for Android development?','Python','Java','C','PHP','Java'),(3,'2 + 5 = ?','5','6','7','8','7'),(4,'Who invented Java?','James Gosling','Dennis Ritchie','Guido van Rossum','Bjarne Stroustrup','James Gosling'),(5,'Which planet is known as Red Planet?','Earth','Mars','Venus','Jupiter','Mars'),(6,'Which device is used to point on screen?','Keyboard','Mouse','Monitor','Printer','Mouse'),(7,'What is H2O?','Salt','Water','Oxygen','Hydrogen','Water'),(8,'5 x 6 = ?','11','25','30','35','30'),(9,'Which company developed Java?','Microsoft','Sun Microsystems','Google','Apple','Sun Microsystems'),(10,'Which gas do plants absorb?','Oxygen','Nitrogen','Carbon Dioxide','Helium','Carbon Dioxide'),(11,'Which is the largest ocean?','Atlantic','Indian','Pacific','Arctic','Pacific'),(12,'What is square root of 81?','7','8','9','10','9'),(13,'CPU stands for?','Central Process Unit','Central Processing Unit','Computer Process Unit','Control Processing Unit','Central Processing Unit'),(14,'Who wrote Ramayana?','Tulsidas','Valmiki','Kalidas','Vyas','Valmiki'),(15,'Which symbol is used for inheritance in Java?','extends','implements','import','package','extends'),(16,'What is 15 / 3 ?','3','4','5','6','5'),(17,'Which country is famous for Eiffel Tower?','Italy','France','USA','Germany','France'),(18,'Which keyword creates object in Java?','class','new','this','create','new'),(19,'Which organ pumps blood?','Liver','Lungs','Heart','Kidney','Heart'),(20,'How many continents are there?','5','6','7','8','7'),(21,'Which is fastest land animal?','Tiger','Lion','Cheetah','Horse','Cheetah'),(22,'What is binary of decimal 2?','10','11','01','100','10'),(23,'Who is known as Father of Computer?','Newton','Charles Babbage','Einstein','Tesla','Charles Babbage'),(24,'Which planet has rings?','Mars','Saturn','Mercury','Venus','Saturn'),(25,'Which collection class allows dynamic array in Java?','Array','ArrayList','HashMap','Stack','ArrayList');
/*!40000 ALTER TABLE `questions_backup_20260420` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `quiz_results`
--

DROP TABLE IF EXISTS `quiz_results`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `quiz_results` (
  `id` int NOT NULL AUTO_INCREMENT,
  `student_email` varchar(255) NOT NULL,
  `score` int NOT NULL,
  `total_questions` int NOT NULL,
  `submitted_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `quiz_results`
--

LOCK TABLES `quiz_results` WRITE;
/*!40000 ALTER TABLE `quiz_results` DISABLE KEYS */;
/*!40000 ALTER TABLE `quiz_results` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `results`
--

DROP TABLE IF EXISTS `results`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `results` (
  `id` int NOT NULL AUTO_INCREMENT,
  `user_email` varchar(100) DEFAULT NULL,
  `score` int DEFAULT NULL,
  `total` int DEFAULT NULL,
  `quiz_date` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `results`
--

LOCK TABLES `results` WRITE;
/*!40000 ALTER TABLE `results` DISABLE KEYS */;
/*!40000 ALTER TABLE `results` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `users`
--

DROP TABLE IF EXISTS `users`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `users` (
  `id` int NOT NULL AUTO_INCREMENT,
  `name` varchar(100) DEFAULT NULL,
  `email` varchar(100) DEFAULT NULL,
  `password` varchar(100) DEFAULT NULL,
  `password_hash` varchar(255) DEFAULT NULL,
  `role` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `email` (`email`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `users`
--

LOCK TABLES `users` WRITE;
/*!40000 ALTER TABLE `users` DISABLE KEYS */;
/*!40000 ALTER TABLE `users` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping routines for database 'smartquiz'
--
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-04-20  3:22:27
