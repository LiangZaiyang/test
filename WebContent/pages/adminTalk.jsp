<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%
	String jsUrl = request.getContextPath() + "/public/js/";
	String cssUrl = request.getContextPath() + "/public/css/";
	String imgUrl = request.getContextPath() + "/public/img/";
%>
<!DOCTYPE html PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN" "http://www.w3.org/TR/html4/loose.dtd">
<html>
<head>
<meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
<meta http-equiv="X-UA-Compatible" content="IE=edge">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>联系管理员</title>
<link href="<%=cssUrl%>bootstrap.min.css" rel="stylesheet">
<link rel="stylesheet" href="<%=cssUrl%>login.css">
<link rel="stylesheet" href="<%=cssUrl%>amazeui.min.css">
<script src="<%=jsUrl%>login.js"></script>
<link href="<%=cssUrl%>index.css" rel="stylesheet">
<link rel="stylesheet" type="text/css" href="public/css/base.css">
<link rel="stylesheet" type="text/css" href="public/css/home.css">
<script type="text/javascript" src="<%=jsUrl%>jquery-3.2.1.min.js"></script>
<script type="text/javascript" src="<%=jsUrl%>bootstrap.min.js"></script>
<style>
	/* 整体容器样式 */
	.chat-page-container {
		max-width: 1200px;
		margin: 60px auto 0;
		padding: 30px 20px;
		background-color: #f8f9fa;
		min-height: calc(100vh - 100px);
	}
	
	/* 聊天界面样式优化 */
	.chat-container {
		background: #fff;
		border-radius: 12px;
		box-shadow: 0 4px 20px rgba(0,0,0,0.1);
		overflow: hidden;
		display: flex;
		flex-direction: column;
		height: 600px;
	}
	
	.chat-header-bar {
		background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
		padding: 20px 25px;
		color: #fff;
		display: flex;
		justify-content: space-between;
		align-items: center;
	}
	
	.chat-header-info h4 {
		margin: 0 0 5px 0;
		font-size: 18px;
		font-weight: 600;
	}
	
	.chat-header-info p {
		margin: 0;
		font-size: 13px;
		opacity: 0.9;
	}
	
	.chat-messages-area {
		flex: 1;
		overflow-y: auto;
		padding: 20px;
		background: #f5f7fa;
	}
	
	.chat-messages-area::-webkit-scrollbar {
		width: 6px;
	}
	
	.chat-messages-area::-webkit-scrollbar-track {
		background: #f1f1f1;
		border-radius: 3px;
	}
	
	.chat-messages-area::-webkit-scrollbar-thumb {
		background: #888;
		border-radius: 3px;
	}
	
	.chat-messages-area::-webkit-scrollbar-thumb:hover {
		background: #555;
	}
	
	.message-item {
		margin-bottom: 20px;
		display: flex;
		animation: fadeIn 0.3s ease;
	}
	
	@keyframes fadeIn {
		from { opacity: 0; transform: translateY(10px); }
		to { opacity: 1; transform: translateY(0); }
	}
	
	.message-item.user-message {
		justify-content: flex-end;
	}
	
	.message-item.admin-message {
		justify-content: flex-start;
	}
	
	.message-bubble {
		max-width: 70%;
		display: flex;
		align-items: flex-start;
		gap: 10px;
	}
	
	.message-item.user-message .message-bubble {
		flex-direction: row-reverse;
	}
	
	.message-avatar {
		width: 40px;
		height: 40px;
		border-radius: 50%;
		flex-shrink: 0;
		object-fit: cover;
		border: 2px solid #fff;
		box-shadow: 0 2px 4px rgba(0,0,0,0.1);
	}
	
	.message-content-wrapper {
		display: flex;
		flex-direction: column;
		gap: 5px;
	}
	
	.message-content {
		padding: 12px 16px;
		border-radius: 18px;
		word-wrap: break-word;
		line-height: 1.5;
		box-shadow: 0 2px 4px rgba(0,0,0,0.1);
	}
	
	.message-item.user-message .message-content {
		background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
		color: #fff;
		border-bottom-right-radius: 4px;
	}
	
	.message-item.admin-message .message-content {
		background: #fff;
		color: #333;
		border-bottom-left-radius: 4px;
	}
	
	.message-meta {
		font-size: 11px;
		color: #999;
		padding: 0 5px;
	}
	
	.message-time {
		font-size: 11px;
		color: #999;
	}
	
	.chat-input-area {
		padding: 20px;
		background: #fff;
		border-top: 1px solid #e0e0e0;
	}
	
	.chat-input-form {
		display: flex;
		gap: 10px;
		align-items: flex-end;
	}
	
	.chat-textarea {
		flex: 1;
		padding: 12px 16px;
		border: 2px solid #e0e0e0;
		border-radius: 8px;
		resize: none;
		font-size: 14px;
		font-family: inherit;
		transition: border-color 0.3s;
		min-height: 60px;
		max-height: 120px;
	}
	
	.chat-textarea:focus {
		outline: none;
		border-color: #667eea;
	}
	
	.send-btn {
		padding: 12px 30px;
		background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
		color: #fff;
		border: none;
		border-radius: 8px;
		cursor: pointer;
		font-size: 14px;
		font-weight: 500;
		transition: all 0.3s;
		white-space: nowrap;
	}
	
	.send-btn:hover {
		transform: translateY(-2px);
		box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
	}
	
	.send-btn:active {
		transform: translateY(0);
	}
	
	.empty-chat-state {
		text-align: center;
		padding: 40px;
		color: #999;
	}
	
	.empty-chat-state-icon {
		font-size: 48px;
		margin-bottom: 15px;
	}
	
	/* 响应式设计 */
	@media (max-width: 768px) {
		.chat-page-container {
			padding: 15px 10px;
			margin-top: 50px;
		}
		
		.chat-container {
			height: calc(100vh - 200px);
		}
		
		.message-bubble {
			max-width: 85%;
		}
	}
