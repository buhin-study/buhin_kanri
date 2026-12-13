-- 自動車部品管理システム 建表文（SQLite）

CREATE TABLE BUHIN (
  BUHIN_ID        INTEGER PRIMARY KEY AUTOINCREMENT,
  BUHIN_NO        TEXT    NOT NULL UNIQUE,      -- 部品番号（例：EN-10001）
  BUHIN_NAME      TEXT    NOT NULL,             -- 部品名
  KUBUN           TEXT    NOT NULL,             -- 部品区分：EN/BR/EL/BD/OT
  SHASHU          TEXT,                         -- 対応車種
  TANA            TEXT    NOT NULL,             -- 保管棚（例：A-01-03）
  TANKA           INTEGER NOT NULL,             -- 単価（円）
  ZAIKO_SU        INTEGER NOT NULL DEFAULT 0,   -- 在庫数
  HACCHU_TEN      INTEGER NOT NULL DEFAULT 0,   -- 発注点
  HAIBAN_FLG      TEXT    NOT NULL DEFAULT '0', -- 廃番フラグ：0=通常 1=廃番
  BIKO            TEXT,                         -- 備考
  KOSHIN_NICHIJI  TEXT    NOT NULL              -- 最終更新日時
);

CREATE TABLE NYUSHUKKO (
  NYUSHUKKO_ID    INTEGER PRIMARY KEY AUTOINCREMENT,
  BUHIN_ID        INTEGER NOT NULL REFERENCES BUHIN(BUHIN_ID),
  KUBUN           TEXT    NOT NULL,             -- 1=入庫 2=出庫
  SURYO           INTEGER NOT NULL,             -- 数量
  NYUSHUKKO_BI    TEXT    NOT NULL,             -- 入出庫日 yyyy-MM-dd
  AITESAKI        TEXT    NOT NULL,             -- 入庫：仕入先、出庫：出庫先
  BIKO            TEXT,                         -- 備考
  TOROKU_NICHIJI  TEXT    NOT NULL              -- 登録日時
);
