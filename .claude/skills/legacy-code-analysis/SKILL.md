---
name: legacy-code-analysis
description: 旧システム（legacy/）の1画面分のコードを解析し、TS 移行に必要な処理を「旧コードの場所付き」で一覧にする。「SC01 を解析して」「部品一覧画面の旧コードを調べて」「Issue #n の画面を解析して」など、画面の移行に着手するときに必ず最初に使う。
---

# 旧コード解析（1画面分）

## 目的

移行する画面について、旧コードが「何をしているか」を漏れなく洗い出し、**すべての項目に根拠（ファイル名:行番号）を付けた解析メモ**を作る。
このメモが、次の Skill「ts-migration」と「migration-test」の入力になる。

- 設計書は作らない（CLAUDE.md の方針）。解析メモはチャットに出す作業メモ
- legacy/ は読むだけ。編集しない

## 画面と旧ファイルの対応

| 画面 | Servlet | 画面用クラス（form） | JSP |
|---|---|---|---|
| SC01 部品一覧 | `web/BuhinListServlet.java` | `form/BuhinListForm.java`、`form/BuhinListRow.java` | `buhinList.jsp` |
| SC02 部品登録・編集 | `web/BuhinEditServlet.java` | `form/BuhinEditForm.java` | `buhinEdit.jsp` |
| SC03 入出庫 | `web/NyushukkoServlet.java` | `form/NyushukkoForm.java` | `nyushukko.jsp` |

Java は `legacy/src/main/java/jp/example/buhin/` の下、JSP は `legacy/src/main/webapp/WEB-INF/jsp/` の下。
対象の Issue がある場合は、まず GitHub MCP で Issue を読み、対象画面を確認する。

## 手順

1. **対象ファイルを全部読む**：上の表の Servlet・form・JSP と、そこから呼ばれる Service・DAO・`common/CodeName.java`。推測で補わず、読んだ範囲だけを書く
2. **DB を確認する**：`legacy/db/schema.sql` で、画面が使うテーブルと列を確認する（SQLite MCP が使えるようになったら MCP で確認してよい）
3. **次の観点で処理を拾い出す**（下の「チェックリスト」を1つずつ埋める）
4. **解析メモを出力する**（下の「出力の形式」）
5. 移行設計書（参照用）がチャットに貼られている、または読める場所にある場合は、その画面の部分と突き合わせ、**食い違いがあれば旧コードを正とし、食い違いとして報告する**

## チェックリスト（すべて確認し、該当なしなら「なし」と書く）

| # | 観点 | 主に見る場所 |
|---|---|---|
| 1 | 初期表示：表示する項目、初期値、プルダウンの選択肢 | Servlet の doGet、form の init、JSP |
| 2 | 検索・データ取得：条件、並び順、件数の上限 | form、Service、DAO の SQL |
| 3 | 表示ルール：行の色、状態の表示名、リンクの出し分け、件数表示 | JSP、CodeName |
| 4 | 入力チェック（画面側）：項目、条件、メッセージの文言 | JSP の JavaScript（alert など） |
| 5 | 入力チェック（サーバー側）：項目、条件、メッセージの文言 | Servlet、form、Service（BusinessException） |
| 6 | ボタン・リンクと画面遷移：押したときの処理、遷移先 URL とパラメータ | JSP の onclick・location.href、Servlet の act |
| 7 | 状態の保持：セッション、hidden 項目、リクエスト属性 | Servlet の getSession・setAttribute、JSP の hidden |
| 8 | メッセージ：完了・警告・エラー・情報の文言と、出す条件 | Servlet、form、JSP |
| 9 | 更新処理：登録・更新・入出庫で DB に何が書かれるか | Service、DAO |
| 10 | 古い仕様（直さずに移す）：不具合に見える動き、hidden の値の流用など | 全体 |

メッセージの文言は**1文字も変えずに**写す（句読点・全角半角も含む）。

## 出力の形式

```
## 解析メモ：SC01 部品一覧

### 対象ファイル
- legacy/src/main/java/jp/example/buhin/web/BuhinListServlet.java
- …

### 処理一覧
| # | 観点 | 内容 | 根拠（ファイル:行） | 新システムでの置き場所 |
|---|---|---|---|---|
| 4 | 入力チェック（画面） | 部品番号が英数字・ハイフン以外なら alert「部品番号は英数字とハイフンで入力してください。」 | buhinList.jsp:31-32 | TypeScript |
| 7 | 状態の保持 | 検索条件をセッション（buhinListForm）に保持 | BuhinListServlet.java:42 | TypeScript（sessionStorage） |
| … | | | | |

### 古い仕様（そのまま移す）
- …（根拠付き）

### 不明点・確認したいこと
- …（旧コードから判断できなかったこと。推測で埋めない）
```

「新システムでの置き場所」は次のどれかで書く：TypeScript ／ Controller ／ Resource ／ DTO ／ Service・DAO（既存のまま）／ JSP。
判断は CLAUDE.md の「3. 層ごとの役割」と「9. 方式の決定事項」に従う。

## してはいけないこと

- 旧コードにない処理・チェックを書き足す
- 旧コードの不具合を「修正案」として新システムの処理に入れる（気づいたら「古い仕様」に書くだけ）
- 根拠（ファイル:行）のない行を処理一覧に入れる
