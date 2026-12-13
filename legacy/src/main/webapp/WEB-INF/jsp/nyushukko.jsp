<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="jp.example.buhin.common.HtmlUtil" %>
<%@ page import="jp.example.buhin.form.NyushukkoForm" %>
<%
    NyushukkoForm form = (NyushukkoForm) request.getAttribute("form");
    String ctx = request.getContextPath();
%>
<!DOCTYPE html>
<html lang="ja">
<head>
<meta charset="UTF-8">
<title><%= form.getTitle() %> - 自動車部品管理システム</title>
<link rel="stylesheet" href="<%= ctx %>/css/style.css">
<script type="text/javascript">
<!--
var submitting = false;
var TODAY = "<%= form.getToday() %>";
var ZAIKO_SU = <%= form.getZaikoSu() %>;
var HACCHU_TEN = <%= form.getHacchuTen() %>;
var MAX_SURYO = <%= NyushukkoForm.MAX_SURYO %>;

/* yyyy-MM-dd の正しい日付か */
function isDate(s) {
    if (!s.match(/^[0-9]{4}-[0-9]{2}-[0-9]{2}$/)) {
        return false;
    }
    var y = parseInt(s.substring(0, 4), 10);
    var m = parseInt(s.substring(5, 7), 10);
    var d = parseInt(s.substring(8, 10), 10);
    var dt = new Date(y, m - 1, d);
    return dt.getFullYear() == y && dt.getMonth() == m - 1 && dt.getDate() == d;
}

/* 登録ボタン */
function doRegister() {
    if (submitting) {
        return;
    }
    var f = document.forms["nyushukkoForm"];
    var mode = f.mode.value;
    var label = (mode == "shukko") ? "出庫" : "入庫";

    // 数量：必須、1～9999
    f.suryo.value = f.suryo.value.replace(/^\s+|\s+$/g, "");
    if (!f.suryo.value.match(/^[0-9]+$/) || parseInt(f.suryo.value, 10) < 1 || parseInt(f.suryo.value, 10) > MAX_SURYO) {
        alert("数量は1～" + MAX_SURYO + "の半角数字で入力してください。");
        f.suryo.focus();
        return;
    }
    var suryo = parseInt(f.suryo.value, 10);
    if (mode == "shukko" && suryo > ZAIKO_SU) {
        alert("出庫数量が在庫数（" + ZAIKO_SU + "）を超えています。");
        f.suryo.focus();
        return;
    }

    // 入出庫日：必須、正しい日付、未来日は不可
    if (!isDate(f.nyushukkoBi.value)) {
        alert(label + "日を yyyy-MM-dd 形式の正しい日付で入力してください。");
        f.nyushukkoBi.focus();
        return;
    }
    if (f.nyushukkoBi.value > TODAY) {
        alert(label + "日に未来の日付は入力できません。");
        f.nyushukkoBi.focus();
        return;
    }

    // 相手先：必須、30文字以内
    var aite = f.aitesaki.value.replace(/^\s+|\s+$/g, "");
    var aiteLabel = (mode == "shukko") ? "出庫先" : "仕入先";
    if (aite == "") {
        alert(aiteLabel + "を入力してください。");
        f.aitesaki.focus();
        return;
    }
    if (aite.length > 30) {
        alert(aiteLabel + "は30文字以内で入力してください。");
        f.aitesaki.focus();
        return;
    }

    // 備考：100文字以内
    if (f.biko.value.length > 100) {
        alert("備考は100文字以内で入力してください。");
        f.biko.focus();
        return;
    }

    var msg = label + "を登録します（" + f.buhinNo.value + " × " + suryo + "）。";
    if (mode == "shukko" && ZAIKO_SU - suryo <= HACCHU_TEN) {
        msg += "\n出庫後の在庫（" + (ZAIKO_SU - suryo) + "）が発注点（" + HACCHU_TEN + "）以下になります。";
    }
    if (!confirm(msg + "\nよろしいですか？")) {
        return;
    }
    submitting = true;
    f.submit();
}

