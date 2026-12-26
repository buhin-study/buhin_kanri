/**
 * 部品一覧画面（SC01）。
 * 旧 buhinList.jsp のインライン JavaScript・スクリプトレットの表示処理と、
 * 旧 BuhinListForm.search() の表示データ作成を移したもの。
 */
import {
  JOTAI_HAIBAN,
  JOTAI_KIRE,
  JOTAI_YOHACCHU,
  KUBUN,
  ZAIKO_JOTAI_JOKEN,
  kubunName,
  zaikoJotai,
  zaikoJotaiName,
} from "./codeName.js";

// ---- 型 ----

/** 検索条件 */
// 根拠: legacy/src/main/java/jp/example/buhin/form/BuhinListForm.java:24-28
interface BuhinListCond {
  condBuhinNo: string;
  condBuhinName: string;
  condKubun: string;
  condZaikoJotai: string;
}

/** API（GET /api/buhin）の1行。移行設計書「API 一覧」の JSON の形 */
// 根拠: legacy/src/main/java/jp/example/buhin/dao/BuhinDao.java:132-147（Buhin の項目）
interface Buhin {
  buhinId: number;
  buhinNo: string;
  buhinName: string;
  kubun: string;
  shashu: string | null;
  tana: string;
  tanka: number;
  zaikoSu: number;
  hacchuTen: number;
  haibanFlg: string;
}

/** API（GET /api/buhin）の結果 */
// 根拠: legacy/src/main/java/jp/example/buhin/form/BuhinListForm.java:73-74
interface BuhinSearchResult {
  count: number;
  rows: Buhin[];
}

/** 一覧の1行分の表示データ */
// 根拠: legacy/src/main/java/jp/example/buhin/form/BuhinListRow.java:10-29
interface BuhinListRow {
  buhinId: number;
  buhinNo: string;
  buhinName: string;
  kubunName: string;
  shashu: string;
  tana: string;
  zaikoSu: string;
  hacchuTen: string;
  zaikoJotai: string;
  zaikoJotaiName: string;
  rowClass: string;
  canEdit: boolean;
  canNyuko: boolean;
  canShukko: boolean;
}

/** 一覧の表示データ */
// 根拠: legacy/src/main/java/jp/example/buhin/form/BuhinListForm.java:30-35
interface BuhinListView {
  rows: BuhinListRow[];
  count: number;
  yohacchuCount: number;
  message: string;
}

// ---- 定数 ----

// 根拠: legacy/src/main/java/jp/example/buhin/form/BuhinListForm.java:21-22
const MAX_ROWS = 100;

// 根拠: legacy/src/main/java/jp/example/buhin/web/BuhinListServlet.java:23（セッションの代わりに sessionStorage。CLAUDE.md 9）
const COND_KEY = "buhinList.cond";

// 根拠: legacy/src/main/java/jp/example/buhin/web/BuhinListServlet.java:74,79（セッションの代わりに sessionStorage。CLAUDE.md 9）
const FLASH_COMPLETE_KEY = "flash.complete";
const FLASH_WARN_KEY = "flash.warn";

// ---- 画面の要素 ----

function byId<T extends HTMLElement>(id: string): T {
  return document.getElementById(id) as T;
}

const listForm = byId<HTMLFormElement>("listForm");
const condBuhinNo = byId<HTMLInputElement>("condBuhinNo");
const condBuhinName = byId<HTMLInputElement>("condBuhinName");
const condKubun = byId<HTMLSelectElement>("condKubun");
const condZaikoJotai = byId<HTMLSelectElement>("condZaikoJotai");
const msgComplete = byId<HTMLDivElement>("msgComplete");
const msgWarn = byId<HTMLDivElement>("msgWarn");
const msgInfo = byId<HTMLDivElement>("msgInfo");
const resultArea = byId<HTMLDivElement>("resultArea");
const countArea = byId<HTMLDivElement>("countArea");
const listBody = byId<HTMLTableSectionElement>("listBody");

// 根拠: legacy/src/main/webapp/WEB-INF/jsp/buhinList.jsp:21
let submitting = false;

// ---- 共通 ----

