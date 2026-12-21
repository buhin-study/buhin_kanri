---
name: ts-migration
description: 解析メモをもとに、1画面分を新システム（new/）の TypeScript・JSP・Controller・Resource・DTO に移行する。「SC01 を TS 化して」「解析メモのとおりに実装して」「部品一覧画面を新システムに移して」など、画面の実装を始めるときに使う。解析メモがなければ先に legacy-code-analysis を使う。
---

# TS 移行（1画面分）

## 前提

- 入力は Skill「legacy-code-analysis」の**解析メモ**。なければ先にそれを作る。メモにない処理は実装しない
- 作業は `new/` の中だけ。`legacy/`、Service・DAO・DB は変更しない（CLAUDE.md「4. 守ること」）
- 作業用ブランチで行う（例：`feature/sc01-buhin-list`）。main に直接コミットしない

## 作るファイル（SC01 の例）

| 種類 | 置き場所 | 役割 |
|---|---|---|
| DTO | `new/src/main/java/jp/example/buhin/dto/` | API の入出力。項目名は旧 form の項目名（camelCase）に合わせる |
| Resource | `new/src/main/java/jp/example/buhin/resource/` | `@RestController`。Service を呼んで JSON を返すだけ |
| Controller | `new/src/main/java/jp/example/buhin/controller/` | `@Controller`。JSP を返すだけ |
| JSP | `new/src/main/webapp/WEB-INF/jsp/` | HTML の骨組みだけ。スクリプトレットを書かない。`<script type="module">` で JS を読む |
| TypeScript | `new/frontend/src/` | 旧 JSP の JavaScript とスクリプトレットの表示処理を移す |

URL・HTTP メソッド・JSON の形は、移行設計書の API 一覧に従う。一覧にない API は作らない。

## 手順

1. 解析メモの「処理一覧」を上から順に、「新システムでの置き場所」の列どおりに実装する
2. **各処理の直前に根拠コメントを書く**。解析メモの「根拠」をそのまま使う
   ```ts
   // 根拠: legacy/src/main/webapp/WEB-INF/jsp/buhinList.jsp:31-35
   if (no !== "" && !/^[A-Za-z0-9\-]+$/.test(no)) {
     alert("部品番号は英数字とハイフンで入力してください。");
     buhinNoInput.focus();
     return;
   }
   ```
   ```java
   // 根拠: legacy/src/main/java/jp/example/buhin/form/BuhinListForm.java:73
   ```
3. 旧の仕組みは、次のとおり置き換える（CLAUDE.md「9. 方式の決定事項」）

   | 旧 | 新 |
   |---|---|
   | form クラスの get/set | TypeScript の interface ＋ Java の DTO |
   | JSP のスクリプトレットでの表示 | TypeScript が Resource を fetch して描画 |
   | セッションに保持した検索条件 | `sessionStorage`（キー：`buhinList.cond`） |
   | 完了・警告メッセージ（1回だけ表示） | `sessionStorage`（キー：`flash.complete`、`flash.warn`）に入れ、一覧表示時に読んで削除 |
   | `location.href` での遷移 | 同じ遷移を TypeScript で行う。パラメータ名も同じにする |
   | `HtmlUtil.esc` | DOM には `textContent` で入れる（`innerHTML` に値を直接入れない） |

4. **メッセージ・ラベル・ボタン名は旧と1文字も変えない**。解析メモからコピーする
5. **「古い仕様」もそのまま再現する**。直したくなっても直さず、根拠コメントに「旧の仕様どおり」と書く
6. 画面の見た目は旧の CSS を使う。新旧を見分けるための緑の背景・ヘッダーは CSS の例外として入っているので、画面ごとに色を足さない

## 終わる前の確認（全部満たしてから PR へ）

- [ ] `cd new` → `npx tsc` がエラーなしで終わる
- [ ] 新しく書いた処理すべてに `// 根拠:` コメントがある（解析メモの各行と対応している）
- [ ] 解析メモにない処理を足していない
- [ ] `git status` で、`legacy/` と Service・DAO に変更がない
- [ ] メッセージの文言を解析メモと照合した

確認が終わったら、Skill「migration-test」で新旧比較の確認表を作る。
サーバーの起動（`mvn spring-boot:run`、`mvn jetty:run`）は自分で実行せず、人に依頼する。
