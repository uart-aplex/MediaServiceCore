package com.liskovsoft.youtubeapi.browse.v2;

import com.liskovsoft.youtubeapi.browse.v2.gen.BrowseHelperKt;
import com.liskovsoft.youtubeapi.browse.v2.gen.BrowseResult;
import com.liskovsoft.youtubeapi.browse.v2.gen.ChipItemWrapper;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.List;
import java.util.Set;

public final class MixesFilter {
    private static final Set<String> TITLES = new HashSet<>(Arrays.asList(
            "mixes", "mix", "\u5408\u8f2f", "\u5408\u8f91", "\u30df\u30c3\u30af\u30b9", "\ubbf9\uc2a4"));

    private MixesFilter() {}

    public static ChipItemWrapper findChip(BrowseResult home) {
        List<ChipItemWrapper> chips = home != null ? BrowseHelperKt.getChips(home) : null;
        if (chips == null) return null;
        for (ChipItemWrapper chip : chips) {
            if (chip == null || !matchesTitle(BrowseHelperKt.getTitle(chip))) continue;
            String token = BrowseHelperKt.getContinuationToken(chip);
            if (token != null && !token.isEmpty()) return chip;
        }
        return null;
    }

    public static boolean matchesTitle(String title) {
        return title != null && TITLES.contains(Normalizer.normalize(title, Normalizer.Form.NFKC)
                .trim().toLowerCase(Locale.ROOT));
    }
}
