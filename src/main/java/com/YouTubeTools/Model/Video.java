package com.YouTubeTools.Model;

import java.util.*;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Video {

    private String id;
    private String title;
    private String channelTitle;
    private List<String> tags;

    // ✅ For frontend copy button
    public String getTagsAsString() {
        if (tags == null || tags.isEmpty()) return "";
        return String.join(", ", tags);
    }
}
