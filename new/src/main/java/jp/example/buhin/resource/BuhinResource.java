package jp.example.buhin.resource;

import java.sql.SQLException;
import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jp.example.buhin.dto.BuhinDto;
import jp.example.buhin.dto.BuhinSearchResultDto;
import jp.example.buhin.model.Buhin;
import jp.example.buhin.service.BuhinService;

/**
 * 部品の REST API。Service を呼んで結果を JSON で返すだけ。
 */
@RestController
public class BuhinResource {

    // 根拠: legacy/src/main/java/jp/example/buhin/web/BuhinListServlet.java:26
    private final BuhinService buhinService = new BuhinService();

    /**
     * 部品の検索（移行設計書「API 一覧」：GET /api/buhin）。
     * SQLException は Spring 標準の 500 になる（旧はエラーページ。BuhinListServlet.java:39-41）。
     */
    @GetMapping("/api/buhin")
    public BuhinSearchResultDto search(
            @RequestParam(required = false) String buhinNo,
            @RequestParam(required = false) String buhinName,
            @RequestParam(required = false) String kubun,
            @RequestParam(required = false) String zaikoJotai) throws SQLException {
        // 根拠: legacy/src/main/java/jp/example/buhin/form/BuhinListForm.java:73
        List<Buhin> list = buhinService.search(buhinNo, buhinName, kubun, zaikoJotai);
        // 根拠: legacy/src/main/java/jp/example/buhin/form/BuhinListForm.java:74（count は全件数）
        List<BuhinDto> rows = list.stream().map(BuhinDto::from).toList();
        return new BuhinSearchResultDto(list.size(), rows);
    }
}
