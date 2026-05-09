package com.example.sp.Controller;

import com.example.sp.Entity.User;
import com.example.sp.Service.UserService;
import com.example.sp.config.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@RestController
@RequestMapping("/oauth/qq")
@CrossOrigin(origins = "*")
public class OauthController {
    @Autowired
    private UserService userService;
    @Autowired
    private RestTemplate restTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @PostMapping("/callback")
    public ResponseEntity<?> qqCallback(@RequestBody Map<String, String> body) {
        if (body == null || body.get("code") == null || body.get("code").trim().isEmpty()) {
            return ResponseEntity.badRequest().body(ApiResponse.error("缺少授权码", 400));
        }
        String code = body.get("code").trim();

        String appId = env("QQ_APP_ID");
        String appKey = env("QQ_APP_KEY");
        String redirectUri = env("QQ_REDIRECT_URI");
        if (isBlank(appId) || isBlank(appKey) || isBlank(redirectUri)) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("服务器未配置QQ OAuth，请设置环境变量: QQ_APP_ID, QQ_APP_KEY, QQ_REDIRECT_URI", 500));
        }

        String openid;
        try {
            String tokenUrl = "https://graph.qq.com/oauth2.0/token"
                    + "?grant_type=authorization_code"
                    + "&client_id=" + url(appId)
                    + "&client_secret=" + url(appKey)
                    + "&code=" + url(code)
                    + "&redirect_uri=" + url(redirectUri);
            String tokenResp = restTemplate.getForObject(tokenUrl, String.class);
            String accessToken = parseAccessToken(tokenResp);
            if (isBlank(accessToken)) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(ApiResponse.error("获取access_token失败", 400));
            }

            String meUrl = "https://graph.qq.com/oauth2.0/me?access_token=" + url(accessToken);
            String meResp = restTemplate.getForObject(meUrl, String.class);
            openid = parseOpenId(meResp);
            if (isBlank(openid)) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(ApiResponse.error("获取openid失败", 400));
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("QQ授权失败: " + e.getMessage(), 500));
        }

        Optional<User> userOpt = userService.findUserByEmail(openid + "@qq.oauth.local");
        User user;
        if (userOpt.isPresent()) {
            user = userOpt.get();
            try {
                userService.updateLastLoginTime(user.getId());
                userService.incrementLoginCount(user.getId());
            } catch (Exception ignored) {}
        } else {
            String baseUsername = "qq_" + openid.substring(Math.max(0, openid.length() - 8));
            String username = baseUsername;
            int idx = 1;
            while (userService.existsByUsername(username)) {
                username = baseUsername + "_" + idx;
                idx++;
            }
            String email = openid + "@qq.oauth.local";
            if (userService.existsByEmail(email)) {
                email = openid + "+" + UUID.randomUUID().toString().substring(0, 6) + "@qq.oauth.local";
            }
            user = new User();
            user.setUsername(username);
            user.setPassword(UUID.randomUUID().toString().replace("-", ""));
            user.setEmail(email);
            user.setNickname("QQ用户" + openid.substring(0, Math.min(6, openid.length())));
            user.setRole(User.UserRole.USER);
            user.setStatus(User.UserStatus.ACTIVE);
            try {
                user = userService.registerUser(user);
            } catch (RuntimeException e) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponse.error(e.getMessage(), 400));
            } catch (Exception e) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ApiResponse.error("创建用户失败: " + e.getMessage(), 500));
            }
        }
        Map<String, Object> loginData = new HashMap<>();
        loginData.put("token", "dummy-token-" + System.currentTimeMillis());
        Map<String, Object> userMap = new HashMap<>();
        userMap.put("id", user.getId());
        userMap.put("username", user.getUsername());
        userMap.put("email", user.getEmail());
        userMap.put("nickname", user.getNickname() != null ? user.getNickname() : user.getUsername());
        userMap.put("role", user.getRole().toString());
        userMap.put("avatar", user.getAvatar());
        loginData.put("user", userMap);
        return ResponseEntity.ok(ApiResponse.success("登录成功", loginData));
    }

    private Map<String, String> cachedEnvFromFile;
    private long cachedEnvTimestamp = 0L;
    private String env(String key) {
        String v = System.getenv(key);
        if (v != null && !v.trim().isEmpty()) return v.trim();
        // fallback to env file
        Map<String, String> m = loadEnvFromFile();
        if (m != null) {
            String fv = m.get(key);
            if (fv != null) return fv.trim();
        }
        return null;
    }
    private synchronized Map<String, String> loadEnvFromFile() {
        long now = System.currentTimeMillis();
        if (cachedEnvFromFile != null && (now - cachedEnvTimestamp) < 30_000) {
            return cachedEnvFromFile;
        }
        String baseDir = System.getProperty("user.dir");
        Path[] envPaths = new Path[]{
                Paths.get(baseDir, "src", "env", ".env"),
                Paths.get(baseDir, "env", ".env"),
                Paths.get(baseDir, "sp", "src", "env", ".env")
        };
        Map<String, String> map = new HashMap<>();
        for (Path p : envPaths) {
            try {
                if (Files.exists(p)) {
                    for (String line : Files.readAllLines(p)) {
                        String l = line.trim();
                        if (l.isEmpty() || l.startsWith("#")) continue;
                        int eq = l.indexOf('=');
                        if (eq > 0) {
                            String k = l.substring(0, eq).trim();
                            String val = l.substring(eq + 1).trim();
                            if ((val.startsWith("\"") && val.endsWith("\"")) ||
                                (val.startsWith("'") && val.endsWith("'")) ||
                                (val.startsWith("`") && val.endsWith("`"))) {
                                val = val.substring(1, val.length() - 1).trim();
                            }
                            map.put(k, val);
                        }
                    }
                    // merge strategy: first found file wins; continue to allow overrides
                }
            } catch (Exception ignored) {}
        }
        cachedEnvFromFile = map;
        cachedEnvTimestamp = now;
        return map;
    }
    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
    private String url(String v) throws Exception {
        return URLEncoder.encode(v, "UTF-8");
    }
    private String parseAccessToken(String body) throws Exception {
        if (body == null) return null;
        if (body.contains("callback")) {
            int lp = body.indexOf('(');
            int rp = body.lastIndexOf(')');
            if (lp >= 0 && rp > lp) {
                String json = body.substring(lp + 1, rp);
                JsonNode node = objectMapper.readTree(json);
                String msg = node.has("error_description") ? node.get("error_description").asText() : "QQ接口错误";
                throw new RuntimeException(msg);
            }
        }
        String[] parts = body.split("&");
        for (String p : parts) {
            if (p.startsWith("access_token=")) {
                return p.substring("access_token=".length());
            }
        }
        return null;
    }
    private String parseOpenId(String body) throws Exception {
        if (body == null) return null;
        int lp = body.indexOf('(');
        int rp = body.lastIndexOf(')');
        String json = (lp >= 0 && rp > lp) ? body.substring(lp + 1, rp) : body;
        JsonNode node = objectMapper.readTree(json);
        if (node.has("openid")) {
            return node.get("openid").asText();
        }
        return null;
    }

    private String sha1Hex(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-1");
            byte[] bytes = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            return UUID.randomUUID().toString().replace("-", "");
        }
    }
}
