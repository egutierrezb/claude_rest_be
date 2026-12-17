package org.example;

import java.util.regex.Pattern;

/**
 * Fixed values shared by {@link ClaudeAgentApp}. Only immutable constants belong here —
 * the logger, the Gson instance and the HttpClient stay on the app class, since those are
 * collaborators rather than configuration.
 */
final class ClaudeAgentConstants {

    private ClaudeAgentConstants() {
        // Constants holder; not instantiable.
    }

    // Kept from the original sample as a reference for quick manual testing.
    public static final String[] REQUEST1 =
            {"Cual es tu carro favorito?", "Cual es tu programa de TV favorito"};

    // --- YouTube lookup behind /api/video ---

    /**
     * The start of a genuine search-result card: {@code "videoRenderer":{"videoId":"..."}. Anchoring
     * on the {@code videoRenderer} prefix (rather than bare {@code "videoId":"..."}) is required
     * because the same id reappears elsewhere on the page with no title nearby — e.g. once per
     * {@code watchEndpoint} in each card's "add to queue" menu — and matching those would pair a
     * card's id with some other card's title.
     */
    static final Pattern VIDEO_RENDERER_ID =
            Pattern.compile("\"videoRenderer\":\\{\"videoId\":\"([\\w-]{11})\"");

    /**
     * A card's title, {@code "title":{"runs":[{"text":"..."}]}} or the rarer
     * {@code "simpleText":"..."} form. Used to rank hits by relevance because YouTube pads channel
     * search results with unrelated videos once literal keyword matches run out, mixed into the
     * same results section with no structural marker distinguishing them from genuine hits.
     */
    static final Pattern VIDEO_TITLE = Pattern.compile(
            "\"title\":\\{(?:\"runs\":\\[\\{\"text\":\"((?:[^\"\\\\]|\\\\.)*)\""
                    + "|\"simpleText\":\"((?:[^\"\\\\]|\\\\.)*)\")",
            Pattern.DOTALL);

    /** {@code sp} filter that restricts a YouTube search to videos only. */
    static final String YT_VIDEOS_ONLY = "EgIQAQ%3D%3D";

    static final String BROWSER_UA = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) "
            + "AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0 Safari/537.36";

    // --- X (Twitter) lookup behind /api/posts ---

    /** Account whose posts /api/posts searches; no leading @, as X's {@code from:} operator wants. */
    static final String X_ACCOUNT_HANDLE = "tucoche_";

    /** X API v2 full-archive search endpoint; {@code /api/posts} bounds it to the last year. */
    static final String X_SEARCH_URL = "https://api.twitter.com/2/tweets/search/all";

    /** How far back {@code /api/posts} searches — full-archive has no built-in limit otherwise. */
    static final long X_SEARCH_WINDOW_DAYS = 365;

    /** App-only bearer token for the X API; without it /api/posts cannot authenticate. */
    static final String X_BEARER_TOKEN = "X_BEARER_TOKEN";

    /** Full-archive search accepts 10–500 per page; we only surface a handful (10 is its minimum). */
    static final int X_MAX_POSTS = 10;

    /** Returned to callers when {@link #X_BEARER_TOKEN} is not set. */
    static final String X_MISSING_TOKEN_MESSAGE =
            "The backend has no X API credentials. Create a project at "
                    + "https://developer.x.com and export its bearer token as X_BEARER_TOKEN.";

    // --- Credential resolution ---

    static final String API_KEY_ENV = "ANTHROPIC_API_KEY";
    static final String AUTH_TOKEN_ENV = "ANTHROPIC_AUTH_TOKEN";
    static final String CONFIG_DIR_ENV = "ANTHROPIC_CONFIG_DIR";

    static final String NO_CREDENTIALS_HELP = """
            No Anthropic credentials found. An API key is not the only option \
            — the SDK resolves credentials in this order:
              1. ANTHROPIC_API_KEY
              2. ANTHROPIC_AUTH_TOKEN
              3. an OAuth profile under ~/.config/anthropic, written by `ant auth login`
            A Claude Pro or Max subscription authenticates through the OAuth profile:
              brew install anthropics/tap/ant && ant auth login
            Otherwise create an API key at https://console.anthropic.com/settings/keys \
            and export it as ANTHROPIC_API_KEY.""";

    /** Message returned to callers when Anthropic rejects whatever credential we did send. */
    static final String REJECTED_CREDENTIALS_MESSAGE =
            "The backend's Anthropic credentials were rejected. Check `ant auth status`, "
                    + "or re-run `ant auth login` if the OAuth profile's refresh token expired.";
}
