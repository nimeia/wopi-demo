package test.wopi.demo.model;


import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * 表示对 CheckFileInfo 操作的响应。
 * 包含有关文件、用户权限以及主机 WOPI 应用程序支持的功能的信息。
 * 属性来源于 CheckFileInfo Response (核心) 和 CheckFileInfo Other Properties (可选/场景)。
 *
 * @see <a href="https://learn.microsoft.com/zh-cn/microsoft-365/cloud-storage-partner-program/rest/files/checkfileinfo/checkfileinfo-response">CheckFileInfo Response</a>
 * @see <a href="https://learn.microsoft.com/zh-cn/microsoft-365/cloud-storage-partner-program/rest/files/checkfileinfo/checkfileinfo-other">CheckFileInfo Other Properties</a>
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CheckFileInfoResponse {

    // ------------------------------------------------------------------------
    // 核心属性 (来自 checkfileinfo-response)
    // ------------------------------------------------------------------------

    /**
     * 文件的基名称（不带扩展名）。
     * 来源: CheckFileInfo Response (核心)
     */
    private String baseFileName;

    /**
     * 拥有该文件的用户的唯一 ID。
     * 来源: CheckFileInfo Response (核心)
     */
    private String ownerId;

    /**
     * 文件的大小（以字节为单位）。必须为非负整数。
     * 来源: CheckFileInfo Response (核心)
     */
    private long size;

    /**
     * 发出此请求的用户的唯一 ID。
     * 来源: CheckFileInfo Response (核心)
     */
    private String userId;

    /**
     * 文件的当前版本字符串。每次更改文件时，此版本都必须更改。
     * 来源: CheckFileInfo Response (核心)
     */
    private String version;

    // ------------------------------------------------------------------------
    // 其他可选/场景属性 (来自 checkfileinfo-other)
    // ------------------------------------------------------------------------

    /**
     * 指示主机是否允许来自外部源（例如 Office 应用商店）的 Marketplace Office 加载项。
     * 默认值为 false。
     * 来源: CheckFileInfo Other Properties (可选/场景)
     */
    private Boolean allowExternalMarketplace;

    /**
     * 指示主机是否支持 Close PostMessage。
     * 注意：此属性已弃用，改用 CheckEditSession。
     * 来源: CheckFileInfo Other Properties (可选/场景)
     */
    private Boolean closePostMessage;

    /**
     * 当用户关闭 Office 应用程序时要导航到的完全限定的 URI。
     * 来源: CheckFileInfo Other Properties (可选/场景)
     */
    private String closeUrl;

    /**
     * 指示浏览器是否应尝试缓存用户文件内容。设置为 true 可防止浏览器缓存文件内容。
     * 默认值为 false。
     * 来源: CheckFileInfo Other Properties (可选/场景)
     */
    private Boolean disableBrowserCachingOfUserContent;

    /**
     * 指示是否禁用 Office 应用程序 UI 中的打印功能。
     * 默认值为 false。
     * 来源: CheckFileInfo Other Properties (可选/场景)
     */
    private Boolean disablePrint;

    /**
     * 指示是否禁用 Office 应用程序 UI 中的翻译功能。
     * 默认值为 false。
     * 来源: CheckFileInfo Other Properties (可选/场景)
     */
    private Boolean disableTranslation;

    /**
     * 用于下载只读方案中的文件的 URL。如果提供，则 Office 应用程序不会调用 GetFile。
     * 来源: CheckFileInfo Other Properties (可选/场景)
     */
    private String downloadUrl;

    /**
     * 文件的扩展名（带前导点）。如果未提供，主机将尝试从 BaseFileName 推断。
     * 来源: CheckFileInfo Other Properties (可选/场景)
     */
    private String fileExtension;

    /**
     * 主机支持的最大文件名长度（包括扩展名）。如果未设置，则 Office 假定没有限制。
     * 来源: CheckFileInfo Other Properties (可选/场景)
     */
    private Integer fileNameMaxLength; // 使用 Integer 允许 null

    /**
     * 用于查看或共享文件的完全限定 URI。
     * 来源: CheckFileInfo Other Properties (可选/场景)
     */
    private String fileSharingUrl;

    /**
     * 用于检索文件内容的完全限定 URI。如果提供了 DownloadUrl，则忽略此项。
     * 来源: CheckFileInfo Other Properties (可选/场景)
     */
    private String fileUrl;

    /**
     * 用于标识用户的身份验证提供程序。用于需要代表用户进行身份验证的方案。
     * 来源: CheckFileInfo Other Properties (可选/场景)
     */
    private String hostAuthenticationId;

    /**
     * 用于在 Office 应用程序中编辑文件的完全限定 URI。
     * 来源: CheckFileInfo Other Properties (可选/场景)
     */
    private String hostEditUrl;

    /**
     * 用于嵌入式编辑会话的完全限定 URI。
     * 来源: CheckFileInfo Other Properties (可选/场景)
     */
    private String hostEmbeddedEditUrl;

    /**
     * 用于嵌入式查看会话的完全限定 URI。
     * 来源: CheckFileInfo Other Properties (可选/场景)
     */
    private String hostEmbeddedViewUrl;

    /**
     * 主机应用程序的名称。
     * 来源: CheckFileInfo Other Properties (可选/场景)
     */
    private String hostName;

    /**
     * 特定于主机的注释，例如用于调试。
     * 来源: CheckFileInfo Other Properties (可选/场景)
     */
    private String hostNotes;

    /**
     * 主机 REST 操作的基 URI。如果提供，则 Office 应用程序可能会使用此 URI 发送其他 REST 请求。
     * 来源: CheckFileInfo Other Properties (可选/场景)
     */
    private String hostRestUrl;

    /**
     * 用于在 Office 应用程序中查看文件的完全限定 URI。
     * 来源: CheckFileInfo Other Properties (可选/场景)
     */
    private String hostViewUrl;

    /**
     * 应用于文件的信息权限管理 (IRM) 策略的说明。
     * 来源: CheckFileInfo Other Properties (可选/场景)
     */
    private String irmPolicyDescription;

    /**
     * 应用于文件的信息权限管理 (IRM) 策略的标题。
     * 来源: CheckFileInfo Other Properties (可选/场景)
     */
    private String irmPolicyTitle;

    /**
     * 指示当前用户是否为匿名用户。
     * 默认值为 false。
     * 来源: CheckFileInfo Other Properties (可选/场景)
     */
    private Boolean isAnonymousUser;

    /**
     * 指示当前用户是否为教育用户。
     * 默认值为 false。
     * 来源: CheckFileInfo Other Properties (可选/场景)
     */
    private Boolean isEduUser;

    /**
     * 指示当前用户是否仅具有只读权限。
     * 默认值为 false。
     * 来源: CheckFileInfo Other Properties (可选/场景)
     */
    private Boolean isReadOnlyUser;

    /**
     * 文件上次修改时间的 ISO 8601 UTC 格式字符串。
     * 来源: CheckFileInfo Other Properties (可选/场景)
     */
    private String lastModifiedTime;

    /**
     * 指示 Office 应用程序是否应检查用户是否拥有有效的 Office 365 许可证以进行编辑。
     * 默认值为 false。
     * 来源: CheckFileInfo Other Properties (可选/场景)
     */
    private Boolean licenseCheckForEditIsEnabled;

    /**
     * 预期的 PostMessage 源域。用于增强 PostMessage 通信的安全性。
     * 来源: CheckFileInfo Other Properties (可选/场景)
     */
    private String postMessageOrigin;

    /**
     * 用于标识状态提供者的字符串。
     * 来源: CheckFileInfo Other Properties (可选/场景)
     */
    private String presenceProvider;

    /**
     * 用于状态提供者的用户 ID。
     * 来源: CheckFileInfo Other Properties (可选/场景)
     */
    private String presenceUserId;

    /**
     * 主机的隐私策略的完全限定 URI。
     * 来源: CheckFileInfo Other Properties (可选/场景)
     */
    private String privacyUrl;

    /**
     * 指示 IRM 保护应由 Office 客户端应用程序处理。
     * 默认值为 false。
     * 来源: CheckFileInfo Other Properties (可选/场景)
     */
    private Boolean protectInClient;

    /**
     * 指示是否应为当前用户以只读模式打开文件。
     * 默认值为 false。
     * 来源: CheckFileInfo Other Properties (可选/场景)
     */
    private Boolean readOnly;

    /**
     * 指示 Office 应用程序是否仅限于使用 Web 视图，并且不应尝试与 Office 客户端应用程序集成。
     * 默认值为 false。
     * 来源: CheckFileInfo Other Properties (可选/场景)
     */
    private Boolean restrictedWebViewOnly;

    /**
     * 文件内容的 SHA256 哈希值（Base64 编码）。
     * 来源: CheckFileInfo Other Properties (可选/场景)
     */
    private String sha256;

    /**
     * 用于用户登录的完全限定 URI。
     * 来源: CheckFileInfo Other Properties (可选/场景)
     */
    private String signInUrl;

    /**
     * 用于用户注销的完全限定 URI。
     * 来源: CheckFileInfo Other Properties (可选/场景)
     */
    private String signoutUrl;

    /**
     * 指示主机是否支持共同创作。
     * 默认值为 false。
     * 来源: CheckFileInfo Other Properties (可选/场景)
     */
    private Boolean supportsCoauth;

    /**
     * 指示主机是否支持 Cobalt 协议 (MS-FSSHTTP)。这是支持共同创作所必需的。
     * 默认值为 false。
     * 来源: CheckFileInfo Other Properties (可选/场景)
     */
    private Boolean supportsCobalt;

    /**
     * 指示主机是否支持扩展的锁定长度。
     * 默认值为 false。
     * 来源: CheckFileInfo Other Properties (可选/场景)
     */
    private Boolean supportsExtendedLockLength;

    /**
     * 指示主机是否支持创建新文件 (PutRelativeFile)。
     * 默认值为 false。
     * 来源: CheckFileInfo Other Properties (可选/场景)
     */
    private Boolean supportsFileCreation;

    /**
     * 指示主机是否支持文件夹操作 (EnumerateChildren, DeleteFile)。
     * 默认值为 false。
     * 来源: CheckFileInfo Other Properties (可选/场景)
     */
    private Boolean supportsFolders;

    /**
     * 指示主机是否支持 GetLock 操作。
     * 默认值为 false。
     * 来源: CheckFileInfo Other Properties (可选/场景)
     */
    private Boolean supportsGetLock;

    /**
     * 指示主机是否支持锁定操作 (Lock, Unlock, RefreshLock)。
     * 默认值为 false。
     * 来源: CheckFileInfo Other Properties (可选/场景)
     */
    private Boolean supportsLocks;

    /**
     * 指示主机是否支持重命名文件 (RenameFile)。
     * 默认值为 false。
     * 来源: CheckFileInfo Other Properties (可选/场景)
     */
    private Boolean supportsRename;

    /**
     * 指示主机是否支持方案特定链接。
     * 注意：此属性已弃用。
     * 来源: CheckFileInfo Other Properties (可选/场景)
     */
    private Boolean supportsScenarioLinks;

    /**
     * 指示主机是否支持安全存储连接。
     * 默认值为 false。
     * 来源: CheckFileInfo Other Properties (可选/场景)
     */
    private Boolean supportsSecureStore;

    /**
     * 指示主机是否支持通过 PutFile 更新文件内容。
     * 默认值为 false。
     * 来源: CheckFileInfo Other Properties (可选/场景)
     */
    private Boolean supportsUpdate;

    /**
     * 指示主机是否支持通过 PutUserInfo 公开用户信息。
     * 默认值为 false。
     * 来源: CheckFileInfo Other Properties (可选/场景)
     */
    private Boolean supportsUserInfo;

    /**
     * Indicates whether the file can be deleted.
     * A value of {@code true} means that the file deletion is supported, while
     * a value of {@code false} means that the file cannot be deleted.
     */
    private Boolean supportsDeleteFile;

    /**
     * 用户所属的租户的 ID。
     * 来源: CheckFileInfo Other Properties (可选/场景)
     */
    private String tenantId;

    /**
     * 主机的使用条款的完全限定 URI。
     * 来源: CheckFileInfo Other Properties (可选/场景)
     */
    private String termsOfUseUrl;

    /**
     * 用户的首选时区（采用 IANA 时区数据库格式，例如 "America/Los_Angeles"）。
     * 来源: CheckFileInfo Other Properties (可选/场景)
     */
    private String timeZone;

    /**
     * 文件内容的唯一稳定标识符。仅当文件内容更改时才应更改。
     * 来源: CheckFileInfo Other Properties (可选/场景)
     */
    private String uniqueContentId;

    /**
     * 指示当前用户是否可以参与或加入 Office 会话。
     * 默认值为 true。
     * 来源: CheckFileInfo Other Properties (可选/场景)
     */
    private Boolean userCanAttend = true; // Default is true

    /**
     * 指示用户是否无法在当前文件所在的位置创建新文件。
     * 默认值为 false。
     * 来源: CheckFileInfo Other Properties (可选/场景)
     */
    private Boolean userCanNotWriteRelative;

    /**
     * 指示当前用户是否可以演示或主持 Office 会话。
     * 默认值为 true。
     * 来源: CheckFileInfo Other Properties (可选/场景)
     */
    private Boolean userCanPresent = true; // Default is true

    /**
     * 指示当前用户是否可以重命名此文件。
     * 默认值为 false。
     * 来源: CheckFileInfo Other Properties (可选/场景)
     */
    private Boolean userCanRename;

    /**
     * 指示当前用户是否具有对此文件的写入权限。
     * 默认值为 false。
     * 来源: CheckFileInfo Other Properties (可选/场景)
     */
    private Boolean userCanWrite;

    /**
     * 要向用户显示的友好名称。
     * 来源: CheckFileInfo Other Properties (可选/场景)
     */
    private String userFriendlyName;

    /**
     * 主机可以存储的与用户相关的任意信息的 Blob。
     * 来源: CheckFileInfo Other Properties (可选/场景)
     */
    private String userInfo;


    // Getters and Setters with @JsonProperty annotations

    @JsonProperty("BaseFileName")
    public String getBaseFileName() {
        return baseFileName;
    }

    public void setBaseFileName(String baseFileName) {
        this.baseFileName = baseFileName;
    }

    @JsonProperty("OwnerId")
    public String getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(String ownerId) {
        this.ownerId = ownerId;
    }

    @JsonProperty("Size")
    public long getSize() {
        return size;
    }

    public void setSize(long size) {
        this.size = size;
    }

    @JsonProperty("UserId")
    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    @JsonProperty("Version")
    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    @JsonProperty("AllowExternalMarketplace")
    public Boolean isAllowExternalMarketplace() {
        return allowExternalMarketplace;
    }

    public void setAllowExternalMarketplace(Boolean allowExternalMarketplace) {
        this.allowExternalMarketplace = allowExternalMarketplace;
    }

    @JsonProperty("ClosePostMessage")
    public Boolean isClosePostMessage() {
        return closePostMessage;
    }

    public void setClosePostMessage(Boolean closePostMessage) {
        this.closePostMessage = closePostMessage;
    }

    @JsonProperty("CloseUrl")
    public String getCloseUrl() {
        return closeUrl;
    }

    public void setCloseUrl(String closeUrl) {
        this.closeUrl = closeUrl;
    }

    @JsonProperty("DisableBrowserCachingOfUserContent")
    public Boolean isDisableBrowserCachingOfUserContent() {
        return disableBrowserCachingOfUserContent;
    }

    public void setDisableBrowserCachingOfUserContent(Boolean disableBrowserCachingOfUserContent) {
        this.disableBrowserCachingOfUserContent = disableBrowserCachingOfUserContent;
    }

    @JsonProperty("DisablePrint")
    public Boolean isDisablePrint() {
        return disablePrint;
    }

    public void setDisablePrint(Boolean disablePrint) {
        this.disablePrint = disablePrint;
    }

    @JsonProperty("DisableTranslation")
    public Boolean isDisableTranslation() {
        return disableTranslation;
    }

    public void setDisableTranslation(Boolean disableTranslation) {
        this.disableTranslation = disableTranslation;
    }

    @JsonProperty("DownloadUrl")
    public String getDownloadUrl() {
        return downloadUrl;
    }

    public void setDownloadUrl(String downloadUrl) {
        this.downloadUrl = downloadUrl;
    }

    @JsonProperty("FileExtension")
    public String getFileExtension() {
        return fileExtension;
    }

    public void setFileExtension(String fileExtension) {
        this.fileExtension = fileExtension;
    }

    @JsonProperty("FileNameMaxLength")
    public Integer getFileNameMaxLength() {
        return fileNameMaxLength;
    }

    public void setFileNameMaxLength(Integer fileNameMaxLength) {
        this.fileNameMaxLength = fileNameMaxLength;
    }

    @JsonProperty("FileSharingUrl")
    public String getFileSharingUrl() {
        return fileSharingUrl;
    }

    public void setFileSharingUrl(String fileSharingUrl) {
        this.fileSharingUrl = fileSharingUrl;
    }

    @JsonProperty("FileUrl")
    public String getFileUrl() {
        return fileUrl;
    }

    public void setFileUrl(String fileUrl) {
        this.fileUrl = fileUrl;
    }

    @JsonProperty("HostAuthenticationId")
    public String getHostAuthenticationId() {
        return hostAuthenticationId;
    }

    public void setHostAuthenticationId(String hostAuthenticationId) {
        this.hostAuthenticationId = hostAuthenticationId;
    }

    @JsonProperty("HostEditUrl")
    public String getHostEditUrl() {
        return hostEditUrl;
    }

    public void setHostEditUrl(String hostEditUrl) {
        this.hostEditUrl = hostEditUrl;
    }

    @JsonProperty("HostEmbeddedEditUrl")
    public String getHostEmbeddedEditUrl() {
        return hostEmbeddedEditUrl;
    }

    public void setHostEmbeddedEditUrl(String hostEmbeddedEditUrl) {
        this.hostEmbeddedEditUrl = hostEmbeddedEditUrl;
    }

    @JsonProperty("HostEmbeddedViewUrl")
    public String getHostEmbeddedViewUrl() {
        return hostEmbeddedViewUrl;
    }

    public void setHostEmbeddedViewUrl(String hostEmbeddedViewUrl) {
        this.hostEmbeddedViewUrl = hostEmbeddedViewUrl;
    }

    @JsonProperty("HostName")
    public String getHostName() {
        return hostName;
    }

    public void setHostName(String hostName) {
        this.hostName = hostName;
    }

    @JsonProperty("HostNotes")
    public String getHostNotes() {
        return hostNotes;
    }

    public void setHostNotes(String hostNotes) {
        this.hostNotes = hostNotes;
    }

    @JsonProperty("HostRestUrl")
    public String getHostRestUrl() {
        return hostRestUrl;
    }

    public void setHostRestUrl(String hostRestUrl) {
        this.hostRestUrl = hostRestUrl;
    }

    @JsonProperty("HostViewUrl")
    public String getHostViewUrl() {
        return hostViewUrl;
    }

    public void setHostViewUrl(String hostViewUrl) {
        this.hostViewUrl = hostViewUrl;
    }

    @JsonProperty("IrmPolicyDescription")
    public String getIrmPolicyDescription() {
        return irmPolicyDescription;
    }

    public void setIrmPolicyDescription(String irmPolicyDescription) {
        this.irmPolicyDescription = irmPolicyDescription;
    }

    @JsonProperty("IrmPolicyTitle")
    public String getIrmPolicyTitle() {
        return irmPolicyTitle;
    }

    public void setIrmPolicyTitle(String irmPolicyTitle) {
        this.irmPolicyTitle = irmPolicyTitle;
    }

    @JsonProperty("IsAnonymousUser")
    public Boolean isAnonymousUser() {
        return isAnonymousUser;
    }

    public void setAnonymousUser(Boolean anonymousUser) {
        isAnonymousUser = anonymousUser;
    }

    @JsonProperty("IsEduUser")
    public Boolean isEduUser() {
        return isEduUser;
    }

    public void setEduUser(Boolean eduUser) {
        isEduUser = eduUser;
    }

    @JsonProperty("IsReadOnlyUser")
    public Boolean isReadOnlyUser() {
        return isReadOnlyUser;
    }

    public void setReadOnlyUser(Boolean readOnlyUser) {
        isReadOnlyUser = readOnlyUser;
    }

    @JsonProperty("LastModifiedTime")
    public String getLastModifiedTime() {
        return lastModifiedTime;
    }

    public void setLastModifiedTime(String lastModifiedTime) {
        this.lastModifiedTime = lastModifiedTime;
    }

    @JsonProperty("LicenseCheckForEditIsEnabled")
    public Boolean isLicenseCheckForEditIsEnabled() {
        return licenseCheckForEditIsEnabled;
    }

    public void setLicenseCheckForEditIsEnabled(Boolean licenseCheckForEditIsEnabled) {
        this.licenseCheckForEditIsEnabled = licenseCheckForEditIsEnabled;
    }

    @JsonProperty("PostMessageOrigin")
    public String getPostMessageOrigin() {
        return postMessageOrigin;
    }

    public void setPostMessageOrigin(String postMessageOrigin) {
        this.postMessageOrigin = postMessageOrigin;
    }

    @JsonProperty("PresenceProvider")
    public String getPresenceProvider() {
        return presenceProvider;
    }

    public void setPresenceProvider(String presenceProvider) {
        this.presenceProvider = presenceProvider;
    }

    @JsonProperty("PresenceUserId")
    public String getPresenceUserId() {
        return presenceUserId;
    }

    public void setPresenceUserId(String presenceUserId) {
        this.presenceUserId = presenceUserId;
    }

    @JsonProperty("PrivacyUrl")
    public String getPrivacyUrl() {
        return privacyUrl;
    }

    public void setPrivacyUrl(String privacyUrl) {
        this.privacyUrl = privacyUrl;
    }

    @JsonProperty("ProtectInClient")
    public Boolean isProtectInClient() {
        return protectInClient;
    }

    public void setProtectInClient(Boolean protectInClient) {
        this.protectInClient = protectInClient;
    }

    @JsonProperty("ReadOnly")
    public Boolean isReadOnly() {
        return readOnly;
    }

    public void setReadOnly(Boolean readOnly) {
        this.readOnly = readOnly;
    }

    @JsonProperty("RestrictedWebViewOnly")
    public Boolean isRestrictedWebViewOnly() {
        return restrictedWebViewOnly;
    }

    public void setRestrictedWebViewOnly(Boolean restrictedWebViewOnly) {
        this.restrictedWebViewOnly = restrictedWebViewOnly;
    }

    @JsonProperty("SHA256")
    public String getSha256() {
        return sha256;
    }

    public void setSha256(String sha256) {
        this.sha256 = sha256;
    }

    @JsonProperty("SignInUrl")
    public String getSignInUrl() {
        return signInUrl;
    }

    public void setSignInUrl(String signInUrl) {
        this.signInUrl = signInUrl;
    }

    @JsonProperty("SignoutUrl")
    public String getSignoutUrl() {
        return signoutUrl;
    }

    public void setSignoutUrl(String signoutUrl) {
        this.signoutUrl = signoutUrl;
    }

    @JsonProperty("SupportsCoauth")
    public Boolean isSupportsCoauth() {
        return supportsCoauth;
    }

    public void setSupportsCoauth(Boolean supportsCoauth) {
        this.supportsCoauth = supportsCoauth;
    }

    @JsonProperty("SupportsCobalt")
    public Boolean isSupportsCobalt() {
        return supportsCobalt;
    }

    public void setSupportsCobalt(Boolean supportsCobalt) {
        this.supportsCobalt = supportsCobalt;
    }

    @JsonProperty("SupportsExtendedLockLength")
    public Boolean isSupportsExtendedLockLength() {
        return supportsExtendedLockLength;
    }

    public void setSupportsExtendedLockLength(Boolean supportsExtendedLockLength) {
        this.supportsExtendedLockLength = supportsExtendedLockLength;
    }

    @JsonProperty("SupportsFileCreation")
    public Boolean isSupportsFileCreation() {
        return supportsFileCreation;
    }

    public void setSupportsFileCreation(Boolean supportsFileCreation) {
        this.supportsFileCreation = supportsFileCreation;
    }

    @JsonProperty("SupportsFolders")
    public Boolean isSupportsFolders() {
        return supportsFolders;
    }

    public void setSupportsFolders(Boolean supportsFolders) {
        this.supportsFolders = supportsFolders;
    }

    @JsonProperty("SupportsGetLock")
    public Boolean isSupportsGetLock() {
        return supportsGetLock;
    }

    public void setSupportsGetLock(Boolean supportsGetLock) {
        this.supportsGetLock = supportsGetLock;
    }

    @JsonProperty("SupportsLocks")
    public Boolean isSupportsLocks() {
        return supportsLocks;
    }

    public void setSupportsLocks(Boolean supportsLocks) {
        this.supportsLocks = supportsLocks;
    }

    @JsonProperty("SupportsRename")
    public Boolean isSupportsRename() {
        return supportsRename;
    }

    public void setSupportsRename(Boolean supportsRename) {
        this.supportsRename = supportsRename;
    }

    @JsonProperty("SupportsScenarioLinks")
    public Boolean isSupportsScenarioLinks() {
        return supportsScenarioLinks;
    }

    public void setSupportsScenarioLinks(Boolean supportsScenarioLinks) {
        this.supportsScenarioLinks = supportsScenarioLinks;
    }

    @JsonProperty("SupportsSecureStore")
    public Boolean isSupportsSecureStore() {
        return supportsSecureStore;
    }

    public void setSupportsSecureStore(Boolean supportsSecureStore) {
        this.supportsSecureStore = supportsSecureStore;
    }

    @JsonProperty("SupportsUpdate")
    public Boolean isSupportsUpdate() {
        return supportsUpdate;
    }

    public void setSupportsUpdate(Boolean supportsUpdate) {
        this.supportsUpdate = supportsUpdate;
    }

    @JsonProperty("SupportsUserInfo")
    public Boolean isSupportsUserInfo() {
        return supportsUserInfo;
    }

    public void setSupportsUserInfo(Boolean supportsUserInfo) {
        this.supportsUserInfo = supportsUserInfo;
    }

    @JsonProperty("TenantId")
    public String getTenantId() {
        return tenantId;
    }

    public void setTenantId(String tenantId) {
        this.tenantId = tenantId;
    }

    @JsonProperty("TermsOfUseUrl")
    public String getTermsOfUseUrl() {
        return termsOfUseUrl;
    }

    public void setTermsOfUseUrl(String termsOfUseUrl) {
        this.termsOfUseUrl = termsOfUseUrl;
    }

    @JsonProperty("TimeZone")
    public String getTimeZone() {
        return timeZone;
    }

    public void setTimeZone(String timeZone) {
        this.timeZone = timeZone;
    }

    @JsonProperty("UniqueContentId")
    public String getUniqueContentId() {
        return uniqueContentId;
    }

    public void setUniqueContentId(String uniqueContentId) {
        this.uniqueContentId = uniqueContentId;
    }

    @JsonProperty("UserCanAttend")
    public Boolean isUserCanAttend() {
        return userCanAttend;
    }

    public void setUserCanAttend(Boolean userCanAttend) {
        this.userCanAttend = userCanAttend;
    }

    @JsonProperty("UserCanNotWriteRelative")
    public Boolean isUserCanNotWriteRelative() {
        return userCanNotWriteRelative;
    }

    public void setUserCanNotWriteRelative(Boolean userCanNotWriteRelative) {
        this.userCanNotWriteRelative = userCanNotWriteRelative;
    }

    @JsonProperty("UserCanPresent")
    public Boolean isUserCanPresent() {
        return userCanPresent;
    }

    public void setUserCanPresent(Boolean userCanPresent) {
        this.userCanPresent = userCanPresent;
    }

    @JsonProperty("UserCanRename")
    public Boolean isUserCanRename() {
        return userCanRename;
    }

    public void setUserCanRename(Boolean userCanRename) {
        this.userCanRename = userCanRename;
    }

    @JsonProperty("UserCanWrite")
    public Boolean isUserCanWrite() {
        return userCanWrite;
    }

    public void setUserCanWrite(Boolean userCanWrite) {
        this.userCanWrite = userCanWrite;
    }

    @JsonProperty("UserFriendlyName")
    public String getUserFriendlyName() {
        return userFriendlyName;
    }

    public void setUserFriendlyName(String userFriendlyName) {
        this.userFriendlyName = userFriendlyName;
    }

    @JsonProperty("UserInfo")
    public String getUserInfo() {
        return userInfo;
    }

    public void setUserInfo(String userInfo) {
        this.userInfo = userInfo;
    }

    @JsonProperty("SupportsDeleteFile")
    public Boolean getSupportsDeleteFile() {
        return supportsDeleteFile;
    }

    public void setSupportsDeleteFile(Boolean supportsDeleteFile) {
        this.supportsDeleteFile = supportsDeleteFile;
    }
}