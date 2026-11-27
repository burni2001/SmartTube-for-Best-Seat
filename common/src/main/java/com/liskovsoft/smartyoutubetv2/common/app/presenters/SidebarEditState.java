package com.liskovsoft.smartyoutubetv2.common.app.presenters;

/**
 * Fork: state of the sidebar edit mode (reorder sections and separators with the remote).
 */
public final class SidebarEditState {
    public static final int NONE = Integer.MIN_VALUE;
    private static boolean sActive;
    private static int sGrabbedId = NONE;
    private static Runnable sListener;

    private SidebarEditState() {
    }

    public static boolean isActive() {
        return sActive;
    }

    public static void setActive(boolean active) {
        sActive = active;
        sGrabbedId = NONE;
        if (sListener != null) {
            sListener.run();
        }
    }

    /** Notified when the mode starts or stops */
    public static void setListener(Runnable listener) {
        sListener = listener;
    }

    public static int getGrabbedId() {
        return sGrabbedId;
    }

    public static void setGrabbedId(int id) {
        sGrabbedId = id;
    }

    /** Marks the view of the grabbed item with a light background, clears it otherwise. */
    public static void applyGrabHighlight(android.view.View view, int sectionId) {
        view.setBackgroundColor(sGrabbedId == sectionId ? 0x44FFFFFF : 0);
    }
}
