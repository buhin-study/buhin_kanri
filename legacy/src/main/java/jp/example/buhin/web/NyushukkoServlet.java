package jp.example.buhin.web;

import java.io.IOException;
import java.sql.SQLException;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import jp.example.buhin.form.NyushukkoForm;
import jp.example.buhin.model.Nyushukko;
import jp.example.buhin.service.BuhinService;
import jp.example.buhin.service.BusinessException;
import jp.example.buhin.service.NyushukkoService;

/**
 * 入庫・出庫画面（SC03）。
 * GET：初期表示（mode=nyuko または shukko、buhinId 必須）
 * POST：入庫登録または出庫登録。成功したら一覧へリダイレクト
 */
public class NyushukkoServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String JSP = "/WEB-INF/jsp/nyushukko.jsp";

    private final BuhinService buhinService = new BuhinService();
    private final NyushukkoService nyushukkoService = new NyushukkoService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        NyushukkoForm form = new NyushukkoForm();
        try {
            if (!form.init(buhinService, nyushukkoService,
                    toInt(req.getParameter("buhinId")), req.getParameter("mode"))) {
                req.getSession().setAttribute("warnMessage", "この部品は現在の状態では入出庫できません。");
                resp.sendRedirect(req.getContextPath() + "/buhinList");
                return;
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        req.setAttribute("form", form);
        req.getRequestDispatcher(JSP).forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        int buhinId = toInt(req.getParameter("buhinId"));
        String mode = req.getParameter("mode");

        NyushukkoForm form = new NyushukkoForm();
        form.setMode(mode);
        form.setBuhinId(buhinId);
        form.setSuryo(req.getParameter("suryo"));
        form.setNyushukkoBi(req.getParameter("nyushukkoBi"));
        form.setAitesaki(req.getParameter("aitesaki"));
        form.setBiko(req.getParameter("biko"));
        Nyushukko n = form.toNyushukko();

        HttpSession session = req.getSession();
        try {
            if (form.isShukko()) {
                int after = nyushukkoService.shukko(n);
                session.setAttribute("completeMessage",
                        req.getParameter("buhinNo") + " を " + n.getSuryo() + " 個出庫しました（在庫 " + after + "）。");
                // 出庫後に在庫が発注点以下になったら注意を出す
                int hacchuTen = toInt(req.getParameter("hacchuTen"));
                if (after <= hacchuTen) {
                    session.setAttribute("warnMessage",
                            "在庫が発注点以下になりました（在庫 " + after + "／発注点 " + hacchuTen + "）。発注を検討してください。");
                }
            } else {
                int after = nyushukkoService.nyuko(n);
                session.setAttribute("completeMessage",
                        req.getParameter("buhinNo") + " を " + n.getSuryo() + " 個入庫しました（在庫 " + after + "）。");
            }
        } catch (BusinessException e) {
            // 画面を作り直して、入力値を戻してエラーを表示する
            try {
                if (!form.init(buhinService, nyushukkoService, buhinId, mode)) {
                    session.setAttribute("warnMessage", e.getMessage());
                    resp.sendRedirect(req.getContextPath() + "/buhinList");
                    return;
                }
            } catch (SQLException ex) {
                throw new ServletException(ex);
            }
            form.setSuryo(req.getParameter("suryo"));
            form.setNyushukkoBi(req.getParameter("nyushukkoBi"));
            form.setAitesaki(req.getParameter("aitesaki"));
            form.setBiko(req.getParameter("biko"));
            form.setErrorMessage(e.getMessage());
            req.setAttribute("form", form);
            req.getRequestDispatcher(JSP).forward(req, resp);
            return;
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        resp.sendRedirect(req.getContextPath() + "/buhinList");
    }

    private static int toInt(String s) {
        try {
            return s == null ? 0 : Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
