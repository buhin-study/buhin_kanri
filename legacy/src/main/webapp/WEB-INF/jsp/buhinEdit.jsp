<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.Map" %>
<%@ page import="jp.example.buhin.common.CodeName" %>
<%@ page import="jp.example.buhin.common.HtmlUtil" %>
<%@ page import="jp.example.buhin.form.BuhinEditForm" %>
<%
    BuhinEditForm form = (BuhinEditForm) request.getAttribute("form");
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
var changed = false;

/* 入力したら変更ありにする（戻るときの確認用） */
function onChange() {
    changed = true;
}

/* 前後の空白を除く */
function trim(s) {
    return s.replace(/^\s+|\s+$/g, "");
}

/* 半角数字だけで、min 以上 max 以下か */
function isNumberInRange(s, min, max) {
    if (!s.match(/^[0-9]+$/)) {
        return false;
    }
    var n = parseInt(s, 10);
    return n >= min && n <= max;
}

/* 登録ボタン */
function doRegister() {
    if (submitting) {
        return;
    }
    var f = document.forms["editForm"];
    var errors = [];
    var firstError = null;

<% if (form.isNew()) { %>
    // 部品番号：必須、英大文字2桁-数字5桁（小文字は大文字にする）、先頭2文字は部品区分と同じ
    f.buhinNo.value = trim(f.buhinNo.value).toUpperCase();
    if (f.buhinNo.value == "") {
        errors.push("部品番号を入力してください。");
        if (!firstError) firstError = f.buhinNo;
    } else if (!f.buhinNo.value.match(/^[A-Z]{2}-[0-9]{5}$/)) {
        errors.push("部品番号は「英字2文字-数字5桁」（例：EN-10001）で入力してください。");
        if (!firstError) firstError = f.buhinNo;
    } else if (f.kubun.value != "" && f.buhinNo.value.substring(0, 2) != f.kubun.value) {
        errors.push("部品番号の先頭2文字は部品区分（" + f.kubun.value + "）と同じにしてください。");
        if (!firstError) firstError = f.buhinNo;
    }
<% } %>

    // 部品名：必須、50文字以内
    var name = trim(f.buhinName.value);
    if (name == "") {
        errors.push("部品名を入力してください。");
        if (!firstError) firstError = f.buhinName;
    } else if (name.length > 50) {
        errors.push("部品名は50文字以内で入力してください。");
        if (!firstError) firstError = f.buhinName;
    }

    // 部品区分：必須
    if (f.kubun.value == "") {
        errors.push("部品区分を選択してください。");
        if (!firstError) firstError = f.kubun;
    }

    // 対応車種：30文字以内
    if (trim(f.shashu.value).length > 30) {
        errors.push("対応車種は30文字以内で入力してください。");
        if (!firstError) firstError = f.shashu;
    }

    // 保管棚：必須、英字1文字-数字2桁-数字2桁（小文字は大文字にする）
    f.tana.value = trim(f.tana.value).toUpperCase();
    if (f.tana.value == "") {
        errors.push("保管棚を入力してください。");
        if (!firstError) firstError = f.tana;
    } else if (!f.tana.value.match(/^[A-Z]-[0-9]{2}-[0-9]{2}$/)) {
        errors.push("保管棚は「英字1文字-数字2桁-数字2桁」（例：A-01-03）で入力してください。");
        if (!firstError) firstError = f.tana;
    }

    // 単価：必須、1～9,999,999（カンマは取り除く）
    f.tanka.value = trim(f.tanka.value).replace(/,/g, "");
    if (!isNumberInRange(f.tanka.value, 1, 9999999)) {
        errors.push("単価は1～9,999,999の半角数字で入力してください。");
        if (!firstError) firstError = f.tanka;
    }

    // 発注点：必須、0～9999
    f.hacchuTen.value = trim(f.hacchuTen.value);
    if (!isNumberInRange(f.hacchuTen.value, 0, 9999)) {
        errors.push("発注点は0～9999の半角数字で入力してください。");
        if (!firstError) firstError = f.hacchuTen;
    }

    // 備考：200文字以内
    if (f.biko.value.length > 200) {
        errors.push("備考は200文字以内で入力してください。（現在 " + f.biko.value.length + " 文字）");
        if (!firstError) firstError = f.biko;
    }

    if (errors.length > 0) {
        alert(errors.join("\n"));
        firstError.focus();
        return;
    }

<% if (form.isHaibanEditable()) { %>
    // 廃番にする場合は念押し
    if (f.haibanFlg.checked) {
        if (!confirm("廃番にすると、この部品は編集・入出庫できなくなります。よろしいですか？")) {
            return;
        }
    }
<% } %>

    if (!confirm("<%= form.isNew() ? "登録" : "更新" %>します。よろしいですか？")) {
        return;
    }
    submitting = true;
    f.submit();
}

