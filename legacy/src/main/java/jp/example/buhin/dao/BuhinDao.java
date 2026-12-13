package jp.example.buhin.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import jp.example.buhin.common.CodeName;
import jp.example.buhin.model.Buhin;

/**
 * BUHIN テーブルのデータアクセス。
 */
public class BuhinDao {

    /**
     * 一覧検索。
     * @param buhinNo    部品番号（前方一致、空なら条件なし）
     * @param buhinName  部品名（部分一致、空なら条件なし）
     * @param kubun      部品区分（一致、空なら条件なし）
     * @param zaikoJotai 在庫状態（空なら「廃番以外」）。1=適正 2=要発注 3=在庫切れ 9=廃番
     */
    public List<Buhin> search(Connection conn, String buhinNo, String buhinName,
                              String kubun, String zaikoJotai) throws SQLException {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT * FROM BUHIN WHERE 1 = 1 ");
        List<String> params = new ArrayList<>();
        if (buhinNo != null && !buhinNo.isEmpty()) {
            sql.append("AND BUHIN_NO LIKE ? ");
            params.add(buhinNo + "%");
        }
        if (buhinName != null && !buhinName.isEmpty()) {
            sql.append("AND BUHIN_NAME LIKE ? ");
            params.add("%" + buhinName + "%");
        }
        if (kubun != null && !kubun.isEmpty()) {
            sql.append("AND KUBUN = ? ");
            params.add(kubun);
        }
        if (CodeName.JOTAI_TEKISEI.equals(zaikoJotai)) {
            sql.append("AND HAIBAN_FLG = '0' AND ZAIKO_SU > HACCHU_TEN AND ZAIKO_SU > 0 ");
        } else if (CodeName.JOTAI_YOHACCHU.equals(zaikoJotai)) {
            sql.append("AND HAIBAN_FLG = '0' AND ZAIKO_SU > 0 AND ZAIKO_SU <= HACCHU_TEN ");
        } else if (CodeName.JOTAI_KIRE.equals(zaikoJotai)) {
            sql.append("AND HAIBAN_FLG = '0' AND ZAIKO_SU = 0 ");
        } else if (CodeName.JOTAI_HAIBAN.equals(zaikoJotai)) {
            sql.append("AND HAIBAN_FLG = '1' ");
        } else {
            sql.append("AND HAIBAN_FLG = '0' ");
        }
        sql.append("ORDER BY BUHIN_NO");

        List<Buhin> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setString(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        }
        return list;
    }

    public Buhin findById(Connection conn, int buhinId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM BUHIN WHERE BUHIN_ID = ?")) {
            ps.setInt(1, buhinId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public Buhin findByNo(Connection conn, String buhinNo) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM BUHIN WHERE BUHIN_NO = ?")) {
            ps.setString(1, buhinNo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public void insert(Connection conn, Buhin b) throws SQLException {
        String sql = "INSERT INTO BUHIN (BUHIN_NO, BUHIN_NAME, KUBUN, SHASHU, TANA, TANKA, ZAIKO_SU, HACCHU_TEN, "
                   + "HAIBAN_FLG, BIKO, KOSHIN_NICHIJI) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, datetime('now', 'localtime'))";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, b.getBuhinNo());
            ps.setString(2, b.getBuhinName());
            ps.setString(3, b.getKubun());
            ps.setString(4, b.getShashu());
            ps.setString(5, b.getTana());
            ps.setInt(6, b.getTanka());
            ps.setInt(7, b.getZaikoSu());
            ps.setInt(8, b.getHacchuTen());
            ps.setString(9, b.getHaibanFlg());
            ps.setString(10, b.getBiko());
            ps.executeUpdate();
        }
    }

    /** 部品情報の更新。在庫数は更新しない（入出庫でのみ変わる） */
    public void update(Connection conn, Buhin b) throws SQLException {
        String sql = "UPDATE BUHIN SET BUHIN_NAME = ?, KUBUN = ?, SHASHU = ?, TANA = ?, TANKA = ?, HACCHU_TEN = ?, "
                   + "HAIBAN_FLG = ?, BIKO = ?, KOSHIN_NICHIJI = datetime('now', 'localtime') WHERE BUHIN_ID = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, b.getBuhinName());
            ps.setString(2, b.getKubun());
            ps.setString(3, b.getShashu());
            ps.setString(4, b.getTana());
            ps.setInt(5, b.getTanka());
            ps.setInt(6, b.getHacchuTen());
            ps.setString(7, b.getHaibanFlg());
            ps.setString(8, b.getBiko());
            ps.setInt(9, b.getBuhinId());
            ps.executeUpdate();
        }
    }

    public void updateZaikoSu(Connection conn, int buhinId, int zaikoSu) throws SQLException {
        String sql = "UPDATE BUHIN SET ZAIKO_SU = ?, KOSHIN_NICHIJI = datetime('now', 'localtime') WHERE BUHIN_ID = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, zaikoSu);
            ps.setInt(2, buhinId);
            ps.executeUpdate();
        }
    }

    private Buhin map(ResultSet rs) throws SQLException {
        Buhin b = new Buhin();
        b.setBuhinId(rs.getInt("BUHIN_ID"));
        b.setBuhinNo(rs.getString("BUHIN_NO"));
        b.setBuhinName(rs.getString("BUHIN_NAME"));
        b.setKubun(rs.getString("KUBUN"));
        b.setShashu(rs.getString("SHASHU"));
        b.setTana(rs.getString("TANA"));
        b.setTanka(rs.getInt("TANKA"));
        b.setZaikoSu(rs.getInt("ZAIKO_SU"));
        b.setHacchuTen(rs.getInt("HACCHU_TEN"));
        b.setHaibanFlg(rs.getString("HAIBAN_FLG"));
        b.setBiko(rs.getString("BIKO"));
        b.setKoshinNichiji(rs.getString("KOSHIN_NICHIJI"));
        return b;
    }
}
