package test.wopi.demo.service;

import test.wopi.demo.model.CheckFileInfoResponse;
import test.wopi.demo.model.FileMeta;

import java.io.InputStream;

/**
 * 文件服务接口，提供文件相关的操作。
 */
public interface FileService {

    /**
     * 获取指定文件的详细信息。
     *
     * @param fileId 文件的唯一标识符
     * @return 包含文件详细信息的 {@link CheckFileInfoResponse} 对象，如果文件不存在则返回 null
     */
    CheckFileInfoResponse getFileInfo(String fileId);

    /**
     * 获取指定文件的元数据信息。
     *
     * @param fileId 文件的唯一标识符
     * @return 包含文件元数据（如文件名、大小和 MIME 类型）的 {@link FileMeta} 对象，如果文件不存在则返回 null
     */
    FileMeta getFileMeta(String fileId);

    /**
     * 获取指定文件的输入流。
     *
     * @param fileId 文件的唯一标识符
     * @return 指定文件的 {@link InputStream} 对象，如果文件不存在则返回 null
     */
    InputStream getFileStream(String fileId);

    /**
     * 保存文件内容到指定的文件ID。
     *
     * @param fileId 文件的唯一标识符
     * @param fileContentStream 包含文件内容的输入流
     */
    void saveFile(String fileId, InputStream fileContentStream);

    /**
     * 获取指定文件的版本信息。
     *
     * @param fileId 文件的唯一标识符
     * @return 指定文件的版本号，如果文件不存在则返回 null
     */
    String getFileVersion(String fileId);
}
