package com.YouTubeTools.controller;

import com.YouTubeTools.Model.SearchVideo;
import com.YouTubeTools.Service.YouTubeService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/youtube")
public class YouTubeTagsController {

    @Autowired
    private YouTubeService youTubeService;

    @PostMapping("/search")
    public String videoTags(@RequestParam("videoTitle") String videoTitle, Model model) {

        if (videoTitle == null || videoTitle.trim().isEmpty()) {
            model.addAttribute("error", "Video Title is required");
            return "home";
        }

        try {
            SearchVideo result = youTubeService.searchVideos(videoTitle);

            model.addAttribute("primaryVideo", result.getPrimaryVideo());
            model.addAttribute("relatedVideos", result.getRelatedVideos());
            model.addAttribute("allTagsAsString", result.getAllTagsAsString());

        } catch (Exception e) {
            model.addAttribute("error", "Error: " + e.getMessage());
        }

        return "home";
    }

    // ✅ ADDED (IMPORTANT FIX)
    @PostMapping("/video-details")
    public String videoDetails(@RequestParam("videoUrlOrId") String input, Model model) {
        model.addAttribute("error", "Feature coming soon");
        return "video-details";
    }
}
