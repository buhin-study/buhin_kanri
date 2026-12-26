package jp.example.buhin.service;

/**
 * 業務エラー。メッセージはそのまま画面に表示する。
 */
public class BusinessException extends Exception {

    private static final long serialVersionUID = 1L;

    public BusinessException(String message) {
        super(message);
    }
}