/* 戻るボタン */
function doBack() {
    if (changed) {
        if (!confirm("入力内容は破棄されます。一覧に戻りますか？")) {
            return;
        }
    }
    location.href = "<%= ctx %>/buhinList";
}

/* 部品区分を選んだら、新規の場合は部品番号の先頭2文字を補う */
function onKubunChange() {
    onChange();
<% if (form.isNew()) { %>
    var f = document.forms["editForm"];
    if (f.buhinNo.value == "" && f.kubun.value != "") {
        f.buhinNo.value = f.kubun.value + "-";
        f.buhinNo.focus();
    }
<% } %>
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

<form name="editForm" method="post" action="<%= ctx %>/buhinEdit">
<input type="hidden" name="mode" value="<%= form.getMode() %>">
<input type="hidden" name="buhinId" value="<%= form.getBuhinId() %>">
<input type="hidden" name="zaikoSu" value="<%= form.getZaikoSu() %>">
<table class="input">
  <tr>
    <th>部品番号<% if (form.isNew()) { %><span class="req">*</span><% } %></th>
    <td>
<% if (form.isNew()) { %>
      <input type="text" name="buhinNo" value="<%= HtmlUtil.esc(form.getBuhinNo()) %>" size="10" maxlength="8" onchange="onChange();">
      <span class="hint">例：EN-10001</span>
<% } else { %>
      <%= HtmlUtil.esc(form.getBuhinNo()) %>
      <input type="hidden" name="buhinNo" value="<%= HtmlUtil.esc(form.getBuhinNo()) %>">
<% } %>
    </td>
  </tr>
  <tr>
    <th>部品名<span class="req">*</span></th>
    <td><input type="text" name="buhinName" value="<%= HtmlUtil.esc(form.getBuhinName()) %>" size="50" onchange="onChange();"></td>
  </tr>
  <tr>
    <th>部品区分<span class="req">*</span></th>
    <td>
      <select name="kubun" onchange="onKubunChange();">
        <option value="">（選択してください）</option>
<%
    for (Map.Entry<String, String> e : CodeName.KUBUN.entrySet()) {
%>
        <option value="<%= e.getKey() %>"<%= HtmlUtil.selected(e.getKey(), form.getKubun()) %>><%= e.getValue() %></option>
<%
    }
%>
      </select>
    </td>
  </tr>
  <tr>
    <th>対応車種</th>
    <td><input type="text" name="shashu" value="<%= HtmlUtil.esc(form.getShashu()) %>" size="30" onchange="onChange();"> <span class="hint">例：プリウス、汎用</span></td>
  </tr>
  <tr>
    <th>保管棚<span class="req">*</span></th>
    <td><input type="text" name="tana" value="<%= HtmlUtil.esc(form.getTana()) %>" size="10" maxlength="7" onchange="onChange();"> <span class="hint">例：A-01-03</span></td>
  </tr>
  <tr>
    <th>単価（円）<span class="req">*</span></th>
    <td><input type="text" name="tanka" value="<%= HtmlUtil.esc(form.getTanka()) %>" size="10" maxlength="9" class="num" onchange="onChange();"></td>
  </tr>
  <tr>
    <th>発注点<span class="req">*</span></th>
    <td><input type="text" name="hacchuTen" value="<%= HtmlUtil.esc(form.getHacchuTen()) %>" size="6" maxlength="4" class="num" onchange="onChange();"> <span class="hint">在庫がこの数以下になったら「要発注」</span></td>
  </tr>
<% if (!form.isNew()) { %>
  <tr>
    <th>在庫数</th>
    <td><%= HtmlUtil.num(form.getZaikoSu()) %> <span class="hint">（入庫・出庫で変わります）</span></td>
  </tr>
  <tr>
    <th>廃番</th>
    <td>
<%   if (form.isHaibanEditable()) { %>
      <label><input type="checkbox" name="haibanFlg" value="1"<%= CodeName.HAIBAN_ARI.equals(form.getHaibanFlg()) ? " checked" : "" %> onclick="onChange();"> 廃番にする</label>
<%   } else { %>
      <span class="hint">在庫があるため廃番にできません</span>
<%   } %>
    </td>
  </tr>
<% } %>
  <tr>
    <th>備考</th>
    <td><textarea name="biko" rows="3" cols="50" onchange="onChange();"><%= HtmlUtil.esc(form.getBiko()) %></textarea></td>
  </tr>
</table>
<div class="buttons">
  <input type="button" value="<%= form.isNew() ? "登録" : "更新" %>" onclick="doRegister();">
  <input type="button" value="戻る" onclick="doBack();">
</div>
</form>
</div>
</body>
</html>
