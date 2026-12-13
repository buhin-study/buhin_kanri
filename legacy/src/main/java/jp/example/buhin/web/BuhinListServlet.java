package jp.example.buhin.web;

import java.io.IOException;
import java.sql.SQLException;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import jp.example.buhin.form.BuhinListForm;
import jp.example.buhin.service.BuhinService;

/**
 * 部品一覧画面（SC01）。
 * GET：初期表示（前回の検索条件がセッションにあれば同じ条件で再検索）
 * POST：act=search で検索、act=clear で条件クリア
 */
public class BuhinListServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String SESSION_KEY = "buhinListForm";
    private static final String JSP = "/WEB-INF/jsp/buhinList.jsp";

    private final BuhinService buhinService = new BuhinService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();
        BuhinListForm form = (BuhinListForm) session.getAttribute(SESSION_KEY);
        try {
            if (form == null) {
                form = new BuhinListForm();
                form.init(buhinService);
            } else {
                form.search(buhinService);
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        session.setAttribute(SESSION_KEY, form);
        moveCompleteMessage(req, session);
        req.setAttribute("form", form);
        req.getRequestDispatcher(JSP).forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession();
        BuhinListForm form = new BuhinListForm();
        String act = req.getParameter("act");
        try {
            if ("clear".equals(act)) {
                form.init(buhinService);
            } else {
                form.setCondBuhinNo(req.getParameter("condBuhinNo"));
                form.setCondBuhinName(req.getParameter("condBuhinName"));
                form.setCondKubun(nvl(req.getParameter("condKubun")));
                form.setCondZaikoJotai(nvl(req.getParameter("condZaikoJotai")));
                form.search(buhinService);
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        session.setAttribute(SESSION_KEY, form);
        req.setAttribute("form", form);
        req.getRequestDispatcher(JSP).forward(req, resp);
    }

    /** 登録画面などから戻ったときの完了メッセージを1回だけ表示する */
    private void moveCompleteMessage(HttpServletRequest req, HttpSession session) {
        Object msg = session.getAttribute("completeMessage");
        if (msg != null) {
            req.setAttribute("completeMessage", msg);
            session.removeAttribute("completeMessage");
        }
        Object warn = session.getAttribute("warnMessage");
        if (warn != null) {
            req.setAttribute("warnMessage", warn);
            session.removeAttribute("warnMessage");
        }
    }

    private static String nvl(String s) {
        return s == null ? "" : s;
    }
}