/* 戻るボタン */
function doBack() {
    location.href = "<%= ctx %>/buhinList";
}
// -->
</script>
</head>
<body>
<div class="header">自動車部品管理システム</div>
<div class="content">
<h1><%= form.getTitle() %></h1>

<% if (form.getErrorMessage().length() > 0) { %>
<div class="msg-error"><%= HtmlUtil.esc(form.getErrorMessage()) %></div>
<% } %>

<form name="nyushukkoForm" method="post" action="<%= ctx %>/nyushukko">
<input type="hidden" name="mode" value="<%= form.getMode() %>">
<input type="hidden" name="buhinId" value="<%= form.getBuhinId() %>">
<input type="hidden" name="buhinNo" value="<%= HtmlUtil.esc(form.getBuhinNo()) %>">
<input type="hidden" name="hacchuTen" value="<%= form.getHacchuTen() %>">
<table class="input">
  <tr>
    <th>部品</th>
    <td><%= HtmlUtil.esc(form.getBuhinNo()) %>　<%= HtmlUtil.esc(form.getBuhinName()) %>（<%= HtmlUtil.esc(form.getKubunName()) %>）　棚 <%= HtmlUtil.esc(form.getTana()) %></td>
  </tr>
  <tr>
    <th>現在の在庫</th>
    <td><%= HtmlUtil.num(form.getZaikoSu()) %>（発注点 <%= HtmlUtil.num(form.getHacchuTen()) %>）
<% if (form.isShukko() && form.isZaikoHacchuTenIka()) { %>
      <span class="warn">発注点以下です</span>
<% } %>
    </td>
  </tr>
  <tr>
    <th>数量<span class="req">*</span></th>
    <td><input type="text" name="suryo" value="<%= HtmlUtil.esc(form.getSuryo()) %>" size="6" maxlength="4" class="num"></td>
  </tr>
  <tr>
    <th><%= form.isShukko() ? "出庫日" : "入庫日" %><span class="req">*</span></th>
    <td><input type="text" name="nyushukkoBi" value="<%= HtmlUtil.esc(form.getNyushukkoBi()) %>" size="12" maxlength="10"> <span class="hint">yyyy-MM-dd</span></td>
  </tr>
  <tr>
    <th><%= form.getAitesakiLabel() %><span class="req">*</span></th>
    <td><input type="text" name="aitesaki" value="<%= HtmlUtil.esc(form.getAitesaki()) %>" size="30"> <span class="hint"><%= form.isShukko() ? "例：整備工場A" : "例：東和オートパーツ" %></span></td>
  </tr>
  <tr>
    <th>備考</th>
    <td><input type="text" name="biko" value="<%= HtmlUtil.esc(form.getBiko()) %>" size="50"></td>
  </tr>
</table>
<div class="buttons">
  <input type="button" value="<%= form.isShukko() ? "出庫登録" : "入庫登録" %>" onclick="doRegister();">
  <input type="button" value="戻る" onclick="doBack();">
</div>
</form>

<h2>入出庫履歴（直近<%= NyushukkoForm.RIREKI_KENSU %>件）</h2>
<% if (form.getRireki().isEmpty()) { %>
<div class="msg-info">入出庫履歴はありません。</div>
<% } else { %>
<table class="list">
  <tr><th>日付</th><th>区分</th><th>数量</th><th>相手先</th><th>備考</th></tr>
<%   for (String[] r : form.getRireki()) { %>
  <tr>
    <td><%= HtmlUtil.esc(r[0]) %></td>
    <td><%= HtmlUtil.esc(r[1]) %></td>
    <td class="num"><%= HtmlUtil.esc(r[2]) %></td>
    <td><%= HtmlUtil.esc(r[3]) %></td>
    <td><%= HtmlUtil.esc(r[4]) %></td>
  </tr>
<%   } %>
</table>
<% } %>
</div>
</body>
</html>
