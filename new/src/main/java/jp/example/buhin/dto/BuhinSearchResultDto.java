package jp.example.buhin.dto;

import java.util.List;

/**
 * 部品一覧 API（GET /api/buhin）の結果。
 * count は検索結果の全件数（100件を超えた分も含む）。
 */
// 根拠: legacy/src/main/java/jp/example/buhin/form/BuhinListForm.java:31-32,74
public record BuhinSearchResultDto(int count, List<BuhinDto> rows) {
}
