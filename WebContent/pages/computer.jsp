<%@page import="org.apache.jasper.tagplugins.jstl.core.Param"%>
<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"  %>
<%
	String jsUrl=request.getContextPath()+"/public/js/";
	String cssUrl=request.getContextPath()+"/public/css/";
	String imgUrl=request.getContextPath()+"/public/img/";
%>
<!DOCTYPE html PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN" "http://www.w3.org/TR/html4/loose.dtd">
<html>
<head>
<meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
<title>商品详情  ${product.name } </title>
<link href="<%=cssUrl%>bootstrap.min.css" rel="stylesheet">

<link href="<%=cssUrl%>index.css" rel="stylesheet">
<link rel="stylesheet"
	href="<%=cssUrl %>login.css">
<script
	src="<%=jsUrl %>login.js"></script>	
<script type="text/javascript" src="<%=jsUrl%>jquery-3.2.1.min.js"></script>
<script type="text/javascript" src="<%=jsUrl%>bootstrap.min.js"></script>
<%@ include file="/commons/queryCondition.jsp" %>

</head>

<body>
	<%@ include file="/commons/header.jsp"%>
	
	<center>
		<%--
    显示产品缩略图
    该代码块用于显示指定产品的缩略图图片，图片路径根据产品ID动态生成
--%>
		<div class="thumbnail">
    <img src="public/img/${product.productid}.jpg?t=${System.currentTimeMillis()}"
         style="width:400px;height:400px;"/>
</div>

		<div class="caption" style="width: 500px;">
		<br><br>
		品牌：${product.addr}
		<br><br>
		名称: ${product.name }
		<br><br>
		价格: ￥ ${product.price }
		<br><br>
		商品备注: <c:if test="${ product.type!=null}">
		         <c:if test="${product.type==0}">无货</c:if>
		         <c:if test="${product.type==1}">少量货源</c:if>
		         <c:if test="${product.type==2}">货源充足</c:if>
		         </c:if>
		<br><br>
		<span style="text-indent: 50px;">商品介绍: ${product.context }</span>
		<br><br>
		
		<a href="products.do" class="btn btn-default">继续购物</a>
		<c:if test="${ product.type!=null}">
		         <c:if test="${product.type!=0}">
		<a href="#" onclick="addcart(p='${product.price}',n='${product.name }',i='${product.productid }');" class="btn btn-primary addToCart" role="button"><span class="glyphicon glyphicon-shopping-cart" aria-hidden="true"></span> 加入购物车</a> 
		</c:if></c:if>
		<c:if test="${loginUser!=null }">
		<c:if test="${product.sellerid != null && !empty product.sellerid}">
		<a href="talk.do?sellerid=${product.sellerid}" target="_blank" class="btn btn-primary addToCart"><span class="glyphicon glyphicon-comment" aria-hidden="true"></span> 联系商家</a>
		</c:if>
		<c:if test="${product.sellerid == null || empty product.sellerid}">
		<a href="talk.do" target="_blank" class="btn btn-primary addToCart"><span class="glyphicon glyphicon-comment" aria-hidden="true"></span> 联系商家</a>
		</c:if>
        <button onclick="showProductReviews(${product.productid})" class="btn btn-info"><span class="glyphicon glyphicon-star" aria-hidden="true"></span> 评论</button>
		</c:if>
		</div>
		
        <!-- 商品评论模态框（仅查看） -->
        <div class="modal fade" id="productReviewsModal" tabindex="-1" role="dialog" aria-labelledby="productReviewsModalLabel">
            <div class="modal-dialog modal-lg" role="document">
                <div class="modal-content">
                    <div class="modal-header">
                        <button type="button" class="close" data-dismiss="modal" aria-label="Close"><span aria-hidden="true">&times;</span></button>
                        <h4 class="modal-title" id="productReviewsModalLabel">商品评论</h4>
                    </div>
                    <div class="modal-body">
                        <!-- 评论分类按钮（模态框） -->
                        <div class="review-filter-buttons" style="margin-bottom: 20px;">
                            <button class="btn btn-default btn-sm active" onclick="filterReviewsModal('all', ${product.productid})" id="filterAllModal">全部</button>
                            <button class="btn btn-success btn-sm" onclick="filterReviewsModal('good', ${product.productid})" id="filterGoodModal">好评 (≥3星)</button>
                            <button class="btn btn-danger btn-sm" onclick="filterReviewsModal('bad', ${product.productid})" id="filterBadModal">差评 (<3星)</button>
                        </div>
                        <div id="reviewsContent">
                            <!-- 评论内容将通过AJAX加载 -->
                            <p>加载评论中...</p>
                        </div>
                    </div>
                    <div class="modal-footer">
                        <button type="button" class="btn btn-default" data-dismiss="modal">关闭</button>
                    </div>
                </div>
            </div>
        </div>
        
        <!-- 商品评论区域（页面下方显示，仅查看） -->
        <div class="container" style="margin-top: 50px; margin-bottom: 50px;">
            <div class="row">
                <div class="col-md-12">
                    <h3>商品评论</h3>
                    <hr/>
                    <p class="text-muted">请在订单详情页对已完成的订单进行评论</p>
                    <!-- 评论分类按钮 -->
                    <div class="review-filter-buttons" style="margin-bottom: 20px;">
                        <button class="btn btn-default active" onclick="filterReviews('all', ${product.productid})" id="filterAll">全部</button>
                        <button class="btn btn-success" onclick="filterReviews('good', ${product.productid})" id="filterGood">好评 (≥3星)</button>
                        <button class="btn btn-danger" onclick="filterReviews('bad', ${product.productid})" id="filterBad">差评 (<3星)</button>
                    </div>
                    <!-- 评论列表 -->
                    <div id="reviewsListPage">
                        <p>加载评论中...</p>
                    </div>
                </div>
            </div>
        </div>

	</center>
	<%@ include file="/commons/footer.jsp"%>
