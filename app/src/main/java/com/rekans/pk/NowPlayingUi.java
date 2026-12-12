package com.rekans.pk;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;

/**
 * Java owner for Now Playing visual styling (original PK black/red theme).
 * Keeps Media3 playback/queue logic in existing code.
 */
public final class NowPlayingUi {
    public static final int MAIN_BG = 0xFF0C0C0F;
    public static final int SECONDARY_BG = 0xFF19191F;
    public static final int ELEVATED = 0xFF19191F;
    public static final int INTERACTIVE = 0xFF2A2A33;
    public static final int PRIMARY_CRIMSON = 0xFFFF3045;
    public static final int BRIGHT_ACCENT = 0xFFFF5C6B;
    public static final int PRIMARY_TEXT = 0xFFFFFFFF;
    public static final int SECONDARY_TEXT = 0xFFB0B0BA;
    public static final int MUTED_TEXT = 0xFF80808C;
    public static final int DIVIDER = 0xFF3A3A46;

    private NowPlayingUi() {}

    public static void applyScreenBackground(View root) {
        if (root != null) root.setBackgroundColor(MAIN_BG);
    }

    public static void styleTitle(TextView title) {
        if (title == null) return;
        title.setTextColor(PRIMARY_TEXT);
        title.setVisibility(View.VISIBLE);
        title.setAlpha(1f);
    }

    public static void styleArtist(TextView artist) {
        if (artist == null) return;
        artist.setTextColor(SECONDARY_TEXT);
        artist.setVisibility(View.VISIBLE);
        artist.setAlpha(1f);
    }

    public static void styleMeta(TextView meta) {
        if (meta != null) meta.setTextColor(MUTED_TEXT);
    }

    public static void styleTransportButton(ImageView view, boolean active, boolean primary) {
        if (view == null) return;
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(primary ? PRIMARY_TEXT : (active ? INTERACTIVE : ELEVATED));
        bg.setStroke(2, primary ? PRIMARY_TEXT : (active ? PRIMARY_CRIMSON : DIVIDER));
        view.setBackground(bg);
        view.setColorFilter(primary ? 0xFF1A1A20 : (active ? BRIGHT_ACCENT : Color.WHITE));
    }

    public static void stylePillButton(ImageView view, boolean active) {
        if (view == null) return;
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(active ? INTERACTIVE : ELEVATED);
        bg.setStroke(2, active ? PRIMARY_CRIMSON : DIVIDER);
        view.setBackground(bg);
        view.setColorFilter(active ? BRIGHT_ACCENT : SECONDARY_TEXT);
    }

    public static void styleProgress(SeekBar progress) {
        if (progress == null) return;
        progress.setProgressTintList(ColorStateList.valueOf(PRIMARY_CRIMSON));
        progress.setThumbTintList(ColorStateList.valueOf(BRIGHT_ACCENT));
        progress.setProgressBackgroundTintList(ColorStateList.valueOf(DIVIDER));
    }

    public static void styleCard(View card, float radiusDpPx) {
        if (card == null) return;
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(radiusDpPx);
        bg.setColor(ELEVATED);
        bg.setStroke(1, DIVIDER);
        card.setBackground(bg);
    }

    public static void styleSurface(View view, float radiusPx) {
        if (view == null) return;
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(radiusPx);
        bg.setColor(SECONDARY_BG);
        bg.setStroke(1, DIVIDER);
        view.setBackground(bg);
    }
}