/**
 * Java の String.trim() と同じく、前後の U+0020 以下の文字だけを取り除く
 * （JS の trim() は全角スペースも取り除くため使わない）。
 */
// 根拠: legacy/src/main/java/jp/example/buhin/form/BuhinListForm.java:124-126
function trim(s: string | null): string {
  return s === null ? "" : s.replace(/^[\u0000-\u0020]+|[\u0000-\u0020]+$/g, "");
}

/** 数値を3桁区切りにする（例：15800 → 15,800） */
// 根拠: legacy/src/main/java/jp/example/buhin/common/HtmlUtil.java:26-29
function num(n: number): string {
  return n.toLocaleString("ja-JP");
}

/** クリックで処理を呼ぶリンクを作る（旧の href="javascript:…"） */
// 根拠: legacy/src/main/webapp/WEB-INF/jsp/buhinList.jsp:164,195,198,201
function link(text: string, onClick: () => void): HTMLAnchorElement {
  const a = document.createElement("a");
  a.href = "#";
  a.textContent = text;
  a.addEventListener("click", (e) => {
    e.preventDefault();
    onClick();
  });
  return a;
}

// ---- 初期表示 ----

/** プルダウンの選択肢 */
// 根拠: legacy/src/main/webapp/WEB-INF/jsp/buhinList.jsp:123-144
function buildOptions(): void {
  for (const [code, name] of KUBUN) {
    condKubun.add(new Option(name, code));
  }
  for (const [code, name] of ZAIKO_JOTAI_JOKEN) {
    condZaikoJotai.add(new Option(name, code));
  }
}

/** 完了・警告メッセージを1回だけ表示する（読んだら削除する） */
// 根拠: legacy/src/main/java/jp/example/buhin/web/BuhinListServlet.java:72-84、legacy/src/main/webapp/WEB-INF/jsp/buhinList.jsp:104-109
function showFlash(): void {
  const complete = sessionStorage.getItem(FLASH_COMPLETE_KEY);
  if (complete !== null) {
    sessionStorage.removeItem(FLASH_COMPLETE_KEY);
    if (complete.length > 0) {
      msgComplete.textContent = complete;
      msgComplete.hidden = false;
    }
  }
  const warn = sessionStorage.getItem(FLASH_WARN_KEY);
  if (warn !== null) {
    sessionStorage.removeItem(FLASH_WARN_KEY);
    if (warn.length > 0) {
      msgWarn.textContent = warn;
      msgWarn.hidden = false;
    }
  }
}

/** 完了・警告メッセージを消す（旧は検索・クリアの POST では出さない） */
// 根拠: legacy/src/main/java/jp/example/buhin/web/BuhinListServlet.java:48-70（doPost は moveCompleteMessage を呼ばない）
function hideFlash(): void {
  msgComplete.hidden = true;
  msgComplete.textContent = "";
  msgWarn.hidden = true;
  msgWarn.textContent = "";
}

/** 空の検索条件 */
// 根拠: legacy/src/main/java/jp/example/buhin/form/BuhinListForm.java:57-61
function emptyCond(): BuhinListCond {
  return { condBuhinNo: "", condBuhinName: "", condKubun: "", condZaikoJotai: "" };
}

// ---- 検索と描画 ----

/** 検索して表示する */
// 根拠: legacy/src/main/java/jp/example/buhin/form/BuhinListForm.java:69-122
async function search(cond: BuhinListCond): Promise<void> {
  // 部品番号は大文字にそろえる。部品名は前後の空白を取り除く
  // 根拠: legacy/src/main/java/jp/example/buhin/form/BuhinListForm.java:70-71
  const c: BuhinListCond = {
    condBuhinNo: trim(cond.condBuhinNo).toUpperCase(),
    condBuhinName: trim(cond.condBuhinName),
    condKubun: cond.condKubun,
    condZaikoJotai: cond.condZaikoJotai,
  };

  // 根拠: legacy/src/main/java/jp/example/buhin/form/BuhinListForm.java:73
  const params = new URLSearchParams({
    buhinNo: c.condBuhinNo,
    buhinName: c.condBuhinName,
    kubun: c.condKubun,
    zaikoJotai: c.condZaikoJotai,
  });
  const res = await fetch("/api/buhin?" + params.toString());
  if (!res.ok) {
    // 画面には何も出さない（旧はサーバーのエラーページ。BuhinListServlet.java:39-41）
    throw new Error("GET /api/buhin: " + res.status);
  }
  const result = (await res.json()) as BuhinSearchResult;

  const view = buildView(result);
  render(c, view);

  // 検索条件を保持する
  // 根拠: legacy/src/main/java/jp/example/buhin/web/BuhinListServlet.java:42,67
  sessionStorage.setItem(COND_KEY, JSON.stringify(c));
}