</body>
<script type="text/javascript">

function addcart(p,n,i){
	var price =p;
	var productname = n;
	var productid = i;
	$
	.ajax({
		type : "post",
		url : "addcart.do",
		data : {
			"price" : price,
			"productname" : productname,
			"productid" : productid
		},
		async : false,
		dataType : 'text',
		success : function(data) {
			alert(data);
		},
		error : function(data) {
			alert("添加出错！请联系管理员" + data);
		}
	});
	return;
}

// 存储所有评论数据
var allReviewsData = [];

// 加载评论列表
function loadReviews(productId, targetElement, filterType) {
    if (!productId) {
        $(targetElement).html('<p class="text-danger">商品ID无效</p>');
        return;
    }
    
    // 如果filterType未指定，默认为'all'
    filterType = filterType || 'all';
    
    $.ajax({
        type: "GET",
        url: "productReviews.do",
        data: { productId: productId },
        dataType: 'json',
        success: function(result) {
            // 处理返回结果
            var reviews = [];
            if (result.success && result.data) {
                reviews = result.data;
            } else if (Array.isArray(result)) {
                // 兼容直接返回数组的情况
                reviews = result;
            }
            
            // 保存所有评论数据
            allReviewsData = reviews;
            
            // 根据筛选类型过滤评论
            var filteredReviews = filterReviewsByType(reviews, filterType);
            
            // 渲染评论列表
            renderReviews(filteredReviews, reviews, targetElement);
        },
        error: function(xhr, status, error) {
            console.error('加载评论失败:', error);
            $(targetElement).html('<p class="text-danger">加载评论失败，请稍后重试。错误信息：' + error + '</p>');
        }
    });
}

// 根据类型筛选评论
function filterReviewsByType(reviews, filterType) {
    if (filterType === 'all') {
        return reviews;
    } else if (filterType === 'good') {
        // 好评：>=3星
        return reviews.filter(function(review) {
            return (review.rating || 5) >= 3;
        });
    } else if (filterType === 'bad') {
        // 差评：<3星
        return reviews.filter(function(review) {
            return (review.rating || 5) < 3;
        });
    }
    return reviews;
}

