package jp.example.buhin.common;

/**
 * JSPで値を出力するときのエスケープ。
 */
public class HtmlUtil {

    public static String esc(String s) {
        if (s == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(s.length());
        for (char c : s.toCharArray()) {
            switch (c) {
                case '&': sb.append("&amp;"); break;
                case '<': sb.append("&lt;"); break;
                case '>': sb.append("&gt;"); break;
                case '"': sb.append("&quot;"); break;
                case '\'': sb.append("&#39;"); break;
                default: sb.append(c);
            }
        }
        return sb.toString();
    }

    /** 数値を3桁区切りにする（例：15800 → 15,800） */
    public static String num(int n) {
        return String.format("%,d", n);
    }

    /** select の option で選択中なら " selected" を返す */
    public static String selected(String value, String current) {
        return value.equals(current == null ? "" : current) ? " selected" : "";
    }
}
