package com.youlu.common.utils.file;

import com.youlu.common.exception.ServiceException;
import org.apache.commons.net.ftp.FTP;
import org.apache.commons.net.ftp.FTPClient;
import org.apache.commons.net.ftp.FTPReply;
import org.apache.xmlbeans.impl.xb.xsdschema.Public;
import org.springframework.web.multipart.MultipartFile;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.SocketException;
import java.net.URL;

/**
 * @author 刘文山
 * @version 1.0
 */
public class FtpUploadExample {

    static String server = "192.168.3.153";
    static int port = 21;
    static String user = "ftpuser";
    static String pass = "FTP0109!";

    public static String uploadFiles(MultipartFile file) {
        FTPClient ftpClient = new FTPClient();
        String downloadUrl = null; // 用于存储下载链接
        try {
            //连接到FTP服务器
            ftpClient.connect(server, port);
            ftpClient.login(user, pass);

            // 检查连接
            int replyCode = ftpClient.getReplyCode();
            if (!FTPReply.isPositiveCompletion(replyCode)) {
                throw new ServiceException("FTP 登录失败， 回复代码" + replyCode);
            }

            // 设置文件类型为二进制
            ftpClient.setFileType(FTP.BINARY_FILE_TYPE);

            // 使用 MultipartFile 的输入流上传
            try (InputStream inputStream = file.getInputStream()) {
                //生成远程文件路径（可以根据需要修改路径）
                String remoteFilePath = "/root/demo/" + file.getOriginalFilename();
                //上传失败 查询是否是文件路径权限的问题
                boolean done = ftpClient.storeFile(remoteFilePath, inputStream);
                if (done) {
                    System.out.println("文件上传成功！");
                    // 构建下载链接
                    downloadUrl = String.format("ftp://%s:%s@%s:%d%s", user, pass, server, port, remoteFilePath);
                } else {
                    throw new ServiceException("文件上传失败");
                }
            }
        } catch (IOException ex) {
            throw new ServiceException("异常: " + ex.getMessage());
        } finally {
            try {
                if (ftpClient.isConnected()) {
                    ftpClient.logout();
                    ftpClient.disconnect();
                }
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }
        return downloadUrl; // 返回下载链接 }
    }
}