// 渲染评论列表
function renderReviews(filteredReviews, allReviews, targetElement) {
    var reviewsHtml = '';
    
    if (allReviews && allReviews.length > 0) {
        // 计算平均评分和评论数量
        var totalRating = 0;
        var reviewCount = allReviews.length;
        var goodCount = 0;
        var badCount = 0;
        
        $.each(allReviews, function(index, review) {
            var rating = review.rating || 5;
            totalRating += rating;
            if (rating >= 3) {
                goodCount++;
            } else {
                badCount++;
            }
        });
        var averageRating = (totalRating / reviewCount).toFixed(1);
        
        // 显示评论统计
        reviewsHtml += '<div class="review-statistics">';
        reviewsHtml += '<span class="average-rating">平均评分：' + averageRating + '分</span>';
        reviewsHtml += '<span class="review-count">（共' + reviewCount + '条评论，';
        reviewsHtml += '<span style="color: green;">好评' + goodCount + '条</span>，';
        reviewsHtml += '<span style="color: red;">差评' + badCount + '条</span>）</span>';
        reviewsHtml += '</div>';
        
        if (filteredReviews && filteredReviews.length > 0) {
            reviewsHtml += '<div class="reviews-list">';
            $.each(filteredReviews, function(index, review) {
                reviewsHtml += '<div class="review-item panel panel-default" style="margin-bottom: 15px;">';
                reviewsHtml += '<div class="panel-heading">';
                reviewsHtml += '<strong>' + (review.user ? review.user.username : (review.userId || '匿名用户')) + '</strong>';
                reviewsHtml += '<span class="pull-right">';

                // 显示星级评分
                var rating = review.rating || 5;
                for (var i = 1; i <= 5; i++) {
                    if (i <= rating) {
                        reviewsHtml += '<span class="glyphicon glyphicon-star" style="color: gold;"></span>';
                    } else {
                        reviewsHtml += '<span class="glyphicon glyphicon-star-empty" style="color: lightgray;"></span>';
                    }
                }

                reviewsHtml += '</span>';
                reviewsHtml += '</div>';
                reviewsHtml += '<div class="panel-body">';
                reviewsHtml += '<p>' + escapeHtml(review.content || '') + '</p>';
                if (review.createTime) {
                    var date = new Date(review.createTime);
                    if (!isNaN(date.getTime())) {
                        // 兼容性处理：padStart方法可能不支持，使用自定义函数
                        function pad(num) {
                            return (num < 10 ? '0' : '') + num;
                        }
                        var dateStr = date.getFullYear() + '-' + 
                                     pad(date.getMonth() + 1) + '-' + 
                                     pad(date.getDate()) + ' ' +
                                     pad(date.getHours()) + ':' + 
                                     pad(date.getMinutes());
                        reviewsHtml += '<small class="text-muted">' + dateStr + '</small>';
                    } else {
                        reviewsHtml += '<small class="text-muted">' + review.createTime + '</small>';
                    }
                }
                reviewsHtml += '</div>';
                reviewsHtml += '</div>';
            });
            reviewsHtml += '</div>';
        } else {
            reviewsHtml += '<p class="text-muted">暂无符合条件的评论</p>';
        }
    } else {
        reviewsHtml += '<div class="review-statistics">';
        reviewsHtml += '<span class="text-muted">暂无评论</span>';
        reviewsHtml += '</div>';
        reviewsHtml += '<p class="text-muted">暂无评论，快来抢沙发吧！</p>';
    }

    $(targetElement).html(reviewsHtml);
}

// 筛选评论（页面）
function filterReviews(filterType, productId) {
    // 更新按钮状态
    $('.review-filter-buttons button').removeClass('active');
    if (filterType === 'all') {
        $('#filterAll').addClass('active');
    } else if (filterType === 'good') {
        $('#filterGood').addClass('active');
    } else if (filterType === 'bad') {
        $('#filterBad').addClass('active');
    }
    
    // 如果有缓存数据，直接筛选；否则重新加载
    if (allReviewsData && allReviewsData.length > 0) {
        var filteredReviews = filterReviewsByType(allReviewsData, filterType);
        renderReviews(filteredReviews, allReviewsData, '#reviewsListPage');
    } else {
        loadReviews(productId, '#reviewsListPage', filterType);
    }
}

// 筛选评论（模态框）
function filterReviewsModal(filterType, productId) {
    // 更新按钮状态
    $('#productReviewsModal .review-filter-buttons button').removeClass('active');
    if (filterType === 'all') {
        $('#filterAllModal').addClass('active');
    } else if (filterType === 'good') {
        $('#filterGoodModal').addClass('active');
    } else if (filterType === 'bad') {
        $('#filterBadModal').addClass('active');
    }
    
    // 如果有缓存数据，直接筛选；否则重新加载
    if (allReviewsData && allReviewsData.length > 0) {
        var filteredReviews = filterReviewsByType(allReviewsData, filterType);
        renderReviews(filteredReviews, allReviewsData, '#reviewsContent');
    } else {
        loadReviews(productId, '#reviewsContent', filterType);
    }
}

// HTML转义函数，防止XSS攻击
function escapeHtml(text) {
    var map = {
        '&': '&amp;',
        '<': '&lt;',
        '>': '&gt;',
        '"': '&quot;',
        "'": '&#039;'
    };
    return text.replace(/[&<>"']/g, function(m) { return map[m]; });
}

// 显示商品评论（模态框，仅查看）
function showProductReviews(productId) {
    $('#productReviewsModal').modal('show');
    // 重置按钮状态
    $('#productReviewsModal .review-filter-buttons button').removeClass('active');
    $('#filterAllModal').addClass('active');
    loadReviews(productId, '#reviewsContent', 'all');
}

// 页面加载时自动加载评论
$(document).ready(function() {
    var productId = ${product.productid};
    if (productId) {
        // 默认显示全部评论
        loadReviews(productId, '#reviewsListPage', 'all');
    } else {
        $('#reviewsListPage').html('<p class="text-danger">无法获取商品ID</p>');
    }
});
</script>
</html>