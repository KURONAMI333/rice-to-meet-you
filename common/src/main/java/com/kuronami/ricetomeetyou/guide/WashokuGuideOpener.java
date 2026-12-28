package com.kuronami.ricetomeetyou.guide;

import com.kuronami.ricetomeetyou.RiceToMeetYou;

/**
 * Opens a book in Kuronami's Guide through its client API. The guide mod is a required
 * dependency; reflection keeps the lookup tolerant of API packaging differences.
 */
public final class WashokuGuideOpener {

    private static final String GUIDE_CLIENT_API = "com.kuronami.guide.api.client.GuideClientApi";
    private static final String OPEN_BOOK_METHOD = "openBook";

    private WashokuGuideOpener() {
    }

    /**
     * Opens {@code bookId} in the guide screen on the client.
     *
     * @return {@code true} when the guide mod handled the call, {@code false} when it is absent or failed.
     */
    public static boolean open(String bookId) {
        try {
            Class<?> api = Class.forName(GUIDE_CLIENT_API);
            api.getMethod(OPEN_BOOK_METHOD, String.class).invoke(null, bookId);
            return true;
        } catch (LinkageError | ReflectiveOperationException e) {
            RiceToMeetYou.LOGGER.error("Failed to open Kuronami's Guide book '{}'", bookId, e);
            return false;
        }
    }
}
