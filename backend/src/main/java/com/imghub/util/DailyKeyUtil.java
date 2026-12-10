package com.imghub.util;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 后台入口的「当日密钥」。
 *
 * 不落库：每天一个，用 HMAC-SHA256(secret, 日期) 算出来，同一天在服务端永远算出同一串。
 * 这样不用建表、不用跑定时任务，也不会因为重启而错乱。
 *
 * 有效期：当天 00:00 到次日 02:00（凌晨那会儿还在用电脑的人，昨天的密钥还认）。
 */
@Component
public class DailyKeyUtil {

    /** 去掉 0/O/1/I 这种容易看错的字符 */
    private static final String ALPHABET = "23456789ABCDEFGHJKLMNPQRSTUVWXYZ";
    private static final DateTimeFormatter DATE = DateTimeFormatter.ISO_LOCAL_DATE;

    @Value("${app.key-secret:}")
    private String secret;

    @PostConstruct
    void checkSecret() {
        if (secret == null || secret.isBlank()) {
            throw new IllegalStateException(
                    "app.key-secret 未配置：请设置环境变量 APP_KEY_SECRET，"
                            + "或在 application-local.yml 中配置 app.key-secret");
        }
    }

    public String todayKey() {
        return keyFor(LocalDate.now());
    }

    public String keyFor(LocalDate date) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec((secret + ":" + date.format(DATE)).getBytes(StandardCharsets.UTF_8),
                    "HmacSHA256"));
            byte[] raw = mac.doFinal("imghub-access".getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(10);
            for (int i = 0; i < 10; i++) {
                sb.append(ALPHABET.charAt(((raw[i] & 0xFF) * ALPHABET.length()) / 256));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new IllegalStateException("生成每日密钥失败", e);
        }
    }

    /** 今天有效；凌晨 2 点前，昨天的密钥还算数 */
    public boolean isValid(String key) {
        if (key == null) return false;
        String normalized = key.trim().toUpperCase().replace("-", "").replace(" ", "");
        if (normalized.isEmpty()) return false;
        if (normalized.equals(todayKey())) return true;
        return LocalDateTime.now().getHour() < 2
                && normalized.equals(keyFor(LocalDate.now().minusDays(1)));
    }

    public String today() {
        return LocalDate.now().format(DATE);
    }

    public LocalDateTime expireAt() {
        return LocalDate.now().plusDays(1).atTime(2, 0);
    }
}