package jp.example.buhin.form;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import jp.example.buhin.common.CodeName;
import jp.example.buhin.common.HtmlUtil;
import jp.example.buhin.model.Buhin;
import jp.example.buhin.model.Nyushukko;
import jp.example.buhin.service.BuhinService;
import jp.example.buhin.service.NyushukkoService;

/**
 * 入庫・出庫画面（SC03）の画面用クラス。
 * mode が "nyuko" のとき入庫登録、"shukko" のとき出庫登録。
 */
public class NyushukkoForm {

    public static final String MODE_NYUKO = "nyuko";
    public static final String MODE_SHUKKO = "shukko";

    /** 画面に表示する入出庫履歴の件数 */
    public static final int RIREKI_KENSU = 5;
    /** 1回に入出庫できる数量の上限 */
    public static final int MAX_SURYO = 9999;

    private String mode = MODE_NYUKO;
    private int buhinId;

    // ---- 部品情報（表示のみ） ----
    private String buhinNo = "";
    private String buhinName = "";
    private String kubunName = "";
    private String tana = "";
    private int zaikoSu;
    private int hacchuTen;

    // ---- 入力項目 ----
    private String suryo = "";
    private String nyushukkoBi = "";
    /** 入庫：仕入先、出庫：出庫先 */
    private String aitesaki = "";
    private String biko = "";

    // ---- 入出庫履歴（表示のみ） ----
    private List<String[]> rireki = new ArrayList<>();

    /** 今日の日付（画面のチェックで使う） */
    private String today = "";
    private String errorMessage = "";

    public String getMode() { return mode; }
    public void setMode(String mode) { this.mode = mode; }
    public int getBuhinId() { return buhinId; }
    public void setBuhinId(int buhinId) { this.buhinId = buhinId; }
    public String getBuhinNo() { return buhinNo; }
    public void setBuhinNo(String buhinNo) { this.buhinNo = buhinNo; }
    public String getBuhinName() { return buhinName; }
    public void setBuhinName(String buhinName) { this.buhinName = buhinName; }
    public String getKubunName() { return kubunName; }
    public void setKubunName(String kubunName) { this.kubunName = kubunName; }
    public String getTana() { return tana; }
    public void setTana(String tana) { this.tana = tana; }
    public int getZaikoSu() { return zaikoSu; }
    public void setZaikoSu(int zaikoSu) { this.zaikoSu = zaikoSu; }
    public int getHacchuTen() { return hacchuTen; }
    public void setHacchuTen(int hacchuTen) { this.hacchuTen = hacchuTen; }
    public String getSuryo() { return suryo; }
    public void setSuryo(String suryo) { this.suryo = suryo; }
    public String getNyushukkoBi() { return nyushukkoBi; }
    public void setNyushukkoBi(String nyushukkoBi) { this.nyushukkoBi = nyushukkoBi; }
    public String getAitesaki() { return aitesaki; }
    public void setAitesaki(String aitesaki) { this.aitesaki = aitesaki; }
    public String getBiko() { return biko; }
    public void setBiko(String biko) { this.biko = biko; }
    /** 入出庫履歴。1行＝{日付, 区分名, 数量(3桁区切り), 相手先, 備考} */
    public List<String[]> getRireki() { return rireki; }
    public void setRireki(List<String[]> rireki) { this.rireki = rireki; }
    public String getToday() { return today; }
    public void setToday(String today) { this.today = today; }
    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }

    public boolean isShukko() {
        return MODE_SHUKKO.equals(mode);
    }

    public String getTitle() {
        return isShukko() ? "出庫登録" : "入庫登録";
    }

    /** 相手先の項目名 */
    public String getAitesakiLabel() {
        return isShukko() ? "出庫先" : "仕入先";
    }

    /**
     * 初期表示。部品情報と直近5件の入出庫履歴を表示し、入出庫日＝今日を初期値にする。
     * 出庫で発注点以下の在庫しかないときは、画面に注意を出すため zaikoSu と hacchuTen を持つ。
     * @return 部品がない、廃番、または出庫で在庫0のとき false
     */
    public boolean init(BuhinService buhinService, NyushukkoService nyushukkoService,
                        int id, String m) throws SQLException {
        errorMessage = "";
        mode = MODE_SHUKKO.equals(m) ? MODE_SHUKKO : MODE_NYUKO;
        today = LocalDate.now().toString();

        Buhin b = buhinService.get(id);
        if (b == null || CodeName.HAIBAN_ARI.equals(b.getHaibanFlg())) {
            return false;
        }
        if (isShukko() && b.getZaikoSu() == 0) {
            return false;
        }
        buhinId = b.getBuhinId();
        buhinNo = b.getBuhinNo();
        buhinName = b.getBuhinName();
        kubunName = CodeName.kubunName(b.getKubun());
        tana = b.getTana();
        zaikoSu = b.getZaikoSu();
        hacchuTen = b.getHacchuTen();

        suryo = "";
        nyushukkoBi = today;
        aitesaki = "";
        biko = "";

        rireki = new ArrayList<>();
        for (Nyushukko n : nyushukkoService.getRireki(id, RIREKI_KENSU)) {
            rireki.add(new String[] {
                n.getNyushukkoBi(),
                CodeName.nyushukkoName(n.getKubun()),
                (CodeName.NYUSHUKKO_SHUKKO.equals(n.getKubun()) ? "-" : "+") + HtmlUtil.num(n.getSuryo()),
                n.getAitesaki(),
                n.getBiko() != null ? n.getBiko() : ""
            });
        }
        return true;
    }

    /** 出庫後に在庫が発注点以下になるか（画面の注意表示用） */
    public boolean isZaikoHacchuTenIka() {
        return zaikoSu <= hacchuTen;
    }

    public Nyushukko toNyushukko() {
        Nyushukko n = new Nyushukko();
        n.setBuhinId(buhinId);
        n.setSuryo(toInt(suryo));
        n.setNyushukkoBi(nyushukkoBi);
        n.setAitesaki(aitesaki == null ? "" : aitesaki.trim());
        n.setBiko(biko == null ? "" : biko.trim());
        return n;
    }

    private static int toInt(String s) {
        try {
            return Integer.parseInt(s == null ? "" : s.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
