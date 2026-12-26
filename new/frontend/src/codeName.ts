/**
 * コードと名称の対応表（旧 CodeName.java を TypeScript に移したもの）。
 * Map は登録した順に並ぶので、旧の LinkedHashMap と同じ順で選択肢を出せる。
 */

// 根拠: legacy/src/main/java/jp/example/buhin/common/CodeName.java:19-20
export const HAIBAN_ARI = "1";

// 根拠: legacy/src/main/java/jp/example/buhin/common/CodeName.java:26-29
export const JOTAI_TEKISEI = "1";
export const JOTAI_YOHACCHU = "2";
export const JOTAI_KIRE = "3";
export const JOTAI_HAIBAN = "9";

/** 部品区分。 */
// 根拠: legacy/src/main/java/jp/example/buhin/common/CodeName.java:32-38
export const KUBUN: ReadonlyMap<string, string> = new Map([
  ["EN", "エンジン"],
  ["BR", "ブレーキ"],
  ["EL", "電装"],
  ["BD", "ボディ"],
  ["OT", "その他"],
]);

/** 一覧画面の在庫状態の検索条件（空欄は「廃番以外」）。 */
// 根拠: legacy/src/main/java/jp/example/buhin/common/CodeName.java:40-46
export const ZAIKO_JOTAI_JOKEN: ReadonlyMap<string, string> = new Map([
  ["", "廃番以外"],
  [JOTAI_TEKISEI, "適正"],
  [JOTAI_YOHACCHU, "要発注"],
  [JOTAI_KIRE, "在庫切れ"],
  [JOTAI_HAIBAN, "廃番"],
]);

// 根拠: legacy/src/main/java/jp/example/buhin/common/CodeName.java:54-57
export function kubunName(code: string): string {
  const name = KUBUN.get(code);
  return name !== undefined ? name : "";
}

/**
 * 在庫状態を判定する。廃番 → 在庫切れ（在庫0）→ 要発注（在庫が発注点以下）→ 適正 の順。
 */
// 根拠: legacy/src/main/java/jp/example/buhin/common/CodeName.java:68-79
export function zaikoJotai(haibanFlg: string, zaikoSu: number, hacchuTen: number): string {
  if (HAIBAN_ARI === haibanFlg) {
    return JOTAI_HAIBAN;
  }
  if (zaikoSu === 0) {
    return JOTAI_KIRE;
  }
  if (zaikoSu <= hacchuTen) {
    return JOTAI_YOHACCHU;
  }
  return JOTAI_TEKISEI;
}

// 根拠: legacy/src/main/java/jp/example/buhin/common/CodeName.java:81-87
export function zaikoJotaiName(jotai: string | null): string {
  if (jotai === null || jotai === "") {
    return "";
  }
  const name = ZAIKO_JOTAI_JOKEN.get(jotai);
  return name !== undefined ? name : "";
}
