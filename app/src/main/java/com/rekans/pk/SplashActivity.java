package com.rekans.pk;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.view.animation.AnimationSet;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.ScaleAnimation;
import android.widget.ImageView;

/**
 * Shows the PK launcher mark briefly before handing off to the player screen.
 */
public class SplashActivity extends Activity {
    private static final long SPLASH_DURATION_MS = 1100L;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable startMain = new Runnable() {
        @Override
        public void run() {
            openMain();
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (!isTaskRoot()) {
            finish();
            overridePendingTransition(0, 0);
            return;
        }

        setContentView(R.layout.activity_splash);

        ImageView icon = findViewById(R.id.splashIcon);
        AnimationSet enter = new AnimationSet(true);
        enter.setInterpolator(new DecelerateInterpolator());

        ScaleAnimation scale = new ScaleAnimation(
                0.82f, 1f,
                0.82f, 1f,
                Animation.RELATIVE_TO_SELF, 0.5f,
                Animation.RELATIVE_TO_SELF, 0.5f);
        scale.setDuration(420L);

        AlphaAnimation fade = new AlphaAnimation(0f, 1f);
        fade.setDuration(420L);

        enter.addAnimation(scale);
        enter.addAnimation(fade);
        enter.setFillAfter(true);
        icon.startAnimation(enter);

        handler.postDelayed(startMain, SPLASH_DURATION_MS);
    }

    private void openMain() {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        Intent intent = new Intent(this, MainActivity.class);
        startActivity(intent);
        finish();
        overridePendingTransition(0, 0);
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(startMain);
        super.onDestroy();
    }

    @Override
    public void onBackPressed() {
        handler.removeCallbacks(startMain);
        super.onBackPressed();
    }
}
