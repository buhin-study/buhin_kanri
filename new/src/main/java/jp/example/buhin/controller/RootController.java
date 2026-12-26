package jp.example.buhin.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 入口。/ にアクセスしたら部品一覧へリダイレクトする。
 */
@Controller
public class RootController {

    // 根拠: legacy/src/main/webapp/index.jsp:2
    @GetMapping("/")
    public String index() {
        return "redirect:/buhinList";
    }
}
