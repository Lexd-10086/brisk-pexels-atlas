package com.imghub.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.imghub.entity.Image;
import lombok.extern.slf4j.Slf4j;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 通过 Pexels 网站公开搜索接口（网站前端内部 API）检索图片，无需个人 API Key。
 *
 * 注意：该接口不是 Pexels 官方文档 API，没有配额 SLA，路径/字段/标识均可能随时变更，
 * 仅适合低频同步使用。本类已内置浏览器请求头、请求限速、失败重试与每页条数上限处理。
 */
@Component
@Slf4j
public class PexelsApiUtil {

    private static final String SEARCH_URL = "https://www.pexels.com/en-us/api/v3/search/photos";
    /**
     * 网站前端公开使用的固定标识（非个人密钥），通过配置注入，
     * 默认留空，未配置时同步会给出明确提示。
     */
    @Value("${pexels.secret-key:}")
    private String secretKey;
    private static final String USER_AGENT =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 "
                    + "(KHTML, like Gecko) Chrome/130.0.0.0 Safari/537.36";

    /** 网站接口每页实际最多返回 24 条 */
    public static final int MAX_PER_PAGE = 24;
    /** 相邻请求最小间隔（毫秒），避免触发反爬 */
    private static final long REQUEST_INTERVAL_MS = 1500L;

    private String requireSecretKey() {
        if (secretKey == null || secretKey.isBlank()) {
            throw new IllegalStateException(
                    "pexels.secret-key 未配置，无法同步图片：请设置环境变量 PEXELS_SECRET_KEY，"
                            + "或在 application-local.yml 中配置 pexels.secret-key");
        }
        return secretKey;
    }

    private final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build();

    private final ObjectMapper objectMapper = new ObjectMapper();

    /** 标签中英翻译器：将 Pexels 返回的英文标签转成中文 */
    private final TagTranslator tagTranslator;

    private volatile long lastRequestAt = 0L;

    public PexelsApiUtil(TagTranslator tagTranslator) {
        this.tagTranslator = tagTranslator;
    }

    public List<Image> search(String query, int perPage, int page, Long categoryId) {
        int size = Math.min(Math.max(perPage, 1), MAX_PER_PAGE);
        String url = SEARCH_URL
                + "?query=" + URLEncoder.encode(query, StandardCharsets.UTF_8)
                + "&per_page=" + size
                + "&page=" + page
                + "&orientation=all&size=all&color=all&seo_tags=true";

        Request request = new Request.Builder()
                .url(url)
                .addHeader("User-Agent", USER_AGENT)
                .addHeader("Accept", "application/json")
                .addHeader("Secret-Key", requireSecretKey())
                .build();

        for (int attempt = 1; attempt <= 3; attempt++) {
            throttle();
            try (Response response = client.newCall(request).execute()) {
                lastRequestAt = System.currentTimeMillis();
                if (response.isSuccessful() && response.body() != null) {
                    JsonNode root = objectMapper.readTree(response.body().string());
                    JsonNode data = root.get("data");
                    List<Image> images = new ArrayList<>();
                    if (data != null && data.isArray()) {
                        for (JsonNode item : data) {
                            images.add(mapImage(item, query, categoryId));
                        }
                    }
                    return images;
                }
                log.warn("Pexels web API returned status: {} for query='{}' page={} (attempt {})",
                        response.code(), query, page, attempt);
            } catch (Exception e) {
                log.error("Pexels web API call failed for query='{}' page={} (attempt {}): {}",
                        query, page, attempt, e.getMessage());
            }
            if (attempt < 3) {
                sleep(3000L * attempt);
            }
        }
        return new ArrayList<>();
    }

    /** 保证相邻请求之间至少间隔 REQUEST_INTERVAL_MS */
    private void throttle() {
        long wait = REQUEST_INTERVAL_MS - (System.currentTimeMillis() - lastRequestAt);
        if (wait > 0) {
            sleep(wait);
        }
    }

    private void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private Image mapImage(JsonNode item, String query, Long categoryId) {
        JsonNode a = item.path("attributes");
        String id = a.path("id").asText(item.path("id").asText());

        Image image = new Image();
        image.setPexelsId(id);

        String alt = firstNonBlank(a, "alt", "description", "title");
        if (alt == null || alt.isBlank()) {
            alt = query;
        }
        image.setTitle(alt.length() > 255 ? alt.substring(0, 255) : alt);

        JsonNode user = a.path("user");
        String name = (user.path("first_name").asText("") + " " + user.path("last_name").asText("")).trim();
        if (name.isBlank()) {
            name = user.path("username").asText("Pexels");
        }
        image.setPhotographer(name);
        String username = user.path("username").asText("");
        image.setPhotographerUrl(
                username.isBlank() ? "https://www.pexels.com/" : "https://www.pexels.com/@" + username);

        image.setWidth(a.path("width").asInt(0));
        image.setHeight(a.path("height").asInt(0));
        image.setAvgColor(toHex(a.path("main_color")));
        image.setCategoryId(categoryId);

        StringBuilder tags = new StringBuilder();
        List<String> tagList = new ArrayList<>();
        JsonNode tagNode = a.path("tags");
        if (tagNode.isArray()) {
            for (JsonNode t : tagNode) {
                if (tagList.size() >= 6) {
                    break;
                }
                // Pexels 搜索接口的 tags 是对象数组 {name, search_term}
                String tagName = t.isObject() ? t.path("name").asText("") : t.asText("");
                if (tagName.isBlank()) {
                    continue;
                }
                // 英文标签翻译为中文，未命中映射时保留原文
                String zh = tagTranslator.translate(tagName);
                if (!tagList.contains(zh)) {
                    tagList.add(zh);
                }
            }
        }
        if (tagList.isEmpty()) {
            for (String w : query.split("\\s+")) {
                String zh = tagTranslator.translate(w);
                if (!zh.isBlank() && !tagList.contains(zh)) {
                    tagList.add(zh);
                }
            }
        }
        tags.append(String.join(",", tagList));
        String tagStr = tags.toString();
        image.setTags(tagStr.length() > 500 ? tagStr.substring(0, 500) : tagStr);

        JsonNode img = a.path("image");
        String original = "https://images.pexels.com/photos/" + id + "/pexels-photo-" + id + ".jpeg";
        image.setUrlOriginal(original);
        image.setUrlLarge(img.path("large").asText(original));
        image.setUrlMedium(img.path("medium").asText(img.path("large").asText(original)));
        image.setUrlSmall(img.path("small").asText(img.path("medium").asText(original)));
        return image;
    }

    private String firstNonBlank(JsonNode node, String... fields) {
        for (String f : fields) {
            JsonNode v = node.get(f);
            if (v != null && !v.isNull() && !v.asText().isBlank()) {
                return v.asText();
            }
        }
        return null;
    }

    /** main_color 为 [r,g,b] 数组，转换为 #rrggbb */
    private String toHex(JsonNode color) {
        if (!color.isArray() || color.size() < 3) {
            return "#CCCCCC";
        }
        return String.format("#%02x%02x%02x",
                clamp255(color.get(0).asInt(204)),
                clamp255(color.get(1).asInt(204)),
                clamp255(color.get(2).asInt(204)));
    }

    private int clamp255(int v) {
        return Math.max(0, Math.min(255, v));
    }
}
