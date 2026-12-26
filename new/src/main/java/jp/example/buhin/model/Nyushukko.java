package jp.example.buhin.model;

/**
 * 入出庫（NYUSHUKKO テーブル）。
 */
public class Nyushukko {

    private int nyushukkoId;
    private int buhinId;
    /** 1=入庫 2=出庫 */
    private String kubun;
    private int suryo;
    private String nyushukkoBi;
    /** 入庫：仕入先、出庫：出庫先 */
    private String aitesaki;
    private String biko;
    private String torokuNichiji;

    public int getNyushukkoId() { return nyushukkoId; }
    public void setNyushukkoId(int nyushukkoId) { this.nyushukkoId = nyushukkoId; }
    public int getBuhinId() { return buhinId; }
    public void setBuhinId(int buhinId) { this.buhinId = buhinId; }
    public String getKubun() { return kubun; }
    public void setKubun(String kubun) { this.kubun = kubun; }
    public int getSuryo() { return suryo; }
    public void setSuryo(int suryo) { this.suryo = suryo; }
    public String getNyushukkoBi() { return nyushukkoBi; }
    public void setNyushukkoBi(String nyushukkoBi) { this.nyushukkoBi = nyushukkoBi; }
    public String getAitesaki() { return aitesaki; }
    public void setAitesaki(String aitesaki) { this.aitesaki = aitesaki; }
    public String getBiko() { return biko; }
    public void setBiko(String biko) { this.biko = biko; }
    public String getTorokuNichiji() { return torokuNichiji; }
    public void setTorokuNichiji(String torokuNichiji) { this.torokuNichiji = torokuNichiji; }
}
