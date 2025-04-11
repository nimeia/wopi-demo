package test.wopi.demo.util;


import jakarta.servlet.http.HttpServletRequest;

public class WopiHeaders {

    public static final String HEADER_X_WOPI_LOCK = "X-WOPI-Lock";
    public static final String HEADER_X_WOPI_OLD_LOCK = "X-WOPI-OldLock";
    public static final String HEADER_X_WOPI_OVERRIDE = "X-WOPI-Override";
    public static final String HEADER_X_WOPI_REQUESTED_NAME = "X-WOPI-RequestedName";
    public static final String HEADER_X_WOPI_ITEM_VERSION = "X-WOPI-ItemVersion";
    public static final String HEADER_AUTHORIZATION = "Authorization";
    public static final String HEADER_X_WOPI_LOCK_FAILURE_REASON = "X-WOPI-LockFailureReason";
    public static final String HEADER_X_WOPI_LOCKED_BY_OTHER_INTERFACE = "X-WOPI-LockedByOtherInterface";
    public static final String HEADER_X_WOPI_RELATIVE_TARGET = "X-WOPI-RelativeTarget";
    public static final String HEADER_X_WOPI_SUGGESTED_TARGET = "X-WOPI-SuggestedTarget";
    public static final String HEADER_X_WOPI_VALID_RELATIVE_TARGET = "X-WOPI-ValidRelativeTarget";
    public static final String HEADER_X_WOPI_OVERWRITE_RELATIVE_TARGET = "X-WOPI-OverwriteRelativeTarget";
    public static final String HEADER_BEARER_ = "Bearer ";
    private final String accessToken;
    private final String lock;
    private final String oldLock;
    private final String override;
    private final String requestedName;
    private final String itemVersion;

    public WopiHeaders(HttpServletRequest request) {
        this.accessToken = extractToken(request.getHeader(HEADER_AUTHORIZATION));
        this.lock = request.getHeader(HEADER_X_WOPI_LOCK);
        this.oldLock = request.getHeader(HEADER_X_WOPI_OLD_LOCK);
        this.override = request.getHeader(HEADER_X_WOPI_OVERRIDE);
        this.requestedName = request.getHeader(HEADER_X_WOPI_REQUESTED_NAME);
        this.itemVersion = request.getHeader(HEADER_X_WOPI_ITEM_VERSION);
    }

    private String extractToken(String authHeader) {
        if (authHeader != null && authHeader.startsWith(HEADER_BEARER_)) {
            return authHeader.substring(HEADER_BEARER_.length());
        }
        return null;
    }

    // Getters
    public String getAccessToken() {
        return accessToken;
    }

    public String getLock() {
        return lock;
    }

    public String getOldLock() {
        return oldLock;
    }

    public String getOverride() {
        return override;
    }

    public String getRequestedName() {
        return requestedName;
    }

    public String getItemVersion() {
        return itemVersion;
    }
}

