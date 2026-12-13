<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.Map" %>
<%@ page import="jp.example.buhin.common.CodeName" %>
<%@ page import="jp.example.buhin.common.HtmlUtil" %>
<%@ page import="jp.example.buhin.form.BuhinListForm" %>
<%@ page import="jp.example.buhin.form.BuhinListRow" %>
<%
    BuhinListForm form = (BuhinListForm) request.getAttribute("form");
    String completeMessage = (String) request.getAttribute("completeMessage");
    String warnMessage = (String) request.getAttribute("warnMessage");
    String ctx = request.getContextPath();
%>
<!DOCTYPE html>
<html lang="ja">
<head>
<meta charset="UTF-8">
<title>部品一覧 - 自動車部品管理システム</title>
<link rel="stylesheet" href="<%= ctx %>/css/style.css">
<script type="text/javascript">
<!--
var submitting = false;

/* 検索ボタン */
function doSearch() {
    if (submitting) {
        return;
    }
    var f = document.forms["listForm"];
    var no = f.condBuhinNo.value;
    // 部品番号は英数字とハイフンのみ（前方一致なので途中まででもよい）
    if (no != "" && !no.match(/^[A-Za-z0-9\-]+$/)) {
        alert("部品番号は英数字とハイフンで入力してください。");
        f.condBuhinNo.focus();
        return;
    }
    if (f.condBuhinName.value.length > 50) {
        alert("部品名は50文字以内で入力してください。");
        f.condBuhinName.focus();
        return;
    }
    f.act.value = "search";
    submitting = true;
    f.submit();
}

/* クリアボタン */
function doClear() {
    if (submitting) {
        return;
    }
    var f = document.forms["listForm"];
    f.act.value = "clear";
    submitting = true;
    f.submit();
}

/* 新規登録ボタン */
function goNew() {
    location.href = "<%= ctx %>/buhinEdit";
}

/* 編集リンク */
function goEdit(buhinId) {
    location.href = "<%= ctx %>/buhinEdit?buhinId=" + buhinId;
}

/* 入庫リンク */
function goNyuko(buhinId) {
    location.href = "<%= ctx %>/nyushukko?mode=nyuko&buhinId=" + buhinId;
}

/* 出庫リンク */
function goShukko(buhinId) {
    location.href = "<%= ctx %>/nyushukko?mode=shukko&buhinId=" + buhinId;
}

/* 「要発注を表示」リンク：状態を要発注にして検索 */
function showYohacchu() {
    var f = document.forms["listForm"];
    f.condBuhinNo.value = "";
    f.condBuhinName.value = "";
    f.condKubun.value = "";
    f.condZaikoJotai.value = "2";
    doSearch();
}

/* 検索条件の入力欄で Enter を押したら検索 */
function onEnter(e) {
    var key = e.keyCode || e.which;
    if (key == 13) {
        doSearch();
        return false;
    }
    return true;
}
// -->
</script>
</head>
<body>
<div class="header">自動車部品管理システム</div>
<div class="content">
<h1>部品一覧</h1>

<% if (completeMessage != null && completeMessage.length() > 0) { %>
<div class="msg-complete"><%= HtmlUtil.esc(completeMessage) %></div>
<% } %>
<% if (warnMessage != null && warnMessage.length() > 0) { %>
<div class="msg-warn"><%= HtmlUtil.esc(warnMessage) %></div>
<% } %>

<form name="listForm" method="post" action="<%= ctx %>/buhinList" onsubmit="return false;">
<input type="hidden" name="act" value="">
<table class="cond">
  <tr>
    <th>部品番号</th>
    <td><input type="text" name="condBuhinNo" value="<%= HtmlUtil.esc(form.getCondBuhinNo()) %>" size="10" maxlength="8" onkeypress="return onEnter(event);"></td>
    <th>部品名</th>
    <td><input type="text" name="condBuhinName" value="<%= HtmlUtil.esc(form.getCondBuhinName()) %>" size="30" onkeypress="return onEnter(event);"></td>
  </tr>
  <tr>
    <th>部品区分</th>
    <td>
      <select name="condKubun">
        <option value="">（すべて）</option>
<%
    for (Map.Entry<String, String> e : CodeName.KUBUN.entrySet()) {
%>
        <option value="<%= e.getKey() %>"<%= HtmlUtil.selected(e.getKey(), form.getCondKubun()) %>><%= e.getValue() %></option>
<%
    }
%>
      </select>
    </td>
    <th>在庫状態</th>
    <td>
      <select name="condZaikoJotai">
<%
    for (Map.Entry<String, String> e : CodeName.ZAIKO_JOTAI_JOKEN.entrySet()) {
%>
        <option value="<%= e.getKey() %>"<%= HtmlUtil.selected(e.getKey(), form.getCondZaikoJotai()) %>><%= e.getValue() %></option>
<%
    }
%>
      </select>
    </td>
  </tr>
</table>
<div class="buttons">
  <input type="button" value="検索" onclick="doSearch();">
  <input type="button" value="クリア" onclick="doClear();">
  <input type="button" value="新規登録" onclick="goNew();" class="right">
</div>
</form>

<% if (form.getMessage().length() > 0) { %>
<div class="msg-info"><%= HtmlUtil.esc(form.getMessage()) %></div>
<% } %>

<% if (form.getCount() > 0) { %>
<div class="count"><%= form.getCount() %> 件
<% if (form.getYohacchuCount() > 0) { %>
  <span class="yohacchu-note">（要発注・在庫切れ <%= form.getYohacchuCount() %> 件
<%   if (!"2".equals(form.getCondZaikoJotai())) { %>
  <a href="javascript:showYohacchu();">要発注を表示</a>
<%   } %>
  ）</span>
<% } %>
</div>
<table class="list">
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
<%
    for (BuhinListRow row : form.getRows()) {
%>
  <tr class="<%= row.getRowClass() %>">
    <td><%= HtmlUtil.esc(row.getBuhinNo()) %></td>
    <td><%= HtmlUtil.esc(row.getBuhinName()) %></td>
    <td><%= HtmlUtil.esc(row.getKubunName()) %></td>
    <td><%= HtmlUtil.esc(row.getShashu()) %></td>
    <td><%= HtmlUtil.esc(row.getTana()) %></td>
    <td class="num"><%= row.getZaikoSu() %></td>
    <td class="num"><%= row.getHacchuTen() %></td>
    <td><%= HtmlUtil.esc(row.getZaikoJotaiName()) %></td>
    <td class="ops">
<% if (row.isCanEdit()) { %>
      <a href="javascript:goEdit(<%= row.getBuhinId() %>);">編集</a>
<% } %>
<% if (row.isCanNyuko()) { %>
      <a href="javascript:goNyuko(<%= row.getBuhinId() %>);">入庫</a>
<% } %>
<% if (row.isCanShukko()) { %>
      <a href="javascript:goShukko(<%= row.getBuhinId() %>);">出庫</a>
<% } %>
    </td>
  </tr>
<%
    }
%>
</table>
<% } %>
</div>
</body>
</html>
