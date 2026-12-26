package jp.example.buhin.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 部品一覧画面（SC01）。画面（JSP）を返すだけ。
 * 検索・表示は buhinList.ts が GET /api/buhin を呼んで行う。
 */
@Controller
public class BuhinListController {

    // 根拠: legacy/src/main/java/jp/example/buhin/web/BuhinListServlet.java:24,29,45
    @GetMapping("/buhinList")
    public String show() {
        return "buhinList";
    }
}