</style>
</head>
<body>
	<%@ include file="../commons/header.jsp" %>
	<div class="chat-page-container">
		<div class="chat-container">
			<!-- 聊天头部 -->
			<div class="chat-header-bar">
				<div class="chat-header-info">
					<h4>管理员</h4>
					<p>正在与管理员聊天中</p>
				</div>
			</div>
			
			<!-- 聊天消息区域 -->
			<div class="chat-messages-area" id="chat-view">
				<c:choose>
					<c:when test="${adminMessages != null && !empty adminMessages}">
						<c:forEach items="${adminMessages}" var="message">
							<c:choose>
								<c:when test="${message.fromid eq loginUser.userid}">
									<!-- 用户发送的消息 -->
									<div class="message-item user-message">
										<div class="message-bubble">
											<img src="<%=imgUrl%>user.jpg" alt="用户头像" class="message-avatar">
											<div class="message-content-wrapper">
												<div class="message-content">
													${message.context}
												</div>
												<div class="message-meta">
													<span class="message-time">
														<fmt:formatDate value="${message.time}" pattern="HH:mm"/>
													</span>
												</div>
											</div>
										</div>
									</div>
								</c:when>
								<c:otherwise>
									<!-- 管理员发送的消息 -->
									<div class="message-item admin-message">
										<div class="message-bubble">
											<img src="<%=imgUrl%>seller.png" alt="管理员头像" class="message-avatar">
											<div class="message-content-wrapper">
												<div class="message-meta">
													<strong>管理员</strong>
												</div>
												<div class="message-content">
													${message.context}
												</div>
												<div class="message-meta">
													<span class="message-time">
														<fmt:formatDate value="${message.time}" pattern="HH:mm"/>
													</span>
												</div>
											</div>
										</div>
									</div>
								</c:otherwise>
							</c:choose>
						</c:forEach>
					</c:when>
					<c:otherwise>
						<div class="empty-chat-state">
							<div class="empty-chat-state-icon">💬</div>
							<p>还没有消息，开始聊天吧！</p>
						</div>
					</c:otherwise>
				</c:choose>
			</div>
			
			<!-- 输入区域 -->
			<div class="chat-input-area">
				<form action="adminTalksend.do" method="post" class="chat-input-form" id="chatForm">
					<input type="hidden" name="fromid" value="${loginUser.userid}">
					<input type="hidden" name="toid" value="${adminId}">
					<textarea 
						class="chat-textarea" 
						id="message" 
						name="context" 
						rows="3"
						placeholder="输入您想发送的消息...（最多500个字符）"
						maxlength="500"
						required></textarea>
					<button class="send-btn" type="submit">
						<span class="glyphicon glyphicon-send" aria-hidden="true"></span>
						发送
					</button>
				</form>
			</div>
		</div>
	</div>
	
	<script>
		// 页面加载后自动滚动到底部
		window.addEventListener('DOMContentLoaded', function() {
			var chatView = document.getElementById('chat-view');
			if (chatView) {
				chatView.scrollTop = chatView.scrollHeight;
			}
		});
		
		// 表单提交后自动滚动到底部
		document.getElementById('chatForm')?.addEventListener('submit', function() {
			setTimeout(function() {
				var chatView = document.getElementById('chat-view');
				if (chatView) {
					chatView.scrollTop = chatView.scrollHeight;
				}
			}, 100);
		});
		
		// 输入框自动调整高度
		var textarea = document.getElementById('message');
		if (textarea) {
			textarea.addEventListener('input', function() {
				this.style.height = 'auto';
				this.style.height = Math.min(this.scrollHeight, 120) + 'px';
			});
		}
	</script>
</body>
</html>
