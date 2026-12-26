package jp.example.buhin.dto;

import jp.example.buhin.model.Buhin;

/**
 * 部品一覧 API（GET /api/buhin）の1行分。
 * 項目は移行設計書「API 一覧」の JSON の形に合わせる。
 * コード・数値はそのまま返し、名称変換・在庫状態の判定・3桁区切りは TypeScript で行う。
 */
public record BuhinDto(
        int buhinId,
        String buhinNo,
        String buhinName,
        String kubun,
        String shashu,
        String tana,
        int tanka,
        int zaikoSu,
        int hacchuTen,
        String haibanFlg) {

    /** Buhin の値をそのまま詰め替える。 */
    // 根拠: legacy/src/main/java/jp/example/buhin/dao/BuhinDao.java:132-147（Buhin の項目）、移行設計書「API 一覧」の JSON の形
    public static BuhinDto from(Buhin b) {
        return new BuhinDto(
                b.getBuhinId(),
                b.getBuhinNo(),
                b.getBuhinName(),
                b.getKubun(),
                b.getShashu(),
                b.getTana(),
                b.getTanka(),
                b.getZaikoSu(),
                b.getHacchuTen(),
                b.getHaibanFlg());
    }
}
