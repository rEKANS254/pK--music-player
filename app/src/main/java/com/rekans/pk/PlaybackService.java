/*
 * Decompiled with CFR 0.152.
 */
package com.rekans.pk;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import androidx.media3.common.AudioAttributes;
import androidx.media3.common.Player;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.session.MediaSession;
import androidx.media3.session.MediaSessionService;
import com.rekans.pk.MainActivity;

public class PlaybackService
extends MediaSessionService {
    private static volatile PlaybackService instance;
    private ExoPlayer player;
    private MediaSession mediaSession;

    public static int currentAudioSessionId() {
        PlaybackService service = instance;
        return service == null || service.player == null ? 0 : service.player.getAudioSessionId();
    }

    public void onCreate() {
        super.onCreate();
        instance = this;
        AudioAttributes audioAttributes = new AudioAttributes.Builder().setUsage(1).setContentType(2).build();
        this.player = new ExoPlayer.Builder((Context)this).build();
        this.player.setAudioAttributes(audioAttributes, true);
        Intent openAppIntent = new Intent((Context)this, MainActivity.class).setFlags(0x24000000);
        PendingIntent sessionActivity = PendingIntent.getActivity((Context)this, (int)0, (Intent)openAppIntent, (int)0xC000000);
        this.mediaSession = new MediaSession.Builder((Context)this, (Player)this.player).setSessionActivity(sessionActivity).setCallback(new MediaSession.Callback(){

            public int onPlayerCommandRequest(MediaSession session, MediaSession.ControllerInfo controller, int playerCommand) {
                boolean nextCommand;
                boolean bl = nextCommand = playerCommand == 8 || playerCommand == 9;
                if (nextCommand && PlaybackService.this.player.getNextMediaItemIndex() != -1) {
                    PlaybackService.this.player.setPlayWhenReady(true);
                }
                return 0;
            }
        }).build();
    }

    public MediaSession onGetSession(MediaSession.ControllerInfo controllerInfo) {
        return this.isTrustedController(controllerInfo) ? this.mediaSession : null;
    }

    private boolean isTrustedController(MediaSession.ControllerInfo controllerInfo) {
        if (controllerInfo == null) {
            return false;
        }
        String packageName = controllerInfo.getPackageName();
        if (packageName == null || packageName.isEmpty()) {
            return false;
        }
        if (this.getPackageName().equals(packageName)) {
            return true;
        }
        try {
            ApplicationInfo appInfo = this.getPackageManager().getApplicationInfo(packageName, 0);
            return (appInfo.flags & 1) != 0;
        }
        catch (Exception ignored) {
            return false;
        }
    }

    public void onDestroy() {
        if (this.mediaSession != null) {
            this.mediaSession.release();
            this.mediaSession = null;
        }
        if (this.player != null) {
            this.player.release();
            this.player = null;
        }
        if (instance == this) {
            instance = null;
        }
        super.onDestroy();
    }
}
