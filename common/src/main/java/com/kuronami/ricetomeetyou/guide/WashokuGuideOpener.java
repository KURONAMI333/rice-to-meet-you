package com.kuronami.ricetomeetyou.guide;

/**
 * Opens a book in Kuronami's Guide through its client API when the guide mod is installed.
 * Optional dependency: this mod never links against the guide classes directly, so the item
 * still works (and simply reports the guide is missing) without the guide mod installed.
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
            return false;
        }
    }
}
