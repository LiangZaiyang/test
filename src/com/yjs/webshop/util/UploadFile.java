package com.yjs.webshop.util;

import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.imageio.ImageIO;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.fileupload.FileItem;
import org.apache.commons.fileupload.disk.DiskFileItemFactory;
import org.apache.commons.fileupload.servlet.ServletFileUpload;

import com.yjs.webshop.entity.Product;

/**
 * 文件上传包装类
 *
 */
public class UploadFile {
		//上传图片存放位置
		private static final String UPLOADImage_DIRECTORY = "public\\img";
		
		// 上传配置
		private static final int MEMORY_THRESHOLD   = 1024 * 1024 * 3;  // 3MB
		private static final int MAX_FILE_SIZE      = 1024 * 1024 * 40; // 40MB
		private static final int MAX_REQUEST_SIZE   = 1024 * 1024 * 50; // 50MB
		
		// 商品图片标准尺寸
		private static final int PRODUCT_IMAGE_WIDTH = 800;
		private static final int PRODUCT_IMAGE_HEIGHT = 600;
		/**
		 * 方法uploadFile("保存的文件名",HttpServletRequest,HttpServletResponse)
		 * @param refilename
		 * @param request
		 * @param response
		 * @return Product
		 */
		public static Product uploadFile(String refilename,HttpServletRequest request,HttpServletResponse response){
			//程序状态
			boolean isok = true;
			// 检测是否为多媒体上传
	        if (!ServletFileUpload.isMultipartContent(request)) {
	            // 如果不是则停止
	        	System.err.println("Error: 表单必须包含 enctype=multipart/form-data");
	          /*  PrintWriter writer = response.getWriter();
	            writer.println("Error: 表单必须包含 enctype=multipart/form-data");
	            writer.flush();*/
	            return null;
	        }
	 
	        // 配置上传参数
	        DiskFileItemFactory factory = new DiskFileItemFactory();
	        // 设置内存临界值 - 超过后将产生临时文件并存储于临时目录中
	        factory.setSizeThreshold(MEMORY_THRESHOLD);
	        // 设置临时存储目录
	        factory.setRepository(new File(System.getProperty("java.io.tmpdir")));
	 
	        ServletFileUpload upload = new ServletFileUpload(factory);
	         
	        // 设置最大文件上传值
	        upload.setFileSizeMax(MAX_FILE_SIZE);
	         
	        // 设置最大请求值 (包含文件和表单数据)
	        upload.setSizeMax(MAX_REQUEST_SIZE);

	        // 中文处理
	        upload.setHeaderEncoding("UTF-8"); 

	        // 构造临时路径来存储上传的文件
	        // 这个路径相对当前应用的目录
	        String uploadImagePath = request.getServletContext().getRealPath("/") + File.separator + UPLOADImage_DIRECTORY;
	       
	         
	        // 如果目录不存在则创建
	        File uploadImageDir = new File(uploadImagePath);
	        if (!uploadImageDir.exists()) {
	        	uploadImageDir.mkdir();
	        }
	        Product product = new Product();
            Map<String,String> pmap = new HashMap<>();
	        try {
	            // 解析请求的内容提取文件数据
	            @SuppressWarnings("unchecked")
	            List<FileItem> formItems = upload.parseRequest(request);
	            if (formItems != null && formItems.size() > 0) {
	                // 迭代表单数据
	                for (FileItem item : formItems) { 
	                	//处理表单字段
	                	if(item.isFormField()) {
	                		pmap.put(item.getFieldName(), item.getString("utf-8"));
	                	}
	                    
	                }
	                for (FileItem item : formItems) { 
	                	// 处理不在表单中的字段
	                    if (!item.isFormField()) {
	                        String fileName = new File(item.getName()).getName();
	                        String fileExtName = fileName.substring(fileName.lastIndexOf(".")+1);
	                        String filePath = uploadImagePath + File.separator + refilename+"."+fileExtName;
	                        if(pmap.get("ttype")!=null) {
	                        filePath = uploadImagePath + File.separator + pmap.get("productid")+"."+fileExtName;
	                        }
	                        File storeFile = new File(filePath);
	                        // 在控制台输出文件的上传路径
	                        System.out.println(filePath);
	                        // 保存文件到硬盘
	                        item.write(storeFile);
	                        System.out.println("文件上传成功!");
						
						// 压缩图片到统一尺寸
						try {
							resizeImage(storeFile, PRODUCT_IMAGE_WIDTH, PRODUCT_IMAGE_HEIGHT);
							System.out.println("图片压缩成功!");
						} catch (Exception e) {
							System.err.println("图片压缩失败: " + e.getMessage());
							e.printStackTrace();
						}
	                        /*request.setAttribute("message",
	                            "文件上传成功!");*/
	                    }
	                }
	                
	                
	            }
	        } catch (Exception ex) {
	        	System.err.println( "错误信息: " + ex.getMessage());
	        	isok = false;
	           /* request.setAttribute("message",
	                    "错误信息: " + ex.getMessage());*/
	        }
	        if(pmap.get("ttype")!=null&&pmap.get("ttype").equals("0")) {
	        	product.setProductid(Integer.valueOf(pmap.get("productid")));
	        }
	        if(!(pmap.get("ttype")!=null&&pmap.get("ttype").equals("0"))) {
	         product.setProductid(Integer.valueOf(refilename));
	        }
	        product.setName(pmap.get("name"));
	        product.setPrice(Integer.valueOf(pmap.get("price")));
	        product.setAddr(pmap.get("addr"));
	        product.setContext(pmap.get("context"));
	        product.setType(Integer.valueOf(pmap.get("type")));
	        product.setTtype(pmap.get("ttype"));
	        return product;
		}
		
