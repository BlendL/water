package com.youlu.common.utils.file;

import com.youlu.common.exception.ServiceException;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;

/**
 * @author 刘文山
 * @version 1.0
 */
public class FileUploadService {

    // 指定文件上传的目录
    private static final String UPLOAD_DIR = "D:\\";

    public static String uploadFile(MultipartFile file) {
        // 检查文件是否为空
        if (file.isEmpty()) {
            throw new ServiceException("文件为空，上传失败！");
        }
        try {
            String fileName = FileUploadUtils.uploadMinio(file);
            return fileName;
        } catch (IOException e) {
            e.printStackTrace();
            throw new ServiceException("文件上传失败，错误信息：" + e.getMessage());
        }
    }

    private static String buildDownloadUrl(String filename) {
        //这里应根据实际情况修改
        String baseUrl = "http://yourdomain.com/files/";
        // 修改为您的实际域名和路径
        return baseUrl + filename;
    }
}

