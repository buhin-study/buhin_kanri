package jp.example.buhin.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import jp.example.buhin.common.CodeName;
import jp.example.buhin.common.DbUtil;
import jp.example.buhin.dao.BuhinDao;
import jp.example.buhin.model.Buhin;

/**
 * 部品の業務処理。
 */
public class BuhinService {

    private final BuhinDao buhinDao = new BuhinDao();

    public List<Buhin> search(String buhinNo, String buhinName, String kubun, String zaikoJotai) throws SQLException {
        Connection conn = null;
        try {
            conn = DbUtil.getConnection();
            return buhinDao.search(conn, buhinNo, buhinName, kubun, zaikoJotai);
        } finally {
            DbUtil.close(conn);
        }
    }

    public Buhin get(int buhinId) throws SQLException {
        Connection conn = null;
        try {
            conn = DbUtil.getConnection();
            return buhinDao.findById(conn, buhinId);
        } finally {
            DbUtil.close(conn);
        }
    }

    /** 新規登録。在庫数は0、廃番なしで登録する */
    public void register(Buhin b) throws SQLException, BusinessException {
        Connection conn = null;
        try {
            conn = DbUtil.getConnection();
            if (buhinDao.findByNo(conn, b.getBuhinNo()) != null) {
                throw new BusinessException("部品番号「" + b.getBuhinNo() + "」は既に登録されています。");
            }
            b.setZaikoSu(0);
            b.setHaibanFlg(CodeName.HAIBAN_NASHI);
            buhinDao.insert(conn, b);
        } finally {
            DbUtil.close(conn);
        }
    }

    /** 更新。在庫が残っている部品は廃番にできない。廃番済みの部品は更新できない */
    public void update(Buhin b) throws SQLException, BusinessException {
        Connection conn = null;
        try {
            conn = DbUtil.getConnection();
            Buhin current = buhinDao.findById(conn, b.getBuhinId());
            if (current == null) {
                throw new BusinessException("対象の部品が見つかりません。");
            }
            if (CodeName.HAIBAN_ARI.equals(current.getHaibanFlg())) {
                throw new BusinessException("廃番の部品は更新できません。");
            }
            if (CodeName.HAIBAN_ARI.equals(b.getHaibanFlg()) && current.getZaikoSu() > 0) {
                throw new BusinessException("在庫が残っているため廃番にできません（在庫 " + current.getZaikoSu() + "）。");
            }
            buhinDao.update(conn, b);
        } finally {
            DbUtil.close(conn);
        }
    }
}
