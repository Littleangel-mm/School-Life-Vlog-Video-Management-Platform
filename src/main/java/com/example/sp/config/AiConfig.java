package com.example.sp.config;

import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Component
public class AiConfig {
    private String sanitize(String v) {
        if (v == null) return null;
        String s = v.trim();
        int ws = s.indexOf(' ');
        if (ws > 0) s = s.substring(0, ws);
        if ((s.startsWith("\"") && s.endsWith("\"")) ||
            (s.startsWith("'") && s.endsWith("'")) ||
            (s.startsWith("`") && s.endsWith("`"))) {
            s = s.substring(1, s.length() - 1);
        }
        return s.trim();
    }
    public String getApiKey() {
        String envVar = System.getenv("OPENAI_API_KEY");
        if (envVar != null && !envVar.isEmpty()) return envVar;
        String apiKeyEnv = System.getenv("API_KEY");
        if (apiKeyEnv != null && !apiKeyEnv.isEmpty()) return apiKeyEnv;
        String baseDir = System.getProperty("user.dir");
        Path[] envPaths = new Path[]{
                Paths.get(baseDir, "src", "env", ".env"),
                Paths.get(baseDir, "sp", "src", "env", ".env"),
                Paths.get(baseDir, "env", ".env")
        };
        for (Path envPath : envPaths) {
            try {
                if (Files.exists(envPath)) {
                    for (String line : Files.readAllLines(envPath)) {
                        String l = line.trim();
                        if (l.startsWith("API_KEY=")) {
                            String v = sanitize(l.substring("API_KEY=".length()));
                            if (v != null && !v.isEmpty()) return v;
                        }
                    }
                }
            } catch (Exception ignored) {}
        }
        // 兼容旧的 env 文件位置
        String[] candidates = new String[]{
                "env/OPENAI_API_KEY.txt",
                "env/OPENAI_API_KEY",
                "env/openai_api_key.txt",
                "env/openai_api_key"
        };
        for (String c : candidates) {
            Path p = Paths.get(baseDir, c);
            try {
                if (Files.exists(p)) {
                    String v = sanitize(Files.readString(p));
                    if (v != null && !v.isEmpty()) return v;
                }
            } catch (Exception ignored) {}
        }
        return null;
    }

    public String getApiUrl() {
        // 优先从环境变量读取完整URL
        String v = System.getenv("OPENAI_API_URL");
        if (v != null && !v.isEmpty()) {
            v = v.trim();
            // 如果已经是完整URL，直接返回
            if (v.contains("/chat/completions")) {
                return v;
            }
            // 否则添加 /chat/completions
            if (v.endsWith("/")) {
                return v + "chat/completions";
            }
            return v + "/chat/completions";
        }
        
        String baseDir = System.getProperty("user.dir");
        Path[] envPaths = new Path[]{
                Paths.get(baseDir, "src", "env", ".env"),
                Paths.get(baseDir, "sp", "src", "env", ".env"),
                Paths.get(baseDir, "env", ".env")
        };
        for (Path envPath : envPaths) {
            try {
                if (Files.exists(envPath)) {
                    for (String line : Files.readAllLines(envPath)) {
                        String l = line.trim();
                        if (l.startsWith("BASE_URL=")) {
                            String url = sanitize(l.substring("BASE_URL=".length()));
                            if (url != null && !url.isEmpty()) {
                                // 如果URL已经包含 /chat/completions，直接返回
                                if (url.contains("/chat/completions")) {
                                    return url;
                                }
                                // 否则添加 /chat/completions
                                if (url.endsWith("/")) {
                                    return url + "chat/completions";
                                }
                                return url + "/chat/completions";
                            }
                        }
                    }
                }
            } catch (Exception ignored) {}
        }
        // 默认使用硅基流动的API
        return "https://api.siliconflow.cn/v1/chat/completions";
    }

    public String getDefaultModel() {
        String v = System.getenv("OPENAI_MODEL");
        if (v != null && !v.isEmpty()) return v;
        String baseDir = System.getProperty("user.dir");
        Path[] envPaths = new Path[]{
                Paths.get(baseDir, "src", "env", ".env"),
                Paths.get(baseDir, "sp", "src", "env", ".env"),
                Paths.get(baseDir, "env", ".env")
        };
        for (Path envPath : envPaths) {
            try {
                if (Files.exists(envPath)) {
                    for (String line : Files.readAllLines(envPath)) {
                        String l = line.trim();
                        if (l.startsWith("MODEL=")) {
                            String m = sanitize(l.substring("MODEL=".length()));
                            if (m != null && !m.isEmpty()) return m;
                        }
                    }
                }
            } catch (Exception ignored) {}
        }
        return "Qwen/Qwen2.5-7B-Instruct";
    }
}