/** 表示データを作る */
// 根拠: legacy/src/main/java/jp/example/buhin/form/BuhinListForm.java:74-121
function buildView(result: BuhinSearchResult): BuhinListView {
  // 根拠: legacy/src/main/java/jp/example/buhin/form/BuhinListForm.java:74-75
  const count = result.count;
  let yohacchuCount = 0;
  const rows: BuhinListRow[] = [];

  for (const b of result.rows) {
    // 根拠: legacy/src/main/java/jp/example/buhin/form/BuhinListForm.java:79
    const jotai = zaikoJotai(b.haibanFlg, b.zaikoSu, b.hacchuTen);
    // 要発注・在庫切れの件数は、100件を超えた分も含めて数える（旧の仕様どおり）
    // 根拠: legacy/src/main/java/jp/example/buhin/form/BuhinListForm.java:80-82
    if (JOTAI_YOHACCHU === jotai || JOTAI_KIRE === jotai) {
      yohacchuCount++;
    }
    // 表示は先頭100件まで
    // 根拠: legacy/src/main/java/jp/example/buhin/form/BuhinListForm.java:83-85
    if (rows.length >= MAX_ROWS) {
      continue;
    }

    // 行の色
    // 根拠: legacy/src/main/java/jp/example/buhin/form/BuhinListForm.java:98-106
    let rowClass: string;
    if (JOTAI_YOHACCHU === jotai) {
      rowClass = "row-yohacchu";
    } else if (JOTAI_KIRE === jotai) {
      rowClass = "row-kire";
    } else if (JOTAI_HAIBAN === jotai) {
      rowClass = "row-haiban";
    } else {
      rowClass = "";
    }

    // 根拠: legacy/src/main/java/jp/example/buhin/form/BuhinListForm.java:108
    const haiban = JOTAI_HAIBAN === jotai;

    // 根拠: legacy/src/main/java/jp/example/buhin/form/BuhinListForm.java:86-112
    rows.push({
      buhinId: b.buhinId,
      buhinNo: b.buhinNo,
      buhinName: b.buhinName,
      kubunName: kubunName(b.kubun),
      shashu: b.shashu !== null ? b.shashu : "",
      tana: b.tana,
      zaikoSu: num(b.zaikoSu),
      hacchuTen: num(b.hacchuTen),
      zaikoJotai: jotai,
      zaikoJotaiName: zaikoJotaiName(jotai),
      rowClass: rowClass,
      canEdit: !haiban,
      canNyuko: !haiban,
      canShukko: !haiban && b.zaikoSu > 0,
    });
  }

  // 根拠: legacy/src/main/java/jp/example/buhin/form/BuhinListForm.java:115-121
  let message: string;
  if (count === 0) {
    message = "該当する部品はありません。";
  } else if (count > MAX_ROWS) {
    message = "検索結果が" + MAX_ROWS + "件を超えました。条件を絞り込んでください（先頭" + MAX_ROWS + "件を表示）。";
  } else {
    message = "";
  }

  return { rows, count, yohacchuCount, message };
}

