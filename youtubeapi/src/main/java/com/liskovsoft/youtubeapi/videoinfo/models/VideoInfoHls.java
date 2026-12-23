package com.liskovsoft.youtubeapi.videoinfo.models;

import com.liskovsoft.googlecommon.common.converters.jsonpath.JsonPath;
import java.util.List;

public class VideoInfoHls {
    @JsonPath("$.videoDetails.videoId")
    private String mVideoId;
    @JsonPath("$.captions.playerCaptionsTracklistRenderer.captionTracks[*]")
    private List<CaptionTrack> mCaptionTracks;
    @JsonPath("$.captions.playerCaptionsTracklistRenderer.translationLanguages[*]")
    private List<TranslationLanguage> mTranslationLanguages;

    public String getVideoId() { return mVideoId; }
    public List<CaptionTrack> getCaptionTracks() { return mCaptionTracks; }
    public List<TranslationLanguage> getTranslationLanguages() { return mTranslationLanguages; }

    @JsonPath("$.streamingData.hlsManifestUrl")
    private String mHlsManifestUrl;

    @JsonPath("$.storyboards.playerStoryboardSpecRenderer.spec")
    private String mStoryboardSpec;

    @JsonPath("$.streamingData.dashManifestUrl")
    private String mDashManifestUrl;

    public String getHlsManifestUrl() {
        return mHlsManifestUrl;
    }

    public String getStoryboardSpec() {
        return mStoryboardSpec;
    }

    public String getDashManifestUrl() {
        return mDashManifestUrl;
    }
}
