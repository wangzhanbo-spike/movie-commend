CREATE TABLE IF NOT EXISTS `user` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `email` VARCHAR(100) NOT NULL UNIQUE,
  `username` VARCHAR(50) NOT NULL UNIQUE,
  `password` VARCHAR(255) NOT NULL,
  `nickname` VARCHAR(50),
  `avatar` VARCHAR(255),
  `role` VARCHAR(20) DEFAULT 'ROLE_USER',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS `sys_config` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `config_key` VARCHAR(100) NOT NULL UNIQUE,
  `config_value` TEXT NOT NULL,
  `description` VARCHAR(255)
);

INSERT IGNORE INTO `sys_config` (`config_key`, `config_value`, `description`) VALUES
('EMAIL_SUBJECT', '【电影网站】您的验证码', '发信的标题'),
('EMAIL_TEMPLATE', '您的验证码是：%s，有效期 %s 分钟。请勿告诉他人。', '发信的内容，包含两个占位符'),
('CAPTCHA_EXPIRE', '15', '验证码有效期(分钟)'),
('SIMILARITY_METHOD', 'cosine', '推荐算法相似度计算方法: cosine / pearson'),
('RECOMMEND_COUNT', '12', '推荐列表返回的电影数量');

CREATE TABLE IF NOT EXISTS `movie` (
  `id` BIGINT PRIMARY KEY,
  `title` VARCHAR(255) NOT NULL,
  `genres` VARCHAR(255),
  `imdb_id` VARCHAR(50),
  `tmdb_id` VARCHAR(50),
  `poster_url` VARCHAR(500)
);

CREATE TABLE IF NOT EXISTS `rating` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `user_id` BIGINT NOT NULL,
  `movie_id` BIGINT NOT NULL,
  `score` DOUBLE NOT NULL,
  `timestamp` BIGINT NOT NULL
);

CREATE TABLE IF NOT EXISTS `comment` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `user_id` BIGINT NOT NULL,
  `movie_id` BIGINT NOT NULL,
  `content` TEXT NOT NULL,
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS `favorite` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `user_id` BIGINT NOT NULL,
  `movie_id` BIGINT NOT NULL,
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP
);
