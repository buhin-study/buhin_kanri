# 自動車部品管理システム（旧システム）

第2週の練習題材です。Servlet ＋ 画面用 Java クラス ＋ JSP（スクリプトレット・インライン JavaScript）で作られた「旧システム」です。
自動車整備で使う部品のマスタ・在庫数・入出庫を管理します。
新システム（TypeScript ＋ JSP、Spring Boot の Controller / Resource）への移行元として使います。

## 必要なもの

- JDK 11 以上
- Maven 3.6 以上（Maven Central に接続できること）

## 起動方法

```
mvn jetty:run
```

ブラウザで http://localhost:8080/buhin-kanri/ を開くと、部品一覧が表示されます。

Tomcat 9 で動かす場合は `mvn package` で `target/buhin-kanri.war` を作り、Tomcat の `webapps/` に置きます。
（Tomcat 10 以降は javax → jakarta の変更があるため動きません）

## DB

- 初回起動時に `~/buhin-kanri/app.db`（ホームフォルダの下）を自動で作成し、`db/schema.sql` と `db/seed.sql` を流します。
- 作り直したいときは、アプリを止めて `app.db` を削除し、もう一度起動します。
- 場所を変えたいときは `src/main/webapp/WEB-INF/web.xml` の `db.path` を変更します。

## 構成

```
db/                          建表文・テストデータ（部品12件・入出庫履歴10件）
src/main/java/jp/example/buhin/
  web/       Servlet（画面のリクエスト受付）
  form/      画面用 Java クラス（項目・get/set・初期表示・検索結果の表示データ作成）
  service/   業務処理（新システムでもそのまま使う）
  dao/       データアクセス（新システムでもそのまま使う）
  model/     エンティティ
  common/    DB接続・コード名称・在庫状態の判定・HTMLエスケープ
src/main/webapp/WEB-INF/jsp/ JSP（画面遷移・ボタン押下時のチェック）
```

## 画面

| 画面ID | 画面名 | URL |
| --- | --- | --- |
| SC01 | 部品一覧 | /buhinList |
| SC02 | 部品登録・編集 | /buhinEdit（buhinId なし＝新規） |
| SC03 | 入庫・出庫 | /nyushukko?mode=nyuko または shukko |

## 注意

- 練習用のサンプルです。実案件のコードは含みません。
- `legacy/` として新システムのリポジトリに置き、編集せずに参照だけしてください。
