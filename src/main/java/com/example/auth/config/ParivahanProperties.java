package com.example.auth.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "parivahan")
public class ParivahanProperties {

    private Token token = new Token();
    private View view = new View();
    private Timeout timeout = new Timeout();
    private int tokenRefreshSkewSeconds = 30;

    public static class Token {
        private String url;
        public String getUrl() { return url; }
        public void setUrl(String url) { this.url = url; }
    }

    public static class View {
        private String url;
        public String getUrl() { return url; }
        public void setUrl(String url) { this.url = url; }
    }

    public static class Timeout {
        private int connectMs = 5000;
        private int readMs = 30000;
        public int getConnectMs() { return connectMs; }
        public void setConnectMs(int connectMs) { this.connectMs = connectMs; }
        public int getReadMs() { return readMs; }
        public void setReadMs(int readMs) { this.readMs = readMs; }
    }

    public Token getToken() { return token; }
    public void setToken(Token token) { this.token = token; }
    public View getView() { return view; }
    public void setView(View view) { this.view = view; }
    public Timeout getTimeout() { return timeout; }
    public void setTimeout(Timeout timeout) { this.timeout = timeout; }
    public int getTokenRefreshSkewSeconds() { return tokenRefreshSkewSeconds; }
    public void setTokenRefreshSkewSeconds(int tokenRefreshSkewSeconds) {
        this.tokenRefreshSkewSeconds = tokenRefreshSkewSeconds;
    }
}