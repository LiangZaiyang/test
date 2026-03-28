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
<title>订单详情</title>
<link href="<%=cssUrl%>bootstrap.min.css" rel="stylesheet">

<link href="<%=cssUrl%>index.css" rel="stylesheet">

<script type="text/javascript" src="<%=jsUrl%>jquery-3.2.1.min.js"></script>
<script type="text/javascript" src="<%=jsUrl%>bootstrap.min.js"></script>
<%@ include file="/commons/queryCondition.jsp" %>
</head>
<body>
	<%@ include file="/commons/header.jsp"%>
	<center>
		<br><br>
		<h4>订单号码: ${order.orderid }</h4>
		<div class="container" style="width: 950px;margin-left: 0px;
			margin-right: 0px;">
			<div class="container" style="width: 950px;margin-left: 0px;
			margin-right: 0px;padding-left: 0px;padding-right: 30px;">
			<table class="table table-striped" width="950">
				<tr>
					<td class="col-md-2 text-center">商品名称</td>
					<td class="col-md-2 text-center">商品数量</td>
					<td class="col-md-2 text-center">价格小计</td>
					<c:if test="${order.type eq '2' }">
					<td class="col-md-2 text-center">操作</td>
					</c:if>
				</tr>
				
				 <c:forEach items = "${orderdetals }" var = "orderdetail">
					 
					
					<tr>
						<td class="col-md-2 text-center " style="text-align: left;" >
							<img src="public/img/${orderdetail.productid }.jpg" height="50px" width="50px;" > <a href="productdetail.do?productid=${orderdetail.productid }" target="_blank">${orderdetail.productname }</a>
						</td>
						<td class="col-md-2 text-center" >
							${orderdetail.number } 
						</td>
						<td class="col-md-2 text-center">￥ <b>${orderdetail.price } </b></td>
						<c:if test="${order.type eq '2' }">
						<td class="col-md-2 text-center">
							<button onclick="showReviewModal(${orderdetail.productid}, '${orderdetail.productname}')" class="btn btn-sm btn-primary">评论</button>
						</td>
						</c:if>
					</tr>
					
					
				 </c:forEach> 
			</table>

<div id="totalMoney" style="font-weight:bold;">总金额：￥    ${order.price}</span> <br>
<c:if test="${order.remark!=null }">
<div id="totalMoney" style="font-weight:bold;">快递单号：    ${order.remark}</span><br>
</c:if>
<c:choose>
	<c:when test="${order.type eq '3' }">
		<div id="totalMoney" style="font-weight:bold;color: #d9534f;">订单已退货</div>
	</c:when>
	<c:when test="${order.type eq '2' }">
		<div id="totalMoney" style="font-weight:bold;">订单已完成！</div>
	</c:when>
</c:choose>
				</div>
</div>
<div class="container">
					<div class="row">
						<div class="col-xs-6 col-md-8"></div>
						<div class="col-xs-12 col-md-4 text-right" style="padding-left:30px;text-align: left;">
						     <c:if test="${order.type eq '1' }">
							<button onclick="takeproduct(orderid='${order.orderid }')" class="btn btn-default" >确认收货</button>
							</c:if>
							<c:if test="${order.type eq '2' }">
							<button onclick="returnorder(orderid='${order.orderid }')" class="btn btn-danger" >申请退货</button>
							</c:if>
							<a href="showorder.do" class="btn btn-default" role="button">返回订单列表</a>
						</div>
						
					</div>		
					
					
			</div>
	
