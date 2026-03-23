-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Hôte : 127.0.0.1
-- Généré le : jeu. 19 mars 2026 à 18:17
-- Version du serveur : 10.4.32-MariaDB
-- Version de PHP : 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Base de données : `persondb`
--

DELIMITER $$
--
-- Procédures
--
CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_get_all_persons` ()   BEGIN
    SELECT * FROM v_person_info;
END$$

CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_get_person_by_id` (IN `personId` INT)   BEGIN
    SELECT * FROM v_person_info WHERE id = personId;
END$$

CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_insert_person` (IN `p_firstName` VARCHAR(50), IN `p_lastName` VARCHAR(50), IN `p_street` VARCHAR(100), IN `p_city` VARCHAR(50), IN `p_postalCode` VARCHAR(20), IN `p_country` VARCHAR(50), IN `p_phoneNumber` VARCHAR(20), IN `p_phoneType` VARCHAR(20))   BEGIN
    DECLARE addressId INT;
    DECLARE phoneId INT;
    
    INSERT INTO address(street, city, postalCode, country) 
    VALUES(p_street, p_city, p_postalCode, p_country);
    SET addressId = LAST_INSERT_ID();
    
    INSERT INTO phone(phoneNumber, phoneType) 
    VALUES(p_phoneNumber, p_phoneType);
    SET phoneId = LAST_INSERT_ID();
    
    INSERT INTO person(firstName, lastName, addressId, phoneId) 
    VALUES(p_firstName, p_lastName, addressId, phoneId);
    
    SELECT LAST_INSERT_ID() AS newPersonId;
END$$

DELIMITER ;

-- --------------------------------------------------------

--
-- Structure de la table `address`
--

CREATE TABLE `address` (
  `id` int(11) NOT NULL,
  `street` varchar(100) NOT NULL,
  `city` varchar(50) NOT NULL,
  `postalCode` varchar(20) DEFAULT NULL,
  `country` varchar(50) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Déchargement des données de la table `address`
--

INSERT INTO `address` (`id`, `street`, `city`, `postalCode`, `country`) VALUES
(1, 'himbi', 'Goma', '2437', 'RDC'),
(3, 'tmk', 'Goma', '243', 'RDC');

-- --------------------------------------------------------

--
-- Structure de la table `person`
--

CREATE TABLE `person` (
  `id` int(11) NOT NULL,
  `firstName` varchar(50) NOT NULL,
  `lastName` varchar(50) NOT NULL,
  `addressId` int(11) NOT NULL,
  `phoneId` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Déchargement des données de la table `person`
--

INSERT INTO `person` (`id`, `firstName`, `lastName`, `addressId`, `phoneId`) VALUES
(1, 'edouard', 'Katati ', 1, 1);

-- --------------------------------------------------------

--
-- Structure de la table `phone`
--

CREATE TABLE `phone` (
  `id` int(11) NOT NULL,
  `phoneNumber` varchar(20) NOT NULL,
  `phoneType` varchar(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Déchargement des données de la table `phone`
--

INSERT INTO `phone` (`id`, `phoneNumber`, `phoneType`) VALUES
(1, '+243815732605', 'Mobile');

-- --------------------------------------------------------

--
-- Doublure de structure pour la vue `v_person_info`
-- (Voir ci-dessous la vue réelle)
--
CREATE TABLE `v_person_info` (
`id` int(11)
,`firstName` varchar(50)
,`lastName` varchar(50)
,`addressId` int(11)
,`street` varchar(100)
,`city` varchar(50)
,`postalCode` varchar(20)
,`country` varchar(50)
,`phoneId` int(11)
,`phoneNumber` varchar(20)
,`phoneType` varchar(20)
);

-- --------------------------------------------------------

--
-- Structure de la vue `v_person_info`
--
DROP TABLE IF EXISTS `v_person_info`;

CREATE ALGORITHM=UNDEFINED DEFINER=`root`@`localhost` SQL SECURITY DEFINER VIEW `v_person_info`  AS SELECT `p`.`id` AS `id`, `p`.`firstName` AS `firstName`, `p`.`lastName` AS `lastName`, `a`.`id` AS `addressId`, `a`.`street` AS `street`, `a`.`city` AS `city`, `a`.`postalCode` AS `postalCode`, `a`.`country` AS `country`, `ph`.`id` AS `phoneId`, `ph`.`phoneNumber` AS `phoneNumber`, `ph`.`phoneType` AS `phoneType` FROM ((`person` `p` join `address` `a` on(`p`.`addressId` = `a`.`id`)) join `phone` `ph` on(`p`.`phoneId` = `ph`.`id`)) ;

--
-- Index pour les tables déchargées
--

--
-- Index pour la table `address`
--
ALTER TABLE `address`
  ADD PRIMARY KEY (`id`);

--
-- Index pour la table `person`
--
ALTER TABLE `person`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `uk_name_person` (`firstName`,`lastName`),
  ADD KEY `fk_person_address` (`addressId`),
  ADD KEY `fk_person_phone` (`phoneId`);

--
-- Index pour la table `phone`
--
ALTER TABLE `phone`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `uk_phone` (`phoneNumber`);

--
-- AUTO_INCREMENT pour les tables déchargées
--

--
-- AUTO_INCREMENT pour la table `address`
--
ALTER TABLE `address`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- AUTO_INCREMENT pour la table `person`
--
ALTER TABLE `person`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT pour la table `phone`
--
ALTER TABLE `phone`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- Contraintes pour les tables déchargées
--

--
-- Contraintes pour la table `person`
--
ALTER TABLE `person`
  ADD CONSTRAINT `fk_person_address` FOREIGN KEY (`addressId`) REFERENCES `address` (`id`),
  ADD CONSTRAINT `fk_person_phone` FOREIGN KEY (`phoneId`) REFERENCES `phone` (`id`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
