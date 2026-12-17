CREATE DATABASE IF NOT EXISTS tset_w2_9_19
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_general_ci;

USE tset_w2_9_19;

CREATE TABLE IF NOT EXISTS `user` (
                                      `id`          INT          NOT NULL AUTO_INCREMENT,
                                      `username`    VARCHAR(50)  NOT NULL,
    `password`    VARCHAR(255) NOT NULL,
    `nickname`    VARCHAR(50)  DEFAULT NULL,
    `email`       VARCHAR(100) DEFAULT NULL,
    `user_pic`    VARCHAR(255) DEFAULT NULL,
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_username` (`username`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';