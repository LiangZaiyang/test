<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"  %>
<!DOCTYPE html PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN" "http://www.w3.org/TR/html4/loose.dtd">

<nav class="navbar navbar-default navbar-static-top">
<%--	登陆弹窗--%>
<div id="dengluinput"
	style="position: fixed; background: rgb(255, 255, 255) none repeat scroll 0% 0%; z-index: 100000; width: 360px; left: 50%; top: 50%; margin: -218px 0px 0px -180px; box-shadow: 0px 0px 3px rgba(0, 0, 0, 0.25); display: none;">

	<div
		style="font-size: 16px; line-height: 49px; height: 49px; color: #787d82; border-bottom: 1px solid #d0d6d9;">

		<span id="denglu" onclick="denglu()"
			style="border-bottom: 1px solid #f01400; color: #f01400; float: left; width: 80px; text-align: center; height: 49px; line-height: 49px; cursor: pointer; padding: 0 20px;">登录</span>

		<span id="zhuce" onclick="zhuce()"
			style="border-bottom: 1px solid #d0d6d9; color: #f01400; float: left; width: 80px; text-align: center; height: 49px; line-height: 49px; cursor: pointer; padding: 0 20px;">注册</span>

		<span style="float: right; cursor: pointer; padding-right: 20px"
			onclick="guanbi()"> X </span>

	</div>
	<div style="padding: 30px 30px;">
		<form id="form1" action="login.do" method="post">
			<label for="username">用户名</label> <input class="denglu-input"
				id="username" type="text" name="username"><br> <label
				for="password">密码</label> <input class="denglu-input" id="password"
				type="password" name="password"><br> <label
				id="labeladdr" for="addr"><br></label>
				<br/> <label id="labelphone"
				for="phone"></label><br> <a id="registseller" href="regist.jsp"></a><span id="tishi"></span><br>
		</form>
<%--提交按钮--%>
		<button id="tijiao" onclick="quickpasswordchat()" type="button"
			style="color: #fff; margin-top: 20px; border-color: #c20a0a; width: 90%; height: 50px; background: #c20a0a;">登录</button>

	</div>
