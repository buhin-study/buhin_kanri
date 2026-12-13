package jp.example.buhin.form;

/**
 * 部品一覧画面の1行分の表示データ。
 */
public class BuhinListRow implements java.io.Serializable {

    private static final long serialVersionUID = 1L;

    private int buhinId;
    private String buhinNo;
    private String buhinName;
    private String kubunName;
    private String shashu;
    private String tana;
    /** 在庫数（3桁区切り済み） */
    private String zaikoSu;
    /** 発注点（3桁区切り済み） */
    private String hacchuTen;
    private String zaikoJotai;
    private String zaikoJotaiName;
    /** 行のCSSクラス（要発注：row-yohacchu、在庫切れ：row-kire、廃番：row-haiban） */
    private String rowClass;
    /** 「編集」リンクを出すか */
    private boolean canEdit;
    /** 「入庫」リンクを出すか */
    private boolean canNyuko;
    /** 「出庫」リンクを出すか */
    private boolean canShukko;

    public int getBuhinId() { return buhinId; }
    public void setBuhinId(int buhinId) { this.buhinId = buhinId; }
    public String getBuhinNo() { return buhinNo; }
    public void setBuhinNo(String buhinNo) { this.buhinNo = buhinNo; }
    public String getBuhinName() { return buhinName; }
    public void setBuhinName(String buhinName) { this.buhinName = buhinName; }
    public String getKubunName() { return kubunName; }
    public void setKubunName(String kubunName) { this.kubunName = kubunName; }
    public String getShashu() { return shashu; }
    public void setShashu(String shashu) { this.shashu = shashu; }
    public String getTana() { return tana; }
    public void setTana(String tana) { this.tana = tana; }
    public String getZaikoSu() { return zaikoSu; }
    public void setZaikoSu(String zaikoSu) { this.zaikoSu = zaikoSu; }
    public String getHacchuTen() { return hacchuTen; }
    public void setHacchuTen(String hacchuTen) { this.hacchuTen = hacchuTen; }
    public String getZaikoJotai() { return zaikoJotai; }
    public void setZaikoJotai(String zaikoJotai) { this.zaikoJotai = zaikoJotai; }
    public String getZaikoJotaiName() { return zaikoJotaiName; }
    public void setZaikoJotaiName(String zaikoJotaiName) { this.zaikoJotaiName = zaikoJotaiName; }
    public String getRowClass() { return rowClass; }
    public void setRowClass(String rowClass) { this.rowClass = rowClass; }
    public boolean isCanEdit() { return canEdit; }
    public void setCanEdit(boolean canEdit) { this.canEdit = canEdit; }
    public boolean isCanNyuko() { return canNyuko; }
    public void setCanNyuko(boolean canNyuko) { this.canNyuko = canNyuko; }
    public boolean isCanShukko() { return canShukko; }
    public void setCanShukko(boolean canShukko) { this.canShukko = canShukko; }
}