/** 画面に描画する */
function render(cond: BuhinListCond, view: BuhinListView): void {
  // 検索条件を入力欄・プルダウンに戻す（部品番号・部品名は trim・大文字化した後の値）
  // 根拠: legacy/src/main/webapp/WEB-INF/jsp/buhinList.jsp:116,118,128,140
  condBuhinNo.value = cond.condBuhinNo;
  condBuhinName.value = cond.condBuhinName;
  condKubun.value = cond.condKubun;
  condZaikoJotai.value = cond.condZaikoJotai;

  // 根拠: legacy/src/main/webapp/WEB-INF/jsp/buhinList.jsp:155-157
  msgInfo.textContent = view.message;
  msgInfo.hidden = view.message.length === 0;

  // 件数が0件なら件数・一覧を出さない
  // 根拠: legacy/src/main/webapp/WEB-INF/jsp/buhinList.jsp:159,209
  resultArea.hidden = !(view.count > 0);

  // 件数と、要発注・在庫切れの注意表示
  // 根拠: legacy/src/main/webapp/WEB-INF/jsp/buhinList.jsp:160-168
  countArea.replaceChildren(view.count + " 件");
  if (view.yohacchuCount > 0) {
    const note = document.createElement("span");
    note.className = "yohacchu-note";
    note.append("（要発注・在庫切れ " + view.yohacchuCount + " 件 ");
    // 在庫状態が「要発注」で検索したときは「要発注を表示」を出さない
    // 根拠: legacy/src/main/webapp/WEB-INF/jsp/buhinList.jsp:163-165
    if ("2" !== cond.condZaikoJotai) {
      note.append(link("要発注を表示", showYohacchu), " ");
    }
    note.append("）");
    countArea.append(" ", note);
  }

  // 一覧の行（見出し行は残す）
  // 根拠: legacy/src/main/webapp/WEB-INF/jsp/buhinList.jsp:181-207
  while (listBody.rows.length > 1) {
    listBody.deleteRow(1);
  }
  for (const row of view.rows) {
    const tr = listBody.insertRow();
    tr.className = row.rowClass;
    // 根拠: legacy/src/main/webapp/WEB-INF/jsp/buhinList.jsp:185-192
    addCell(tr, row.buhinNo, "");
    addCell(tr, row.buhinName, "");
    addCell(tr, row.kubunName, "");
    addCell(tr, row.shashu, "");
    addCell(tr, row.tana, "");
    addCell(tr, row.zaikoSu, "num");
    addCell(tr, row.hacchuTen, "num");
    addCell(tr, row.zaikoJotaiName, "");

    // 操作リンクの出し分け
    // 根拠: legacy/src/main/webapp/WEB-INF/jsp/buhinList.jsp:193-203
    const ops = tr.insertCell();
    ops.className = "ops";
    if (row.canEdit) {
      ops.append(link("編集", () => goEdit(row.buhinId)), " ");
    }
    if (row.canNyuko) {
      ops.append(link("入庫", () => goNyuko(row.buhinId)), " ");
    }
    if (row.canShukko) {
      ops.append(link("出庫", () => goShukko(row.buhinId)), " ");
    }
  }
}

/** セルを1つ足す。値は textContent で入れる（旧の HtmlUtil.esc の代わり） */
// 根拠: legacy/src/main/webapp/WEB-INF/jsp/buhinList.jsp:185-192
function addCell(tr: HTMLTableRowElement, text: string, className: string): void {
  const td = tr.insertCell();
  if (className !== "") {
    td.className = className;
  }
  td.textContent = text;
}

/** 検索を実行し、終わったら二重送信のフラグを戻す（旧は送信後に画面を読み直すので戻っていた） */
// 根拠: legacy/src/main/webapp/WEB-INF/jsp/buhinList.jsp:42-43,53-54
async function runSearch(cond: BuhinListCond): Promise<void> {
  submitting = true;
  hideFlash();
  await search(cond);
  submitting = false;
}

// ---- ボタン・リンク ----

/** 検索ボタン */
// 根拠: legacy/src/main/webapp/WEB-INF/jsp/buhinList.jsp:23-44
function doSearch(): void {
  if (submitting) {
    return;
  }
  const no = condBuhinNo.value;
  // 部品番号は英数字とハイフンのみ（前方一致なので途中まででもよい）
  // 根拠: legacy/src/main/webapp/WEB-INF/jsp/buhinList.jsp:30-35
  if (no !== "" && !/^[A-Za-z0-9\-]+$/.test(no)) {
    alert("部品番号は英数字とハイフンで入力してください。");
    condBuhinNo.focus();
    return;
  }
  // 根拠: legacy/src/main/webapp/WEB-INF/jsp/buhinList.jsp:36-40（trim 前の長さで判定。旧の仕様どおり）
  if (condBuhinName.value.length > 50) {
    alert("部品名は50文字以内で入力してください。");
    condBuhinName.focus();
    return;
  }
  // 根拠: legacy/src/main/java/jp/example/buhin/web/BuhinListServlet.java:58-62
  void runSearch({
    condBuhinNo: condBuhinNo.value,
    condBuhinName: condBuhinName.value,
    condKubun: condKubun.value,
    condZaikoJotai: condZaikoJotai.value,
  });
}

