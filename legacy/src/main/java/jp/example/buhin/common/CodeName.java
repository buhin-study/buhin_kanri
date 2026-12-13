package jp.example.buhin.common;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * コードと名称の対応表。
 */
public class CodeName {

    /** 部品区分 */
    public static final Map<String, String> KUBUN;
    /** 一覧画面の在庫状態の検索条件（空欄は「廃番以外」） */
    public static final Map<String, String> ZAIKO_JOTAI_JOKEN;
    /** 入出庫区分 */
    public static final Map<String, String> NYUSHUKKO_KUBUN;

    public static final String HAIBAN_NASHI = "0";
    public static final String HAIBAN_ARI = "1";

    public static final String NYUSHUKKO_NYUKO = "1";
    public static final String NYUSHUKKO_SHUKKO = "2";

    /** 在庫状態（画面表示用。DBには持たず、在庫数・発注点・廃番フラグから決める） */
    public static final String JOTAI_TEKISEI = "1";
    public static final String JOTAI_YOHACCHU = "2";
    public static final String JOTAI_KIRE = "3";
    public static final String JOTAI_HAIBAN = "9";

    static {
        Map<String, String> k = new LinkedHashMap<>();
        k.put("EN", "エンジン");
        k.put("BR", "ブレーキ");
        k.put("EL", "電装");
        k.put("BD", "ボディ");
        k.put("OT", "その他");
        KUBUN = Collections.unmodifiableMap(k);

        Map<String, String> j = new LinkedHashMap<>();
        j.put("", "廃番以外");
        j.put(JOTAI_TEKISEI, "適正");
        j.put(JOTAI_YOHACCHU, "要発注");
        j.put(JOTAI_KIRE, "在庫切れ");
        j.put(JOTAI_HAIBAN, "廃番");
        ZAIKO_JOTAI_JOKEN = Collections.unmodifiableMap(j);

        Map<String, String> n = new LinkedHashMap<>();
        n.put(NYUSHUKKO_NYUKO, "入庫");
        n.put(NYUSHUKKO_SHUKKO, "出庫");
        NYUSHUKKO_KUBUN = Collections.unmodifiableMap(n);
    }

    public static String kubunName(String code) {
        String name = KUBUN.get(code);
        return name != null ? name : "";
    }

    public static String nyushukkoName(String code) {
        String name = NYUSHUKKO_KUBUN.get(code);
        return name != null ? name : "";
    }

    /**
     * 在庫状態を判定する。
     * 廃番 → 在庫切れ（在庫0）→ 要発注（在庫が発注点以下）→ 適正 の順に判定する。
     */
    public static String zaikoJotai(String haibanFlg, int zaikoSu, int hacchuTen) {
        if (HAIBAN_ARI.equals(haibanFlg)) {
            return JOTAI_HAIBAN;
        }
        if (zaikoSu == 0) {
            return JOTAI_KIRE;
        }
        if (zaikoSu <= hacchuTen) {
            return JOTAI_YOHACCHU;
        }
        return JOTAI_TEKISEI;
    }

    public static String zaikoJotaiName(String jotai) {
        if (jotai == null || jotai.isEmpty()) {
            return "";
        }
        String name = ZAIKO_JOTAI_JOKEN.get(jotai);
        return name != null ? name : "";
    }
}