		/**
		 * 上传用户头像
		 * @param userId 用户ID
		 * @param request HttpServletRequest对象
		 * @param response HttpServletResponse对象
		 * @return 头像文件路径，如果上传失败返回null
		 */
		public static String uploadAvatar(String userId, HttpServletRequest request, HttpServletResponse response) {
		    // 检测是否为多媒体上传
		    if (!ServletFileUpload.isMultipartContent(request)) {
		        System.err.println("Error: 表单必须包含 enctype=multipart/form-data");
		        return null;
		    }
		 
		    // 配置上传参数
		    DiskFileItemFactory factory = new DiskFileItemFactory();
		    // 设置内存临界值 - 超过后将产生临时文件并存储于临时目录中
		    factory.setSizeThreshold(MEMORY_THRESHOLD);
		    // 设置临时存储目录
		    factory.setRepository(new File(System.getProperty("java.io.tmpdir")));
		 
		    ServletFileUpload upload = new ServletFileUpload(factory);
		    
		    // 设置最大文件上传值
		    upload.setFileSizeMax(MAX_FILE_SIZE);
		    
		    // 设置最大请求值 (包含文件和表单数据)
		    upload.setSizeMax(MAX_REQUEST_SIZE);
		
		    // 中文处理
		    upload.setHeaderEncoding("UTF-8"); 
		
		    // 构造临时路径来存储上传的文件
		    // 这个路径相对当前应用的目录
		    String uploadImagePath = request.getServletContext().getRealPath("/") + File.separator + UPLOADImage_DIRECTORY;
		    
		    // 如果目录不存在则创建
		    File uploadImageDir = new File(uploadImagePath);
		    if (!uploadImageDir.exists()) {
		    	uploadImageDir.mkdir();
		    }
		    
		    try {
		        // 解析请求的内容提取文件数据
		        @SuppressWarnings("unchecked")
		        List<FileItem> formItems = upload.parseRequest(request);
		        if (formItems != null && formItems.size() > 0) {
		            // 查找文件项
		            for (FileItem item : formItems) {
		                // 处理不在表单中的字段（文件）
		                if (!item.isFormField()) {
		                    if ("avatarFile".equals(item.getFieldName())) {
		                        String fileName = new File(item.getName()).getName();
		                        String fileExtName = fileName.substring(fileName.lastIndexOf(".")+1);
		                        // 使用用户ID作为文件名
		                        String newFileName = "avatar_" + userId + "." + fileExtName;
		                        String filePath = uploadImagePath + File.separator + newFileName;
		                        File storeFile = new File(filePath);
		                        // 保存文件到硬盘
		                        item.write(storeFile);
		                        System.out.println("头像上传成功! 路径: " + filePath);
		                        // 返回相对于web根目录的路径
		                        return "/public/img/" + newFileName;
		                    }
		                }
		            }
		        }
		    } catch (Exception ex) {
		        System.err.println("头像上传错误信息: " + ex.getMessage());
		        return null;
		    }
		    
		    return null;
		}
		
		/**
		 * 压缩图片到指定尺寸
		 * @param imageFile 图片文件
		 * @param targetWidth 目标宽度
		 * @param targetHeight 目标高度
		 * @throws IOException
		 */
		private static void resizeImage(File imageFile, int targetWidth, int targetHeight) throws IOException {
			// 检查文件是否存在
			if (!imageFile.exists() || !imageFile.isFile()) {
				throw new IOException("图片文件不存在: " + imageFile.getAbsolutePath());
			}
			
			// 读取原始图片
			BufferedImage originalImage = ImageIO.read(imageFile);
			if (originalImage == null) {
				throw new IOException("无法读取图片文件: " + imageFile.getAbsolutePath());
			}
			
			// 获取原始图片尺寸
			int originalWidth = originalImage.getWidth();
			int originalHeight = originalImage.getHeight();
			
			// 如果图片已经是目标尺寸或更小，可以选择不处理或强制调整
			// 这里选择强制调整到目标尺寸，保持统一
			
			// 计算缩放比例，保持宽高比
			double widthRatio = (double) targetWidth / originalWidth;
			double heightRatio = (double) targetHeight / originalHeight;
			double ratio = Math.min(widthRatio, heightRatio); // 使用较小的比例，确保图片完全显示在目标尺寸内
			
			// 计算实际缩放后的尺寸
			int scaledWidth = (int) (originalWidth * ratio);
			int scaledHeight = (int) (originalHeight * ratio);
			
			// 创建目标尺寸的BufferedImage
			BufferedImage resizedImage = new BufferedImage(targetWidth, targetHeight, BufferedImage.TYPE_INT_RGB);
			Graphics2D g2d = resizedImage.createGraphics();
			
			// 设置高质量渲染
			g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
			g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
			g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			
			// 填充白色背景（如果图片比例不同，会有白色边距）
			g2d.setColor(java.awt.Color.WHITE);
			g2d.fillRect(0, 0, targetWidth, targetHeight);
			
			// 计算居中位置
			int x = (targetWidth - scaledWidth) / 2;
			int y = (targetHeight - scaledHeight) / 2;
			
			// 绘制缩放后的图片
			g2d.drawImage(originalImage.getScaledInstance(scaledWidth, scaledHeight, Image.SCALE_SMOOTH), 
					x, y, scaledWidth, scaledHeight, null);
			g2d.dispose();
			
			// 获取文件扩展名
			String fileName = imageFile.getName();
			String fileExt = fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();
			
			// 支持的图片格式
			String formatName = "jpg";
			if ("png".equals(fileExt)) {
				formatName = "png";
			} else if ("gif".equals(fileExt)) {
				formatName = "gif";
			}
			
			// 保存压缩后的图片（覆盖原文件）
			ImageIO.write(resizedImage, formatName, imageFile);
		}
}
