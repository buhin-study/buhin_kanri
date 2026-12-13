package jp.example.buhin.web;

import java.io.IOException;
import java.sql.SQLException;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import jp.example.buhin.common.CodeName;
import jp.example.buhin.form.BuhinEditForm;
import jp.example.buhin.model.Buhin;
import jp.example.buhin.service.BuhinService;
import jp.example.buhin.service.BusinessException;

/**
 * 部品登録・編集画面（SC02）。
 * GET：初期表示（buhinId なし＝新規、あり＝編集）
 * POST：登録・更新。成功したら一覧へリダイレクト、業務エラーなら同じ画面にエラー表示
 */
public class BuhinEditServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String JSP = "/WEB-INF/jsp/buhinEdit.jsp";

    private final BuhinService buhinService = new BuhinService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        BuhinEditForm form = new BuhinEditForm();
        try {
            if (!form.init(buhinService, toInt(req.getParameter("buhinId")))) {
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
        BuhinEditForm form = new BuhinEditForm();
        form.setMode(req.getParameter("mode"));
        form.setBuhinId(toInt(req.getParameter("buhinId")));
        form.setBuhinNo(req.getParameter("buhinNo"));
        form.setBuhinName(req.getParameter("buhinName"));
        form.setKubun(req.getParameter("kubun"));
        form.setShashu(req.getParameter("shashu"));
        form.setTana(req.getParameter("tana"));
        form.setTanka(req.getParameter("tanka"));
        form.setHacchuTen(req.getParameter("hacchuTen"));
        form.setZaikoSu(toInt(req.getParameter("zaikoSu")));
        // チェックボックスは、チェックしたときだけ値が送られる
        form.setHaibanFlg(req.getParameter("haibanFlg") != null ? CodeName.HAIBAN_ARI : CodeName.HAIBAN_NASHI);
        form.setBiko(req.getParameter("biko"));

        try {
            Buhin b = form.toBuhin();
            if (form.isNew()) {
                buhinService.register(b);
                req.getSession().setAttribute("completeMessage", "部品「" + b.getBuhinNo() + "」を登録しました。");
            } else {
                buhinService.update(b);
                if (CodeName.HAIBAN_ARI.equals(b.getHaibanFlg())) {
                    req.getSession().setAttribute("completeMessage", "部品「" + b.getBuhinNo() + "」を廃番にしました。");
                } else {
                    req.getSession().setAttribute("completeMessage", "部品「" + b.getBuhinNo() + "」を更新しました。");
                }
            }
        } catch (BusinessException e) {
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
            return s == null ? 0 : Integer.parseInt(s);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
