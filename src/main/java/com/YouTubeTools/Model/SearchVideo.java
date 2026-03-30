package com.YouTubeTools.Model;

import lombok.*;
import java.util.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SearchVideo {

    private Video primaryVideo;
    private List<Video> relatedVideos;

    // ✅ For "Copy All" button
    public String getAllTagsAsString() {
        if (relatedVideos == null) return "";

        List<String> allTags = new ArrayList<>();

        for (Video video : relatedVideos) {
            if (video.getTags() != null) {
                allTags.addAll(video.getTags());
            }
        }

        return String.join(", ", allTags);
    }
}
