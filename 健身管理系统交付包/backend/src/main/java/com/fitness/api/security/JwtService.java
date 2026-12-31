package com.fitness.api.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

/** 轻量 JWT（HS256），无额外依赖，生产可替换为 jjwt 等成熟库 */
@Component
public class JwtService {
    private final String secret;
    private final long expireMillis;

    public JwtService(@Value("${jwt.secret}") String secret,
                      @Value("${jwt.expire-minutes}") long minutes) {
        this.secret = secret;
        this.expireMillis = minutes * 60_000L;
    }

    public String generate(String username, String role) {
        long now = System.currentTimeMillis();
        String header = b64("{\"alg\":\"HS256\",\"typ\":\"JWT\"}");
        String payload = b64("{\"sub\":\"" + username + "\",\"role\":\"" + role + "\",\"exp\":" + (now + expireMillis) + "}");
        String data = header + "." + payload;
        return data + "." + sign(data);
    }

    /** 解析并校验，失败抛异常；返回 {sub, role} */
    public Map<String, String> parse(String token) {
        String[] parts = token.split("\\.");
        if (parts.length != 3) {
            throw new RuntimeException("非法令牌");
        }
        String data = parts[0] + "." + parts[1];
        if (!sign(data).equals(parts[2])) {
            throw new RuntimeException("签名校验失败");
        }
        String json = new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8);
        long exp = Long.parseLong(extract(json, "exp"));
        if (exp < System.currentTimeMillis()) {
            throw new RuntimeException("令牌已过期");
        }
        Map<String, String> map = new HashMap<>();
        map.put("sub", extract(json, "sub"));
        map.put("role", extract(json, "role"));
        return map;
    }

    private String extract(String json, String key) {
        return json.replaceAll(".*\"" + key + "\":\"?([^,\"}]+)\"?,?.*", "$1").replaceAll("\\}", "");
    }

    private String b64(String s) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(s.getBytes(StandardCharsets.UTF_8));
    }

    private String sign(String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException("JWT 签名失败", e);
        }
    }
}
