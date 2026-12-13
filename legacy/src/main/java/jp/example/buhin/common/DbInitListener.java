package jp.example.buhin.common;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.Statement;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;

/**
 * 起動時にDBファイルのパスを決め、ファイルが無ければ schema.sql と seed.sql で作成する。
 * パスは web.xml の context-param「db.path」。先頭の「~」はユーザーのホームフォルダに置き換える。
 */
public class DbInitListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        String path = sce.getServletContext().getInitParameter("db.path");
        if (path == null || path.isEmpty()) {
            path = "~/buhin-kanri/app.db";
        }
        if (path.startsWith("~")) {
            path = System.getProperty("user.home") + path.substring(1);
        }
        DbUtil.setDbPath(path);

        File dbFile = new File(path);
        if (dbFile.exists()) {
            sce.getServletContext().log("DBファイルを使用します：" + path);
            return;
        }
        if (dbFile.getParentFile() != null) {
            dbFile.getParentFile().mkdirs();
        }
        Connection conn = null;
        try {
            conn = DbUtil.getConnection();
            runScript(conn, "db/schema.sql");
            runScript(conn, "db/seed.sql");
            sce.getServletContext().log("DBファイルを作成しました：" + path);
        } catch (Exception e) {
            throw new RuntimeException("DBの初期化に失敗しました：" + path, e);
        } finally {
            DbUtil.close(conn);
        }
    }

    private void runScript(Connection conn, String resource) throws Exception {
        StringBuilder sb = new StringBuilder();
        try (InputStream in = getClass().getClassLoader().getResourceAsStream(resource);
             BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.startsWith("--")) {
                    continue;
                }
                sb.append(line).append("\n");
            }
        }
        try (Statement st = conn.createStatement()) {
            for (String sql : sb.toString().split(";")) {
                if (!sql.trim().isEmpty()) {
                    st.execute(sql);
                }
            }
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
    }
}
