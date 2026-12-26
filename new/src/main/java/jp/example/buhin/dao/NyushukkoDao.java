package jp.example.buhin.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import jp.example.buhin.model.Nyushukko;

/**
 * NYUSHUKKO テーブルのデータアクセス。
 */
public class NyushukkoDao {

    /** 部品の入出庫履歴を新しい順に取得する */
    public List<Nyushukko> findRecent(Connection conn, int buhinId, int limit) throws SQLException {
        String sql = "SELECT * FROM NYUSHUKKO WHERE BUHIN_ID = ? "
                   + "ORDER BY NYUSHUKKO_BI DESC, NYUSHUKKO_ID DESC LIMIT ?";
        List<Nyushukko> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, buhinId);
            ps.setInt(2, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Nyushukko n = new Nyushukko();
                    n.setNyushukkoId(rs.getInt("NYUSHUKKO_ID"));
                    n.setBuhinId(rs.getInt("BUHIN_ID"));
                    n.setKubun(rs.getString("KUBUN"));
                    n.setSuryo(rs.getInt("SURYO"));
                    n.setNyushukkoBi(rs.getString("NYUSHUKKO_BI"));
                    n.setAitesaki(rs.getString("AITESAKI"));
                    n.setBiko(rs.getString("BIKO"));
                    n.setTorokuNichiji(rs.getString("TOROKU_NICHIJI"));
                    list.add(n);
                }
            }
        }
        return list;
    }

    public void insert(Connection conn, Nyushukko n) throws SQLException {
        String sql = "INSERT INTO NYUSHUKKO (BUHIN_ID, KUBUN, SURYO, NYUSHUKKO_BI, AITESAKI, BIKO, TOROKU_NICHIJI) "
                   + "VALUES (?, ?, ?, ?, ?, ?, datetime('now', 'localtime'))";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, n.getBuhinId());
            ps.setString(2, n.getKubun());
            ps.setInt(3, n.getSuryo());
            ps.setString(4, n.getNyushukkoBi());
            ps.setString(5, n.getAitesaki());
            ps.setString(6, n.getBiko());
            ps.executeUpdate();
        }
    }
}
