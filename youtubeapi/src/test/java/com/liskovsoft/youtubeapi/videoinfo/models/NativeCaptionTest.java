package com.liskovsoft.youtubeapi.videoinfo.models;

import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import static org.junit.Assert.*;

public class NativeCaptionTest {
    private static <T> T field(T object, String name, Object value) throws Exception {
        Field f = object.getClass().getDeclaredField(name);
        f.setAccessible(true);
        f.set(object, value);
        return object;
    }

    private CaptionTrack track(String code, boolean auto) throws Exception {
        CaptionTrack track = field(new CaptionTrack(), "mLanguageCode", code);
        field(track, "mBaseUrl", "https://www.youtube.com/api/timedtext?v=test&lang=" + code);
        return field(track, "mType", auto ? "asr" : null);
    }

    private TranslationLanguage target(String code) throws Exception {
        return field(new TranslationLanguage(), "mLanguageCode", code);
    }

    @Test public void uploadedChineseDoesNotHideAutomaticChinese() throws Exception {
        CaptionTrack uploaded = track("zh-Hant", false);
        CaptionTrack japanese = track("ja", true);
        VideoInfo info = field(new VideoInfo(), "mCaptionTracks", Arrays.asList(uploaded, japanese));
        info.setTranslationLanguages(Arrays.asList(target("ja"), target("zh-Hant"), target("zh-hant"), target("zh-Hans")));
        List<CaptionTrack> tracks = info.getCaptionTracks();
        assertEquals(4, tracks.size());
        assertSame(uploaded, tracks.get(0));
        assertEquals(japanese.getBaseUrl() + "&tlang=zh-Hant", tracks.get(2).getBaseUrl());
        assertEquals(japanese.getBaseUrl() + "&tlang=zh-Hans", tracks.get(3).getBaseUrl());
    }

    @Test public void avoidDuplicateAutomaticTrack() throws Exception {
        VideoInfo info = field(new VideoInfo(), "mCaptionTracks", Arrays.asList(track("ko", true), track("en", true)));
        info.setTranslationLanguages(Arrays.asList(target("ko"), target("EN")));
        assertEquals(2, info.getCaptionTracks().size());
    }

    @Test public void onlySupplementMissingCaptionsForSameVideo() throws Exception {
        VideoInfo info = field(new VideoInfo(), "mVideoDetails", field(new VideoDetails(), "mVideoId", "test"));
        VideoInfoHls extra = field(new VideoInfoHls(), "mVideoId", "other");
        CaptionTrack original = track("ko", true);
        field(extra, "mCaptionTracks", Collections.singletonList(original));
        info.supplementCaptions(extra);
        assertFalse(info.hasSubtitles());
        info.supplementCaptions(field(extra, "mVideoId", "test"));
        assertSame(original, info.getCaptionTracks().get(0));
        info.supplementCaptions(field(extra, "mCaptionTracks", Collections.singletonList(track("en", true))));
        info.setTranslationLanguages(Collections.singletonList(target("zh-Hant")));
        assertEquals(original.getBaseUrl() + "&tlang=zh-Hant", info.getCaptionTracks().get(1).getBaseUrl());
    }

    @Test public void cacheFollowsSubtitleFormat() throws Exception {
        CaptionTrack track = track("fr", true);
        CaptionTrack.CaptionFormat previous = CaptionTrack.sFormat;
        try {
            CaptionTrack.sFormat = CaptionTrack.CaptionFormat.VTT;
            assertSame(track.getBaseUrl(), track.getBaseUrl());
            assertTrue(track.getBaseUrl().contains("fmt=vtt"));
            CaptionTrack.sFormat = CaptionTrack.CaptionFormat.TTML;
            assertTrue(track.getBaseUrl().contains("fmt=ttml"));
        } finally {
            CaptionTrack.sFormat = previous;
        }
    }
}
