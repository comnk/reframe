package com.example.reframe.video;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@RestController
@RequestMapping("/api/videos")
public class VideoController {

    @GetMapping
    // shortcut: stub, replace with videos fetched from the YouTube API
    public String getVideos() {
        return "Videos";
    }

    @GetMapping("/{id}")
    public String getVideoById(@PathVariable String id) {
        return "Video: " + id;
    }

}
