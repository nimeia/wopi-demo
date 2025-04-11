package test.wopi.demo.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import test.wopi.demo.model.CheckFileInfoResponse;
import org.springframework.stereotype.Service;
import test.wopi.demo.model.FileMeta;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.Base64;
import java.time.Instant; // New import

/**
 * 文件服务实现类，提供了文件相关的操作实现。
 */
@Service
public class FileServiceImpl implements FileService {

    private static final Logger logger = LoggerFactory.getLogger(FileServiceImpl.class);

    /**
     * The file path where the WOPI (Web Application Open Platform Interface) files are stored.
     * This value is injected from the application properties using the key "wopi.file-path".
     */
    @Value("${wopi.file-path}")
    private String filePath;

    public CheckFileInfoResponse getFileInfo(String fileId) {
        Path path = Paths.get(this.filePath, fileId);
        File file = path.toFile();

        if (!file.exists()) {
            return null;
        }

        CheckFileInfoResponse response = new CheckFileInfoResponse();
        try {
            response.setBaseFileName(file.getName());
            response.setSize(file.length());
            response.setSha256(calculateSHA256(path));
            response.setUserId("user123");  // 假设当前用户ID为"user123"
            response.setOwnerId("user123");
            response.setUserCanWrite(true);  // 假设用户可以写入
            response.setUserCanNotWriteRelative(false);  // 假设用户可以写入相对路径
            response.setLastModifiedTime(Instant.ofEpochMilli(file.lastModified()).toString());
            response.setVersion(getFileVersion(fileId));  // 假设版本号
            response.setUserFriendlyName("User Friendly Name");  // 假设用户友好名称
            response.setUserCanRename(true);
            response.setSupportsUpdate(true);
            response.setSupportsLocks(true);
            response.setSupportsGetLock(true);
            response.setSupportsExtendedLockLength(true);
            response.setSupportsDeleteFile(true);
        } catch (Exception e) {
            logger.error(e.getMessage(),e);
            return null;
        }

        return response;
    }


    @Override
    public FileMeta getFileMeta(String fileId) {
        CheckFileInfoResponse fileInfo = getFileInfo(fileId);
        FileMeta meta = new FileMeta();
        if (fileInfo != null) {
            meta.setFileName(fileInfo.getBaseFileName());
            meta.setMimeType("text/plain");
            meta.setSize(fileInfo.getSize());
            return meta;
        }
        return null;
    }

    @Override
    public InputStream getFileStream(String fileId) {
        Path path = Paths.get(this.filePath, fileId);
        File file = path.toFile();
        try {
            return new FileInputStream(file);
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Long saveFile(String fileId, InputStream fileContentStream) {
        Long fileSize = 0L;
        Path path = Paths.get(this.filePath, fileId);
        try (OutputStream outputStream = new FileOutputStream(path.toFile())) {
            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = fileContentStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to save file: " + fileId, e);
        }
        return fileSize;
    }

    @Override
    public String getFileVersion(String fileId) {
        Path path = Paths.get(this.filePath, fileId);
        File file = path.toFile();
        if (!file.exists()) {
            throw new RuntimeException("File not found: " + fileId);
        }
        return Instant.ofEpochMilli(file.lastModified()).toString();
    }

    @Override
    public String generateFileId(String targetName) {
        return targetName.replaceAll("[^a-zA-Z0-9_.-]", "_");
    }

    @Override
    public boolean exists(String newFileId) {
        Path path = Paths.get(this.filePath, newFileId);
        File file = path.toFile();
        return file.exists();
    }


    @Override
    public String generateUniqueFileId(String baseName) {
        String name = baseName;
        int index = 1;
        while (exists(generateFileId(name))) {
            int dotIndex = baseName.lastIndexOf(".");
            if (dotIndex > 0) {
                name = baseName.substring(0, dotIndex) + "(" + index + ")" + baseName.substring(dotIndex);
            } else {
                name = baseName + "(" + index + ")";
            }
            index++;
        }
        return generateFileId(name);
    }

    @Override
    public Object getFileAccessUrl(String newFileId) {
        //todo 生成访问url
        return "http://localhost:8080/wopi/files/" + newFileId + "?access_token=" +"MyAccessToken";
    }

    @Override
    public void deleteFile(String fileId) {
        try {
            Files.deleteIfExists(Paths.get(this.filePath, fileId));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public String getHostViewUrl(String newFileId) {
        return "http://Not/Imp";
    }

    @Override
    public String getHostEditUrl(String newFileId) {
        return "http://Not/Imp";
    }

    /**
     * 计算给定文件的SHA-256哈希值，并将其编码为Base64字符串。
     *
     * @param filePath 文件路径
     * @return 给定文件的SHA-256哈希值的Base64编码字符串
     * @throws IOException 如果读取文件时发生I/O错误
     * @throws NoSuchAlgorithmException 如果无法找到SHA-256算法
     */
    private String calculateSHA256(Path filePath) throws IOException, NoSuchAlgorithmException {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] hash = digest.digest(Files.readAllBytes(filePath));
        return Base64.getEncoder().encodeToString(hash);
    }
}
