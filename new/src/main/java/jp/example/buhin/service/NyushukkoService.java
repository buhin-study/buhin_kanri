package jp.example.buhin.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import jp.example.buhin.common.CodeName;
import jp.example.buhin.common.DbUtil;
import jp.example.buhin.dao.BuhinDao;
import jp.example.buhin.dao.NyushukkoDao;
import jp.example.buhin.model.Buhin;
import jp.example.buhin.model.Nyushukko;

/**
 * 入庫・出庫の業務処理。
 */
public class NyushukkoService {

    /** 在庫数の上限 */
    public static final int MAX_ZAIKO_SU = 99999;

    private final BuhinDao buhinDao = new BuhinDao();
    private final NyushukkoDao nyushukkoDao = new NyushukkoDao();

    /** 入出庫履歴（新しい順） */
    public List<Nyushukko> getRireki(int buhinId, int limit) throws SQLException {
        Connection conn = null;
        try {
            conn = DbUtil.getConnection();
            return nyushukkoDao.findRecent(conn, buhinId, limit);
        } finally {
            DbUtil.close(conn);
        }
    }

    /**
     * 入庫登録。在庫数を増やす。
     * @return 入庫後の在庫数
     */
    public int nyuko(Nyushukko n) throws SQLException, BusinessException {
        Connection conn = null;
        try {
            conn = DbUtil.getConnection();
            conn.setAutoCommit(false);
            Buhin b = getUsableBuhin(conn, n.getBuhinId());
            int after = b.getZaikoSu() + n.getSuryo();
            if (after > MAX_ZAIKO_SU) {
                throw new BusinessException("在庫数の上限（" + MAX_ZAIKO_SU + "）を超えます（現在の在庫 " + b.getZaikoSu() + "）。");
            }
            n.setKubun(CodeName.NYUSHUKKO_NYUKO);
            nyushukkoDao.insert(conn, n);
            buhinDao.updateZaikoSu(conn, b.getBuhinId(), after);
            conn.commit();
            return after;
        } catch (SQLException | BusinessException e) {
            DbUtil.rollback(conn);
            throw e;
        } finally {
            DbUtil.close(conn);
        }
    }

    /**
     * 出庫登録。在庫数を減らす。在庫が足りなければエラー。
     * @return 出庫後の在庫数
     */
    public int shukko(Nyushukko n) throws SQLException, BusinessException {
        Connection conn = null;
        try {
            conn = DbUtil.getConnection();
            conn.setAutoCommit(false);
            Buhin b = getUsableBuhin(conn, n.getBuhinId());
            if (b.getZaikoSu() < n.getSuryo()) {
                throw new BusinessException("在庫が不足しています（在庫 " + b.getZaikoSu() + "）。");
            }
            int after = b.getZaikoSu() - n.getSuryo();
            n.setKubun(CodeName.NYUSHUKKO_SHUKKO);
            nyushukkoDao.insert(conn, n);
            buhinDao.updateZaikoSu(conn, b.getBuhinId(), after);
            conn.commit();
            return after;
        } catch (SQLException | BusinessException e) {
            DbUtil.rollback(conn);
            throw e;
        } finally {
            DbUtil.close(conn);
        }
    }

    /** 入出庫できる部品か（存在して、廃番でない） */
    private Buhin getUsableBuhin(Connection conn, int buhinId) throws SQLException, BusinessException {
        Buhin b = buhinDao.findById(conn, buhinId);
        if (b == null) {
            throw new BusinessException("対象の部品が見つかりません。");
        }
        if (CodeName.HAIBAN_ARI.equals(b.getHaibanFlg())) {
            throw new BusinessException("廃番の部品は入出庫できません。");
        }
        return b;
    }
}
