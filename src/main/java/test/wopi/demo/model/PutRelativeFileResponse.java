package test.wopi.demo.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public class PutRelativeFileResponse {

    @JsonProperty("Name")
    private String name;

    @JsonProperty("Url")
    private String url;

    @JsonProperty("HostEditUrl")
    private String hostEditUrl;

    @JsonProperty("HostViewUrl")
    private String hostViewUrl;

    // 可选，告诉客户端这个文件是新建的
    @JsonProperty("IsNew")
    private boolean isNew;

    // Getters and Setters

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getHostEditUrl() {
        return hostEditUrl;
    }

    public void setHostEditUrl(String hostEditUrl) {
        this.hostEditUrl = hostEditUrl;
    }

    public String getHostViewUrl() {
        return hostViewUrl;
    }

    public void setHostViewUrl(String hostViewUrl) {
        this.hostViewUrl = hostViewUrl;
    }

    public boolean isNew() {
        return isNew;
    }

    public void setNew(boolean aNew) {
        isNew = aNew;
    }
}

