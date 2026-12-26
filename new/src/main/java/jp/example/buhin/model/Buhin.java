package jp.example.buhin.model;

/**
 * 部品（BUHIN テーブル）。
 */
public class Buhin {

    private int buhinId;
    private String buhinNo;
    private String buhinName;
    private String kubun;
    private String shashu;
    private String tana;
    private int tanka;
    private int zaikoSu;
    private int hacchuTen;
    private String haibanFlg;
    private String biko;
    private String koshinNichiji;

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
    public int getTanka() { return tanka; }
    public void setTanka(int tanka) { this.tanka = tanka; }
    public int getZaikoSu() { return zaikoSu; }
    public void setZaikoSu(int zaikoSu) { this.zaikoSu = zaikoSu; }
    public int getHacchuTen() { return hacchuTen; }
    public void setHacchuTen(int hacchuTen) { this.hacchuTen = hacchuTen; }
    public String getHaibanFlg() { return haibanFlg; }
    public void setHaibanFlg(String haibanFlg) { this.haibanFlg = haibanFlg; }
    public String getBiko() { return biko; }
    public void setBiko(String biko) { this.biko = biko; }
    public String getKoshinNichiji() { return koshinNichiji; }
    public void setKoshinNichiji(String koshinNichiji) { this.koshinNichiji = koshinNichiji; }
}
