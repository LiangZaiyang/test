<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"  %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%
	String jsUrl=request.getContextPath()+"/public/js/";
	String cssUrl=request.getContextPath()+"/public/css/";
%>
<!DOCTYPE html>
<html>
<head>
<meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
<title>日销售额统计</title>
<link href="<%=cssUrl%>bootstrap.min.css" rel="stylesheet">
<link href="<%=cssUrl%>index.css" rel="stylesheet">
<script type="text/javascript" src="<%=jsUrl%>jquery-3.2.1.min.js"></script>
<script type="text/javascript" src="<%=jsUrl%>bootstrap.min.js"></script>
<style>
.statistics-container {
    padding: 20px;
}
.statistics-header {
    margin-bottom: 30px;
    padding-bottom: 15px;
    border-bottom: 2px solid #e0e0e0;
}
.statistics-header h2 {
    color: #333;
    margin: 0;
}
.total-amount {
    font-size: 24px;
    color: #f40;
    font-weight: bold;
    margin-top: 10px;
}
.sales-table {
    width: 100%;
    margin-top: 20px;
}
.sales-table th {
    background-color: #f5f5f5;
    padding: 12px;
    text-align: center;
    border: 1px solid #ddd;
}
.sales-table td {
    padding: 12px;
    text-align: center;
    border: 1px solid #ddd;
}
.sales-table tr:nth-child(even) {
    background-color: #f9f9f9;
}
.sales-table tr:hover {
    background-color: #f0f0f0;
}
.amount-cell {
    color: #f40;
    font-weight: bold;
}
.no-data {
    text-align: center;
    padding: 40px;
    color: #999;
}
</style>
</head>
<body>
<div class="statistics-container">
    <div class="statistics-header">
        <h2>${statisticsType}</h2>
        <div class="total-amount">
            总销售额：￥<fmt:formatNumber value="${totalAmount}" pattern="#,##0.00" />
        </div>
    </div>
    
    <c:if test="${salesData != null && !salesData.isEmpty()}">
        <table class="sales-table">
            <thead>
                <tr>
                    <th style="width: 30%;">日期</th>
                    <th style="width: 40%;">销售额（元）</th>
                    <th style="width: 30%;">占比</th>
                </tr>
            </thead>
            <tbody>
                <c:set var="total" value="${totalAmount}" />
                <c:forEach var="entry" items="${salesData}">
                    <tr>
                        <td>${entry.key}</td>
                        <td class="amount-cell">￥<fmt:formatNumber value="${entry.value}" pattern="#,##0.00" /></td>
                        <td>
                            <c:if test="${total > 0}">
                                <c:set var="percentage" value="${(entry.value / total) * 100}" />
                                <fmt:formatNumber value="${percentage}" pattern="0.00" />%
                            </c:if>
                            <c:if test="${total == 0}">
                                0.00%
                            </c:if>
                        </td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </c:if>
    <c:if test="${salesData == null || salesData.isEmpty()}">
        <div class="no-data">
            <p>暂无销售数据</p>
        </div>
    </c:if>
</div>
</body>
</html>

