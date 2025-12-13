package com.collector.reddit;

import com.collector.domain.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
public class RedditCommentFetcher implements CommentFetcher {
    private static final String BASE_URL = "https://api.pullpush.io/reddit/search/submission/";
    private static final int PAGE_SIZE = 100;   
    private static final int MAX_PAGES = 10;    

    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public List<Comment> fetchComments(CollectRequest request) {

        if (request.getSource() != SourceType.REDDIT) {
            throw new IllegalArgumentException("RedditCommentFetcher chỉ dùng cho REDDIT");
        }

        String keyword = request.getKeyword();
        LocalDate startDate = request.getStartDate();
        LocalDate endDate = request.getEndDate();
        long startEpoch = startDate.atStartOfDay(ZoneOffset.UTC).toEpochSecond();
        long endEpoch = endDate.plusDays(1).atStartOfDay(ZoneOffset.UTC).toEpochSecond() - 1; // inclusive

        Instant startInstant = Instant.ofEpochSecond(startEpoch);
        Instant endInstant = Instant.ofEpochSecond(endEpoch);

        List<Comment> all = new ArrayList<>();

        try {
            String encodedKeyword = URLEncoder.encode(keyword, "UTF-8");

            long before = endEpoch;  // sort desc, đi lùi dần
            int page = 0;

            while (page < MAX_PAGES) {
                StringBuilder sb = new StringBuilder(BASE_URL)
                        .append("?q=").append(encodedKeyword)
                        .append("&after=").append(startEpoch)
                        .append("&before=").append(before)
                        .append("&size=").append(PAGE_SIZE)
                        .append("&sort=desc")
                        .append("&sort_type=created_utc");

                String url = sb.toString();
                System.out.println("🔎 Reddit (Pushshift) page " + (page + 1) + " keyword = " + keyword);

                JsonNode root = callApi(url);
                JsonNode data = root.path("data");

                if (!data.isArray() || data.size() == 0) {
                    break;
                }

                long oldestInPage = before; // để cập nhật cho lần sau

                for (JsonNode d : data) {
                    long createdUtc = d.path("created_utc").asLong(0);
                    if (createdUtc == 0) {
                        continue;
                    }

                    Instant createdAt = Instant.ofEpochSecond(createdUtc);
                    if (createdAt.isBefore(startInstant) || createdAt.isAfter(endInstant)) {
                        continue;
                    }

                    String title     = getText(d, "title", "");
                    String selftext  = getText(d, "selftext", "");
                    String author    = getText(d, "author", "[unknown]");
                    String subreddit = getText(d, "subreddit", "");
                    String id        = getText(d, "id", "");
                    String link = getText(d, "full_link", null);

                    if (link == null || link.isEmpty()) {
                        String perma = getText(d, "permalink", "");
                        if (!perma.isEmpty()) {
                            link = "https://www.reddit.com" + perma;
                        }
                    }


                    StringBuilder text = new StringBuilder();
                    if (!subreddit.isEmpty()) {
                        text.append("[").append(subreddit).append("] ");
                    }
                    text.append(title);
                    if (!selftext.isEmpty()) {
                        text.append("\n\n").append(selftext);
                    }
                    if (link != null && !link.isEmpty()) {
                        text.append("\n\n").append(link);
                    }

                    Comment c = new Comment(
                            link != null && !link.isEmpty() ? link : "reddit:" + id,
                            author,
                            text.toString(),
                            createdAt,
                            "REDDIT"
                    );

                    all.add(c);

                    // update oldest
                    if (createdUtc < oldestInPage) {
                        oldestInPage = createdUtc;
                    }
                }

                if (oldestInPage >= before) {
                    break; 
                }

                before = oldestInPage - 1;
                page++;
                Thread.sleep(800); 
            }

        } catch (Exception e) {
            System.err.println("❌ Lỗi khi fetch Reddit (Pushshift/PullPush): " + e.getMessage());
            e.printStackTrace();
        }

        System.out.println("✅ Reddit (Pushshift) fetch xong, tổng số bài: " + all.size());
        return all;
    }
    protected String getText(JsonNode node, String field, String defaultValue) {
        JsonNode n = node.path(field);
        if (n.isMissingNode() || n.isNull()) {
            return defaultValue;
        }
        String v = n.asText();
        return (v == null || v.isEmpty()) ? defaultValue : v;
    }


    protected JsonNode callApi(String urlStr) throws Exception {
        URL url = new URL(urlStr);
        HttpURLConnection con = (HttpURLConnection) url.openConnection();

        con.setRequestMethod("GET");
        con.setRequestProperty("User-Agent", "Mozilla/5.0");
        con.setConnectTimeout(10000);
        con.setReadTimeout(10000);

        int code = con.getResponseCode();
        if (code != 200) {
            throw new RuntimeException("HTTP " + code + " khi gọi " + urlStr);
        }

        BufferedReader in = new BufferedReader(
                new InputStreamReader(con.getInputStream(), StandardCharsets.UTF_8)
        );

        StringBuilder sb = new StringBuilder();
        String line;

        while ((line = in.readLine()) != null) {
            sb.append(line);
        }
        in.close();

        return mapper.readTree(sb.toString());
    }
}