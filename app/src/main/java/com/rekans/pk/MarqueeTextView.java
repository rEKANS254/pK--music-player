package com.rekans.pk;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.os.SystemClock;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.view.View;
import android.widget.TextView;

/**
 * Single-line title view that scrolls only when the text is wider than the
 * available space. The offset is kept while paused, so resuming playback
 * continues from the same position instead of restarting the animation.
 */
public final class MarqueeTextView
extends TextView {
    private static final float SPEED_DP_PER_SECOND = 34.0f;
    private static final int LOOP_GAP_DP = 56;
    private static final long MAX_FRAME_MS = 64L;

    private final Runnable frameRunnable = new Runnable(){

        @Override
        public void run() {
            MarqueeTextView.this.frameScheduled = false;
            if (!MarqueeTextView.this.shouldAnimate()) {
                MarqueeTextView.this.lastFrameAtMs = 0L;
                MarqueeTextView.this.invalidate();
                return;
            }
            long now = SystemClock.uptimeMillis();
            if (MarqueeTextView.this.lastFrameAtMs <= 0L) {
                MarqueeTextView.this.lastFrameAtMs = now;
            }
            long delta = Math.min(MAX_FRAME_MS, Math.max(0L, now - MarqueeTextView.this.lastFrameAtMs));
            MarqueeTextView.this.lastFrameAtMs = now;
            if (delta > 0L) {
                float density = MarqueeTextView.this.getResources().getDisplayMetrics().density;
                float cycle = MarqueeTextView.this.textWidth() + (float)LOOP_GAP_DP * density;
                MarqueeTextView.this.offsetPx += SPEED_DP_PER_SECOND * density * (float)delta / 1000.0f;
                if (cycle > 0.0f) {
                    while (MarqueeTextView.this.offsetPx >= cycle) {
                        MarqueeTextView.this.offsetPx -= cycle;
                    }
                }
                MarqueeTextView.this.invalidate();
            }
            if (MarqueeTextView.this.shouldAnimate()) {
                MarqueeTextView.this.frameScheduled = true;
                MarqueeTextView.this.postOnAnimation(MarqueeTextView.this.frameRunnable);
            }
        }
    };
    private boolean marqueeEnabled;
    private boolean frameScheduled;
    private long lastFrameAtMs;
    private float offsetPx;
    private String cachedText = "";
    private float cachedTextSize = -1.0f;
    private Typeface cachedTypeface;
    private float cachedTextWidth;

    public MarqueeTextView(Context context) {
        super(context);
        this.setup();
    }

    public MarqueeTextView(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.setup();
    }

    public MarqueeTextView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.setup();
    }

    private void setup() {
        this.setSingleLine(true);
        this.setMaxLines(1);
        this.setEllipsize(null);
        this.setHorizontallyScrolling(true);
    }

    public void setMarqueeEnabled(boolean enabled) {
        if (this.marqueeEnabled == enabled) {
            this.updateFrameLoop();
            return;
        }
        this.marqueeEnabled = enabled;
        if (!enabled) {
            this.offsetPx = 0.0f;
        }
        this.updateFrameLoop();
    }

    private boolean shouldAnimate() {
        return this.marqueeEnabled && this.isAttachedToWindow() && this.getVisibility() == View.VISIBLE && this.getWindowVisibility() == View.VISIBLE && this.hasOverflow();
    }

    private boolean hasOverflow() {
        float available = this.availableWidth();
        return available > 0.0f && this.textWidth() > available + 0.5f;
    }

    private float availableWidth() {
        int width = this.getWidth() - this.getPaddingLeft() - this.getPaddingRight();
        return width > 0 ? (float)width : 0.0f;
    }

    private float textWidth() {
        CharSequence text = this.getText();
        if (TextUtils.isEmpty(text)) {
            return 0.0f;
        }
        String value = text.toString();
        float size = this.getTextSize();
        Typeface typeface = this.getTypeface();
        if (!value.equals(this.cachedText) || size != this.cachedTextSize || typeface != this.cachedTypeface) {
            this.cachedText = value;
            this.cachedTextSize = size;
            this.cachedTypeface = typeface;
            this.cachedTextWidth = this.getPaint().measureText(value);
        }
        return this.cachedTextWidth;
    }

    private void updateFrameLoop() {
        if (this.shouldAnimate()) {
            if (!this.frameScheduled) {
                this.lastFrameAtMs = SystemClock.uptimeMillis();
                this.frameScheduled = true;
                this.postOnAnimation(this.frameRunnable);
            }
        } else {
            this.removeCallbacks(this.frameRunnable);
            this.frameScheduled = false;
            this.lastFrameAtMs = 0L;
            if (!this.marqueeEnabled) {
                this.offsetPx = 0.0f;
            }
        }
        this.invalidate();
    }

    @Override
    protected void onTextChanged(CharSequence text, int start, int lengthBefore, int lengthAfter) {
        super.onTextChanged(text, start, lengthBefore, lengthAfter);
        this.offsetPx = 0.0f;
        this.cachedText = "";
        this.cachedTextWidth = 0.0f;
        this.updateFrameLoop();
    }

    @Override
    protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        super.onSizeChanged(width, height, oldWidth, oldHeight);
        this.updateFrameLoop();
    }

    @Override
    protected void onVisibilityChanged(View changedView, int visibility) {
        super.onVisibilityChanged(changedView, visibility);
        this.updateFrameLoop();
    }

    @Override
    protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        this.updateFrameLoop();
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        this.updateFrameLoop();
    }

    @Override
    protected void onDetachedFromWindow() {
        this.removeCallbacks(this.frameRunnable);
        this.frameScheduled = false;
        this.lastFrameAtMs = 0L;
        super.onDetachedFromWindow();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        CharSequence value = this.getText();
        if (!this.hasOverflow() || TextUtils.isEmpty(value)) {
            super.onDraw(canvas);
            return;
        }
        String text = value.toString();
        float density = this.getResources().getDisplayMetrics().density;
        float cycle = this.textWidth() + (float)LOOP_GAP_DP * density;
        float left = this.getPaddingLeft();
        float right = this.getWidth() - this.getPaddingRight();
        float top = this.getPaddingTop();
        float bottom = this.getHeight() - this.getPaddingBottom();
        if (cycle <= 0.0f || right <= left || bottom <= top) {
            super.onDraw(canvas);
            return;
        }
        Paint paint = this.getPaint();
        paint.setColor(this.getCurrentTextColor());
        Paint.FontMetrics metrics = paint.getFontMetrics();
        float baseline = top + (bottom - top - (metrics.descent - metrics.ascent)) / 2.0f - metrics.ascent;
        int save = canvas.save();
        canvas.clipRect(left, top, right, bottom);
        float x = left - this.offsetPx;
        while (x < right) {
            canvas.drawText(text, x, baseline, paint);
            x += cycle;
        }
        canvas.restoreToCount(save);
    }
}
