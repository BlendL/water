package com.youlu.common.utils;


import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.model.PutObjectRequest;

import java.io.File;
import java.util.Date;

/**
 * OSS设置配置信息
 */
public class OssUploader {

    private String endpoint = "https://oss-cn-qingdao.aliyuncs.com"; // OSS endpoint
    private String accessKeyId = ""; // Your Access Key Id
    private String accessKeySecret = ""; // Your Access Key Secret
    private String bucketName = ""; // Your bucket name

    public String uploadFile(String filePath, String objectName) {
        // 创建OSSClient实例
        OSS ossClient = new OSSClientBuilder().build(endpoint, accessKeyId, accessKeySecret);
        String url = null;

        try {
            // 设置 URL 超时时间，单位为秒，这里设置为 3600 秒（1 小时）
            Date expiration = new Date(System.currentTimeMillis() + 3600 * 1000);
            // 创建 PutObjectRequest
            PutObjectRequest putObjectRequest = new PutObjectRequest(bucketName, objectName, new File(filePath));

            // 上传文件
            ossClient.putObject(putObjectRequest);

            // 生成文件的 URL，使用过期时间
            url = ossClient.generatePresignedUrl(bucketName, objectName, expiration).toString();

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            // 关闭OSSClient
            ossClient.shutdown();
        }

        return url; // 返回下载的URL
    }
}