</div>
	      <div class="container" style="display: flex; align-items: center; flex-wrap: nowrap;">
		        <div class="navbar-header" style="flex-shrink: 0; margin-right: 20px;">
		          <button type="button" class="navbar-toggle collapsed" data-toggle="collapse" data-target="#navbar" aria-expanded="false" aria-controls="navbar" style="margin-top: 0; margin-bottom: 0;">
		            <span class="sr-only">Toggle navigation</span>
		            <span class="icon-bar"></span>
		            <span class="icon-bar"></span>
		            <span class="icon-bar"></span>
		          </button>
		          <a class="navbar-brand" href="index.do" style="padding: 8px 15px; height: auto;">
		          	<img src="public/img/logo1.jpg" alt="logo" style="border: 0; vertical-align: middle; width: 40px; height: 35px; display: inline-block;">
		          </a>
		        </div>
		        <div id="navbar" class="navbar-collapse collapse" style="display: flex !important; flex: 1; align-items: center; justify-content: space-between;">
		          <ul class="nav navbar-nav" style="display: flex; flex-direction: row; margin: 0; flex-shrink: 0;">
		            <li style="float: none;"><a href="index.do">首页</a></li>
		            <li style="float: none;"><a href="products.do">所有商品</a></li>
		            <li style="float: none;"><a href="productsucah.do?name=手串">手串</a></li>
		            <li style="float: none;"><a href="productsucah.do?name=家具">家具</a></li>
		            <li style="float: none;"><a href="productsucah.do?name=摆件">摆件</a></li>
		            <li style="float: none;"><a href="productsucah.do?name=挂件">挂件</a></li>
		            <li style="float: none;"><a href="productsucah.do?name=雕像">雕像</a></li>
		            <li style="float: none;"><a href="productsucah.do?name=纪念品">纪念品</a></li>
		          </ul>
		          <!-- 搜索框 -->
		          <div class="navbar-search" style="flex: 1; max-width: 500px; margin: 0 20px; display: flex; align-items: center;">
		          	<form action="productsucah.do" method="post" class="form-inline" style="width: 100%; margin: 0; display: flex;">
		          		<div class="input-group" style="width: 100%; display: flex; align-items: stretch;">
		          			<div class="input-group-addon" style="flex-shrink: 0; display: flex; align-items: center;">搜索商品</div>
		          			<input type="text" class="form-control" name="name" value="${name }" placeholder="请输入商品名称..." style="flex: 1; min-width: 0; height: 34px;"/>
		          			<span class="input-group-btn" style="flex-shrink: 0; display: flex; align-items: stretch;">
		          				<button type="submit" class="btn btn-primary searchBtn" style="margin-left: 0; height: 34px; padding: 6px 12px; border-radius: 0 4px 4px 0; line-height: 1.42857143;"><span class="glyphicon glyphicon-search" aria-hidden="true"></span></button>
		          			</span>
		          		</div>
		          	</form>
		          </div>
		          <ul class="nav navbar-nav navbar-right" style="display: flex; flex-direction: row; margin: 0; flex-shrink: 0;">
		          <c:if test="${loginUser!=null }">
      				<li role="presentation" style="float: none;"><a href="cart.do" style="padding: 15px 10px;"><span class="glyphicon glyphicon-shopping-cart" aria-hidden="true"></span>&nbsp;购物车&nbsp;<span id="huowugeshu" class="badge" style="background-color: red;">${cartnumber }</span></a></li>
        		  </c:if>
        		  <c:if test="${loginUser!=null }">
      				<li role="presentation" style="float: none;"><a href="#" onclick="openChatWindow(); return false;" style="color: #5cb85c; padding: 15px 10px;"><span class="glyphicon glyphicon-comment" aria-hidden="true"></span>&nbsp;AI助手</a></li>
        		  </c:if>
	       	 		<li class="dropdown" style="float: none;">
		          		<c:if test="${loginUser!=null}">
		          		<a name="top" href="#" class="dropdown-toggle" data-toggle="dropdown" role="button" aria-haspopup="true" aria-expanded="false" style="padding: 15px 10px; display: flex; align-items: center;">
                            <c:choose>
                                <c:when test="${loginUser.avatar != null && loginUser.avatar != ''}">
                                    <img src="${loginUser.avatar}" alt="Avatar" style="width: 20px; height: 20px; border-radius: 50%; margin-right: 5px; flex-shrink: 0;">
                                </c:when>
                                <c:otherwise>
                                    <span class="glyphicon glyphicon-user" aria-hidden="true" style="margin-right: 5px;"></span>
                                </c:otherwise>
                            </c:choose>
		          		<span style="white-space: nowrap;">${loginUser.username}</span><c:if test="isnew"><span class="badge" style="background-color: red; margin-left: 3px;">new</span></c:if><span class="caret" style="margin-left: 5px;"></span></a>
		          		<ul class="dropdown-menu">
				            <li><a href="info.do?type=0">我的账号</a></li>
				            <li><a href="info.do?type=1">修改密码</a></li>
				            <li><a href="info.do?type=2">我的订单</a></li>
				            <li><a href="talk.do" target="_blank">我的消息<c:if test="isnew"><span class="badge" style="background-color: red;">new</span></c:if></a></li>
				            <li><a href="talkAdmin.do" target="_blank"><span class="glyphicon glyphicon-headphones" aria-hidden="true"></span> 联系管理员</a></li>
				            <li role="separator" class="divider"></li>
				            <li><a href="logout.do">退出</a></li>
		          		</ul>
		          		</c:if>
		          		<c:if test="${loginUser==null}">
		          		<a href="#" name="top" onclick="showdenglu()" class="dropdown-toggle" data-toggle="dropdown" role="button" aria-haspopup="true" aria-expanded="false" style="padding: 15px 10px;">
		          		登录|注册
		          		</a>
		          		</c:if>
	        		</li>
      			  </ul>
		        </div><!--/.nav-collapse -->
	      </div>
    	</nav>
    	
    	<!-- 聊天窗口 -->
    	<c:if test="${loginUser!=null }">
    	<div id="chatWindow" class="chat-container" style="position: fixed; bottom: 20px; right: 20px; width: 400px; height: 600px; background: white; border-radius: 10px; box-shadow: 0 4px 20px rgba(0,0,0,0.3); display: none; flex-direction: column; z-index: 10000;">
		    <div class="chat-header" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; padding: 15px; border-radius: 10px 10px 0 0; display: flex; justify-content: space-between; align-items: center;">
		        <h4 style="margin: 0; font-size: 16px;">🤖 创业大模型助手</h4>
		        <button class="chat-close" onclick="closeChatWindow()" style="background: none; border: none; color: white; font-size: 20px; cursor: pointer; padding: 0; width: 25px; height: 25px;">×</button>
		    </div>
		    <div class="chat-messages" id="chatMessages" style="flex: 1; overflow-y: auto; padding: 15px; background: #f5f5f5;">
		        <div class="message assistant" style="margin-bottom: 15px; display: flex; flex-direction: column; align-items: flex-start;">
		            <div class="message-content" style="max-width: 75%; padding: 10px 15px; border-radius: 18px; word-wrap: break-word; background: white; color: #333; box-shadow: 0 2px 5px rgba(0,0,0,0.1);">
		                您好！我是创业大模型助手，可以帮您：
		                <br>• 了解传统木雕文化
		                <br>• 推荐适合的商品
		                <br>• 解答购物疑问
		                <br>• 提供购买建议
		                <br><br>有什么可以帮您的吗？
		            </div>
		            <div class="message-time" style="font-size: 11px; color: #999; margin-top: 5px; padding: 0 5px;">刚刚</div>
		        </div>
		    </div>
		    <div class="chat-input-container" style="padding: 15px; background: white; border-top: 1px solid #e0e0e0; border-radius: 0 0 10px 10px;">
		        <div class="chat-input-wrapper" style="display: flex; gap: 10px;">
		            <input type="text" class="chat-input" id="chatInput" placeholder="输入您的问题..." onkeypress="handleChatKeyPress(event)" style="flex: 1; padding: 10px 15px; border: 1px solid #ddd; border-radius: 20px; outline: none; font-size: 14px;">
		            <button class="chat-send-btn" id="sendBtn" onclick="sendChatMessage()" style="padding: 10px 20px; background: #667eea; color: white; border: none; border-radius: 20px; cursor: pointer; font-size: 14px; transition: background 0.3s;">发送</button>
		        </div>
		    </div>
		</div>
		</c:if>
		
		<style>
		.chat-container .message {
		    margin-bottom: 15px;
		    display: flex;
		    flex-direction: column;
		}
		.chat-container .message.user {
		    align-items: flex-end;
		}
		.chat-container .message.assistant {
		    align-items: flex-start;
		}
		.chat-container .message-content {
		    max-width: 75%;
		    padding: 10px 15px;
		    border-radius: 18px;
		    word-wrap: break-word;
		}
		.chat-container .message.user .message-content {
		    background: #667eea;
		    color: white;
		}
		.chat-container .message.assistant .message-content {
		    background: white;
		    color: #333;
		    box-shadow: 0 2px 5px rgba(0,0,0,0.1);
		}
		.chat-container .message-time {
		    font-size: 11px;
		    color: #999;
		    margin-top: 5px;
		    padding: 0 5px;
		}
		.chat-container .product-recommendation {
		    margin-top: 10px;
		    padding: 10px;
		    background: #fff3cd;
		    border-left: 4px solid #ffc107;
		    border-radius: 5px;
		}
		.chat-container .product-item {
		    display: flex;
		    align-items: center;
		    padding: 8px;
		    margin: 5px 0;
		    background: white;
		    border-radius: 5px;
		    cursor: pointer;
		    transition: all 0.3s;
		}
		.chat-container .product-item:hover {
		    background: #f0f0f0;
		    transform: translateX(5px);
		}
		.chat-container .product-item img {
		    width: 50px;
		    height: 50px;
		    object-fit: cover;
		    border-radius: 5px;
		    margin-right: 10px;
		}
		.chat-container .product-info {
		    flex: 1;
		}
		.chat-container .product-name {
		    font-weight: bold;
		    color: #333;
		    margin-bottom: 3px;
		}
		.chat-container .product-price {
		    color: #e74c3c;
		    font-size: 14px;
		}
		.chat-container .chat-send-btn:hover {
		    background: #5568d3;
		}
		.chat-container .chat-send-btn:disabled {
		    background: #ccc;
		    cursor: not-allowed;
		}
		.chat-container .chat-input:focus {
		    border-color: #667eea;
		}
		@keyframes spin {
		    0% { transform: rotate(0deg); }
		    100% { transform: rotate(360deg); }
		}
		.chat-container .loading {
		    display: inline-block;
		    width: 20px;
		    height: 20px;
		    border: 3px solid #f3f3f3;
		    border-top: 3px solid #667eea;
		    border-radius: 50%;
		    animation: spin 1s linear infinite;
		}
		</style>
		
		<style>
		/* 导航栏单行布局优化 */
		.navbar {
			min-height: 50px;
		}
		.navbar .container {
			display: flex;
			align-items: center;
			flex-wrap: nowrap;
		}
		.navbar-nav {
			display: flex;
			flex-direction: row;
		}
		.navbar-nav > li {
			float: none;
		}
		.navbar-nav > li > a {
			padding: 15px 12px;
			line-height: 20px;
		}
		.navbar-search {
			flex: 1;
			max-width: 500px;
			margin: 0 20px;
		}
		.navbar-search .form-inline {
			width: 100%;
			margin: 0;
		}
		.navbar-search .input-group {
			width: 100%;
			display: flex;
		}
		.navbar-search .form-control {
			flex: 1;
			min-width: 0;
			height: 34px;
		}
		.navbar-search .input-group-btn {
			display: flex;
			align-items: stretch;
		}
		.navbar-search .searchBtn {
			height: 34px;
			padding: 6px 12px;
			border-radius: 0 4px 4px 0;
			line-height: 1.42857143;
			margin-left: 0;
		}
		.navbar-search .input-group-addon {
			display: flex;
			align-items: center;
		}
		.navbar-right {
			display: flex;
			flex-direction: row;
			margin: 0;
		}
		.navbar-right > li {
			float: none;
		}
		/* 响应式处理 */
		@media (max-width: 768px) {
			.navbar .container {
				flex-wrap: wrap;
			}
			.navbar-search {
				order: 3;
				width: 100%;
				margin: 10px 0 0 0;
				max-width: 100%;
			}
		}
		</style>
		
		<script>
		function openChatWindow() {
		    var chatWindow = document.getElementById('chatWindow');
		    if (chatWindow) {
		        chatWindow.style.display = 'flex';
		        var chatInput = document.getElementById('chatInput');
		        if (chatInput) {
		            chatInput.focus();
		        }
		    }
		}
		
		function closeChatWindow() {
		    var chatWindow = document.getElementById('chatWindow');
		    if (chatWindow) {
		        chatWindow.style.display = 'none';
		    }
		}
		
		function handleChatKeyPress(event) {
		    if (event.key === 'Enter') {
		        sendChatMessage();
		    }
		}
		
		function sendChatMessage() {
		    var input = document.getElementById('chatInput');
		    var message = input.value.trim();
		    
		    if (!message) {
		        return;
		    }
		    
		    // 添加用户消息
		    addChatMessage('user', message);
		    input.value = '';
		    
		    // 禁用发送按钮
		    var sendBtn = document.getElementById('sendBtn');
		    sendBtn.disabled = true;
		    sendBtn.innerHTML = '<span class="loading"></span>';
		    
		    // 发送请求到后端
		    var xhr = new XMLHttpRequest();
		    xhr.open('POST', 'chat.do', true);
		    xhr.setRequestHeader('Content-Type', 'application/x-www-form-urlencoded');
		    xhr.onreadystatechange = function() {
		        if (xhr.readyState === 4) {
		            sendBtn.disabled = false;
		            sendBtn.innerHTML = '发送';
		            
		            if (xhr.status === 200) {
		                try {
		                    var data = JSON.parse(xhr.responseText);
		                    if (data.success) {
		                        addChatMessage('assistant', data.response);
		                        
		                        // 如果有商品推荐，显示推荐
		                        if (data.products && data.products.length > 0) {
		                            showProductRecommendations(data.products);
		                        }
		                    } else {
		                        addChatMessage('assistant', '抱歉，我遇到了一些问题，请稍后再试。');
		                    }
		                } catch (e) {
		                    addChatMessage('assistant', '响应解析错误，请稍后再试。');
		                }
		            } else {
		                addChatMessage('assistant', '网络错误，请检查网络连接。');
		            }
		        }
		    };
		    xhr.send('message=' + encodeURIComponent(message));
		}
		
		function addChatMessage(type, content) {
		    var messagesDiv = document.getElementById('chatMessages');
		    if (!messagesDiv) return;
		    
		    var messageDiv = document.createElement('div');
		    messageDiv.className = 'message ' + type;
		    messageDiv.style.marginBottom = '15px';
		    messageDiv.style.display = 'flex';
		    messageDiv.style.flexDirection = 'column';
		    messageDiv.style.alignItems = type === 'user' ? 'flex-end' : 'flex-start';
		    
		    var contentDiv = document.createElement('div');
		    contentDiv.className = 'message-content';
		    contentDiv.innerHTML = content.replace(/\n/g, '<br>');
		    
		    var timeDiv = document.createElement('div');
		    timeDiv.className = 'message-time';
		    timeDiv.textContent = getCurrentTime();
		    
		    messageDiv.appendChild(contentDiv);
		    messageDiv.appendChild(timeDiv);
		    messagesDiv.appendChild(messageDiv);
		    
		    // 滚动到底部
		    messagesDiv.scrollTop = messagesDiv.scrollHeight;
		}
		
		function showProductRecommendations(products) {
		    var messagesDiv = document.getElementById('chatMessages');
		    if (!messagesDiv) return;
		    
		    var recommendationDiv = document.createElement('div');
		    recommendationDiv.className = 'product-recommendation';
		    
		    var title = document.createElement('div');
		    title.style.fontWeight = 'bold';
		    title.style.marginBottom = '10px';
		    title.textContent = '为您推荐以下商品：';
		    recommendationDiv.appendChild(title);
		    
		    products.forEach(function(product) {
		        var productItem = document.createElement('div');
		        productItem.className = 'product-item';
		        productItem.onclick = function() {
		            window.location.href = 'productdetail.do?productid=' + product.productid;
		        };
		        
		        var img = document.createElement('img');
		        img.src = 'public/img/' + product.productid + '.jpg';
		        img.onerror = function() {
		            this.src = 'public/img/logo1.jpg';
		        };
		        
		        var info = document.createElement('div');
		        info.className = 'product-info';
		        
		        var name = document.createElement('div');
		        name.className = 'product-name';
		        name.textContent = product.name;
		        
		        var price = document.createElement('div');
		        price.className = 'product-price';
		        price.textContent = '￥' + product.price;
		        
		        info.appendChild(name);
		        info.appendChild(price);
		        
		        productItem.appendChild(img);
		        productItem.appendChild(info);
		        recommendationDiv.appendChild(productItem);
		    });
		    
		    messagesDiv.appendChild(recommendationDiv);
		    messagesDiv.scrollTop = messagesDiv.scrollHeight;
		}
		
		function getCurrentTime() {
		    var now = new Date();
		    var hours = now.getHours().toString().padStart(2, '0');
		    var minutes = now.getMinutes().toString().padStart(2, '0');
		    return hours + ':' + minutes;
		}
		</script>