package com.example.auth.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "itms")
public class ItmsProperties
{

    private String baseUrl;
    private String authenticatePath = "/authenticate";
    private String groupName = "Challan";
    private String appName = "itmschallan";
    private String password;
    private int tokenTtlSeconds = 300;
    private int refreshBufferSeconds = 30;
    private int connectTimeoutMs = 5000;
    private int readTimeoutMs = 10000;

    // getters / setters
    public String getBaseUrl() { return baseUrl; }
    public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }
    public String getAuthenticatePath() { return authenticatePath; }
    public void setAuthenticatePath(String authenticatePath) { this.authenticatePath = authenticatePath; }
    public String getGroupName() { return groupName; }
    public void setGroupName(String groupName) { this.groupName = groupName; }
    public String getAppName() { return appName; }
    public void setAppName(String appName) { this.appName = appName; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public int getTokenTtlSeconds() { return tokenTtlSeconds; }
    public void setTokenTtlSeconds(int tokenTtlSeconds) { this.tokenTtlSeconds = tokenTtlSeconds; }
    public int getRefreshBufferSeconds() { return refreshBufferSeconds; }
    public void setRefreshBufferSeconds(int refreshBufferSeconds) { this.refreshBufferSeconds = refreshBufferSeconds; }
    public int getConnectTimeoutMs() { return connectTimeoutMs; }
    public void setConnectTimeoutMs(int connectTimeoutMs) { this.connectTimeoutMs = connectTimeoutMs; }
    public int getReadTimeoutMs() { return readTimeoutMs; }
    public void setReadTimeoutMs(int readTimeoutMs) { this.readTimeoutMs = readTimeoutMs; }
    
}