<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%-- 部品一覧画面（SC01）。HTML の骨組みだけ。表示・検索・チェックは js/buhinList.js（frontend/src/buhinList.ts）で行う --%>
<%-- 根拠: legacy/src/main/webapp/WEB-INF/jsp/buhinList.jsp:13-212 --%>
<!DOCTYPE html>
<html lang="ja">
<head>
<meta charset="UTF-8">
<title>部品一覧 - 自動車部品管理システム</title>
<link rel="stylesheet" href="/css/style.css">
<script type="module" src="/js/buhinList.js"></script>
</head>
<body>
<%-- 「（新システム）」は新旧を見分けるための例外（CLAUDE.md 4-5）。根拠: 旧 buhinList.jsp:100 --%>
<div class="header">自動車部品管理システム（新システム）</div>
<div class="content">
<h1>部品一覧</h1>

<%-- 根拠: 旧 buhinList.jsp:104-109 --%>
<div id="msgComplete" class="msg-complete" hidden></div>
<div id="msgWarn" class="msg-warn" hidden></div>

<%-- 根拠: 旧 buhinList.jsp:111-153 --%>
<form name="listForm" id="listForm">
<table class="cond">
  <tr>
    <th>部品番号</th>
    <td><input type="text" name="condBuhinNo" id="condBuhinNo" value="" size="10" maxlength="8"></td>
    <th>部品名</th>
    <td><input type="text" name="condBuhinName" id="condBuhinName" value="" size="30"></td>
  </tr>
  <tr>
    <th>部品区分</th>
    <td>
      <select name="condKubun" id="condKubun">
        <option value="">（すべて）</option>
      </select>
    </td>
    <th>在庫状態</th>
    <td>
      <select name="condZaikoJotai" id="condZaikoJotai">
      </select>
    </td>
  </tr>
</table>
<div class="buttons">
  <input type="button" value="検索" id="btnSearch">
  <input type="button" value="クリア" id="btnClear">
  <input type="button" value="新規登録" id="btnNew" class="right">
</div>
</form>

<%-- 根拠: 旧 buhinList.jsp:155-157 --%>
<div id="msgInfo" class="msg-info" hidden></div>

<%-- 根拠: 旧 buhinList.jsp:159-209（件数が0件なら件数・一覧を出さない） --%>
<div id="resultArea" hidden>
<div id="countArea" class="count"></div>
<table class="list">
  <tbody id="listBody">
  <tr>
    <th>部品番号</th>
    <th>部品名</th>
    <th>区分</th>
    <th>対応車種</th>
    <th>保管棚</th>
    <th>在庫数</th>
    <th>発注点</th>
    <th>状態</th>
    <th>操作</th>
  </tr>
  </tbody>
</table>
</div>
</div>
</body>
</html>
