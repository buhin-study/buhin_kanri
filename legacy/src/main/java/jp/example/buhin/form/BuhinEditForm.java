package jp.example.buhin.form;

import java.sql.SQLException;

import jp.example.buhin.common.CodeName;
import jp.example.buhin.model.Buhin;
import jp.example.buhin.service.BuhinService;

/**
 * 部品登録・編集画面（SC02）の画面用クラス。
 * buhinId が 0 のときは新規登録、それ以外は編集。
 * 単価・発注点は入力のまま文字列で持ち、登録時に数値に変換する。
 */
public class BuhinEditForm {

    public static final String MODE_NEW = "new";
    public static final String MODE_EDIT = "edit";

    private String mode = MODE_NEW;
    private int buhinId;
    private String buhinNo = "";
    private String buhinName = "";
    private String kubun = "";
    private String shashu = "";
    private String tana = "";
    private String tanka = "";
    private String hacchuTen = "";
    /** 在庫数（表示のみ。入出庫でしか変わらない） */
    private int zaikoSu;
    private String haibanFlg = CodeName.HAIBAN_NASHI;
    private String biko = "";
    private String errorMessage = "";

    public String getMode() { return mode; }
    public void setMode(String mode) { this.mode = mode; }
    public int getBuhinId() { return buhinId; }
    public void setBuhinId(int buhinId) { this.buhinId = buhinId; }
    public String getBuhinNo() { return buhinNo; }
    public void setBuhinNo(String buhinNo) { this.buhinNo = buhinNo; }
    public String getBuhinName() { return buhinName; }
    public void setBuhinName(String buhinName) { this.buhinName = buhinName; }
    public String getKubun() { return kubun; }
    public void setKubun(String kubun) { this.kubun = kubun; }
    public String getShashu() { return shashu; }
    public void setShashu(String shashu) { this.shashu = shashu; }
    public String getTana() { return tana; }
    public void setTana(String tana) { this.tana = tana; }
    public String getTanka() { return tanka; }
    public void setTanka(String tanka) { this.tanka = tanka; }
    public String getHacchuTen() { return hacchuTen; }
    public void setHacchuTen(String hacchuTen) { this.hacchuTen = hacchuTen; }
    public int getZaikoSu() { return zaikoSu; }
    public void setZaikoSu(int zaikoSu) { this.zaikoSu = zaikoSu; }
    public String getHaibanFlg() { return haibanFlg; }
    public void setHaibanFlg(String haibanFlg) { this.haibanFlg = haibanFlg; }
    public String getBiko() { return biko; }
    public void setBiko(String biko) { this.biko = biko; }
    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }

    public boolean isNew() {
        return MODE_NEW.equals(mode);
    }

    /** 画面タイトル */
    public String getTitle() {
        return isNew() ? "部品登録" : "部品編集";
    }

    /** 廃番のチェックボックスを操作できるか（編集モードで、在庫が0のとき） */
    public boolean isHaibanEditable() {
        return !isNew() && zaikoSu == 0;
    }

    /**
     * 初期表示。buhinId が 0 なら新規（空の画面、発注点の初期値は0）、それ以外は DB から読み込む。
     * @return 対象の部品が見つからない、または廃番のとき false
     */
    public boolean init(BuhinService service, int id) throws SQLException {
        errorMessage = "";
        if (id == 0) {
            mode = MODE_NEW;
            buhinId = 0;
            buhinNo = "";
            buhinName = "";
            kubun = "";
            shashu = "";
            tana = "";
            tanka = "";
            hacchuTen = "0";
            zaikoSu = 0;
            haibanFlg = CodeName.HAIBAN_NASHI;
            biko = "";
            return true;
        }
        Buhin b = service.get(id);
        if (b == null || CodeName.HAIBAN_ARI.equals(b.getHaibanFlg())) {
            return false;
        }
        mode = MODE_EDIT;
        buhinId = b.getBuhinId();
        buhinNo = b.getBuhinNo();
        buhinName = b.getBuhinName();
        kubun = b.getKubun();
        shashu = b.getShashu() != null ? b.getShashu() : "";
        tana = b.getTana();
        tanka = String.valueOf(b.getTanka());
        hacchuTen = String.valueOf(b.getHacchuTen());
        zaikoSu = b.getZaikoSu();
        haibanFlg = b.getHaibanFlg();
        biko = b.getBiko() != null ? b.getBiko() : "";
        return true;
    }

    /** 入力内容を Buhin に詰め替える。部品番号・保管棚は大文字にそろえる */
    public Buhin toBuhin() {
        Buhin b = new Buhin();
        b.setBuhinId(buhinId);
        b.setBuhinNo(trim(buhinNo).toUpperCase());
        b.setBuhinName(trim(buhinName));
        b.setKubun(kubun);
        b.setShashu(trim(shashu));
        b.setTana(trim(tana).toUpperCase());
        b.setTanka(toInt(tanka));
        b.setHacchuTen(toInt(hacchuTen));
        b.setHaibanFlg(CodeName.HAIBAN_ARI.equals(haibanFlg) ? CodeName.HAIBAN_ARI : CodeName.HAIBAN_NASHI);
        b.setBiko(trim(biko));
        return b;
    }

    private static String trim(String s) {
        return s == null ? "" : s.trim();
    }

    private static int toInt(String s) {
        try {
            return Integer.parseInt(trim(s));
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
