package com.collector.youtube;

import com.collector.domain.*;
import com.google.gson.*;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class YoutubeCommentFetcher implements CommentFetcher {

    private static final String SEARCH_URL =
            "https://www.googleapis.com/youtube/v3/search?part=snippet&type=video&maxResults=10&q=%s&key=%s";

    private static final String COMMENT_URL =
            "https://www.googleapis.com/youtube/v3/commentThreads?part=snippet&videoId=%s&maxResults=50&key=%s";

    @Override
    public List<Comment> fetchComments(CollectRequest request) {

        System.out.println("🔍 Đang tìm video với keyword: " + request.getKeyword());

        List<String> videoIds = searchVideos(request.getKeyword(), request.getApiKey());

        System.out.println("📌 Tìm thấy " + videoIds.size() + " video.");

        List<Comment> allComments = new ArrayList<>();

        for (String videoId : videoIds) {
            allComments.addAll(fetchCommentsFromVideo(videoId, request.getApiKey()));
        }

        return allComments;
    }
    private List<String> searchVideos(String keyword, String apiKey) {
        List<String> ids = new ArrayList<>();
        try {
            String url = String.format(SEARCH_URL, keyword, apiKey);
            JsonObject json = callApi(url);

            JsonArray items = json.getAsJsonArray("items");
            for (JsonElement item : items) {
                JsonObject idObj = item.getAsJsonObject().getAsJsonObject("id");
                String videoId = idObj.get("videoId").getAsString();
                ids.add(videoId);
            }
        } catch (Exception e) {
            System.err.println("❌ Lỗi tìm video: " + e.getMessage());
        }
        return ids;
    }
    private List<Comment> fetchCommentsFromVideo(String videoId, String apiKey) {

        System.out.println("💬 Đang lấy comment từ videoId = " + videoId);

        List<Comment> list = new ArrayList<>();
        try {
            String url = String.format(COMMENT_URL, videoId, apiKey);
            JsonObject json = callApi(url);

            JsonArray items = json.getAsJsonArray("items");

            for (JsonElement item : items) {
                JsonObject snippet = item.getAsJsonObject()
                        .getAsJsonObject("snippet")
                        .getAsJsonObject("topLevelComment")
                        .getAsJsonObject("snippet");

                String author = snippet.get("authorDisplayName").getAsString();
                String text = snippet.get("textDisplay").getAsString();
                String id = snippet.get("videoId").getAsString();
                String publishedAt = snippet.get("publishedAt").getAsString();

                Comment c = new Comment(
                        id,
                        author,
                        text,
                        Instant.parse(publishedAt),
                        "YOUTUBE"
                );

                list.add(c);
            }

        } catch (Exception e) {
            System.err.println("❌ Lỗi lấy comment video: " + e.getMessage());
        }

        return list;
    }
    private JsonObject callApi(String urlStr) throws Exception {

        URL url = new URL(urlStr);
        HttpURLConnection con = (HttpURLConnection) url.openConnection();

        con.setRequestMethod("GET");
        con.setConnectTimeout(5000);
        con.setReadTimeout(5000);

        BufferedReader in =
                new BufferedReader(new InputStreamReader(con.getInputStream()));

        String inputLine;
        StringBuilder content = new StringBuilder();

        while ((inputLine = in.readLine()) != null) {
            content.append(inputLine);
        }

        in.close();
        con.disconnect();

        return JsonParser.parseString(content.toString()).getAsJsonObject();
    }
}