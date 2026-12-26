# CLAUDE.md — 自動車部品管理システム 移行プロジェクト

このリポジトリは、第2段階学習の練習用プロジェクトです。
旧システム（Java Servlet ＋ JSP）の画面側を、新システム（TypeScript ＋ JSP、Spring Boot）に作り替えます。
**旧システムのコードを根拠に、見た目と動きを変えずに移行する**ことが目的です。

> 表の列がずれて読みにくいときは、VS Code で `Ctrl＋Shift＋V` を押してください。新しいタブにプレビューが開き、表は罫線付き・列がそろった形で表示されます（`Ctrl＋K` → `V` なら左右に並べて表示）。

## 1. 構成

```
buhin_kanri/
├─ CLAUDE.md              ← このファイル
├─ .mcp.json              ← MCP の設定（GitHub）。トークンは環境変数 GITHUB_PAT から読む
├─ .claude/
│   ├─ settings.json      ← Hooks の登録
│   ├─ hooks/             ← Hooks のスクリプト
│   └─ skills/            ← Skills（コード解析／TS 移行／テスト作成）
├─ legacy/                ← 旧システム。参照のみ。絶対に編集しない
│   ├─ pom.xml
│   └─ src/...
└─ new/                   ← 新システム。作業はすべてこの中で行う
    ├─ pom.xml            ← Spring Boot
    ├─ src/main/java/...  ← controller / resource / dto（新規）、service / dao（legacy からコピー）
    ├─ src/main/webapp/   ← JSP、CSS、tsc の出力先 js/
    ├─ frontend/src/      ← TypeScript のソース
    ├─ package.json
    └─ tsconfig.json
```
- GitHub リポジトリ：`buhin-study/buhin_kanri`（Public）
- 移行設計書（画面・テーブル・API・新旧対応・入力チェック一覧）は**参照のみ**。この練習では設計書の作成・変更はしない

## 2. 技術スタック

| | 旧システム（legacy/） | 新システム |
|---|---|---|
| 画面 | JSP（スクリプトレット＋インライン JavaScript） | JSP（HTML の骨組みだけ）＋ TypeScript |
| サーバー | Servlet ＋ 画面用 Java クラス（form） | Spring Boot：Controller（JSP を返す）＋ Resource（REST API、JSON を返す）＋ DTO |
| 業務処理 | Service・DAO | **旧と同じもの**（legacy からコピーし、変更しない） |
| DB | SQLite（`~/buhin-kanri/app.db`） | 同じ DB を使う |
| Java | JDK 21（ソースは Java 11 互換） | JDK 21 |
| ポート | 8080（`/buhin-kanri/`） | **8081** |

## 3. 層ごとの役割（新システム）

- **Controller**：画面の表示と遷移だけ。JSP を返す。業務ロジックを書かない
- **Resource**：REST API。Service を呼んで結果を JSON で返すだけ。業務ロジックを書かない
- **DTO**：API の入出力。旧 form クラスの項目に合わせる
- **Service・DAO**：旧システムのものをそのまま使う。**変更禁止**
- **TypeScript**：旧 JSP のスクリプトレット・インライン JavaScript の処理（初期表示、検索結果の描画、ボタン押下時のチェック、画面遷移）を移す
  - 旧 form クラスの項目（get/set）→ TypeScript の interface
  - 表示処理 → fetch で Resource を呼び、結果を描画
- TypeScript は `tsc` でコンパイルし、出力先は `new/src/main/webapp/js/`（Git に入れない）
- 新システムのファイルはすべて `new/` の下に作る（`.claude/` の Skills・Hooks など、リポジトリ共通の設定は除く）

### 3-1. legacy からコピーするもの（中身は変更しない）

パッケージ名は旧と同じ `jp.example.buhin.*` のまま、ファイルをそのままコピーする。

| コピーする | コピーしない（新システムで作り直す・使わない） |
|---|---|
| `model/`（Buhin、Nyushukko） | `web/`（Servlet）→ Controller・Resource に置き換え |
| `dao/`（BuhinDao、NyushukkoDao） | `form/`（画面用クラス）→ DTO と TypeScript に置き換え |
| `service/`（BuhinService、NyushukkoService、BusinessException） | `common/DbInitListener`（Servlet 用のため） |
| `common/DbUtil`、`common/CodeName` | `common/HtmlUtil`、JSP、`web.xml` |

新しく作るクラスは `jp.example.buhin.controller` / `resource` / `dto` / `config` に置く。

### 3-2. DB の接続先

- 新システムは旧システムと**同じ DB ファイル**を使う：`~/buhin-kanri/app.db`
- 旧では `DbInitListener` が `DbUtil.setDbPath()` を呼んでいた。新では `config` の起動処理で同じく `DbUtil.setDbPath()` を呼ぶ
- パスは `application.properties` に書く：`buhin.db.path=${user.home}/buhin-kanri/app.db`
- 新システムではテーブル作成・初期データ投入をしない。DB がなければ、先に旧システムを一度起動して作る
- DB の中身の確認には sqlite MCP（読み取り専用）を使う。パスは各自の `C:\Users\<ユーザー名>\buhin-kanri\app.db`（絶対パス）
- sqlite MCP で app.db 以外のファイルを開かない

### 3-3. API

