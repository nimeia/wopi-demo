package test.wopi.demo.util;

/**
 * WOPI Header 常量类，包含所有常见的请求和响应头字段。
 * 这些常量用于规范化 Header 的命名，方便维护和使用。
 */
public class WopiHeaderConstants {

    //禁止初始化
    private WopiHeaderConstants() {
    }

    // 请求头常量
    /**
     * Authorization Header：用于传递 Bearer Token（<token> 是访问令牌）。
     * WOPI 客户端不一定需要在 Authorization 中传递 Token，但必须在所有 WOPI 操作中通过 URL 参数传递 Token。
     * 为了兼容性，WOPI 主机应当始终在 URL 参数中或没有 Authorization 时回退到 URL 参数传递 Token。
     */
    public static final String HEADER_AUTHORIZATION = "Authorization";

    /**
     * Bearer Token 的前缀。
     */
    public static final String HEADER_BEARER_ = "Bearer ";

    /**
     * X-Request-ID Header：用于关联日志和特定的 WOPI 请求，帮助主机记录请求活动。
     * 该字段用于日志关联和诊断追踪。
     */
    public static final String HEADER_X_REQUEST_ID = "X-Request-ID";

    /**
     * X-WOPI-AppEndpoint Header：指示发送请求的 WOPI 客户端的端点信息（如地理位置、数据中心等）。
     * 仅供日志记录，不应用于其他用途。
     */
    public static final String HEADER_X_WOPI_APP_ENDPOINT = "X-WOPI-AppEndpoint";

    /**
     * X-WOPI-RequestingApplication Header：指示发送请求的 WOPI 客户端应用程序。
     * 该字段仅用于日志记录。
     */
    public static final String HEADER_X_WOPI_REQUESTING_APPLICATION = "X-WOPI-RequestingApplication";

    /**
     * X-WOPI-ClientVersion Header：表示发送请求的 WOPI 客户端版本。
     * 此字段应仅用于日志记录。
     */
    public static final String HEADER_X_WOPI_CLIENT_VERSION = "X-WOPI-ClientVersion";

    /**
     * X-WOPI-CorrelationId Header：用于将 WOPI 主机日志活动与 WOPI 客户端活动关联。
     * 该字段在诊断和追踪过程中非常有用。
     */
    public static final String HEADER_X_WOPI_CORRELATION_ID = "X-WOPI-CorrelationId";

    /**
     * X-WOPI-DeviceId Header：表示请求来源设备的 ID，用于日志记录。
     * 该字段仅供日志用途，不应被用作其他功能。
     */
    public static final String HEADER_X_WOPI_DEVICE_ID = "X-WOPI-DeviceId";

    /**
     * X-WOPI-SessionId Header：用于将 WOPI 客户端活动与会话关联。
     * 该字段仅供日志用途。
     */
    public static final String HEADER_X_WOPI_SESSION_ID = "X-WOPI-SessionId";

    /**
     * X-WOPI-MachineName Header：指示发出请求的 WOPI 客户端机器名称，用于日志记录。
     * 该字段仅供日志用途。
     */
    public static final String HEADER_X_WOPI_MACHINE_NAME = "X-WOPI-MachineName";

    /**
     * X-WOPI-PerfTraceRequested Header：此 Header 为预留，未来可能用于性能跟踪。
     */
    public static final String HEADER_X_WOPI_PERF_TRACE_REQUESTED = "X-WOPI-PerfTraceRequested";

    /**
     * X-WOPI-Proof Header：此字段表示使用 SHA256 加密算法签名的数据。
     * 该 Header 用于验证请求是否来自 Microsoft 365 Web。
     */
    public static final String HEADER_X_WOPI_PROOF = "X-WOPI-Proof";

    /**
     * X-WOPI-ProofOld Header：表示签名数据，用于验证请求是否来自 Microsoft 365 Web。
     * 已弃用，建议使用 X-WOPI-Proof。
     */
    public static final String HEADER_X_WOPI_PROOF_OLD = "X-WOPI-ProofOld";

    /**
     * X-WOPI-TimeStamp Header：一个 64 位整数，表示从公元 0001 年 1 月 1 日午夜 12 点开始，到当前请求的时间所经过的 100 纳秒间隔。
     */
    public static final String HEADER_X_WOPI_TIMESTAMP = "X-WOPI-TimeStamp";

    // 响应头常量

    /**
     * Content-Type Header：根据响应体的类型设置正确的 MIME 类型。
     * 例如，当返回 JSON 格式的数据时，Content-Type 应为 application/json。
     */
    public static final String HEADER_CONTENT_TYPE = "Content-Type";

    /**
     * X-WOPI-HostEndpoint Header：表示处理请求的 WOPI 主机端点信息，类似于请求头中的 X-WOPI-AppEndpoint。
     * 该字段仅供日志记录，不应用于其他用途。
     */
    public static final String HEADER_X_WOPI_HOST_ENDPOINT = "X-WOPI-HostEndpoint";

    /**
     * X-WOPI-HostMachineName Header：指示 WOPI 主机服务器的名称，用于日志记录。
     * 该字段仅供日志用途。
     */
    public static final String HEADER_X_WOPI_HOST_MACHINE_NAME = "X-WOPI-MachineName";

    /**
     * X-WOPI-PerfTrace Header：该 Header 为预留，未来可能用于性能跟踪。
     */
    public static final String HEADER_X_WOPI_PERF_TRACE = "X-WOPI-PerfTrace";

    /**
     * X-WOPI-ServerError Header：当 WOPI 请求处理过程中发生错误时返回。
     * 该 Header 应该包含关于错误的详细信息。
     */
    public static final String HEADER_X_WOPI_SERVER_ERROR = "X-WOPI-ServerError";

    /**
     * X-WOPI-ServerVersion Header：指示处理请求的 WOPI 主机服务器的版本。
     * 该字段仅供日志用途，不应用于其他功能。
     */
    public static final String HEADER_X_WOPI_SERVER_VERSION = "X-WOPI-ServerVersion";
}