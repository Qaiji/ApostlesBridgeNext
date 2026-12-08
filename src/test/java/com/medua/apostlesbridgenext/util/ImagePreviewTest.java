package com.medua.apostlesbridgenext.util;

import org.junit.jupiter.api.Test;

import java.net.URI;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ImagePreviewTest {
    @Test
    void discordGifProxyFallsBackToTheOriginalGif() {
        URI proxy = URI.create("https://images-ext-1.discordapp.net/external/hash/https/media.tenor.com/id/my%20gif.gif");
        URI gif = URI.create("https://media.tenor.com/id/my%20gif.gif");

        assertEquals(java.util.List.of(proxy, gif), ImagePreview.previewCandidates(proxy.toString()));
    }

    @Test
    void discordFallbacksPreserveEncodedPathAndSignedQuery() {
        String path = "/attachments/123/456/photo%2Btest%20copy.png";
        String query = "ex=abcdef&is=123456&hm=signature&name=a%26b";
        URI original = URI.create("https://cdn.discordapp.com" + path + "?" + query);

        var candidates = ImagePreview.previewCandidates(original.toString());

        assertEquals(original, candidates.getFirst());
        assertTrue(candidates.contains(URI.create("https://media.discordapp.net" + path
                + "?" + query + "&format=png&quality=lossless")));
        assertTrue(candidates.stream().allMatch(candidate -> path.equals(candidate.getRawPath())
                && candidate.getRawQuery().startsWith(query)));
    }

    @Test
    void discordMediaFallbackReplacesWebpWithoutChangingTheSignature() {
        String attachment = "/attachments/123/456/photo%2Btest.png?ex=abcdef&is=123456&hm=signature";
        URI original = URI.create("https://media.discordapp.net" + attachment + "&=&format=webp&quality=lossless");

        var candidates = ImagePreview.previewCandidates(original.toString());

        assertEquals(original, candidates.getFirst());
        assertTrue(candidates.contains(URI.create("https://media.discordapp.net" + attachment + "&format=png&quality=lossless")));
    }

    @Test
    void discordVideoThumbnailsKeepTheOriginalAttachmentPathAndSignature() {
        String path = "/attachments/123/456/clip.mp4";
        String query = "ex=abcdef&is=123456&hm=signature";
        URI original = URI.create("https://cdn.discordapp.com" + path + "?" + query);

        var candidates = ImagePreview.previewCandidates(original.toString());

        assertTrue(candidates.contains(URI.create("https://media.discordapp.net" + path
                + "?" + query + "&format=webp&quality=lossless")));
        assertTrue(candidates.stream().allMatch(candidate -> path.equals(candidate.getRawPath())
                && candidate.getRawQuery().startsWith(query)));
    }
}