- Resource の URL・HTTP メソッド・JSON の形は、**移行設計書の API 一覧に従う**。一覧にない API を作らない
- JSON の項目名は、旧 form クラスの項目名（camelCase）に合わせる

### 3-4. Spring Boot の前提

- Spring Boot 3 系（`jakarta.*`）。JSP を使うため packaging は `war`、`tomcat-embed-jasper` を依存に入れる
- `server.port=8081`

## 4. 守ること（必須）

1. **legacy/ は読むだけ。** 編集・移動・削除をしない。コピーは可
2. **Service・DAO・DB（schema.sql、seed.sql、app.db）を変更しない**
3. **根拠のないことを書かない。** 新コードは、旧コードに根拠がある処理だけを書く。推測で処理やチェックを足さない
4. **根拠コメント必須。** 新しく書いた各処理に、根拠となる旧コードの場所をコメントで残す
   - Java（例）：`// 根拠: legacy/src/main/java/jp/example/buhin/web/BuhinListServlet.java:35`
   - TypeScript（例）：`// 根拠: legacy/src/main/webapp/WEB-INF/jsp/buhinList.jsp:120-135`
5. **見た目・動き・メッセージは旧画面と同じ。** 機能を足さない。文言は1文字も変えない
   - **例外（これだけ）**：新旧を見分けるため、新システムは背景を薄い緑、ヘッダーを緑にし、ヘッダーに「（新システム）」と表示する。一覧表の見出し行も緑にする
6. **旧システムの「古い仕様」も直さない。** 不具合に見えてもそのまま移す。気づいたら Issue に書いて報告するだけにする。例：
   - サーバー側では形式チェックをしていない（チェックは画面の JavaScript だけ）
   - 「要発注を表示」は在庫切れを含まないが、件数表示は在庫切れを含む
   - 入出庫画面のメッセージは hidden 項目（buhinNo・hacchuTen）の値を使う
   - 一覧の上限は 100 件、入出庫履歴は 5 件、入出庫数量の上限は 9999
7. 分からないこと、旧コードに根拠が見つからないことは、作らずに質問する

## 5. 作業の流れ（1画面ずつ）

1. GitHub MCP で Issue を読む（例：#1「SC01 部品一覧画面を TS 化」）
2. Skills（コード解析）で旧コードを解析し、DB と移行設計書で表示ルール・入力チェックを確認する
3. Skills（TS 移行）で TypeScript・Controller・Resource・DTO を書く（根拠コメント付き）
4. Skills（テスト作成）で新旧の同じ操作の結果を比べる（画面と DB の結果が一致すること）
5. GitHub MCP で PR を作る。**マージは人が行う**

完成の判定：新旧で同じ操作をして、画面の表示・メッセージ・DB の結果が一致すること。

## 6. Git のルール

- `main` に直接コミット・push しない。作業ごとにブランチを作り、PR を出す
- ブランチ名の例：`feature/sc01-buhin-list`
- `git push --force`、`git branch -D`、`git reset --hard` は使わない
- 依頼されていないファイルを削除しない

## 7. してはいけないこと

- トークン・パスワードをファイル、コミット、チャット、コマンドの出力に出さない（リポジトリは Public）
- 実案件のコード・データ・会社名・顧客名を入れない
- 旧システムの起動（`mvn jetty:run`）や新システムの起動（`mvn spring-boot:run`）など、**終わらないコマンドを実行しない**。起動は人がターミナルで行う
- `.mcp.json`・`.claude/settings.json` を、依頼なしに変更しない

## 8. よく使うコマンド

```
# 旧システムの起動（人が実行する）
cd legacy
mvn jetty:run                 # http://localhost:8080/buhin-kanri/
mvn clean jetty:run           # NoClassDefFoundError などが出たとき

# 新システムの起動（人が実行する）
cd new
mvn spring-boot:run           # http://localhost:8081/

# TypeScript のコンパイル
cd new
npx tsc                       # 出力先 new/src/main/webapp/js/
```

## 9. 方式の決定事項（推奨案。グループで確認し、変えたらここを直す）

| 項目 | 決定（推奨） | 理由 |
|---|---|---|
| 検索条件の保持 | TypeScript で `sessionStorage` に保存（キー：`buhinList.cond`）。一覧を開いたときに読み戻す | 旧の「セッションに保持し、編集・入出庫から戻ると条件が残る」動きを、サーバーを変えずに再現できる |
| 完了メッセージの受け渡し | 登録・更新・入出庫の成功時に `sessionStorage` へ保存（キー：`flash.complete`、`flash.warn`）し、一覧の表示時に1回だけ読んで削除する | 旧の「1回だけ表示されるメッセージ」と同じ動き。URL にメッセージを出さない |
| TypeScript のビルド | `tsc` のみ（バンドラーなし）。`module: ES2020`、`target: ES2020`、`strict: true`。JSP からは `<script type="module">` で読み込む | 3画面だけなので最小構成にする。設定が少なく全員がそろえやすい |
| テストの方法 | 新旧比較を手動で行う。確認項目は手順書4の確認リスト＋移行設計書の入力チェック一覧。Skills（テスト作成）は確認表を作り、結果を PR に貼る。Jest は使わない（第3週の深掘り候補） | 完成の判定は「新旧で同じ結果」なので、画面と DB の比較が本体。単体テストまで作ると第2週に収まらない |
