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
    Long saveFile(String fileId, InputStream fileContentStream);

    /**
     * 获取指定文件的版本信息。
     *
     * @param fileId 文件的唯一标识符
     * @return 指定文件的版本号，如果文件不存在则返回 null
     */
    String getFileVersion(String fileId);

    /**
     * 生成一个基于目标文件名的唯一文件标识符。
     *
     * @param targetName 目标文件名，用于生成文件标识符
     * @return 生成的文件唯一标识符
     */
    String generateFileId(String targetName);

    /**
     * 检查指定文件ID的文件是否存在。
     *
     * @param newFileId 文件的唯一标识符
     * @return 如果文件存在则返回 true，否则返回 false
     */
    boolean exists(String newFileId);

    /**
     * 生成一个基于目标文件名的唯一文件标识符。
     * @param targetName 目标文件名，用于生成文件标识符
     * @return 生成的文件唯一标识符
     */
    String generateUniqueFileId(String targetName);

    /**
     * 生成指定文件的访问URL。
     *
     * @param newFileId 文件的唯一标识符
     * @return 指定文件的访问URL，如果文件不存在则返回 null
     */
    Object getFileAccessUrl(String newFileId);

    /**
     * 删除指定文件。
     *
     * @param fileId 文件的唯一标识符
     */
    void deleteFile(String fileId);

    /**
     * 生成指定文件的主机视图URL。
     *
     * @param newFileId 文件的唯一标识符
     * @return 指定文件的主机视图URL，如果文件不存在则返回 null
     */
    String getHostViewUrl(String newFileId);

    /**
     * 生成指定文件的主机编辑URL。
     *
     * @param newFileId 文件的唯一标识符
     * @return 指定文件的主机编辑URL，如果文件不存在则返回 null
     */
    String getHostEditUrl(String newFileId);
}