/** クリアボタン：条件を空にして検索する */
// 根拠: legacy/src/main/webapp/WEB-INF/jsp/buhinList.jsp:46-55、legacy/src/main/java/jp/example/buhin/web/BuhinListServlet.java:55-56
function doClear(): void {
  if (submitting) {
    return;
  }
  void runSearch(emptyCond());
}

/** 新規登録ボタン */
// 根拠: legacy/src/main/webapp/WEB-INF/jsp/buhinList.jsp:57-60
function goNew(): void {
  location.href = "/buhinEdit";
}

/** 編集リンク */
// 根拠: legacy/src/main/webapp/WEB-INF/jsp/buhinList.jsp:62-65
function goEdit(buhinId: number): void {
  location.href = "/buhinEdit?buhinId=" + buhinId;
}

/** 入庫リンク */
// 根拠: legacy/src/main/webapp/WEB-INF/jsp/buhinList.jsp:67-70
function goNyuko(buhinId: number): void {
  location.href = "/nyushukko?mode=nyuko&buhinId=" + buhinId;
}

/** 出庫リンク */
// 根拠: legacy/src/main/webapp/WEB-INF/jsp/buhinList.jsp:72-75
function goShukko(buhinId: number): void {
  location.href = "/nyushukko?mode=shukko&buhinId=" + buhinId;
}

/** 「要発注を表示」リンク：状態を要発注にして検索（在庫切れは出ない。旧の仕様どおり） */
// 根拠: legacy/src/main/webapp/WEB-INF/jsp/buhinList.jsp:77-85
function showYohacchu(): void {
  condBuhinNo.value = "";
  condBuhinName.value = "";
  condKubun.value = "";
  condZaikoJotai.value = "2";
  doSearch();
}

/** 検索条件の入力欄で Enter を押したら検索 */
// 根拠: legacy/src/main/webapp/WEB-INF/jsp/buhinList.jsp:87-95
function onEnter(e: KeyboardEvent): void {
  if (e.key === "Enter") {
    doSearch();
    e.preventDefault();
  }
}

// ---- 起動 ----

/** 画面を開いたとき */
// 根拠: legacy/src/main/java/jp/example/buhin/web/BuhinListServlet.java:28-46
function init(): void {
  buildOptions();

  // 根拠: legacy/src/main/webapp/WEB-INF/jsp/buhinList.jsp:111（onsubmit="return false;"）
  listForm.addEventListener("submit", (e) => e.preventDefault());
  // 根拠: legacy/src/main/webapp/WEB-INF/jsp/buhinList.jsp:116,118（onkeypress）
  condBuhinNo.addEventListener("keypress", onEnter);
  condBuhinName.addEventListener("keypress", onEnter);
  // 根拠: legacy/src/main/webapp/WEB-INF/jsp/buhinList.jsp:149-151
  byId<HTMLInputElement>("btnSearch").addEventListener("click", doSearch);
  byId<HTMLInputElement>("btnClear").addEventListener("click", doClear);
  byId<HTMLInputElement>("btnNew").addEventListener("click", goNew);

  // 根拠: legacy/src/main/java/jp/example/buhin/web/BuhinListServlet.java:43
  showFlash();

  // 前回の検索条件があれば同じ条件で再検索、なければ条件を空にして検索
  // 根拠: legacy/src/main/java/jp/example/buhin/web/BuhinListServlet.java:31-38
  const saved = sessionStorage.getItem(COND_KEY);
  const cond = saved !== null ? (JSON.parse(saved) as BuhinListCond) : emptyCond();
  void search(cond);
}

init();
