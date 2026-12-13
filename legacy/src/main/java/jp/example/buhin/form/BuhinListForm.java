package jp.example.buhin.form;

import java.io.Serializable;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import jp.example.buhin.common.CodeName;
import jp.example.buhin.common.HtmlUtil;
import jp.example.buhin.model.Buhin;
import jp.example.buhin.service.BuhinService;

/**
 * 部品一覧画面（SC01）の画面用クラス。
 * 検索条件はセッションに保持し、登録画面などから戻ったときに同じ条件で再検索する。
 */
public class BuhinListForm implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 一覧に表示する最大件数 */
    public static final int MAX_ROWS = 100;

    // ---- 検索条件 ----
    private String condBuhinNo = "";
    private String condBuhinName = "";
    private String condKubun = "";
    private String condZaikoJotai = "";

    // ---- 表示データ ----
    private List<BuhinListRow> rows = new ArrayList<>();
    private int count;
    /** 要発注・在庫切れの件数（一覧上部の注意表示用） */
    private int yohacchuCount;
    private String message = "";

    public String getCondBuhinNo() { return condBuhinNo; }
    public void setCondBuhinNo(String condBuhinNo) { this.condBuhinNo = condBuhinNo; }
    public String getCondBuhinName() { return condBuhinName; }
    public void setCondBuhinName(String condBuhinName) { this.condBuhinName = condBuhinName; }
    public String getCondKubun() { return condKubun; }
    public void setCondKubun(String condKubun) { this.condKubun = condKubun; }
    public String getCondZaikoJotai() { return condZaikoJotai; }
    public void setCondZaikoJotai(String condZaikoJotai) { this.condZaikoJotai = condZaikoJotai; }
    public List<BuhinListRow> getRows() { return rows; }
    public void setRows(List<BuhinListRow> rows) { this.rows = rows; }
    public int getCount() { return count; }
    public void setCount(int count) { this.count = count; }
    public int getYohacchuCount() { return yohacchuCount; }
    public void setYohacchuCount(int yohacchuCount) { this.yohacchuCount = yohacchuCount; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    /**
     * 初期表示。検索条件をクリアし、廃番以外の全件を表示する。
     */
    public void init(BuhinService service) throws SQLException {
        condBuhinNo = "";
        condBuhinName = "";
        condKubun = "";
        condZaikoJotai = "";
        search(service);
    }

    /**
     * 検索して一覧の表示データを作る。
     * 部品番号は大文字にそろえてから前方一致で検索する。
     */
    public void search(BuhinService service) throws SQLException {
        condBuhinNo = trim(condBuhinNo).toUpperCase();
        condBuhinName = trim(condBuhinName);

        List<Buhin> list = service.search(condBuhinNo, condBuhinName, condKubun, condZaikoJotai);
        count = list.size();
        yohacchuCount = 0;

        rows = new ArrayList<>();
        for (Buhin b : list) {
            String jotai = CodeName.zaikoJotai(b.getHaibanFlg(), b.getZaikoSu(), b.getHacchuTen());
            if (CodeName.JOTAI_YOHACCHU.equals(jotai) || CodeName.JOTAI_KIRE.equals(jotai)) {
                yohacchuCount++;
            }
            if (rows.size() >= MAX_ROWS) {
                continue;
            }
            BuhinListRow row = new BuhinListRow();
            row.setBuhinId(b.getBuhinId());
            row.setBuhinNo(b.getBuhinNo());
            row.setBuhinName(b.getBuhinName());
            row.setKubunName(CodeName.kubunName(b.getKubun()));
            row.setShashu(b.getShashu() != null ? b.getShashu() : "");
            row.setTana(b.getTana());
            row.setZaikoSu(HtmlUtil.num(b.getZaikoSu()));
            row.setHacchuTen(HtmlUtil.num(b.getHacchuTen()));
            row.setZaikoJotai(jotai);
            row.setZaikoJotaiName(CodeName.zaikoJotaiName(jotai));

            if (CodeName.JOTAI_YOHACCHU.equals(jotai)) {
                row.setRowClass("row-yohacchu");
            } else if (CodeName.JOTAI_KIRE.equals(jotai)) {
                row.setRowClass("row-kire");
            } else if (CodeName.JOTAI_HAIBAN.equals(jotai)) {
                row.setRowClass("row-haiban");
            } else {
                row.setRowClass("");
            }

            boolean haiban = CodeName.JOTAI_HAIBAN.equals(jotai);
            row.setCanEdit(!haiban);
            row.setCanNyuko(!haiban);
            row.setCanShukko(!haiban && b.getZaikoSu() > 0);
            rows.add(row);
        }

        if (count == 0) {
            message = "該当する部品はありません。";
        } else if (count > MAX_ROWS) {
            message = "検索結果が" + MAX_ROWS + "件を超えました。条件を絞り込んでください（先頭" + MAX_ROWS + "件を表示）。";
        } else {
            message = "";
        }
    }

    private static String trim(String s) {
        return s == null ? "" : s.trim();
    }
}
