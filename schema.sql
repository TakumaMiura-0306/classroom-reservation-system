-- 教室予約システム DBスキーマ
-- 注意: 元の講義環境のスキーマが残っていなかったため、ソースコード中のSQL文から
-- 推定して再構成したものです。カラム名はコードと一致させていますが、型・制約は推定です。

CREATE DATABASE IF NOT EXISTS db_reservation
  DEFAULT CHARACTER SET utf8mb4;
USE db_reservation;

-- 教室マスタ
-- コード参照: facility_id, explanation, open_time, close_time
CREATE TABLE IF NOT EXISTS facility (
  facility_id VARCHAR(16)  NOT NULL,
  explanation TEXT,
  open_time   TIME         NOT NULL,
  close_time  TIME         NOT NULL,
  PRIMARY KEY (facility_id)
);

-- ユーザー
-- コード参照: user_id, password
CREATE TABLE IF NOT EXISTS user (
  user_id  VARCHAR(32) NOT NULL,
  password VARCHAR(64) NOT NULL,
  PRIMARY KEY (user_id)
);

-- 予約
-- コード参照: reservation_id, facility_id, user_id, date（予約登録日時）,
--             day（予約日）, start_time, end_time
CREATE TABLE IF NOT EXISTS reservation (
  reservation_id INT         NOT NULL AUTO_INCREMENT,
  facility_id    VARCHAR(16) NOT NULL,
  user_id        VARCHAR(32) NOT NULL,
  date           DATETIME    NOT NULL,
  day            DATE        NOT NULL,
  start_time     TIME        NOT NULL,
  end_time       TIME        NOT NULL,
  PRIMARY KEY (reservation_id)
);

-- 動作確認用サンプルデータ
INSERT IGNORE INTO facility (facility_id, explanation, open_time, close_time) VALUES
  ('101', 'サンプル教室101', '09:00:00', '21:00:00'),
  ('102', 'サンプル教室102', '09:00:00', '21:00:00'),
  ('201', 'サンプル教室201', '10:00:00', '20:00:00');

INSERT IGNORE INTO user (user_id, password) VALUES
  ('sample', 'sample');
