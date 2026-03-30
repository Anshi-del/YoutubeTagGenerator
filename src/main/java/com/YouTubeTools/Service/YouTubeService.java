package com.YouTubeTools.Service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.YouTubeTools.Model.SearchVideo;
import com.YouTubeTools.Model.Video;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class YouTubeService {

    private final WebClient webClient;

    public YouTubeService() {
        this.webClient = WebClient.create();
    }

    @Value("${youtube.api.key}")
    private String apiKey;

    @Value("${youtube.api.base.url}")
    private String baseUrl;

    @Value("${youtube.api.max.related.videos}")
    private int maxResults;

    public SearchVideo searchVideos(String videoTitle) {

        try {
            List<String> videoIds = searchForVideoIds(videoTitle);

            if (videoIds.isEmpty()) {
                return new SearchVideo(null, new ArrayList<>());
            }

            List<Video> videos = fetchVideoDetails(videoIds);

            Video primary = videos.get(0);
            List<Video> related = videos.size() > 1 ? videos.subList(1, videos.size()) : new ArrayList<>();

            return new SearchVideo(primary, related);

        } catch (Exception e) {
            return new SearchVideo(null, new ArrayList<>());
        }
    }

    private List<String> searchForVideoIds(String videoTitle) {

        SearchResponse response = webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .scheme("https")
                        .host("www.googleapis.com")
                        .path("/youtube/v3/search")
                        .queryParam("part", "snippet")
                        .queryParam("q", videoTitle)
                        .queryParam("type", "video")
                        .queryParam("maxResults", maxResults)
                        .queryParam("key", apiKey)
                        .build())
                .retrieve()
                .bodyToMono(SearchResponse.class)
                .block();

        if (response == null || response.items == null) {
            return Collections.emptyList();
        }

        return response.items.stream()
                .map(item -> item.id != null ? item.id.videoId : null)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    private List<Video> fetchVideoDetails(List<String> videoIds) {

        String ids = String.join(",", videoIds);

        VideoResponse response = webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .scheme("https")
                        .host("www.googleapis.com")
                        .path("/youtube/v3/videos")
                        .queryParam("part", "snippet")
                        .queryParam("id", ids)
                        .queryParam("key", apiKey)
                        .build())
                .retrieve()
                .bodyToMono(VideoResponse.class)
                .block();

        if (response == null || response.items == null) {
            return Collections.emptyList();
        }

        return response.items.stream()
                .map(item -> Video.builder()
                        .id(item.id)
                        .title(item.snippet.title)
                        .channelTitle(item.snippet.channelTitle)
                        .tags(item.snippet.tags != null ? item.snippet.tags : new ArrayList<>())
                        .build())
                .collect(Collectors.toList());
    }

    // DTOs
    static class SearchResponse {
        public List<SearchItem> items;
    }

    static class SearchItem {
        public Id id;
    }

    static class Id {
        public String videoId;
    }

    static class VideoResponse {
        public List<VideoItem> items;
    }

    static class VideoItem {
        public String id;
        public Snippet snippet;
    }

    static class Snippet {
        public String title;
        public String channelTitle;
        public List<String> tags;
    }
}