</div>
	</center>
	
	<!-- 评论模态框 -->
    <div class="modal fade" id="reviewModal" tabindex="-1" role="dialog" aria-labelledby="reviewModalLabel">
        <div class="modal-dialog" role="document">
            <div class="modal-content">
                <div class="modal-header">
                    <button type="button" class="close" data-dismiss="modal" aria-label="Close"><span aria-hidden="true">&times;</span></button>
                    <h4 class="modal-title" id="reviewModalLabel">商品评论</h4>
                </div>
                <div class="modal-body">
                    <form id="reviewForm">
                        <input type="hidden" id="reviewProductId" name="productId" value="" />
                        <div class="form-group">
                            <label>商品名称：</label>
                            <p id="reviewProductName" class="form-control-static"></p>
                        </div>
                        <div class="form-group">
                            <label>评分：</label>
                            <div class="rating-group">
                                <input type="radio" name="rating" value="5" id="rating5" checked/>
                                <label for="rating5" class="rating-star">★</label>
                                <input type="radio" name="rating" value="4" id="rating4"/>
                                <label for="rating4" class="rating-star">★</label>
                                <input type="radio" name="rating" value="3" id="rating3"/>
                                <label for="rating3" class="rating-star">★</label>
                                <input type="radio" name="rating" value="2" id="rating2"/>
                                <label for="rating2" class="rating-star">★</label>
                                <input type="radio" name="rating" value="1" id="rating1"/>
                                <label for="rating1" class="rating-star">★</label>
                            </div>
                            <small class="text-muted">点击星星进行评分（1-5星）</small>
                        </div>
                        <div class="form-group">
                            <label for="reviewContent">评论内容：</label>
                            <textarea class="form-control" id="reviewContent" name="content" rows="4" placeholder="请输入您的评论..." required></textarea>
                        </div>
                    </form>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-default" data-dismiss="modal">取消</button>
                    <button type="button" class="btn btn-primary" onclick="submitReview()">提交评论</button>
                </div>
            </div>
        </div>
    </div>

	<%@ include file="/commons/footer.jsp"%>
</body>
<script type="text/javascript">
function takeproduct(orderid){
	var r=confirm("请确认您已收货！确认收货后货款将交给卖家！");
	if (r==true){
		
		$.ajax({
			type : "post",
			url : "takeproduct.do",
			data : {
				"orderid" : orderid
			},
			async : true,
			dataType : 'text',
			success : function(data) {
				alert(data);
				location.reload(true);
			},
			error : function(data) {
				alert("出错！请联系管理员" + data);
				isok = false;
			}
		});}
	}

function returnorder(orderid){
	var r=confirm("确认要退货吗？退货后将退回全部货款，该订单将不计入商家和管理员的销售额。");
	if (r==true){
		$.ajax({
			type : "post",
			url : "returnorder.do",
			data : {
				"orderid" : orderid
			},
			async : true,
			dataType : 'text',
			success : function(data) {
				alert(data);
				location.reload(true);
			},
			error : function(data) {
				alert("出错！请联系管理员" + data);
			}
		});
	}
}

// 显示评论模态框
function showReviewModal(productId, productName) {
    $('#reviewProductId').val(productId);
    $('#reviewProductName').text(productName);
    $('#reviewContent').val('');
    $('#rating5').prop('checked', true);
    $('#reviewModal').modal('show');
}

// 提交评论
function submitReview() {
    var productId = $('#reviewProductId').val();
    var content = $('#reviewContent').val();
    var rating = $('input[name="rating"]:checked').val();
    
    if (!productId) {
        alert('商品ID不能为空！');
        return;
    }
    
    if (!content || content.trim() === '') {
        alert('请输入评论内容！');
        return;
    }
    
    if (!rating) {
        alert('请选择评分！');
        return;
    }
    
    $.ajax({
        type: "POST",
        url: "submitReview.do",
        data: {
            productId: parseInt(productId),
            content: content,
            rating: parseInt(rating)
        },
        dataType: 'json',
        success: function(result) {
            console.log('提交评论返回结果:', result);
            if (result && result.success) {
                alert(result.message || '评论提交成功！');
                $('#reviewModal').modal('hide');
                // 刷新页面以更新评论按钮状态
                location.reload();
            } else {
                alert(result ? (result.message || '评论提交失败！') : '评论提交失败！');
            }
        },
        error: function(xhr, status, error) {
            console.error('提交评论失败:', {
                status: status,
                error: error,
                responseText: xhr.responseText,
                statusCode: xhr.status
            });
            // 尝试解析响应文本
            try {
                var response = JSON.parse(xhr.responseText);
                if (response && response.message) {
                    alert(response.message);
                } else {
                    alert('提交失败，请稍后重试！错误：' + error);
                }
            } catch (e) {
                alert('提交失败，请稍后重试！错误：' + error);
            }
        }
    });
}

</script>
</html>