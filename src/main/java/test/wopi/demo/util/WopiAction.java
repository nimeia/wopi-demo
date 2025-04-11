package test.wopi.demo.util;


/**
 * 表示 WOPI Discovery XML 中的单个 action。
 */
public class WopiAction {
    private String app;       // 应用名称，如 Word、Excel、PowerPoint
    private String name;      // 操作名，如 view、edit、embedview 等
    private String ext;       // 支持的文件扩展名
    private String urlSrc;    // 启动 Office 的 URL（不含 WOPISrc 参数）
    private boolean isDefault; // 是否是默认操作

    public String getApp() {
        return app;
    }

    public void setApp(String app) {
        this.app = app;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getExt() {
        return ext;
    }

    public void setExt(String ext) {
        this.ext = ext;
    }

    public String getUrlSrc() {
        return urlSrc;
    }

    public void setUrlSrc(String urlSrc) {
        this.urlSrc = urlSrc;
    }

    public boolean isDefault() {
        return isDefault;
    }

    public void setDefault(boolean aDefault) {
        isDefault = aDefault;
    }

    @Override
    public String toString() {
        return "WopiAction{" +
                "app='" + app + '\'' +
                ", name='" + name + '\'' +
                ", ext='" + ext + '\'' +
                ", urlSrc='" + urlSrc + '\'' +
                ", isDefault=" + isDefault +
                '}';
    }
}