package jp.example.buhin.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import jakarta.annotation.PostConstruct;
import jp.example.buhin.common.DbUtil;

/**
 * 起動時に DB ファイルのパスを DbUtil に設定する。
 * 新システムではテーブル作成・初期データ投入はしない（CLAUDE.md 3-2）。
 */
@Configuration
public class DbPathConfig {

    @Value("${buhin.db.path}")
    private String dbPath;

    @PostConstruct
    public void init() {
        // 根拠: legacy/src/main/java/jp/example/buhin/common/DbInitListener.java:29
        DbUtil.setDbPath(dbPath);
    }
}
