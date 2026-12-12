/*
 * Decompiled with CFR 0.152.
 */
package com.rekans.pk;

import android.animation.ValueAnimator;
import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.ContentUris;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.UriPermission;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.content.res.TypedArray;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioManager;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.ParcelFileDescriptor;
import android.os.SystemClock;
import android.provider.DocumentsContract;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.SpannableString;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.util.Base64;
import android.util.Log;
import android.util.LruCache;
import android.util.Size;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.ViewTreeObserver;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.SpinnerAdapter;
import android.widget.TextView;
import android.widget.Toast;
import androidx.core.content.FileProvider;
import androidx.media3.common.MediaItem;
import androidx.media3.common.MediaMetadata;
import androidx.media3.common.PlaybackException;
import androidx.media3.common.PlaybackParameters;
import androidx.media3.common.Player;
import androidx.media3.session.MediaController;
import androidx.media3.session.SessionToken;
import com.google.common.util.concurrent.ListenableFuture;
import com.rekans.pk.PlaybackService;
import com.rekans.pk.QueueUtils;
import com.rekans.pk.R;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeMap;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.json.JSONArray;
import org.json.JSONObject;

public class MainActivity
extends Activity {
    private static final String TAG = "PKMusic";
    private int BLACK = Color.parseColor("#0C0C0F");
    private int SURFACE = Color.parseColor("#19191F");
    private int RED = Color.parseColor("#FF3045");
    private int SKY_BLUE = Color.parseColor("#87CEEB");
    private int WHITE = -1;
    private int SECONDARY = Color.parseColor("#B0B0BA");
    private int PLAYER_BG = Color.parseColor("#0C0C0F");
    private final int DIALOG_FG = -1;
    private String themeName = "Dark";
    private boolean searchVisible = false;
    private static final String PREFS_NAME = "pk_music_settings";
    private static final String THEME_KEY = "app_theme";
    private static final String SPEED_KEY = "playback_speed";
    private static final String PLAYLIST_PREFS = "pk_music_playlists";
    private static final String PLAYLIST_NAMES_KEY = "playlist_names";
    private static final String PLAYLIST_ITEM_PREFIX = "pl_v2_";
    private static final String RECENT_PREFS = "pk_music_recent";
    private static final String RECENT_KEY = "recent_media_ids";
    private static final int MAX_RECENT_SONGS = 20;
    private static final String PLAYBACK_STATE_PREFS = "pk_music_playback_state";
    private static final String PLAYBACK_QUEUE_KEY = "queue_ids";
    private static final String PLAYBACK_INDEX_KEY = "queue_index";
    private static final String PLAYBACK_POSITION_KEY = "position_ms";
    private static final String PLAYBACK_SOURCE_KEY = "queue_source";
    private static final String PLAYBACK_SHUFFLE_KEY = "shuffle";
    private static final String PLAYBACK_REPEAT_KEY = "repeat";
    private static final String FOLDER_URI_KEY = "selected_folder_uri";
    private static final String UPDATE_URL = "https://github.com/rEKANS254/pK--music-player/releases";
    private static final String TRUSTED_UPDATE_CERT_SHA256 = "3d79c5954abe85f68488dcf4b9fa5f6e3b2bf8a8e29a7311c08f8ddecb69982d";
    private static final String FALLBACK_VERSION_NAME = "2.0.0";
    private static final String UPDATE_API_URL = "https://api.github.com/repos/rEKANS254/pK--music-player/releases/latest";
    private static final String UPDATE_PREFS = "pk_music_updates";
    private static final String LAST_UPDATE_CHECK_KEY = "last_check_ms";
    private static final String LAST_UPDATE_SUCCESS_KEY = "last_success_ms";
    private static final String LAST_UPDATE_ATTEMPT_KEY = "last_attempt_ms";
    private static final String IGNORED_UPDATE_VERSION_KEY = "ignored_version";
    private static final String CACHED_UPDATE_VERSION_KEY = "cached_version";
    private static final String CACHED_UPDATE_NOTES_KEY = "cached_notes";
    private static final String CACHED_UPDATE_APK_URL_KEY = "cached_apk_url";
    private static final String CACHED_UPDATE_SHA_KEY = "cached_sha256";
    private static final long UPDATE_CHECK_INTERVAL_MS = 21600000L;
    private static final long MANUAL_CHECK_INTERVAL_MS = 30000L;
    private static final int MAX_RELEASE_JSON_BYTES = 0x400000;
    private static final int MAX_CHECKSUM_BYTES = 8192;
    private static final long MAX_UPDATE_APK_BYTES = 0x10000000L;
    private volatile boolean checkingForUpdate = false;
    private volatile boolean cancelUpdateCheck = false;
    private AlertDialog checkingDialog;
    private AlertDialog downloadDialog;
    private final ArrayList<AlertDialog> activeDialogs = new ArrayList();
    private ProgressBar downloadProgressBar;
    private TextView downloadStatusText;
    private static volatile UpdateDownloadState activeUpdateDownload;
    private static final Handler UPDATE_UI_HANDLER;
    private static volatile WeakReference<MainActivity> activityRef;
    private LinearLayout songList;
    private LinearLayout libraryScreen;
    private View homeScreen;
    private View browseScreen;
    private View playlistsScreen;
    private View settingsScreen;
    private View detailScreen;
    private FrameLayout screenContainer;
    private LinearLayout bottomNav;
    private View lastLibraryScreen;
    private View currentScreen;
    private final Deque<String> libraryBackStack = new ArrayDeque<String>();
    private boolean restoringDetailState = false;
    private TextView homeCountText;
    private LinearLayout homeRecentList;
    private LinearLayout homeFavouritesList;
    private LinearLayout homePlaylistsList;
    private TextView homeGreetingText;
    private EditText homeSearchInput;
    private LinearLayout homeFilterRow;
    private HorizontalScrollView homeRecentScroll;
    private LinearLayout homeQuickPicksList;
    private String homeFilter = "Songs";
    private boolean syncingSearchText = false;
    private LinearLayout browseCategoryList;
    private LinearLayout playlistsRootList;
    private LinearLayout favouritesRootList;
    private LinearLayout recentRootList;
    private TextView detailTitle;
    private LinearLayout detailActions;
    private LinearLayout detailList;
    private ArrayList<SongInfo> detailSongs = new ArrayList();
    private QueueSource detailSource = QueueSource.LIBRARY;
    private boolean detailPlayActions = false;
    private String detailGroupMode = "";
    private boolean pendingScreenRestore = false;
    private String pendingScreenTag = "";
    private String pendingLibraryScreenTag = "";
    private String pendingDetailTitle = "";
    private String pendingDetailSource = "";
    private boolean pendingDetailPlayActions = false;
    private String pendingDetailGroupMode = "";
    private final ArrayList<String> pendingDetailIds = new ArrayList();
    private LinearLayout playerScreen;
    private View playerRoot;
    private boolean showingPlayerScreen = false;
    private ScrollView libraryScrollView;
    private String savedSearchQuery = "";
    private int savedSortPosition = 0;
    private int savedScrollY = 0;
    private volatile boolean activityDestroyed = false;
    private boolean suppressingPlaybackStateSave = false;
    private ArrayList<String> savedQueueIds = new ArrayList();
    private int savedQueueIndex = 0;
    private long savedQueuePosition = 0L;
    private String savedQueueSource = "";
    private String currentQueueSignature = "";
    private EditText searchInput;
    private Spinner sortSpinner;
    private int songRenderGeneration = 0;
    private boolean songRowsDirty = false;
    private final Runnable searchRenderRunnable = new Runnable(){

        @Override
        public void run() {
            MainActivity.this.renderSongRows();
            MainActivity.this.updateHomeCount();
        }
    };
    private final ArrayList<SongInfo> songInfo = new ArrayList();
    private TextView countText;
    private TextView statusText;
    private String libraryMessage = "";
    private View.OnClickListener libraryMessageAction = null;
    private volatile boolean folderReadFailed = false;
    private volatile int folderScanGeneration = 0;
    private final ArrayList<SongInfo> restoreLookupSongs = new ArrayList();
    private final ArrayList<SongInfo> visibleSongInfo = new ArrayList();
    private final ArrayList<MediaItem> currentQueueItems = new ArrayList();
    private QueueSource baseQueueSource = QueueSource.LIBRARY;
    private QueueSource activeQueueSource = QueueSource.LIBRARY;
    private QueueSource currentQueueSource = null;
    private boolean pendingPlaybackRestore = true;
    private long lastPersistedPositionMs = -1L;
    private MarqueeTextView nowTitle;
    private TextView nowArtist;
    private LinearLayout homeNowPlaying;
    private ImageView homeNowIcon;
    private MarqueeTextView homeNowTitle;
    private TextView homeNowArtist;
    private TextView coverPlaceholder;
    private FrameLayout vinylDisc;
    private ImageView albumArtwork;
    private TextView artworkFallback;
    private TextView quoteText;
    private String quoteSongId = "";
    private final Random quoteRandom = new Random();
    private int lastQuoteIndex = -1;
    private static final String[] MUSIC_QUOTES;
    private TextView homeLogoP;
    private TextView homeLogoK;
    private TextView homeCaret;
    private int logoGeneration;
    private TextView elapsedText;
    private TextView durationText;
    private ImageView shuffleButton;
    private ImageView repeatButton;
    private ImageView favouriteButton;
    private ImageView playButton;
    private SeekBar seekBar;
    private float playbackSpeed = 1.0f;
    private int sleepTimerMinutes = 0;
    private long sleepTimerStartedAtMs = 0L;
    private MediaController controller;
    private ListenableFuture<MediaController> controllerFuture;
    private final ArrayList<MediaItem> songs = new ArrayList();
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Executor mainThreadExecutor = command -> this.handler.post(command);
    private final ExecutorService folderExecutor = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "PK-Folder-Scanner");
        thread.setPriority(1);
        return thread;
    });
    private boolean activityResumed = false;
    private boolean userSeeking = false;
    private boolean playbackGestureDown = false;
    private boolean playbackGestureVolumeActive = false;
    private boolean playbackGestureHorizontal = false;
    private float playbackGestureDownX = 0.0f;
    private float playbackGestureDownY = 0.0f;
    private float playbackGestureLastY = 0.0f;
    private float playbackGestureVolumeAnchorY = 0.0f;
    private int playbackGestureVolumeSteps = 0;
    private int playbackGesturePointerId = -1;
    private Toast playbackVolumeToast;
    private final Runnable playbackLongPressRunnable = new Runnable(){

        @Override
        public void run() {
            if (MainActivity.this.activityDestroyed || !MainActivity.this.playbackGestureDown || MainActivity.this.playbackGestureHorizontal || MainActivity.this.playbackGestureVolumeActive) {
                return;
            }
            MainActivity.this.playbackGestureVolumeActive = true;
            MainActivity.this.playbackGestureVolumeAnchorY = MainActivity.this.playbackGestureLastY;
            MainActivity.this.playbackGestureVolumeSteps = 0;
            if (MainActivity.this.playerRoot != null) {
                MainActivity.this.playerRoot.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
            }
            MainActivity.this.showMusicVolumeHud();
        }
    };
    private boolean shuffleEnabled = false;
    private int repeatMode = 0;
    private static final int AUDIO_PERMISSION_CODE = 101;
    private static final int NOTIFICATION_PERMISSION_CODE = 102;
    private final Runnable progressUpdater = new Runnable(){

        @Override
        public void run() {
            MainActivity.this.updateProgress();
            MainActivity.this.handler.postDelayed((Runnable)this, 500L);
        }
    };
    private final Runnable sleepTimerUpdater = new Runnable(){

        @Override
        public void run() {
            if (MainActivity.this.sleepTimerMinutes <= 0 || MainActivity.this.activityDestroyed) {
                return;
            }
            long elapsedSeconds = (SystemClock.elapsedRealtime() - MainActivity.this.sleepTimerStartedAtMs) / 1000L;
            long remainingSeconds = (long)MainActivity.this.sleepTimerMinutes * 60L - elapsedSeconds;
            if (remainingSeconds <= 0L) {
                MainActivity.this.sleepTimerMinutes = 0;
                MainActivity.this.sleepTimerStartedAtMs = 0L;
                if (MainActivity.this.controller != null && MainActivity.this.controller.isPlaying()) {
                    MainActivity.this.controller.pause();
                }
                MainActivity.this.toast("Sleep timer finished");
                return;
            }
            MainActivity.this.handler.postDelayed((Runnable)this, Math.min(remainingSeconds * 1000L, 30000L));
        }
    };
    private final Player.Listener playerListener = new Player.Listener(){

        public void onMediaItemTransition(MediaItem mediaItem, int reason) {
            MainActivity.this.updateNowPlaying(mediaItem);
            MainActivity.this.chooseQuoteForCurrentSong(mediaItem);
            MainActivity.this.updateFavouriteButton();
            MainActivity.this.refreshSongHighlights();
            String playedId = MainActivity.this.currentMediaId();
            if (playedId != null) {
                MainActivity.this.recordRecentlyPlayed(playedId);
            }
            MainActivity.this.savePlaybackState();
        }

        public void onIsPlayingChanged(boolean isPlaying) {
            MainActivity.this.updatePlayButton();
            MainActivity.this.updateFavouriteButton();
            MainActivity.this.updateNowPlaying();
            MainActivity.this.updateTitleMarquee();
            MainActivity.this.refreshSongHighlights();
        }

        public void onPlaybackStateChanged(int playbackState) {
            MainActivity.this.updateNowPlaying();
            MainActivity.this.updateFavouriteButton();
            MainActivity.this.updateProgress();
        }

        public void onMediaMetadataChanged(MediaMetadata metadata) {
            MainActivity.this.updateNowPlaying();
        }

        public void onShuffleModeEnabledChanged(boolean enabled) {
            MainActivity.this.shuffleEnabled = enabled;
            MainActivity.this.updateModeButtons();
        }

        public void onRepeatModeChanged(int mode) {
            MainActivity.this.repeatMode = mode;
            MainActivity.this.updateModeButtons();
            MainActivity.this.savePlaybackState();
        }

        public void onPlayerError(PlaybackException error) {
            Log.e((String)MainActivity.TAG, (String)"Playback failed", (Throwable)error);
            MainActivity.this.toast("Could not play this file. Refresh the library if it moved.");
        }
    };
    private static final int FOLDER_PICKER_CODE = 202;
    private volatile boolean isScanning = false;
    private volatile int scanGeneration = 0;
    private static final String SONG_CACHE_PREFS = "pk_music_cache";
    private static final String SONG_CACHE_KEY = "library_v2";
    private static final String SONG_CACHE_VERSION_KEY = "library_cache_version";
    private static final String SONG_CACHE_SIGNATURE_KEY = "library_signature_v3";
    private static final String LEGACY_SONG_CACHE_KEY = "library_v1";
    private static final String LEGACY_SIGNATURE_KEY_V1 = "library_signature_v1";
    private static final String LEGACY_SIGNATURE_KEY_V2 = "library_signature_v2";
    private final Handler artworkHandler = new Handler(Looper.getMainLooper());
    private static final int MAX_ARTWORK_BYTES = 0x800000;
    private static final int MAX_ARTWORK_THUMBNAIL_SIZE = 512;
    private static final int MAX_DECODED_DIMENSION = 768;
    private static final long ARTWORK_RETRY_AFTER_MS = 30000L;
    private static final int ARTWORK_CACHE_BYTES = 0x800000;
    private static final int ROW_ARTWORK_CACHE_BYTES = 0x200000;
    private volatile int artworkGeneration = 0;
    private volatile int artworkCacheGeneration = 0;
    private String displayedArtworkKey = "";
    private final LruCache<String, Bitmap> artworkBitmapCache = new LruCache<String, Bitmap>(ARTWORK_CACHE_BYTES){

        protected int sizeOf(String key, Bitmap value) {
            return value.getByteCount();
        }
    };
    private final LruCache<String, Bitmap> rowArtworkCache = new LruCache<String, Bitmap>(ROW_ARTWORK_CACHE_BYTES){

        protected int sizeOf(String key, Bitmap value) {
            return value.getByteCount();
        }
    };
    private final ConcurrentHashMap<String, Long> artworkUnavailable = new ConcurrentHashMap();
    private final ExecutorService artworkExecutor = Executors.newFixedThreadPool(2, runnable -> {
        Thread thread = new Thread(runnable, "PK-Artwork-Loader");
        thread.setPriority(1);
        return thread;
    });

    private static String identityWithoutPath(String key) {
        if (key == null) {
            return "";
        }
        int marker = key.indexOf("|path=");
        return marker >= 0 ? key.substring(0, marker) : key;
    }

    private boolean isArtworkMarkedUnavailable(String key) {
        if (key == null || key.isEmpty()) {
            return false;
        }
        Long markedAt = (Long)this.artworkUnavailable.get(key);
        if (markedAt == null) {
            return false;
        }
        if (SystemClock.uptimeMillis() - markedAt.longValue() < ARTWORK_RETRY_AFTER_MS) {
            return true;
        }
        this.artworkUnavailable.remove(key);
        return false;
    }

    private void markArtworkUnavailable(String key) {
        if (key == null || key.isEmpty()) {
            return;
        }
        this.artworkUnavailable.put(key, Long.valueOf(SystemClock.uptimeMillis()));
    }

    private static boolean sameMediaIdentity(String left, String right) {
        String a = MainActivity.identityWithoutPath(left);
        String b = MainActivity.identityWithoutPath(right);
        return !a.isEmpty() && a.equals(b);
    }

    private static String songIdentityKey(SongInfo info) {
        if (info == null) {
            return "";
        }
        if (info.identityKey != null && !info.identityKey.isEmpty()) {
            return info.identityKey;
        }
        if (info.item != null && info.item.mediaId != null) {
            return info.item.mediaId;
        }
        return "";
    }

    private static ArrayList<SongInfo> dedupeSongs(List<SongInfo> songs) {
        ArrayList<SongInfo> result = new ArrayList<SongInfo>();
        HashSet<String> seen = new HashSet<String>();
        if (songs == null) {
            return result;
        }
        for (SongInfo info : songs) {
            String key;
            if (info == null || !(key = MainActivity.identityWithoutPath(MainActivity.songIdentityKey(info))).isEmpty() && !seen.add(key)) continue;
            result.add(info);
        }
        return result;
    }

    private static String cursorText(Cursor cursor, int column) {
        if (column < 0 || cursor.isNull(column)) {
            return "";
        }
        String value = cursor.getString(column);
        return value == null ? "" : value;
    }

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        activityRef = new WeakReference<MainActivity>(this);
        if (savedInstanceState != null) {
            this.savedSearchQuery = savedInstanceState.getString("pk_search", "");
            this.savedSortPosition = savedInstanceState.getInt("pk_sort", 0);
            this.savedScrollY = savedInstanceState.getInt("pk_scroll", 0);
            this.showingPlayerScreen = savedInstanceState.getBoolean("pk_player", false);
            this.searchVisible = !this.savedSearchQuery.isEmpty();
            this.pendingScreenTag = savedInstanceState.getString("pk_screen", "");
            this.pendingLibraryScreenTag = savedInstanceState.getString("pk_last_library", "");
            this.pendingDetailTitle = savedInstanceState.getString("pk_detail_title", "");
            this.pendingDetailSource = savedInstanceState.getString("pk_detail_source", "");
            this.pendingDetailPlayActions = savedInstanceState.getBoolean("pk_detail_actions", false);
            this.pendingDetailGroupMode = savedInstanceState.getString("pk_detail_group", "");
            ArrayList savedDetailIds = savedInstanceState.getStringArrayList("pk_detail_ids");
            if (savedDetailIds != null) {
                this.pendingDetailIds.addAll(savedDetailIds);
            }
            this.pendingScreenRestore = !this.pendingScreenTag.isEmpty() || !this.pendingDetailTitle.isEmpty() || !this.pendingDetailIds.isEmpty();
        }
        this.loadSavedTheme();
        this.loadPlaybackModes();
        this.loadSavedSettings();
        this.buildScreen();
        this.applyLibraryMessage();
        this.connectPlaybackService();
        // First launch / no permission: request then scan automatically in onRequestPermissionsResult.
        // Subsequent launches: load cached library immediately, refresh in background.
        if (this.hasAudioPermission()) {
            if (!this.restoreSavedFolderLibrary()) {
                this.loadSongs(false);
            }
            this.handler.postDelayed(this::requestNotificationPermissionIfNeeded, 400L);
        } else {
            this.showPermissionRequired();
            this.requestAudioPermission();
        }
        this.handler.post(this.progressUpdater);
        this.scheduleUpdateCheck();
        if (this.getIntent().getBooleanExtra("pk_open_updates", false)) {
            this.getIntent().removeExtra("pk_open_updates");
            this.handler.postDelayed(this::showUpdateMessage, 600L);
        }
    }

    protected void onSaveInstanceState(Bundle outState) {
        if (this.libraryScrollView != null) {
            this.savedScrollY = this.libraryScrollView.getScrollY();
        }
        outState.putString("pk_search", this.savedSearchQuery);
        outState.putInt("pk_sort", this.savedSortPosition);
        outState.putInt("pk_scroll", this.savedScrollY);
        outState.putBoolean("pk_player", this.showingPlayerScreen);
        outState.putString("pk_screen", MainActivity.screenTag(this.currentScreen));
        outState.putString("pk_last_library", MainActivity.screenTag(this.lastLibraryScreen));
        outState.putString("pk_detail_title", this.detailTitle == null ? "" : this.detailTitle.getText().toString());
        outState.putString("pk_detail_source", this.detailSource.name());
        outState.putBoolean("pk_detail_actions", this.detailPlayActions);
        outState.putString("pk_detail_group", this.detailGroupMode);
        ArrayList<String> detailIds = new ArrayList<String>();
        if (this.detailPlayActions) {
            for (SongInfo info : this.detailSongs) {
                if (info.item.mediaId == null) continue;
                detailIds.add(info.item.mediaId);
            }
        }
        outState.putStringArrayList("pk_detail_ids", detailIds);
        super.onSaveInstanceState(outState);
    }

    private void showLibraryScreen() {
        this.showingPlayerScreen = false;
        View target = this.lastLibraryScreen != null ? this.lastLibraryScreen : this.homeScreen;
        this.showScreen(target);
    }

    private void showPlayerScreen() {
        this.showingPlayerScreen = true;
        this.showScreen(this.playerRoot);
        this.refreshPlayerViews();
    }

    private void showScreen(View screen) {
        boolean playerVisible;
        if (screen == null || this.screenContainer == null) {
            return;
        }
        if (screen != this.playerRoot) {
            this.lastLibraryScreen = screen;
        }
        for (int i = 0; i < this.screenContainer.getChildCount(); ++i) {
            View child = this.screenContainer.getChildAt(i);
            child.setVisibility(child == screen ? 0 : 8);
        }
        this.currentScreen = screen;
        if (screen == this.libraryScreen && this.songRowsDirty) {
            this.songRowsDirty = false;
            this.renderSongRows();
        }
        if (screen == this.homeScreen) {
            if (this.activityResumed) {
                this.playLogoTypewriter();
            } else {
                this.settleLogo();
            }
        }
        boolean bl = playerVisible = screen == this.playerRoot;
        if (!playerVisible) {
            this.cancelPlaybackGestures();
        }
        if (this.bottomNav != null) {
            this.bottomNav.setVisibility(playerVisible ? 8 : 0);
        }
        this.updateBottomNavState();
        this.updateTitleMarquee();
        this.refreshSongHighlights();
        if (screen == this.playerRoot) {
            this.refreshPlayerViews();
        }
    }

    private void showLibraryDestination(View screen) {
        this.showingPlayerScreen = false;
        this.showScreen(screen);
    }

    private void playLogoTypewriter() {
        if (!this.activityResumed || this.activityDestroyed || this.homeLogoP == null || this.homeLogoK == null || this.homeCaret == null) {
            return;
        }
        final int generation = ++this.logoGeneration;
        this.homeLogoP.setPivotX(0.0f);
        this.homeLogoK.setPivotX(0.0f);
        this.setLogoProgress(0.0f);
        this.homeCaret.setVisibility(0);
        final long start = SystemClock.uptimeMillis();
        Runnable tick = new Runnable(){

            @Override
            public void run() {
                if (generation != MainActivity.this.logoGeneration || !MainActivity.this.activityResumed || MainActivity.this.activityDestroyed) {
                    return;
                }
                long elapsed = SystemClock.uptimeMillis() - start;
                float progress = Math.min(1.0f, (float)elapsed / 700.0f);
                MainActivity.this.setLogoProgress(progress);
                if (progress < 1.0f) {
                    MainActivity.this.handler.postDelayed((Runnable)this, 16L);
                } else {
                    MainActivity.this.settleLogo();
                    MainActivity.this.scheduleNextLogoCycle(generation);
                }
            }
        };
        this.handler.post(tick);
        this.handler.postDelayed(() -> {
            if (generation == this.logoGeneration && this.activityResumed && !this.activityDestroyed) {
                this.settleLogo();
            }
        }, 950L);
    }

    private void scheduleNextLogoCycle(int generation) {
        this.handler.postDelayed(() -> {
            if (generation != this.logoGeneration || this.activityDestroyed || !this.activityResumed) {
                return;
            }
            if (this.showingPlayerScreen || this.currentScreen != this.homeScreen) {
                return;
            }
            this.playLogoTypewriter();
        }, 1200L);
    }

    private void setLogoProgress(float progress) {
        float p = Math.max(0.0f, Math.min(1.0f, progress / 0.32f));
        float k = Math.max(0.0f, Math.min(1.0f, (progress - 0.38f) / 0.34f));
        float pe = 1.0f - (1.0f - p) * (1.0f - p);
        float ke = 1.0f - (1.0f - k) * (1.0f - k);
        this.homeLogoP.setAlpha(pe);
        this.homeLogoK.setAlpha(ke);
        this.homeLogoP.setScaleX(0.4f + 0.6f * pe);
        this.homeLogoK.setScaleX(0.4f + 0.6f * ke);
        this.homeLogoP.setTranslationY((1.0f - pe) * (float)this.dp(8));
        this.homeLogoK.setTranslationY((1.0f - ke) * (float)this.dp(8));
        boolean blink = progress < 0.95f && (long)(progress * 700.0f) / 110L % 2L == 0L;
        this.homeCaret.setAlpha(blink ? 1.0f : 0.0f);
    }

    private void settleLogo() {
        if (this.homeLogoP != null) {
            this.homeLogoP.setAlpha(1.0f);
            this.homeLogoP.setScaleX(1.0f);
            this.homeLogoP.setTranslationY(0.0f);
        }
        if (this.homeLogoK != null) {
            this.homeLogoK.setAlpha(1.0f);
            this.homeLogoK.setScaleX(1.0f);
            this.homeLogoK.setTranslationY(0.0f);
        }
        if (this.homeCaret != null) {
            this.homeCaret.setAlpha(0.0f);
            this.homeCaret.setVisibility(4);
        }
    }

    public void onBackPressed() {
        if (this.showingPlayerScreen) {
            this.showLibraryScreen();
            return;
        }
        if (this.searchVisible && this.searchInput != null) {
            this.searchVisible = false;
            this.searchInput.setVisibility(8);
            this.searchInput.setText((CharSequence)"");
            this.savedSearchQuery = "";
            this.hideKeyboard();
            return;
        }
        if ("detail".equals(MainActivity.screenTag(this.currentScreen))) {
            View target;
            String targetTag = "browse";
            while (!this.libraryBackStack.isEmpty()) {
                String candidate = this.libraryBackStack.pop();
                if (candidate.isEmpty() || "detail".equals(candidate)) continue;
                targetTag = candidate;
                break;
            }
            this.showLibraryDestination((target = this.screenByTag(targetTag)) != null ? target : this.browseScreen);
            return;
        }
        if (this.currentScreen != null && this.currentScreen != this.homeScreen) {
            this.showScreen(this.homeScreen);
            return;
        }
        super.onBackPressed();
    }

    protected void onResume() {
        super.onResume();
        this.activityResumed = true;
        activityRef = new WeakReference<MainActivity>(this);
        this.syncUpdateDownloadUi();
        this.updateTitleMarquee();
        this.refreshSongHighlights();
        if (!this.showingPlayerScreen && this.currentScreen == this.homeScreen) {
            this.playLogoTypewriter();
        }
    }

    protected void onPause() {
        this.activityResumed = false;
        this.cancelPlaybackGestures();
        ++this.logoGeneration;
        this.settleLogo();
        this.updateTitleMarquee();
        this.stopEqualizerAnimationsInList(this.songList);
        this.stopEqualizerAnimationsInList(this.homeQuickPicksList);
        this.stopEqualizerAnimationsInList(this.detailList);
        super.onPause();
    }

    private void buildScreen() {
        LinearLayout root = new LinearLayout((Context)this);
        root.setOrientation(1);
        root.setBackgroundColor(this.BLACK);
        root.setPadding(this.dp(18), this.dp(12), this.dp(18), this.dp(8));
        LinearLayout logo = new LinearLayout((Context)this);
        logo.setGravity(8388627);
        logo.setOrientation(0);
        TextView letterP = new TextView((Context)this);
        letterP.setText((CharSequence)"p");
        letterP.setTextColor(this.RED);
        letterP.setTextSize(38.0f);
        letterP.setTypeface(Typeface.DEFAULT, 1);
        TextView letterK = new TextView((Context)this);
        letterK.setText((CharSequence)"k");
        letterK.setTextColor(this.SKY_BLUE);
        letterK.setTextSize(38.0f);
        letterK.setTypeface(Typeface.DEFAULT, 1);
        logo.addView((View)letterP);
        logo.addView((View)letterK);
        TextView heading = new TextView((Context)this);
        heading.setText((CharSequence)"MUSIC PLAYER");
        heading.setTextColor(this.SKY_BLUE);
        heading.setTextSize(16.0f);
        heading.setTypeface(Typeface.DEFAULT, 1);
        heading.setGravity(17);
        TextView libraryTitle = new TextView((Context)this);
        libraryTitle.setText((CharSequence)"Your music library");
        libraryTitle.setTextColor(this.WHITE);
        libraryTitle.setTextSize(22.0f);
        libraryTitle.setTypeface(Typeface.DEFAULT, 1);
        libraryTitle.setPadding(0, this.dp(12), 0, this.dp(3));
        this.countText = new TextView((Context)this);
        this.countText.setTextColor(this.SECONDARY);
        this.countText.setTextSize(13.0f);
        this.statusText = new TextView((Context)this);
        this.statusText.setTextColor(this.SECONDARY);
        this.statusText.setTextSize(13.0f);
        this.statusText.setPadding(0, this.dp(4), 0, this.dp(6));
        this.statusText.setVisibility(8);
        this.searchInput = new EditText((Context)this);
        this.searchInput.setSingleLine(true);
        this.searchInput.setVisibility(this.searchVisible ? 0 : 8);
        this.searchInput.setTextColor(this.WHITE);
        this.searchInput.setHintTextColor(this.SECONDARY);
        this.searchInput.setHint((CharSequence)"Search title or artist");
        this.searchInput.setTextSize(15.0f);
        this.searchInput.setPadding(this.dp(12), this.dp(6), this.dp(12), this.dp(6));
        GradientDrawable searchBackground = new GradientDrawable();
        searchBackground.setColor(this.SURFACE);
        searchBackground.setCornerRadius((float)this.dp(16));
        searchBackground.setStroke(this.dp(1), Color.rgb((int)65, (int)65, (int)75));
        this.searchInput.setBackground((Drawable)searchBackground);
        this.searchInput.setMinHeight(this.dp(48));
        this.searchInput.setText((CharSequence)this.savedSearchQuery);
        this.sortSpinner = new Spinner((Context)this);
        Object[] sortOptions = new String[]{"Newest first", "Oldest first", "Title A-Z", "Artist A-Z"};
        ArrayAdapter sortAdapter = new ArrayAdapter((Context)this, 17367048, sortOptions);
        sortAdapter.setDropDownViewResource(0x1090009);
        this.sortSpinner.setAdapter((SpinnerAdapter)sortAdapter);
        this.sortSpinner.setSelection(this.savedSortPosition, false);
        this.sortSpinner.setVisibility(8);
        this.sortSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){

            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                MainActivity.this.savedSortPosition = position;
                MainActivity.this.sortAndRenderSongs();
            }

            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
        this.searchInput.addTextChangedListener(new TextWatcher(){

            public void beforeTextChanged(CharSequence text, int start, int count, int after) {
            }

            public void onTextChanged(CharSequence text, int start, int before, int count) {
                if (MainActivity.this.syncingSearchText) return;
                MainActivity.this.savedSearchQuery = text.toString();
                if (MainActivity.this.homeSearchInput != null && !MainActivity.this.homeSearchInput.getText().toString().equals(text.toString())) {
                    MainActivity.this.syncingSearchText = true;
                    MainActivity.this.homeSearchInput.setText((CharSequence)text.toString());
                    MainActivity.this.homeSearchInput.setSelection(MainActivity.this.homeSearchInput.getText().length());
                    MainActivity.this.syncingSearchText = false;
                }
                MainActivity.this.handler.removeCallbacks(MainActivity.this.searchRenderRunnable);
                MainActivity.this.handler.postDelayed(MainActivity.this.searchRenderRunnable, 140L);
                MainActivity.this.refreshHomeQuickPicks();
                MainActivity.this.updateHomeCount();
            }

            public void afterTextChanged(Editable text) {
            }
        });
        this.songList = new LinearLayout((Context)this);
        this.songList.setOrientation(1);
        ScrollView scrollView = new ScrollView((Context)this);
        scrollView.setFillViewport(false);
        scrollView.addView((View)this.songList);
        this.libraryScrollView = scrollView;
        scrollView.setOnScrollChangeListener((v, scrollX, scrollY, oldScrollX, oldScrollY) -> {
            this.savedScrollY = scrollY;
        });
        LinearLayout nowPanel = new LinearLayout((Context)this);
        nowPanel.setOrientation(1);
        nowPanel.setPadding(this.dp(4), this.dp(6), this.dp(4), this.dp(8));
        nowPanel.setBackgroundColor(this.SURFACE);
        this.nowTitle = new MarqueeTextView((Context)this);
        this.nowTitle.setText((CharSequence)"No song selected");
        this.nowTitle.setTextColor(this.WHITE);
        this.nowTitle.setTextSize(16.0f);
        this.nowTitle.setTypeface(Typeface.DEFAULT, 1);
        this.nowTitle.setMaxLines(1);
        this.nowArtist = new TextView((Context)this);
        this.nowArtist.setText((CharSequence)"Choose a song from your library");
        this.nowArtist.setTextColor(this.SECONDARY);
        this.nowArtist.setTextSize(13.0f);
        this.nowArtist.setGravity(17);
        this.nowArtist.setMaxLines(1);
        float density = this.getResources().getDisplayMetrics().density;
        Configuration config = this.getResources().getConfiguration();
        int screenWidthDp = config.screenWidthDp > 0 ? config.screenWidthDp : (int)((float)this.getResources().getDisplayMetrics().widthPixels / density);
        int screenHeightDp = config.screenHeightDp > 0 ? config.screenHeightDp : (int)((float)this.getResources().getDisplayMetrics().heightPixels / density);
        int controlGapDp = 2;
        int controlWidthDp = Math.max(274, Math.min(400, screenWidthDp - 38 - 4 * controlGapDp));
        int mainControlSize = Math.max(70, Math.min(104, Math.round((float)controlWidthDp * 0.28f)));
        int sideControlSize = Math.max(50, Math.min(74, Math.round((float)controlWidthDp * 0.2f)));
        int modeControlSize = Math.max(48, Math.min(58, Math.round((float)controlWidthDp * 0.15f)));
        int sideControlHeight = Math.round((float)sideControlSize * 1.08f);
        int modeControlHeight = Math.round((float)modeControlSize * 1.12f);
        int coverSize = Math.max(136, Math.min(304, screenHeightDp - 390));
        coverSize = Math.min(coverSize, Math.max(136, screenWidthDp - 68));
        this.vinylDisc = new FrameLayout((Context)this);
        int artworkCorner = this.dp(20);
        GradientDrawable coverBackground = new GradientDrawable();
        coverBackground.setColor(NowPlayingUi.ELEVATED);
        coverBackground.setCornerRadius((float)artworkCorner);
        coverBackground.setStroke(this.dp(1), NowPlayingUi.DIVIDER);
        this.vinylDisc.setBackground((Drawable)coverBackground);
        this.vinylDisc.setOutlineProvider(new ViewOutlineProvider(){

            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), (float)artworkCorner);
            }
        });
        this.vinylDisc.setClipToOutline(true);
        this.albumArtwork = new ImageView((Context)this);
        this.albumArtwork.setScaleType(ImageView.ScaleType.FIT_CENTER);
        this.albumArtwork.setImageDrawable(this.makeFallbackArtwork());
        this.albumArtwork.setBackgroundColor(NowPlayingUi.MAIN_BG);
        this.displayedArtworkKey = "";
        ++this.artworkGeneration;
        this.vinylDisc.addView((View)this.albumArtwork, (ViewGroup.LayoutParams)new FrameLayout.LayoutParams(-1, -1));
        this.artworkFallback = new TextView((Context)this);
        SpannableString pkPlaceholder = new SpannableString((CharSequence)"pk");
        pkPlaceholder.setSpan((Object)new ForegroundColorSpan(this.RED), 0, 1, 0);
        pkPlaceholder.setSpan((Object)new ForegroundColorSpan(this.SKY_BLUE), 1, 2, 0);
        pkPlaceholder.setSpan((Object)new StyleSpan(1), 0, 2, 0);
        this.artworkFallback.setText((CharSequence)pkPlaceholder);
        this.artworkFallback.setTextSize(Math.max(56.0f, (float)coverSize / 3.2f));
        this.artworkFallback.setGravity(17);
        this.artworkFallback.setClickable(false);
        this.vinylDisc.addView((View)this.artworkFallback, (ViewGroup.LayoutParams)new FrameLayout.LayoutParams(-1, -1));
        LinearLayout artworkFrame = new LinearLayout((Context)this);
        artworkFrame.setOrientation(1);
        artworkFrame.setGravity(17);
        LinearLayout artCard = new LinearLayout((Context)this);
        artCard.setOrientation(1);
        NowPlayingUi.styleSurface((View)artCard, (float)this.dp(24));
        LinearLayout.LayoutParams coverParams = new LinearLayout.LayoutParams(this.dp(coverSize), this.dp(coverSize));
        coverParams.gravity = 17;
        coverParams.topMargin = 0;
        coverParams.bottomMargin = 0;
        nowPanel.addView((View)artworkFrame, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(-1, 0, 1.0f));
        artworkFrame.addView((View)artCard, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(-2, -2));
        artCard.addView((View)this.vinylDisc, (ViewGroup.LayoutParams)coverParams);
        this.quoteText = new TextView((Context)this);
        this.quoteText.setText((CharSequence)"");
        this.quoteText.setTextColor(this.SECONDARY);
        this.quoteText.setTextSize(12.0f);
        this.quoteText.setGravity(17);
        this.quoteText.setMaxLines(1);
        this.quoteText.setEllipsize(TextUtils.TruncateAt.END);
        this.quoteText.setPadding(this.dp(4), this.dp(7), this.dp(4), 0);
        this.quoteText.setVisibility(4);
        this.seekBar = new WaveformSeekBar((Context)this);
        this.seekBar.setMax(1000);
        this.seekBar.setProgressTintList(ColorStateList.valueOf((int)this.RED));
        this.seekBar.setThumbTintList(ColorStateList.valueOf((int)this.RED));
        this.seekBar.setProgressBackgroundTintList(ColorStateList.valueOf((int)this.SECONDARY));
        this.elapsedText = new TextView((Context)this);
        this.elapsedText.setText((CharSequence)"0:00");
        this.elapsedText.setTextColor(this.SECONDARY);
        this.elapsedText.setTextSize(12.0f);
        this.elapsedText.setGravity(0x800003);
        this.durationText = new TextView((Context)this);
        this.durationText.setText((CharSequence)"0:00");
        this.durationText.setTextColor(this.SECONDARY);
        this.durationText.setTextSize(12.0f);
        this.durationText.setGravity(0x800005);
        try { NowPlayingUi.styleProgress(this.seekBar); } catch (Throwable ignore) {}
        try { NowPlayingUi.styleMeta(this.elapsedText); } catch (Throwable ignore) {}
        try { NowPlayingUi.styleMeta(this.durationText); } catch (Throwable ignore) {}
        this.seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){

            public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                if (fromUser) {
                    MainActivity.this.userSeeking = true;
                }
            }

            public void onStartTrackingTouch(SeekBar bar) {
                MainActivity.this.userSeeking = true;
            }

            public void onStopTrackingTouch(SeekBar bar) {
                long duration;
                if (MainActivity.this.controller != null && MainActivity.this.controller.isCommandAvailable(5) && (duration = MainActivity.this.controller.getDuration()) > 0L) {
                    MainActivity.this.controller.seekTo((long)((double)(duration * (long)bar.getProgress()) / 1000.0));
                }
                MainActivity.this.userSeeking = false;
                MainActivity.this.updateProgress();
            }
        });
        LinearLayout controls = new LinearLayout((Context)this);
        controls.setGravity(17);
        controls.setOrientation(0);
        controls.setPadding(0, this.dp(4), 0, this.dp(4));
        ImageView previousButton = new ImageView((Context)this);
        this.playButton = new ImageView((Context)this);
        ImageView nextButton = new ImageView((Context)this);
        int sideIconPadding = this.dp(Math.max(10, sideControlSize / 5));
        previousButton.setImageResource(R.drawable.ic_pk_previous);
        nextButton.setImageResource(R.drawable.ic_pk_next);
        previousButton.setImageTintList(ColorStateList.valueOf((int)this.WHITE));
        nextButton.setImageTintList(ColorStateList.valueOf((int)this.WHITE));
        previousButton.setScaleType(ImageView.ScaleType.FIT_CENTER);
        nextButton.setScaleType(ImageView.ScaleType.FIT_CENTER);
        previousButton.setPadding(sideIconPadding, sideIconPadding, sideIconPadding, sideIconPadding);
        nextButton.setPadding(sideIconPadding, sideIconPadding, sideIconPadding, sideIconPadding);
        previousButton.setMinimumWidth(this.dp(sideControlSize));
        nextButton.setMinimumWidth(this.dp(sideControlSize));
        previousButton.setMinimumHeight(this.dp(sideControlHeight));
        nextButton.setMinimumHeight(this.dp(sideControlHeight));
        previousButton.setStateListAnimator(null);
        nextButton.setStateListAnimator(null);
        previousButton.setContentDescription((CharSequence)"Previous track");
        nextButton.setContentDescription((CharSequence)"Next track");
        this.playButton.setImageResource(R.drawable.ic_pk_play);
        this.playButton.setImageTintList(ColorStateList.valueOf((int)this.WHITE));
        this.playButton.setScaleType(ImageView.ScaleType.FIT_CENTER);
        this.playButton.setContentDescription((CharSequence)"Play");
        this.playButton.setStateListAnimator(null);
        int mainIconPadding = this.dp(Math.max(10, mainControlSize / 7));
        this.playButton.setPadding(mainIconPadding, mainIconPadding, mainIconPadding, mainIconPadding);
        this.applyRipple((View)previousButton);
        this.applyRipple((View)nextButton);
        this.applyRipple((View)this.playButton);
        try { NowPlayingUi.styleTransportButton(previousButton, false, false); } catch (Throwable ignore) {}
        try { NowPlayingUi.styleTransportButton(nextButton, false, false); } catch (Throwable ignore) {}
        previousButton.setOnClickListener(v -> {
            if (this.controller == null || this.controller.getMediaItemCount() == 0) {
                this.toast("No song is playing");
                return;
            }
            if (this.controller.getCurrentPosition() > 3000L && this.controller.isCommandAvailable(5)) {
                this.controller.seekTo(0L);
            } else if (this.controller.isCommandAvailable(6)) {
                this.controller.seekToPreviousMediaItem();
            } else if (this.controller.isCommandAvailable(5)) {
                this.controller.seekTo(0L);
            }
            this.updateProgress();
            this.savePlaybackState();
        });
        this.playButton.setOnClickListener(v -> {
            if (this.controller == null) {
                this.toast("Player is connecting. Try again.");
                return;
            }
            if (this.controller.isPlaying()) {
                this.controller.pause();
            } else if (this.controller.getMediaItemCount() > 0) {
                if (this.controller.getPlaybackState() == 4) {
                    this.controller.seekTo(0L);
                } else if (this.controller.getPlaybackState() == 1) {
                    this.controller.prepare();
                }
                this.controller.play();
            } else if (!this.visibleSongInfo.isEmpty()) {
                this.playCollection(this.visibleSongInfo, 0, this.activeQueueSource);
            } else {
                this.toast("No songs found");
            }
            this.updatePlayButton();
        });
        nextButton.setOnClickListener(v -> {
            if (this.controller == null || this.controller.getMediaItemCount() == 0) {
                this.toast("No song is playing");
                return;
            }
            if (this.controller.isCommandAvailable(8) && this.controller.getNextMediaItemIndex() != -1) {
                this.controller.seekToNextMediaItem();
                this.controller.play();
                this.updatePlayButton();
                this.updateProgress();
                this.savePlaybackState();
            } else {
                this.toast("End of queue");
            }
        });
        this.shuffleButton = new ImageView((Context)this);
        this.repeatButton = new ImageView((Context)this);
        int modeIconPadding = this.dp(Math.max(6, modeControlSize / 6));
        this.shuffleButton.setScaleType(ImageView.ScaleType.FIT_CENTER);
        this.shuffleButton.setPadding(modeIconPadding, modeIconPadding, modeIconPadding, modeIconPadding);
        this.shuffleButton.setContentDescription((CharSequence)"Shuffle");
        this.shuffleButton.setStateListAnimator(null);
        this.repeatButton.setScaleType(ImageView.ScaleType.FIT_CENTER);
        this.repeatButton.setPadding(modeIconPadding, modeIconPadding, modeIconPadding, modeIconPadding);
        this.repeatButton.setContentDescription((CharSequence)"Repeat");
        this.repeatButton.setStateListAnimator(null);
        this.applyRipple((View)this.shuffleButton);
        this.applyRipple((View)this.repeatButton);
        LinearLayout.LayoutParams modeControl = new LinearLayout.LayoutParams(this.dp(modeControlSize), this.dp(modeControlHeight));
        LinearLayout.LayoutParams sideControl = new LinearLayout.LayoutParams(this.dp(sideControlSize), this.dp(sideControlHeight));
        LinearLayout.LayoutParams mainControl = new LinearLayout.LayoutParams(this.dp(mainControlSize), this.dp(mainControlSize));
        modeControl.rightMargin = this.dp(controlGapDp);
        sideControl.rightMargin = this.dp(controlGapDp);
        mainControl.rightMargin = this.dp(controlGapDp);
        LinearLayout.LayoutParams repeatControl = new LinearLayout.LayoutParams(this.dp(modeControlSize), this.dp(modeControlHeight));
        controls.addView((View)this.shuffleButton, (ViewGroup.LayoutParams)modeControl);
        controls.addView((View)previousButton, (ViewGroup.LayoutParams)sideControl);
        controls.addView((View)this.playButton, (ViewGroup.LayoutParams)mainControl);
        controls.addView((View)nextButton, (ViewGroup.LayoutParams)sideControl);
        controls.addView((View)this.repeatButton, (ViewGroup.LayoutParams)repeatControl);
        this.shuffleButton.setOnClickListener(v -> {
            boolean bl = this.shuffleEnabled = !this.shuffleEnabled;
            if (this.controller != null) {
                this.controller.setShuffleModeEnabled(this.shuffleEnabled);
            }
            this.updateModeButtons();
            this.savePlaybackState();
        });
        this.repeatButton.setOnClickListener(v -> {
            this.repeatMode = this.repeatMode == 0 ? 2 : (this.repeatMode == 2 ? 1 : 0);
            if (this.controller != null) {
                this.controller.setRepeatMode(this.repeatMode);
            }
            this.updateModeButtons();
            this.savePlaybackState();
        });
        LinearLayout infoPanel = new LinearLayout((Context)this);
        infoPanel.setOrientation(1);
        infoPanel.setGravity(1);
        infoPanel.setPadding(0, this.dp(2), 0, this.dp(2));
        this.nowTitle.setTextSize(Math.max(21.0f, Math.min(24.0f, (float)controlWidthDp / 16.0f)));
        this.nowTitle.setTextColor(this.WHITE);
        NowPlayingUi.styleTitle(this.nowTitle);
        this.nowTitle.setGravity(17);
        this.nowTitle.setMaxLines(1);
        this.nowTitle.setMinHeight(this.dp(34));
        this.nowTitle.setPadding(this.dp(4), this.dp(5), this.dp(4), this.dp(2));
        this.nowArtist.setTextSize(Math.max(13.0f, Math.min(16.0f, (float)controlWidthDp / 24.0f)));
        this.nowArtist.setTextColor(this.SECONDARY);
        NowPlayingUi.styleArtist(this.nowArtist);
        this.nowArtist.setEllipsize(TextUtils.TruncateAt.END);
        this.nowArtist.setGravity(17);
        this.nowArtist.setMaxLines(1);
        this.nowArtist.setMinHeight(this.dp(22));
        this.nowArtist.setPadding(this.dp(4), 0, this.dp(4), this.dp(4));
        this.elapsedText.setTextSize(13.0f);
        this.durationText.setTextSize(13.0f);
        infoPanel.addView((View)this.nowTitle, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(-1, -2));
        infoPanel.addView((View)this.nowArtist, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(-1, -2));
        LinearLayout.LayoutParams seekParams = new LinearLayout.LayoutParams(-1, this.dp(38));
        seekParams.leftMargin = this.dp(4);
        seekParams.rightMargin = this.dp(4);
        infoPanel.addView((View)this.seekBar, (ViewGroup.LayoutParams)seekParams);
        LinearLayout timeRow = new LinearLayout((Context)this);
        timeRow.setOrientation(0);
        timeRow.setPadding(this.dp(4), this.dp(3), this.dp(4), 0);
        timeRow.addView((View)this.elapsedText, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(0, -2, 1.0f));
        timeRow.addView((View)this.durationText, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(0, -2, 1.0f));
        infoPanel.addView((View)timeRow, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(-1, -2));
        infoPanel.addView((View)this.quoteText, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(-1, this.dp(30)));
        LinearLayout.LayoutParams controlParams = new LinearLayout.LayoutParams(-1, this.dp(mainControlSize + 12));
        controlParams.topMargin = this.dp(10);
        infoPanel.addView((View)controls, (ViewGroup.LayoutParams)controlParams);
        LinearLayout.LayoutParams infoParams = new LinearLayout.LayoutParams(-1, -2);
        infoParams.topMargin = this.dp(4);
        nowPanel.addView((View)infoPanel, (ViewGroup.LayoutParams)infoParams);
        LinearLayout topBar = new LinearLayout((Context)this);
        topBar.setOrientation(0);
        topBar.setGravity(16);
        topBar.addView((View)logo, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView menuButton = new TextView((Context)this);
        menuButton.setText((CharSequence)"\u22ee");
        menuButton.setTextColor(this.WHITE);
        menuButton.setTextSize(30.0f);
        menuButton.setGravity(17);
        menuButton.setContentDescription((CharSequence)"Open app menu");
        menuButton.setPadding(this.dp(12), 0, this.dp(4), 0);
        menuButton.setOnClickListener(v -> this.showTopMenu((View)menuButton));
        topBar.addView((View)menuButton, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(this.dp(48), this.dp(52)));
        root.addView((View)topBar);
        root.addView((View)heading);
        root.addView((View)libraryTitle);
        root.addView((View)this.countText);
        root.addView((View)this.statusText);
        root.addView((View)this.searchInput, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(-1, this.dp(48)));
        root.addView((View)this.sortSpinner, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(-1, this.dp(48)));
        root.addView((View)scrollView, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(-1, 0, 1.0f));
        this.libraryScreen = root;
        this.playerScreen = new LinearLayout((Context)this);
        this.playerScreen.setOrientation(1);
        this.playerScreen.setBackgroundColor(NowPlayingUi.MAIN_BG);
        this.playerScreen.setPadding(this.dp(8), this.dp(6), this.dp(8), this.dp(8));
        FrameLayout playerTopBar = new FrameLayout((Context)this);
        playerTopBar.setBackgroundColor(NowPlayingUi.MAIN_BG);
        ImageView backButton = new ImageView((Context)this);
        backButton.setImageResource(R.drawable.ic_pk_back);
        backButton.setImageTintList(ColorStateList.valueOf((int)this.WHITE));
        backButton.setScaleType(ImageView.ScaleType.FIT_CENTER);
        backButton.setPadding(this.dp(10), this.dp(10), this.dp(10), this.dp(10));
        backButton.setContentDescription((CharSequence)"Back to library");
        this.applyRipple((View)backButton);
        backButton.setOnClickListener(v -> this.showLibraryScreen());
        playerTopBar.addView((View)backButton, (ViewGroup.LayoutParams)new FrameLayout.LayoutParams(this.dp(48), this.dp(52), 8388627));
        LinearLayout playerActions = new LinearLayout((Context)this);
        playerActions.setOrientation(0);
        playerActions.setGravity(16);
        this.favouriteButton = this.makeIconAction(R.drawable.ic_pk_favourite, "Toggle favourite", 48);
        playerActions.addView((View)this.favouriteButton);
        this.favouriteButton.setOnClickListener(v -> this.toggleCurrentFavourite());
        ImageView shareButton = this.makeIconAction(R.drawable.ic_pk_share, "Share current song", 48);
        playerActions.addView((View)shareButton);
        ImageView playerMenu = this.makeIconAction(R.drawable.ic_pk_more, "Open player menu", 48);
        playerActions.addView((View)playerMenu);
        shareButton.setOnClickListener(v -> {
            if (this.controller == null || this.controller.getCurrentMediaItem() == null) {
                this.toast("Choose a song first");
                return;
            }
            MediaMetadata md = this.controller.getCurrentMediaItem().mediaMetadata;
            String title = md.title == null ? "Music" : md.title.toString();
            String artist = md.artist == null ? "" : md.artist.toString();
            Intent send = new Intent("android.intent.action.SEND");
            send.setType("text/plain");
            send.putExtra("android.intent.extra.TEXT", title + (artist.isEmpty() ? "" : " - " + artist));
            this.startActivity(Intent.createChooser((Intent)send, (CharSequence)"Share song details"));
        });
        playerMenu.setOnClickListener(v -> this.showTopMenu((View)playerMenu));
        playerTopBar.addView((View)playerActions, (ViewGroup.LayoutParams)new FrameLayout.LayoutParams(-2, this.dp(52), 8388629));
        this.playerScreen.addView((View)playerTopBar, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(-1, this.dp(52)));
        nowPanel.setBackgroundColor(NowPlayingUi.SECONDARY_BG);
        nowPanel.setGravity(1);
        this.playerScreen.addView((View)nowPanel, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(-1, 0, 1.0f));
        this.playerRoot = new ScrollView((Context)this);
        this.playerRoot.setBackgroundColor(this.PLAYER_BG);
        NowPlayingUi.applyScreenBackground((View)this.playerRoot);
        ((ScrollView)this.playerRoot).setFillViewport(true);
        ((ScrollView)this.playerRoot).addView((View)this.playerScreen, (ViewGroup.LayoutParams)new FrameLayout.LayoutParams(-1, -2));
        this.installPlayerGestures(this.playerRoot);
        this.buildHomeScreen();
        this.buildBrowseScreen();
        this.buildDetailScreen();
        this.buildPlaylistsScreen();
        this.buildSettingsScreen();
        this.homeScreen.setTag((Object)"home");
        this.browseScreen.setTag((Object)"browse");
        this.libraryScreen.setTag((Object)"songs");
        this.detailScreen.setTag((Object)"detail");
        this.playlistsScreen.setTag((Object)"playlists");
        this.settingsScreen.setTag((Object)"settings");
        this.playerRoot.setTag((Object)"player");
        this.screenContainer = new FrameLayout((Context)this);
        this.addScreenToContainer(this.homeScreen);
        this.addScreenToContainer(this.browseScreen);
        this.addScreenToContainer((View)this.libraryScreen);
        this.addScreenToContainer(this.detailScreen);
        this.addScreenToContainer(this.playlistsScreen);
        this.addScreenToContainer(this.settingsScreen);
        this.addScreenToContainer(this.playerRoot);
        this.bottomNav = this.buildBottomNav();
        LinearLayout appRoot = new LinearLayout((Context)this);
        appRoot.setOrientation(1);
        appRoot.setBackgroundColor(this.BLACK);
        appRoot.addView((View)this.screenContainer, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(-1, 0, 1.0f));
        appRoot.addView((View)this.bottomNav, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(-1, this.dp(66)));
        this.setContentView((View)appRoot);
        this.playerScreen.getViewTreeObserver().addOnPreDrawListener((ViewTreeObserver.OnPreDrawListener)new PlayerSizer(this.playerRoot, (View)artworkFrame, (View)artCard, this.nowTitle, this.nowArtist, this.artworkFallback, this.vinylDisc, controls, previousButton, this.playButton, nextButton, this.shuffleButton, this.repeatButton, coverParams, sideControl, mainControl, modeControl, repeatControl, controlParams));
        this.showScreen(this.showingPlayerScreen ? this.playerRoot : this.homeScreen);
        this.updateModeButtons();
        this.refreshPlayerViews();
        this.sortAndRenderSongs();
    }

    private void addScreenToContainer(View screen) {
        if (screen == null) {
            return;
        }
        this.screenContainer.addView(screen, (ViewGroup.LayoutParams)new FrameLayout.LayoutParams(-1, -1));
    }

    private LinearLayout newContentColumn() {
        LinearLayout content = new LinearLayout((Context)this);
        content.setOrientation(1);
        content.setBackgroundColor(this.BLACK);
        content.setPadding(this.dp(18), this.dp(12), this.dp(18), this.dp(20));
        return content;
    }

    private ScrollView wrapContent(LinearLayout content) {
        ScrollView scroll = new ScrollView((Context)this);
        scroll.setBackgroundColor(this.BLACK);
        scroll.addView((View)content, (ViewGroup.LayoutParams)new FrameLayout.LayoutParams(-1, -2));
        return scroll;
    }

    private TextView sectionTitle(String text) {
        TextView view = new TextView((Context)this);
        view.setText((CharSequence)text);
        view.setTextColor(this.SECONDARY);
        view.setTextSize(12.0f);
        view.setTypeface(Typeface.DEFAULT, 1);
        view.setLetterSpacing(0.1f);
        view.setPadding(0, this.dp(18), 0, this.dp(8));
        return view;
    }

    private TextView bodyText(String text, int size, boolean bold) {
        TextView view = new TextView((Context)this);
        view.setText((CharSequence)text);
        view.setTextColor(this.WHITE);
        view.setTextSize((float)size);
        view.setTypeface(Typeface.DEFAULT, bold ? 1 : 0);
        return view;
    }

    private LinearLayout makeCard(String icon, String title, String subtitle, View.OnClickListener click) {
        LinearLayout card = new LinearLayout((Context)this);
        card.setOrientation(0);
        card.setGravity(16);
        card.setPadding(this.dp(14), this.dp(14), this.dp(14), this.dp(14));
        card.setMinimumHeight(this.dp(84));
        card.setClickable(true);
        card.setFocusable(true);
        GradientDrawable background = new GradientDrawable();
        background.setColor(this.SURFACE);
        background.setCornerRadius((float)this.dp(18));
        background.setStroke(this.dp(1), Color.rgb((int)58, (int)58, (int)70));
        card.setBackground((Drawable)background);
        TextView iconView = this.bodyText(icon, 24, true);
        iconView.setTextColor(this.RED);
        iconView.setMinWidth(this.dp(38));
        iconView.setGravity(17);
        LinearLayout labels = new LinearLayout((Context)this);
        labels.setOrientation(1);
        TextView titleView = this.bodyText(title, 15, true);
        TextView subtitleView = new TextView((Context)this);
        subtitleView.setText((CharSequence)subtitle);
        subtitleView.setTextColor(this.SECONDARY);
        subtitleView.setTextSize(12.0f);
        subtitleView.setMaxLines(1);
        subtitleView.setEllipsize(TextUtils.TruncateAt.END);
        labels.addView((View)titleView);
        labels.addView((View)subtitleView);
        card.addView((View)iconView);
        card.addView((View)labels, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(0, -2, 1.0f));
        card.setOnClickListener(click);
        return card;
    }

    private TextView actionText(String label, View.OnClickListener click) {
        TextView view = new TextView((Context)this);
        view.setText((CharSequence)label);
        view.setTextColor(this.SKY_BLUE);
        view.setTextSize(13.0f);
        view.setTypeface(Typeface.DEFAULT, 1);
        view.setPadding(this.dp(8), this.dp(4), this.dp(8), this.dp(4));
        view.setClickable(true);
        view.setOnClickListener(click);
        return view;
    }

    private ImageView makeIconAction(int iconRes, String description, int widthDp) {
        ImageView view = new ImageView((Context)this);
        view.setImageResource(iconRes);
        view.setImageTintList(ColorStateList.valueOf((int)this.WHITE));
        view.setScaleType(ImageView.ScaleType.FIT_CENTER);
        view.setPadding(this.dp(10), this.dp(10), this.dp(10), this.dp(10));
        view.setContentDescription((CharSequence)description);
        view.setClickable(true);
        view.setFocusable(true);
        view.setLayoutParams((ViewGroup.LayoutParams)new LinearLayout.LayoutParams(this.dp(widthDp), -1));
        this.applyRipple((View)view);
        return view;
    }

    private void applyRipple(View view) {
        int[] attrs = new int[]{16843868, 16843534};
        TypedArray array = this.obtainStyledAttributes(attrs);
        int ripple = array.getResourceId(0, 0);
        if (ripple == 0) {
            ripple = array.getResourceId(1, 0);
        }
        array.recycle();
        if (ripple != 0) {
            view.setBackgroundResource(ripple);
        }
    }

    private LinearLayout makeCard(int iconRes, String title, String subtitle, View.OnClickListener click) {
        LinearLayout card = new LinearLayout((Context)this);
        card.setOrientation(0);
        card.setGravity(16);
        card.setPadding(this.dp(14), this.dp(14), this.dp(14), this.dp(14));
        card.setMinimumHeight(this.dp(84));
        card.setClickable(true);
        card.setFocusable(true);
        GradientDrawable background = new GradientDrawable();
        background.setColor(this.SURFACE);
        background.setCornerRadius((float)this.dp(18));
        background.setStroke(this.dp(1), Color.rgb((int)58, (int)58, (int)70));
        card.setBackground((Drawable)background);
        ImageView iconView = new ImageView((Context)this);
        iconView.setImageResource(iconRes);
        iconView.setImageTintList(ColorStateList.valueOf((int)this.RED));
        iconView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        iconView.setPadding(this.dp(4), this.dp(4), this.dp(4), this.dp(4));
        LinearLayout labels = new LinearLayout((Context)this);
        labels.setOrientation(1);
        TextView titleView = this.bodyText(title, 15, true);
        TextView subtitleView = new TextView((Context)this);
        subtitleView.setText((CharSequence)subtitle);
        subtitleView.setTextColor(this.SECONDARY);
        subtitleView.setTextSize(12.0f);
        subtitleView.setMaxLines(1);
        subtitleView.setEllipsize(TextUtils.TruncateAt.END);
        labels.addView((View)titleView);
        labels.addView((View)subtitleView);
        card.addView((View)iconView, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(this.dp(38), this.dp(38)));
        card.addView((View)labels, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(0, -2, 1.0f));
        card.setOnClickListener(click);
        return card;
    }

    private void addHeader(LinearLayout content, String title) {
        LinearLayout header = new LinearLayout((Context)this);
        header.setOrientation(0);
        header.setGravity(16);
        LinearLayout logo = new LinearLayout((Context)this);
        logo.setOrientation(0);
        TextView p = this.bodyText("p", 34, true);
        p.setTextColor(this.RED);
        TextView k = this.bodyText("k", 34, true);
        k.setTextColor(this.SKY_BLUE);
        logo.addView((View)p);
        logo.addView((View)k);
        if ("PK MUSIC PLAYER".equals(title)) {
            this.homeLogoP = p;
            this.homeLogoK = k;
            this.homeCaret = new TextView((Context)this);
            this.homeCaret.setText((CharSequence)"|");
            this.homeCaret.setTextColor(this.RED);
            this.homeCaret.setTextSize(30.0f);
            this.homeCaret.setTypeface(Typeface.DEFAULT, 1);
            this.homeCaret.setMinWidth(this.dp(4));
            this.homeCaret.setPadding(this.dp(2), 0, 0, 0);
            this.homeCaret.setVisibility(4);
            logo.addView((View)this.homeCaret);
        }
        TextView heading = this.bodyText(title, 17, true);
        heading.setGravity(17);
        heading.setPadding(this.dp(10), 0, this.dp(10), 0);
        ImageView search = this.makeIconAction(R.drawable.ic_pk_search, "Search", 48);
        search.setLayoutParams((ViewGroup.LayoutParams)new LinearLayout.LayoutParams(this.dp(48), this.dp(52)));
        search.setOnClickListener(v -> this.toggleSearchOnLibrary());
        ImageView menu = this.makeIconAction(R.drawable.ic_pk_more, "Open app menu", 48);
        menu.setLayoutParams((ViewGroup.LayoutParams)new LinearLayout.LayoutParams(this.dp(48), this.dp(52)));
        menu.setOnClickListener(v -> this.showTopMenu((View)menu));
        header.addView((View)logo, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(-2, -2));
        header.addView((View)heading, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(0, -2, 1.0f));
        header.addView((View)search);
        header.addView((View)menu);
        content.addView((View)header);
    }

    private void toggleSearchOnLibrary() {
        this.showLibraryDestination((View)this.libraryScreen);
        this.searchVisible = !this.searchVisible;
        this.searchInput.setVisibility(this.searchVisible ? 0 : 8);
        if (this.searchVisible) {
            this.searchInput.requestFocus();
        } else {
            this.searchInput.setText((CharSequence)"");
            this.hideKeyboard();
        }
    }

    private String greetingText() {
        int hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY);
        if (hour < 12) return "Good morning";
        if (hour < 17) return "Good afternoon";
        return "Good evening";
    }

    private void addHomeHeader(LinearLayout content) {
        LinearLayout header = new LinearLayout((Context)this);
        header.setOrientation(0);
        header.setGravity(16);

        LinearLayout brand = new LinearLayout((Context)this);
        brand.setOrientation(0);
        brand.setGravity(16);
        TextView p = this.bodyText("p", 30, true);
        p.setTextColor(this.RED);
        TextView k = this.bodyText("k", 30, true);
        k.setTextColor(this.SKY_BLUE);
        brand.addView((View)p);
        brand.addView((View)k);
        this.homeLogoP = p;
        this.homeLogoK = k;
        this.homeCaret = new TextView((Context)this);
        this.homeCaret.setText((CharSequence)"|");
        this.homeCaret.setTextColor(this.RED);
        this.homeCaret.setTextSize(26.0f);
        this.homeCaret.setTypeface(Typeface.DEFAULT, 1);
        this.homeCaret.setMinWidth(this.dp(4));
        this.homeCaret.setPadding(this.dp(2), 0, 0, 0);
        this.homeCaret.setVisibility(4);
        brand.addView((View)this.homeCaret);

        TextView name = this.bodyText("  PK Music Player", 16, true);
        name.setTextColor(this.WHITE);
        brand.addView((View)name);

        // Top header keeps branding only; Settings remains in bottom navigation.
        header.addView((View)brand, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(-2, -2));
        content.addView((View)header);
    }

    private TextView makeFilterChip(String label) {
        TextView chip = new TextView((Context)this);
        chip.setText((CharSequence)label);
        chip.setTextSize(13.0f);
        chip.setTypeface(Typeface.DEFAULT, 1);
        chip.setPadding(this.dp(14), this.dp(8), this.dp(14), this.dp(8));
        chip.setClickable(true);
        chip.setFocusable(true);
        chip.setTag((Object)label);
        chip.setOnClickListener(v -> {
            this.homeFilter = label;
            this.updateFilterChipStyles();
            this.handleHomeFilterSelection(label);
        });
        return chip;
    }

    private void updateFilterChipStyles() {
        if (this.homeFilterRow == null) return;
        for (int i = 0; i < this.homeFilterRow.getChildCount(); i++) {
            View child = this.homeFilterRow.getChildAt(i);
            if (!(child instanceof TextView)) continue;
            TextView chip = (TextView)child;
            boolean active = this.homeFilter.equals(chip.getTag());
            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius((float)this.dp(20));
            bg.setColor(active ? this.RED : this.SURFACE);
            bg.setStroke(this.dp(1), active ? this.RED : Color.rgb((int)65, (int)65, (int)75));
            chip.setBackground((Drawable)bg);
            chip.setTextColor(active ? -1 : this.SECONDARY);
        }
    }

    private void handleHomeFilterSelection(String filter) {
        // Songs opens the full indexed songs list; Albums/Artists open real grouped views.
        if ("Albums".equals(filter)) {
            this.showAlbumList();
            return;
        }
        if ("Artists".equals(filter)) {
            this.showArtistList();
            return;
        }
        this.showSongsScreen();
    }

    private void refreshHomeQuickPicks() {
        if (this.homeQuickPicksList == null) return;
        this.stopEqualizerAnimationsInList(this.homeQuickPicksList);
        this.homeQuickPicksList.removeAllViews();
        String q = this.homeSearchInput == null ? "" : this.homeSearchInput.getText().toString().trim().toLowerCase(Locale.ROOT);
        ArrayList<SongInfo> picks = new ArrayList<SongInfo>();
        for (SongInfo info : this.songInfo) {
            if (q.isEmpty() || info.titleLower.contains(q) || info.artistLower.contains(q) || info.albumLower.contains(q)) {
                picks.add(info);
            }
        }
        if (picks.isEmpty()) {
            TextView empty = this.bodyText(q.isEmpty() ? "No songs in your library yet." : "No songs match your search.", 13, false);
            empty.setTextColor(this.SECONDARY);
            empty.setPadding(0, this.dp(8), 0, this.dp(8));
            this.homeQuickPicksList.addView((View)empty);
            return;
        }
        for (int i = 0; i < picks.size(); i++) {
            this.addSongRow(this.homeQuickPicksList, picks.get(i), i, picks, this.baseQueueSource);
        }
    }

    private void buildHomeScreen() {
        LinearLayout content = this.newContentColumn();
        this.addHomeHeader(content);

        this.homeGreetingText = this.bodyText(this.greetingText(), 28, true);
        this.homeGreetingText.setPadding(0, this.dp(10), 0, 0);
        content.addView((View)this.homeGreetingText);
        this.homeCountText = this.bodyText("0 songs in your library", 13, false);
        this.homeCountText.setTextColor(this.SECONDARY);
        content.addView((View)this.homeCountText);

        this.homeSearchInput = new EditText((Context)this);
        this.homeSearchInput.setSingleLine(true);
        this.homeSearchInput.setTextColor(this.WHITE);
        this.homeSearchInput.setHintTextColor(this.SECONDARY);
        this.homeSearchInput.setHint((CharSequence)"Search songs, artists, albums");
        this.homeSearchInput.setTextSize(15.0f);
        this.homeSearchInput.setPadding(this.dp(14), this.dp(10), this.dp(14), this.dp(10));
        GradientDrawable searchBg = new GradientDrawable();
        searchBg.setColor(this.SURFACE);
        searchBg.setCornerRadius((float)this.dp(16));
        searchBg.setStroke(this.dp(1), Color.rgb((int)65, (int)65, (int)75));
        this.homeSearchInput.setBackground((Drawable)searchBg);
        LinearLayout.LayoutParams searchLp = new LinearLayout.LayoutParams(-1, -2);
        searchLp.topMargin = this.dp(14);
        content.addView((View)this.homeSearchInput, (ViewGroup.LayoutParams)searchLp);
        this.homeSearchInput.addTextChangedListener(new TextWatcher(){
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (MainActivity.this.syncingSearchText) return;
                MainActivity.this.savedSearchQuery = s.toString();
                if (MainActivity.this.searchInput != null && !MainActivity.this.searchInput.getText().toString().equals(s.toString())) {
                    MainActivity.this.syncingSearchText = true;
                    MainActivity.this.searchInput.setText((CharSequence)s.toString());
                    MainActivity.this.searchInput.setSelection(MainActivity.this.searchInput.getText().length());
                    MainActivity.this.syncingSearchText = false;
                }
                MainActivity.this.handler.removeCallbacks(MainActivity.this.searchRenderRunnable);
                MainActivity.this.handler.postDelayed(MainActivity.this.searchRenderRunnable, 140L);
                MainActivity.this.refreshHomeQuickPicks();
                MainActivity.this.updateHomeCount();
            }
            public void afterTextChanged(Editable s) { }
        });

        this.homeFilterRow = new LinearLayout((Context)this);
        this.homeFilterRow.setOrientation(0);
        this.homeFilterRow.setPadding(0, this.dp(12), 0, 0);
        String[] filters = new String[]{"Songs", "Albums", "Artists"};
        for (String f : filters) {
            TextView chip = this.makeFilterChip(f);
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(-2, -2);
            clp.rightMargin = this.dp(8);
            this.homeFilterRow.addView((View)chip, (ViewGroup.LayoutParams)clp);
        }
        content.addView((View)this.homeFilterRow);
        this.homeFilter = "Songs";
        this.updateFilterChipStyles();

        this.homeNowPlaying = new LinearLayout((Context)this);
        this.homeNowPlaying.setOrientation(0);
        this.homeNowPlaying.setGravity(16);
        this.homeNowPlaying.setPadding(this.dp(12), this.dp(10), this.dp(12), this.dp(10));
        GradientDrawable nowStrip = new GradientDrawable();
        nowStrip.setColor(this.SURFACE);
        nowStrip.setCornerRadius((float)this.dp(14));
        nowStrip.setStroke(this.dp(1), Color.rgb((int)55, (int)55, (int)66));
        this.homeNowPlaying.setBackground((Drawable)nowStrip);
        this.homeNowPlaying.setClickable(true);
        this.homeNowPlaying.setFocusable(true);
        this.homeNowPlaying.setOnClickListener(v -> this.showPlayerScreen());
        this.homeNowIcon = this.makeIconAction(R.drawable.ic_pk_play, "Open player", 40);
        this.homeNowIcon.setImageTintList(ColorStateList.valueOf((int)this.SKY_BLUE));
        this.homeNowIcon.setOnClickListener(null);
        this.homeNowIcon.setClickable(false);
        this.homeNowIcon.setFocusable(false);
        LinearLayout nowLabels = new LinearLayout((Context)this);
        nowLabels.setOrientation(1);
        this.homeNowTitle = new MarqueeTextView((Context)this);
        this.homeNowTitle.setText((CharSequence)"No song selected");
        this.homeNowTitle.setTextColor(this.WHITE);
        this.homeNowTitle.setTextSize(15.0f);
        this.homeNowTitle.setTypeface(Typeface.DEFAULT, 1);
        this.homeNowTitle.setMaxLines(1);
        this.homeNowTitle.setMinHeight(this.dp(20));
        this.homeNowArtist = new TextView((Context)this);
        this.homeNowArtist.setText((CharSequence)"Choose a song from your library");
        this.homeNowArtist.setTextColor(this.SECONDARY);
        this.homeNowArtist.setTextSize(12.0f);
        this.homeNowArtist.setMaxLines(1);
        this.homeNowArtist.setEllipsize(TextUtils.TruncateAt.END);
        this.homeNowArtist.setMinHeight(this.dp(16));
        nowLabels.addView((View)this.homeNowTitle);
        nowLabels.addView((View)this.homeNowArtist);
        this.homeNowPlaying.addView((View)this.homeNowIcon, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(this.dp(40), this.dp(40)));
        this.homeNowPlaying.addView((View)nowLabels, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(0, -2, 1.0f));
        LinearLayout.LayoutParams nowParams = new LinearLayout.LayoutParams(-1, -2);
        nowParams.topMargin = this.dp(14);
        content.addView((View)this.homeNowPlaying, (ViewGroup.LayoutParams)nowParams);

        LinearLayout recentHeader = new LinearLayout((Context)this);
        recentHeader.setOrientation(0);
        recentHeader.setGravity(16);
        recentHeader.addView((View)this.sectionTitle("JUMP BACK IN"), (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(-1, -2, 1.0f));
        content.addView((View)recentHeader);
        this.homeRecentList = new LinearLayout((Context)this);
        this.homeRecentList.setOrientation(0);
        this.homeRecentScroll = new HorizontalScrollView((Context)this);
        this.homeRecentScroll.setHorizontalScrollBarEnabled(false);
        this.homeRecentScroll.addView((View)this.homeRecentList, (ViewGroup.LayoutParams)new FrameLayout.LayoutParams(-2, -2));
        content.addView((View)this.homeRecentScroll);

        LinearLayout quickHeader = new LinearLayout((Context)this);
        quickHeader.setOrientation(0);
        quickHeader.setGravity(16);
        quickHeader.addView((View)this.sectionTitle("QUICK PICKS"), (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(0, -2, 1.0f));
        quickHeader.addView((View)this.actionText("All songs", v -> this.showSongsScreen()));
        content.addView((View)quickHeader);
        this.homeQuickPicksList = new LinearLayout((Context)this);
        this.homeQuickPicksList.setOrientation(1);
        content.addView((View)this.homeQuickPicksList);

        // Keep legacy shortcut containers non-null for existing code paths.
        this.homeFavouritesList = new LinearLayout((Context)this);
        this.homePlaylistsList = new LinearLayout((Context)this);

        this.homeScreen = this.wrapContent(content);
    }

    private void buildBrowseScreen() {
        LinearLayout content = this.newContentColumn();
        this.addHeader(content, "BROWSE");
        content.addView((View)this.bodyText("Browse", 24, true));
        content.addView((View)this.bodyText("Find music your way.", 13, false));
        this.browseCategoryList = new LinearLayout((Context)this);
        this.browseCategoryList.setOrientation(1);
        this.browseCategoryList.setPadding(0, this.dp(14), 0, 0);
        content.addView((View)this.browseCategoryList);
        this.browseScreen = this.wrapContent(content);
    }

    private void buildDetailScreen() {
        LinearLayout content = this.newContentColumn();
        content.addView((View)this.actionText("\u2039 Back to Browse", v -> this.showLibraryDestination(this.browseScreen)));
        this.detailTitle = this.bodyText("", 22, true);
        this.detailTitle.setPadding(0, this.dp(10), 0, this.dp(4));
        content.addView((View)this.detailTitle);
        LinearLayout actions = new LinearLayout((Context)this);
        actions.setOrientation(0);
        TextView playAll = this.actionText("\u25b6  Play all", v -> {
            if (!this.detailSongs.isEmpty()) {
                this.playCollection(this.detailSongs, 0, this.detailSource);
            }
        });
        TextView shuffle = this.actionText("\u2928  Shuffle", v -> {
            if (!this.detailSongs.isEmpty()) {
                this.shuffleEnabled = true;
                if (this.controller != null) {
                    this.controller.setShuffleModeEnabled(true);
                }
                this.updateModeButtons();
                this.playCollection(this.detailSongs, new Random().nextInt(this.detailSongs.size()), this.detailSource);
            }
        });
        actions.addView((View)playAll);
        actions.addView((View)shuffle);
        this.detailActions = actions;
        content.addView((View)actions);
        this.detailList = new LinearLayout((Context)this);
        this.detailList.setOrientation(1);
        content.addView((View)this.detailList);
        this.detailScreen = this.wrapContent(content);
    }

    private void buildPlaylistsScreen() {
        LinearLayout content = this.newContentColumn();
        this.addHeader(content, "PLAYLISTS");
        content.addView((View)this.bodyText("Playlists", 24, true));
        LinearLayout actions = new LinearLayout((Context)this);
        actions.setOrientation(0);
        actions.addView((View)this.actionText("+ New playlist", v -> this.promptCreatePlaylist()));
        actions.addView((View)this.actionText("+ Add current song", v -> this.promptAddCurrentSongToPlaylist()));
        content.addView((View)actions);
        content.addView((View)this.sectionTitle("YOUR PLAYLISTS"));
        this.playlistsRootList = new LinearLayout((Context)this);
        this.playlistsRootList.setOrientation(1);
        content.addView((View)this.playlistsRootList);
        content.addView((View)this.sectionTitle("FAVOURITES"));
        this.favouritesRootList = new LinearLayout((Context)this);
        this.favouritesRootList.setOrientation(1);
        content.addView((View)this.favouritesRootList);
        content.addView((View)this.sectionTitle("RECENTLY PLAYED"));
        this.recentRootList = new LinearLayout((Context)this);
        this.recentRootList.setOrientation(1);
        content.addView((View)this.recentRootList);
        this.playlistsScreen = this.wrapContent(content);
    }

    private void buildSettingsScreen() {
        LinearLayout content = this.newContentColumn();
        this.addHeader(content, "SETTINGS");
        content.addView((View)this.bodyText("Settings", 24, true));
        // Theme selection removed per request; default theme remains active.
        content.addView((View)this.sectionTitle("PLAYBACK"));
        content.addView((View)this.makeCard("\u23e9", "Playback speed", "0.5x to 2x", v -> this.showPlaybackSpeedPicker()));
        content.addView((View)this.makeCard("\u263e", "Sleep timer", "Stop playback automatically", v -> this.showSleepTimerPicker()));
        content.addView((View)this.sectionTitle("ABOUT"));
        content.addView((View)this.makeCard("i", "App information", "Version and developer", v -> this.showAboutDialog()));
        content.addView((View)this.makeCard("\u21a5", "App Update", "Check for a newer version", v -> this.showUpdateMessage()));
        this.settingsScreen = this.wrapContent(content);
    }

    private LinearLayout buildBottomNav() {
        LinearLayout nav = new LinearLayout((Context)this);
        nav.setOrientation(0);
        nav.setBackgroundColor(this.SURFACE);
        nav.setPadding(0, this.dp(4), 0, this.dp(4));
        this.addNavItem(nav, "\u2302", "Home", this.homeScreen);
        this.addNavSearchItem(nav);
        this.addNavItem(nav, "\u266b", "Library", this.libraryScreen);
        this.addNavItem(nav, "\u2699", "Settings", this.settingsScreen);
        return nav;
    }

    private void addNavSearchItem(LinearLayout nav) {
        LinearLayout item = new LinearLayout((Context)this);
        item.setOrientation(1);
        item.setGravity(17);
        item.setTag((Object)"nav_search");
        item.setClickable(true);
        item.setFocusable(true);
        TextView iconView = this.bodyText("\u2315", 20, true);
        iconView.setGravity(17);
        TextView labelView = new TextView((Context)this);
        labelView.setText((CharSequence)"Search");
        labelView.setTextSize(11.0f);
        labelView.setTextColor(this.SECONDARY);
        labelView.setGravity(17);
        item.addView((View)iconView);
        item.addView((View)labelView);
        item.setOnClickListener(v -> this.showSearchScreen());
        nav.addView((View)item, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(0, -1, 1.0f));
    }

    private void showSearchScreen() {
        this.showingPlayerScreen = false;
        this.searchVisible = true;
        this.showScreen(this.libraryScreen);
        if (this.searchInput != null) {
            this.searchInput.setVisibility(0);
            this.searchInput.requestFocus();
        }
    }

    private void addNavItem(LinearLayout nav, String icon, String label, View destination) {
        LinearLayout item = new LinearLayout((Context)this);
        item.setOrientation(1);
        item.setGravity(17);
        item.setTag((Object)destination);
        item.setClickable(true);
        item.setFocusable(true);
        TextView iconView = this.bodyText(icon, 20, true);
        iconView.setGravity(17);
        TextView labelView = new TextView((Context)this);
        labelView.setText((CharSequence)label);
        labelView.setTextSize(11.0f);
        labelView.setTextColor(this.SECONDARY);
        labelView.setGravity(17);
        item.addView((View)iconView);
        item.addView((View)labelView);
        item.setOnClickListener(v -> {
            this.showingPlayerScreen = false;
            this.showScreen(destination);
        });
        nav.addView((View)item, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(0, -1, 1.0f));
    }

    private void updateBottomNavState() {
        if (this.bottomNav == null || this.currentScreen == null) {
            return;
        }
        for (int i = 0; i < this.bottomNav.getChildCount(); ++i) {
            View item = this.bottomNav.getChildAt(i);
            Object tag = item.getTag();
            boolean active;
            if ("nav_search".equals(tag)) {
                active = this.currentScreen == this.libraryScreen && this.searchVisible;
            } else if (tag == this.libraryScreen) {
                active = this.currentScreen == this.libraryScreen && !this.searchVisible;
            } else {
                active = tag == this.currentScreen;
            }
            for (int j = 0; j < ((LinearLayout)item).getChildCount(); ++j) {
                View child = ((LinearLayout)item).getChildAt(j);
                if (!(child instanceof TextView)) continue;
                ((TextView)child).setTextColor(active ? this.RED : (j == 0 ? this.WHITE : this.SECONDARY));
            }
        }
    }

    private void addListRow(LinearLayout container, String title, String subtitle, View.OnClickListener click, String actionLabel, View.OnClickListener action) {
        LinearLayout row = new LinearLayout((Context)this);
        row.setOrientation(0);
        row.setGravity(16);
        row.setPadding(this.dp(12), this.dp(12), this.dp(12), this.dp(12));
        row.setMinimumHeight(this.dp(64));
        GradientDrawable background = new GradientDrawable();
        background.setColor(this.SURFACE);
        background.setCornerRadius((float)this.dp(14));
        background.setStroke(this.dp(1), Color.rgb((int)55, (int)55, (int)66));
        row.setBackground((Drawable)background);
        LinearLayout labels = new LinearLayout((Context)this);
        labels.setOrientation(1);
        TextView titleView = this.bodyText(title, 14, true);
        titleView.setMaxLines(1);
        titleView.setEllipsize(TextUtils.TruncateAt.END);
        TextView subtitleView = new TextView((Context)this);
        subtitleView.setText((CharSequence)subtitle);
        subtitleView.setTextColor(this.SECONDARY);
        subtitleView.setTextSize(12.0f);
        subtitleView.setMaxLines(1);
        subtitleView.setEllipsize(TextUtils.TruncateAt.END);
        labels.addView((View)titleView);
        labels.addView((View)subtitleView);
        row.addView((View)labels, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(0, -2, 1.0f));
        if (actionLabel != null && action != null) {
            TextView actionView = this.actionText(actionLabel, action);
            row.addView((View)actionView);
        }
        if (click != null) {
            row.setClickable(true);
            row.setFocusable(true);
            row.setOnClickListener(click);
        }
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.bottomMargin = this.dp(8);
        container.addView((View)row, (ViewGroup.LayoutParams)params);
    }

    private void prepareDetailScreen(String title, boolean showPlayActions) {
        String previousTag = MainActivity.screenTag(this.currentScreen);
        if (!(this.restoringDetailState || previousTag.isEmpty() || "detail".equals(previousTag))) {
            this.libraryBackStack.push(previousTag);
        }
        this.detailTitle.setText((CharSequence)title);
        this.stopEqualizerAnimationsInList(this.detailList);
        this.detailList.removeAllViews();
        this.detailPlayActions = showPlayActions;
        this.detailActions.setVisibility(showPlayActions ? 0 : 8);
        this.showScreen(this.detailScreen);
    }

    private void showCategoryDetail(String title, ArrayList<SongInfo> songs, QueueSource source) {
        this.detailSongs.clear();
        this.detailSongs.addAll(MainActivity.dedupeSongs(songs));
        this.detailSource = source;
        this.detailGroupMode = "";
        this.prepareDetailScreen(title, true);
        if (this.detailSongs.isEmpty()) {
            this.detailList.addView((View)this.bodyText("Nothing here yet.", 14, false));
            return;
        }
        for (int i = 0; i < this.detailSongs.size(); ++i) {
            this.addSongRow(this.detailList, this.detailSongs.get(i), i, this.detailSongs, this.detailSource);
        }
    }

    private void showSongsScreen() {
        this.searchVisible = false;
        if (this.searchInput != null) {
            this.searchInput.setVisibility(8);
            this.searchInput.setText((CharSequence)"");
        }
        if (this.homeSearchInput != null && !this.homeSearchInput.getText().toString().isEmpty()) {
            this.syncingSearchText = true;
            this.homeSearchInput.setText((CharSequence)"");
            this.syncingSearchText = false;
        }
        this.savedSearchQuery = "";
        this.showLibraryDestination((View)this.libraryScreen);
        this.songRowsDirty = false;
        this.renderSongRows();
    }


    private void showFavouritesScreen() {
        this.showCategoryDetail("Favourites", this.favouriteSongs(), QueueSource.FAVOURITES);
    }

    private void showPlaylistDetail(String name) {
        ArrayList<SongInfo> songs = this.songsByIds(this.loadPlaylist(name));
        this.showCategoryDetail(name, songs, QueueSource.PLAYLIST);
    }

    private void showGroupList(boolean byAlbum) {
        ArrayList group;
        TreeMap<String, ArrayList> groups = new TreeMap<String, ArrayList>(String.CASE_INSENSITIVE_ORDER);
        for (SongInfo songInfo : MainActivity.dedupeSongs(this.songInfo)) {
            String key = byAlbum ? songInfo.album : songInfo.artist;
            group = (ArrayList)groups.get(key);
            if (group == null) {
                group = new ArrayList();
                groups.put(key, group);
            }
            group.add(songInfo);
        }
        this.detailGroupMode = byAlbum ? "album" : "artist";
        this.prepareDetailScreen(byAlbum ? "Albums" : "Artists", false);
        if (groups.isEmpty()) {
            this.detailList.addView((View)this.bodyText("Refresh the library first.", 14, false));
            return;
        }
        for (Map.Entry entry : groups.entrySet()) {
            String name = (String)entry.getKey();
            group = (ArrayList)entry.getValue();
            QueueSource source = byAlbum ? QueueSource.ALBUM : QueueSource.ARTIST;
            final ArrayList entryGroup = group;
            final QueueSource entrySource = source;
            this.addListRow(this.detailList, name, group.size() + (group.size() == 1 ? " song" : " songs"), v -> this.showCategoryDetail(name, entryGroup, entrySource), null, null);
        }
    }

    private void showArtistList() {
        this.showGroupList(false);
    }

    private void showAlbumList() {
        this.showGroupList(true);
    }

    private void updateHomeCount() {
        if (this.homeCountText == null) {
            return;
        }
        int count = this.visibleSongCount();
        String q = this.homeSearchInput == null ? "" : this.homeSearchInput.getText().toString().trim();
        if (q.isEmpty()) {
            this.homeCountText.setText((CharSequence)(count + (count == 1 ? " song in your library" : " songs in your library")));
        } else {
            this.homeCountText.setText((CharSequence)(count + (count == 1 ? " match" : " matches")));
        }
    }

    private int visibleSongCount() {
        String query = this.searchInput == null ? this.savedSearchQuery : this.searchInput.getText().toString();
        String string = query = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        if (query.isEmpty()) {
            return this.songInfo.size();
        }
        int count = 0;
        for (SongInfo info : this.songInfo) {
            if (!info.titleLower.contains(query) && !info.artistLower.contains(query)) continue;
            ++count;
        }
        return count;
    }

    private void refreshHomeData() {
        this.updateHomeCount();
        this.refreshBrowseData();
        if (this.homeGreetingText != null) {
            this.homeGreetingText.setText((CharSequence)this.greetingText());
        }
        if (this.homeRecentList != null) {
            this.homeRecentList.removeAllViews();
            ArrayList<SongInfo> recent = this.recentSongs();
            if (recent.isEmpty()) {
                TextView empty = this.bodyText("Play something to see it here.", 13, false);
                empty.setTextColor(this.SECONDARY);
                empty.setPadding(this.dp(4), this.dp(10), this.dp(4), this.dp(10));
                this.homeRecentList.addView((View)empty);
            } else {
                int limit = Math.min(12, recent.size());
                for (int i = 0; i < limit; ++i) {
                    final int index = i;
                    final SongInfo info = recent.get(i);
                    this.homeRecentList.addView((View)this.makeRecentCard(info, v -> this.playCollection(recent, index, QueueSource.RECENT)));
                }
            }
        }
        this.refreshHomeQuickPicks();
        // keep legacy shortcuts harmlessly in sync (hidden containers)
        if (this.homeFavouritesList != null) {
            this.homeFavouritesList.removeAllViews();
        }
        if (this.homePlaylistsList != null) {
            this.homePlaylistsList.removeAllViews();
        }
    }

    private View makeRecentCard(SongInfo info, View.OnClickListener click) {
        LinearLayout card = new LinearLayout((Context)this);
        card.setOrientation(1);
        card.setPadding(this.dp(8), this.dp(8), this.dp(8), this.dp(8));
        card.setClickable(true);
        card.setFocusable(true);
        this.applyRipple(card);
        card.setOnClickListener(click);

        FrameLayout artWrap = new FrameLayout((Context)this);
        GradientDrawable artBg = new GradientDrawable();
        artBg.setColor(Color.rgb((int)30, (int)30, (int)36));
        artBg.setCornerRadius((float)this.dp(14));
        artBg.setStroke(this.dp(1), Color.rgb((int)55, (int)55, (int)66));
        artWrap.setBackground((Drawable)artBg);
        artWrap.setClipToOutline(true);
        artWrap.setOutlineProvider(new ViewOutlineProvider(){
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), (float)MainActivity.this.dp(14));
            }
        });
        ImageView art = new ImageView((Context)this);
        art.setScaleType(ImageView.ScaleType.FIT_CENTER);
        art.setImageResource(R.drawable.ic_pk_songs);
        art.setImageTintList(ColorStateList.valueOf((int)this.SECONDARY));
        art.setPadding(this.dp(22), this.dp(22), this.dp(22), this.dp(22));
        art.setContentDescription((CharSequence)("Album artwork for " + info.title));
        artWrap.addView((View)art, (ViewGroup.LayoutParams)new FrameLayout.LayoutParams(-1, -1));
        this.loadRowArtwork(art, info);
        card.addView((View)artWrap, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(this.dp(118), this.dp(118)));

        TextView title = new TextView((Context)this);
        title.setText((CharSequence)info.title);
        title.setTextColor(this.WHITE);
        title.setTextSize(13.0f);
        title.setTypeface(Typeface.DEFAULT, 1);
        title.setMaxLines(1);
        title.setEllipsize(TextUtils.TruncateAt.END);
        title.setPadding(0, this.dp(8), 0, 0);
        card.addView((View)title, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(this.dp(118), -2));

        TextView sub = new TextView((Context)this);
        sub.setText((CharSequence)info.artist);
        sub.setTextColor(this.SECONDARY);
        sub.setTextSize(11.0f);
        sub.setMaxLines(1);
        sub.setEllipsize(TextUtils.TruncateAt.END);
        card.addView((View)sub, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(this.dp(118), -2));

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
        lp.rightMargin = this.dp(6);
        card.setLayoutParams((ViewGroup.LayoutParams)lp);
        return (View)card;
    }

    private void refreshBrowseData() {
        if (this.browseCategoryList == null) {
            return;
        }
        this.browseCategoryList.removeAllViews();
        HashSet<String> artists = new HashSet<String>();
        HashSet<String> albums = new HashSet<String>();
        for (SongInfo info : this.songInfo) {
            artists.add(info.artistLower);
            albums.add(info.albumLower);
        }
        this.browseCategoryList.addView((View)this.makeCard("\u266b", "Songs", this.songInfo.size() + " in library", v -> this.showSongsScreen()));
        this.browseCategoryList.addView((View)this.makeCard("\u25a4", "Folders", this.baseQueueSource == QueueSource.FOLDER ? this.songInfo.size() + " in selected folder" : "Choose a folder", v -> this.browseFolders()));
        this.browseCategoryList.addView((View)this.makeCard("\u25c9", "Artists", artists.size() + " artists", v -> this.showArtistList()));
        this.browseCategoryList.addView((View)this.makeCard("\u25a1", "Albums", albums.size() + " albums", v -> this.showAlbumList()));
    }

    private void refreshPlaylistsScreen() {
        if (this.playlistsRootList == null) {
            return;
        }
        this.playlistsRootList.removeAllViews();
        ArrayList<String> names = this.loadPlaylistNames();
        if (names.isEmpty()) {
            this.playlistsRootList.addView((View)this.bodyText("No playlists yet.", 13, false));
        } else {
            Iterator<String> iterator = names.iterator();
            while (iterator.hasNext()) {
                String name;
                String playlistName = name = iterator.next();
                int size = this.loadPlaylist(name).size();
                this.addListRow(this.playlistsRootList, name, size + (size == 1 ? " song" : " songs"), v -> this.showPlaylistDetail(playlistName), "\u22ef", v -> this.showPlaylistActions(playlistName));
            }
        }
        this.favouritesRootList.removeAllViews();
        ArrayList<SongInfo> favourites = this.favouriteSongs();
        if (favourites.isEmpty()) {
            this.favouritesRootList.addView((View)this.bodyText("No favourite songs yet.", 13, false));
        } else {
            for (int i = 0; i < favourites.size(); ++i) {
                int index = i;
                SongInfo info = favourites.get(i);
                this.addListRow(this.favouritesRootList, info.title, info.artist, v -> this.playCollection(favourites, index, QueueSource.FAVOURITES), "Remove", v -> {
                    this.setFavourite(info.item.mediaId, false);
                    this.refreshPlaylistsScreen();
                    this.refreshHomeData();
                });
            }
        }
        this.recentRootList.removeAllViews();
        ArrayList<SongInfo> recent = this.recentSongs();
        if (recent.isEmpty()) {
            this.recentRootList.addView((View)this.bodyText("Nothing played yet.", 13, false));
        } else {
            for (int i = 0; i < Math.min(10, recent.size()); ++i) {
                int index = i;
                SongInfo info = recent.get(i);
                this.addListRow(this.recentRootList, info.title, info.artist, v -> this.playCollection(recent, index, QueueSource.RECENT), null, null);
            }
        }
    }

    private void refreshPlayerViews() {
        this.updateNowPlaying();
        this.updatePlayButton();
        this.updateFavouriteButton();
        this.updateProgress();
        this.chooseQuoteForCurrentSong();
    }

    private void updateTitleMarquee() {
        if (this.nowTitle == null) {
            return;
        }
        boolean playing = this.controller != null && this.controller.isPlaying();
        this.nowTitle.setMarqueeEnabled(playing && this.showingPlayerScreen && this.activityResumed && !this.activityDestroyed);
        if (this.homeNowTitle != null) {
            this.homeNowTitle.setMarqueeEnabled(playing && this.currentScreen == this.homeScreen && !this.showingPlayerScreen && this.activityResumed && !this.activityDestroyed);
        }
        if (this.homeNowPlaying != null) {
            boolean hasSong = this.controller != null && this.controller.getCurrentMediaItem() != null;
            this.homeNowPlaying.setVisibility(hasSong && this.currentScreen == this.homeScreen && !this.showingPlayerScreen ? 0 : 8);
        }
    }

    private void loadSavedTheme() {
        SharedPreferences prefs = this.getSharedPreferences(PREFS_NAME, 0);
        this.themeName = prefs.getString(THEME_KEY, "Dark");
        this.applyThemeColors();
    }

    private void applyThemeColors() {
        // Original PK Music Player black/red theme. Keep themeName stable for prefs compatibility.
        this.themeName = "Dark";
        this.BLACK = Color.parseColor("#0C0C0F");
        this.SURFACE = Color.parseColor("#19191F");
        this.RED = Color.parseColor("#FF3045");
        this.SKY_BLUE = Color.parseColor("#87CEEB");
        this.WHITE = -1;
        this.SECONDARY = Color.parseColor("#B0B0BA");
        this.PLAYER_BG = this.BLACK;
    }

    private void showTopMenu(View anchor) {
        PopupMenu popup = new PopupMenu((Context)this, anchor);
        popup.getMenu().add(0, 1, 0, (CharSequence)"Search music");
        popup.getMenu().add(0, 2, 1, (CharSequence)"Sort songs");
        popup.getMenu().add(0, 3, 2, (CharSequence)"Refresh library");
        popup.getMenu().add(0, 6, 3, (CharSequence)"Browse folders");
        popup.getMenu().add(0, 5, 4, (CharSequence)"About / Developer");
        popup.getMenu().add(0, 7, 5, (CharSequence)"App Update");
        popup.setOnMenuItemClickListener(item -> {
            switch (item.getItemId()) {
                case 1: {
                    this.showLibraryScreen();
                    this.searchVisible = !this.searchVisible;
                    this.searchInput.setVisibility(this.searchVisible ? 0 : 8);
                    if (this.searchVisible) {
                        this.searchInput.requestFocus();
                    } else {
                        this.searchInput.setText((CharSequence)"");
                        this.hideKeyboard();
                    }
                    return true;
                }
                case 2: {
                    this.showSortPicker();
                    return true;
                }
                case 6: {
                    this.browseFolders();
                    return true;
                }
                case 3: {
                    if (this.hasAudioPermission()) {
                        this.loadSongs(true);
                    } else {
                        this.requestAudioPermission();
                    }
                    return true;
                }
                case 13: {
                    this.showSettings();
                    return true;
                }
                case 7: {
                    this.showUpdateMessage();
                    return true;
                }
                case 5: {
                    this.showAboutDialog();
                    return true;
                }
            }
            return false;
        });
        popup.show();
    }

    private void showUpdateMessage() {
        long lastAttempt = this.updatePrefs().getLong(LAST_UPDATE_ATTEMPT_KEY, 0L);
        if (System.currentTimeMillis() - lastAttempt < 30000L) {
            this.toast("No newer version found. Check again in a moment.");
            return;
        }
        UpdateInfo cached = this.readCachedUpdate();
        if (cached != null && MainActivity.compareVersions(cached.version, this.installedVersionName()) <= 0) {
            this.clearCachedUpdate();
            cached = null;
        }
        if (cached != null) {
            this.showUpdatePrompt(cached);
            return;
        }
        this.checkForUpdates(true);
    }

    private void scheduleUpdateCheck() {
        long now = System.currentTimeMillis();
        long lastSuccess = this.lastSuccessfulUpdateCheck();
        long lastAttempt = this.updatePrefs().getLong(LAST_UPDATE_ATTEMPT_KEY, 0L);
        if (now - lastSuccess < 21600000L) {
            return;
        }
        if (now - lastAttempt < 30000L) {
            return;
        }
        this.handler.postDelayed(() -> {
            if (!this.activityDestroyed) {
                this.checkForUpdates(false);
            }
        }, 2000L);
    }

    private long lastSuccessfulUpdateCheck() {
        SharedPreferences prefs = this.updatePrefs();
        return Math.max(prefs.getLong(LAST_UPDATE_CHECK_KEY, 0L), prefs.getLong(LAST_UPDATE_SUCCESS_KEY, 0L));
    }

    private void checkForUpdates(boolean manual) {
        if (this.checkingForUpdate) {
            if (manual) {
                this.toast("Update check already in progress.");
            }
            return;
        }
        long now = System.currentTimeMillis();
        long lastSuccess = this.lastSuccessfulUpdateCheck();
        long lastAttempt = this.updatePrefs().getLong(LAST_UPDATE_ATTEMPT_KEY, 0L);
        if (manual) {
            if (lastAttempt >= lastSuccess && now - lastAttempt < 30000L) {
                return;
            }
        } else {
            if (now - lastSuccess < 21600000L) {
                return;
            }
            if (now - lastAttempt < 30000L) {
                return;
            }
        }
        this.checkingForUpdate = true;
        this.cancelUpdateCheck = false;
        if (manual) {
            this.showCheckingDialog();
        }
        new Thread(() -> {
            UpdateInfo[] result = new UpdateInfo[1];
            String[] error = new String[1];
            long checkedAt = System.currentTimeMillis();
            try {
                if (this.cancelUpdateCheck) {
                    throw new IOException("Update check cancelled");
                }
                result[0] = this.fetchLatestUpdate();
                if (this.cancelUpdateCheck) {
                    throw new IOException("Update check cancelled");
                }
            }
            catch (Exception e) {
                error[0] = MainActivity.readableError(e);
            }
            UPDATE_UI_HANDLER.post(() -> {
                this.checkingForUpdate = false;
                this.dismissDialog(this.checkingDialog);
                this.checkingDialog = null;
                if (this.activityDestroyed || this.cancelUpdateCheck) {
                    return;
                }
                SharedPreferences.Editor editor = this.updatePrefs().edit().putLong(LAST_UPDATE_ATTEMPT_KEY, checkedAt);
                if (error[0] == null) {
                    editor.putLong(LAST_UPDATE_SUCCESS_KEY, checkedAt);
                }
                editor.apply();
                if (error[0] != null) {
                    Log.w((String)TAG, (String)("Update check failed: " + error[0]));
                    if (manual) {
                        this.showUpdateError("Could not check for updates: " + error[0]);
                    }
                    return;
                }
                if (result[0] != null) {
                    this.cacheUpdate(result[0]);
                    if (manual) {
                        this.showUpdatePrompt(result[0]);
                    } else {
                        this.notifyUpdateAvailable(result[0]);
                    }
                } else {
                    this.clearCachedUpdate();
                    if (manual) {
                        this.toast("You are up to date (" + this.installedVersionName() + ").");
                    }
                }
            });
        }, "PK-Update-Check").start();
    }

    private UpdateInfo fetchLatestUpdate() throws Exception {
        JSONObject release = new JSONObject(MainActivity.readUrl(UPDATE_API_URL, MAX_RELEASE_JSON_BYTES));
        String tag = release.optString("tag_name", "").trim();
        if (tag.isEmpty()) {
            throw new IOException("Latest release has no version tag");
        }
        if (MainActivity.compareVersions(tag, this.installedVersionName()) <= 0) {
            return null;
        }
        String notes = release.optString("body", "").trim();
        if (notes.isEmpty()) {
            notes = "No release notes were provided.";
        }
        JSONArray assets = release.optJSONArray("assets");
        String releaseVersion = MainActivity.versionToken(tag);
        ReleaseAsset bestApk = null;
        int bestRank = Integer.MAX_VALUE;
        if (assets != null) {
            for (int i = 0; i < assets.length(); ++i) {
                int rank;
                JSONObject asset = assets.getJSONObject(i);
                String name = asset.optString("name", "").trim();
                String url = asset.optString("browser_download_url", "");
                String lower = name.toLowerCase(Locale.ROOT);
                if (url.isEmpty() || !lower.endsWith(".apk") || !MainActivity.apkMatchesVersion(lower, releaseVersion) || !MainActivity.apkMatchesDeviceAbi(lower) || (rank = MainActivity.apkAssetRank(lower)) >= bestRank) continue;
                bestRank = rank;
                bestApk = new ReleaseAsset(name, url);
            }
        }
        if (bestApk == null) {
            throw new IOException("Release has no compatible APK asset");
        }
        String checksumUrl = MainActivity.checksumUrlFor(assets, bestApk.name);
        String sha = "";
        if (checksumUrl != null) {
            String checksumText = MainActivity.readUrl(checksumUrl, 8192).trim();
            if (!checksumText.isEmpty()) {
                String candidate = checksumText.split("\\s+")[0];
                if (candidate.matches("[a-fA-F0-9]{64}")) {
                    sha = candidate;
                }
            }
        }
        return new UpdateInfo(tag, notes, bestApk.url, checksumUrl == null ? "" : checksumUrl, sha);
    }

    private static String versionToken(String raw) {
        Matcher matcher = Pattern.compile("(\\d+(?:\\.\\d+)+)").matcher(raw == null ? "" : raw);
        return matcher.find() ? matcher.group(1) : "";
    }

    private static boolean apkMatchesVersion(String name, String releaseVersion) {
        if (releaseVersion == null || releaseVersion.isEmpty()) {
            return false;
        }
        Matcher matcher = Pattern.compile("(\\d+(?:\\.\\d+)+)").matcher(name);
        if (!matcher.find()) {
            return false;
        }
        return releaseVersion.equals(matcher.group(1));
    }

    private static boolean apkMatchesDeviceAbi(String name) {
        String[] supported = Build.SUPPORTED_ABIS;
        boolean arm64 = false;
        boolean arm32 = false;
        boolean x86 = false;
        boolean x86_64 = false;
        for (String abi : supported) {
            String lowerAbi = abi.toLowerCase(Locale.ROOT);
            arm64 |= lowerAbi.contains("arm64") || lowerAbi.contains("aarch64");
            arm32 |= lowerAbi.contains("armeabi") || lowerAbi.contains("armv7");
            x86_64 |= lowerAbi.contains("x86_64");
            x86 |= lowerAbi.contains("x86") && !lowerAbi.contains("x86_64");
        }
        if ((name.contains("arm64-v8a") || name.contains("aarch64")) && !arm64) {
            return false;
        }
        if ((name.contains("armeabi-v7a") || name.contains("armv7")) && !arm32) {
            return false;
        }
        if (name.contains("x86_64") && !x86_64) {
            return false;
        }
        return !name.contains("x86") || name.contains("x86_64") || x86;
    }

    private static int apkAssetRank(String name) {
        String deviceAbi;
        String string = deviceAbi = Build.CPU_ABI == null ? "" : Build.CPU_ABI.toLowerCase(Locale.ROOT);
        if (name.contains("universal") || name.contains("all-abis")) {
            return 0;
        }
        if (!deviceAbi.isEmpty() && name.contains(deviceAbi)) {
            return 1;
        }
        return 2;
    }

    private static String checksumUrlFor(JSONArray assets, String apkName) {
        if (assets == null) {
            return null;
        }
        String withoutApk = apkName.endsWith(".apk") ? apkName.substring(0, apkName.length() - 4) : apkName;
        for (int i = 0; i < assets.length(); ++i) {
            String url;
            String base;
            String name;
            String lower;
            JSONObject asset = assets.optJSONObject(i);
            if (asset == null || !(lower = (name = asset.optString("name", "").trim()).toLowerCase(Locale.ROOT)).endsWith(".sha256") && !lower.endsWith(".sha256.txt")) continue;
            String string = base = lower.endsWith(".sha256.txt") ? lower.substring(0, lower.length() - ".sha256.txt".length()) : lower.substring(0, lower.length() - ".sha256".length());
            if (!base.equals(apkName.toLowerCase(Locale.ROOT)) && !base.equals(withoutApk.toLowerCase(Locale.ROOT)) || (url = asset.optString("browser_download_url", "")).isEmpty()) continue;
            return url;
        }
        return null;
    }

    private void showUpdatePrompt(UpdateInfo info) {
        String notes = info.notes;
        if (notes.length() > 1200) {
            notes = notes.substring(0, 1200) + "\n\n(Release notes truncated.)";
        }
        this.trackDialog(new AlertDialog.Builder((Context)this).setTitle((CharSequence)"Update Available").setMessage((CharSequence)("Version " + info.version + " is available.\nInstalled: " + this.installedVersionName() + "\n\nRelease notes:\n" + notes)).setPositiveButton((CharSequence)"Download", (dialog, which) -> {
            this.updatePrefs().edit().remove(IGNORED_UPDATE_VERSION_KEY).apply();
            this.downloadUpdate(info);
        }).setNeutralButton((CharSequence)"View releases", (dialog, which) -> this.openUpdatePage()).setNegativeButton((CharSequence)"Later", (dialog, which) -> this.updatePrefs().edit().putString(IGNORED_UPDATE_VERSION_KEY, info.version).apply()).show());
    }

    private void notifyUpdateAvailable(UpdateInfo info) {
        String ignored = this.updatePrefs().getString(IGNORED_UPDATE_VERSION_KEY, "");
        if (info.version.equals(ignored)) {
            return;
        }
        if (Build.VERSION.SDK_INT >= 33 && this.checkSelfPermission("android.permission.POST_NOTIFICATIONS") != 0) {
            return;
        }
        NotificationManager manager = (NotificationManager)this.getSystemService("notification");
        if (manager == null) {
            return;
        }
        String channelId = "pk_updates";
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel = new NotificationChannel("pk_updates", (CharSequence)"App updates", 2);
            channel.setDescription("New PK Music Player versions");
            manager.createNotificationChannel(channel);
        }
        Intent launch = new Intent((Context)this, MainActivity.class).putExtra("pk_open_updates", true).addFlags(0x20000000);
        int flags = 0x8000000;
        if (Build.VERSION.SDK_INT >= 23) {
            flags |= 0x4000000;
        }
        PendingIntent intent = PendingIntent.getActivity((Context)this, (int)77, (Intent)launch, (int)flags);
        Notification.Builder builder = Build.VERSION.SDK_INT >= 26 ? new Notification.Builder((Context)this, "pk_updates") : new Notification.Builder((Context)this);
        Notification notification = builder.setSmallIcon(0x1080081).setContentTitle((CharSequence)"PK Music Player update").setContentText((CharSequence)("Version " + info.version + " is available")).setContentIntent(intent).setAutoCancel(true).build();
        manager.notify(7001, notification);
    }

    private void downloadUpdate(UpdateInfo info) {
        UpdateDownloadState state;
        UpdateDownloadState existing = activeUpdateDownload;
        if (existing != null && !existing.finished) {
            this.showDownloadDialog();
            this.updateDownloadProgress(existing.progress, existing.totalBytes);
            return;
        }
        File updateDir = new File(this.getCacheDir(), "updates");
        String fileName = "PK-Music-Player-" + info.version.replaceAll("[^A-Za-z0-9._-]", "_") + ".apk";
        File finalFile = new File(updateDir, fileName);
        File partFile = new File(updateDir, fileName + "." + UUID.randomUUID().toString().replace("-", "") + ".part");
        activeUpdateDownload = state = new UpdateDownloadState(info, finalFile, partFile);
        this.showDownloadDialog();
        new Thread(() -> {
            try {
                if (!updateDir.exists() && !updateDir.mkdirs()) {
                    throw new IOException("Could not create update directory");
                }
                if (finalFile.exists() && !finalFile.delete()) {
                    throw new IOException("Could not replace old update file");
                }
                this.downloadApkToFile(info.apkUrl, partFile, state);
                if (state.cancelled) {
                    throw new IOException("Download cancelled");
                }
                if (activeUpdateDownload != state) {
                    throw new IOException("Download was superseded");
                }
                String actualSha = MainActivity.sha256OfFile(partFile);
                if (!info.sha256.isEmpty() && !actualSha.equalsIgnoreCase(info.sha256)) {
                    throw new IOException("SHA-256 checksum mismatch");
                }
                if (!MainActivity.apkHasTrustedCertificate((Context)this, partFile)) {
                    throw new IOException("Update APK signing certificate does not match the trusted release certificate");
                }
                if (!partFile.renameTo(finalFile)) {
                    throw new IOException("Could not finalize downloaded APK");
                }
                state.finished = true;
            }
            catch (Exception e) {
                state.error = MainActivity.readableError(e);
                state.finished = true;
            }
            UPDATE_UI_HANDLER.post(() -> this.handleDownloadResult(state));
        }, "PK-Update-Download").start();
    }

    private void cancelUpdateDownload(UpdateDownloadState state) {
        if (state == null || state.finished) {
            return;
        }
        state.cancelled = true;
        state.finished = true;
        state.error = "Download cancelled";
        HttpURLConnection connection = state.connection;
        if (connection != null) {
            try {
                connection.disconnect();
            }
            catch (Exception exception) {
                // empty catch block
            }
        }
        this.dismissDialog(this.downloadDialog);
        this.downloadDialog = null;
    }

    private void syncUpdateDownloadUi() {
        UpdateDownloadState state = activeUpdateDownload;
        if (state == null) {
            return;
        }
        if (state.finished) {
            this.handleDownloadResult(state);
            return;
        }
        this.showDownloadDialog();
        this.updateDownloadProgress(state.progress, state.totalBytes);
    }

    private void handleDownloadResult(UpdateDownloadState state) {
        MainActivity current = (MainActivity)((Object)activityRef.get());
        if (current == null || current.activityDestroyed) {
            return;
        }
        if (state.resultHandled) {
            return;
        }
        state.resultHandled = true;
        if (activeUpdateDownload == state) {
            activeUpdateDownload = null;
        }
        current.dismissDialog(current.downloadDialog);
        current.downloadDialog = null;
        if (state.cancelled) {
            state.partFile.delete();
            current.toast("Update download cancelled.");
        } else if (state.error != null) {
            state.partFile.delete();
            current.showUpdateError("Download failed: " + state.error);
        } else {
            current.installApk(state.finalFile);
        }
    }

    private void installApk(File apkFile) {
        if (Build.VERSION.SDK_INT >= 26 && !this.getPackageManager().canRequestPackageInstalls()) {
            this.trackDialog(new AlertDialog.Builder((Context)this)
                    .setTitle((CharSequence)"Allow app installs")
                    .setMessage((CharSequence)"Android requires permission before PK Music Player can install an update. Open Settings, allow Install unknown apps for this app, then try the update again.")
                    .setPositiveButton((CharSequence)"Open settings", (dialog, which) -> {
                        try {
                            this.startActivity(new Intent(android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:" + this.getPackageName())));
                        }
                        catch (ActivityNotFoundException e) {
                            this.showUpdateError("Could not open install permission settings.");
                        }
                    })
                    .setNegativeButton((CharSequence)"Cancel", null)
                    .show());
            return;
        }
        Uri apkUri = FileProvider.getUriForFile((Context)this, (String)(this.getPackageName() + ".fileprovider"), (File)apkFile);
        Intent intent = new Intent("android.intent.action.VIEW");
        intent.setDataAndType(apkUri, "application/vnd.android.package-archive");
        intent.addFlags(1);
        intent.addFlags(0x10000000);
        if (intent.resolveActivity(this.getPackageManager()) == null) {
            this.showUpdateError("No package installer is available on this device.");
            return;
        }
        try {
            this.startActivity(intent);
            this.toast("Tap Install to confirm the update.");
        }
        catch (ActivityNotFoundException e) {
            this.showUpdateError("Could not open the package installer.");
        }
    }

    private void showCheckingDialog() {
        if (this.checkingDialog != null && this.checkingDialog.isShowing()) {
            return;
        }
        LinearLayout panel = new LinearLayout((Context)this);
        panel.setOrientation(1);
        panel.setPadding(this.dp(20), this.dp(16), this.dp(20), this.dp(8));
        TextView label = new TextView((Context)this);
        label.setText((CharSequence)"Checking GitHub for the latest release...");
        label.setTextColor(-1);
        label.setTextSize(14.0f);
        panel.addView((View)label);
        panel.addView((View)new ProgressBar((Context)this), (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(-2, -2));
        this.checkingDialog = this.trackDialog(new AlertDialog.Builder((Context)this).setTitle((CharSequence)"Check for Updates").setView((View)panel).setNegativeButton((CharSequence)"Close", (dialog, which) -> {
            this.cancelUpdateCheck = true;
            this.dismissDialog(this.checkingDialog);
            this.checkingDialog = null;
        }).setOnCancelListener(dialog -> {
            this.cancelUpdateCheck = true;
        }).show());
    }

    private void showDownloadDialog() {
        LinearLayout panel = new LinearLayout((Context)this);
        panel.setOrientation(1);
        panel.setPadding(this.dp(20), this.dp(16), this.dp(20), this.dp(8));
        this.downloadStatusText = new TextView((Context)this);
        this.downloadStatusText.setText((CharSequence)"Starting download...");
        this.downloadStatusText.setTextColor(-1);
        this.downloadStatusText.setTextSize(14.0f);
        panel.addView((View)this.downloadStatusText);
        this.downloadProgressBar = new ProgressBar((Context)this, null, 16842872);
        this.downloadProgressBar.setMax(100);
        panel.addView((View)this.downloadProgressBar, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(-1, -2));
        UpdateDownloadState state = activeUpdateDownload;
        this.downloadDialog = this.trackDialog(new AlertDialog.Builder((Context)this).setTitle((CharSequence)"Downloading Update").setView((View)panel).setNegativeButton((CharSequence)"Cancel", (dialog, which) -> this.cancelUpdateDownload(state)).setOnCancelListener(dialog -> this.cancelUpdateDownload(state)).show());
    }

    private void updateDownloadProgress(int percent, long totalBytes) {
        if (this.downloadProgressBar == null || this.downloadStatusText == null) {
            return;
        }
        if (percent < 0) {
            this.downloadProgressBar.setIndeterminate(true);
            this.downloadStatusText.setText((CharSequence)"Downloading update...");
        } else {
            this.downloadProgressBar.setIndeterminate(false);
            this.downloadProgressBar.setProgress(percent);
            this.downloadStatusText.setText((CharSequence)("Downloading update... " + percent + "%"));
        }
    }

    private void showUpdateError(String message) {
        this.trackDialog(new AlertDialog.Builder((Context)this).setTitle((CharSequence)"Update Error").setMessage((CharSequence)message).setNeutralButton((CharSequence)"View releases", (dialog, which) -> this.openUpdatePage()).setPositiveButton((CharSequence)"OK", null).show());
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private AlertDialog trackDialog(AlertDialog dialog) {
        if (dialog == null) {
            return null;
        }
        ArrayList<AlertDialog> arrayList = this.activeDialogs;
        synchronized (arrayList) {
            this.activeDialogs.add(dialog);
        }
        dialog.setOnDismissListener(d -> {
            ArrayList<AlertDialog> dialogList = this.activeDialogs;
            synchronized (dialogList) {
                this.activeDialogs.remove(d);
            }
        });
        return dialog;
    }

    private void dismissDialog(AlertDialog dialog) {
        if (dialog == null || !dialog.isShowing()) {
            return;
        }
        try {
            dialog.dismiss();
        }
        catch (Exception exception) {
            // empty catch block
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void dismissAllDialogs() {
        this.dismissDialog(this.checkingDialog);
        this.dismissDialog(this.downloadDialog);
        this.checkingDialog = null;
        this.downloadDialog = null;
        synchronized (this.activeDialogs) {
            AlertDialog[] dialogs = this.activeDialogs.toArray(new AlertDialog[0]);
            this.activeDialogs.clear();
            // ** MonitorExit[var2_1] (shouldn't be in output)
            for (AlertDialog dialog : dialogs) {
                this.dismissDialog(dialog);
            }
            return;
        }
    }

    private void openUpdatePage() {
        Intent intent = new Intent("android.intent.action.VIEW", Uri.parse((String)UPDATE_URL));
        if (intent.resolveActivity(this.getPackageManager()) == null) {
            this.toast("No browser available to open the update page.");
            return;
        }
        try {
            this.startActivity(intent);
        }
        catch (ActivityNotFoundException e) {
            this.toast("Could not open the update page.");
        }
    }

    private SharedPreferences updatePrefs() {
        return this.getSharedPreferences(UPDATE_PREFS, 0);
    }

    private void cacheUpdate(UpdateInfo info) {
        this.updatePrefs().edit().putString(CACHED_UPDATE_VERSION_KEY, info.version).putString(CACHED_UPDATE_NOTES_KEY, info.notes).putString(CACHED_UPDATE_APK_URL_KEY, info.apkUrl).putString(CACHED_UPDATE_SHA_KEY, info.sha256).apply();
    }

    private UpdateInfo readCachedUpdate() {
        SharedPreferences prefs = this.updatePrefs();
        String version = prefs.getString(CACHED_UPDATE_VERSION_KEY, "");
        String apkUrl = prefs.getString(CACHED_UPDATE_APK_URL_KEY, "");
        String sha = prefs.getString(CACHED_UPDATE_SHA_KEY, "");
        if (version.isEmpty() || apkUrl.isEmpty() || sha.isEmpty()) {
            return null;
        }
        return new UpdateInfo(version, prefs.getString(CACHED_UPDATE_NOTES_KEY, "No release notes were provided."), apkUrl, "", sha);
    }

    private void clearCachedUpdate() {
        this.updatePrefs().edit().remove(CACHED_UPDATE_VERSION_KEY).remove(CACHED_UPDATE_NOTES_KEY).remove(CACHED_UPDATE_APK_URL_KEY).remove(CACHED_UPDATE_SHA_KEY).apply();
    }

    private String installedVersionName() {
        try {
            String version = this.getPackageManager().getPackageInfo((String)this.getPackageName(), (int)0).versionName;
            return version == null ? FALLBACK_VERSION_NAME : version;
        }
        catch (PackageManager.NameNotFoundException e) {
            return FALLBACK_VERSION_NAME;
        }
    }

    private static int compareVersions(String left, String right) {
        int[] a = MainActivity.parseVersion(left);
        int[] b = MainActivity.parseVersion(right);
        int length = Math.max(a.length, b.length);
        for (int i = 0; i < length; ++i) {
            int bv;
            int av = i < a.length ? a[i] : 0;
            int n = bv = i < b.length ? b[i] : 0;
            if (av == bv) continue;
            return av > bv ? 1 : -1;
        }
        return 0;
    }

    private static int[] parseVersion(String raw) {
        Matcher matcher = Pattern.compile("(\\d+(?:\\.\\d+)*)").matcher(raw == null ? "" : raw);
        if (!matcher.find()) {
            return new int[0];
        }
        String[] parts = matcher.group(1).split("\\.");
        int[] values = new int[parts.length];
        for (int i = 0; i < parts.length; ++i) {
            try {
                values[i] = Integer.parseInt(parts[i]);
                continue;
            }
            catch (NumberFormatException e) {
                values[i] = 0;
            }
        }
        return values;
    }

    private static String readUrl(String urlString, int maxBytes) throws IOException {
        HttpURLConnection connection = (HttpURLConnection)new URL(urlString).openConnection();
        connection.setInstanceFollowRedirects(true);
        connection.setConnectTimeout(8000);
        connection.setReadTimeout(12000);
        connection.setRequestProperty("User-Agent", "PK-Music-Player-UpdateChecker");
        connection.setRequestProperty("Accept", "*/*");
        int responseCode = connection.getResponseCode();
        if (responseCode < 200 || responseCode >= 300) {
            throw new IOException("HTTP " + responseCode + " from update server");
        }
        try {
            String string;
            block10: {
                InputStream in = connection.getInputStream();
                try {
                    string = new String(MainActivity.readAllBytes(in, maxBytes), StandardCharsets.UTF_8);
                    if (in == null) break block10;
                }
                catch (Throwable throwable) {
                    if (in != null) {
                        try {
                            in.close();
                        }
                        catch (Throwable throwable2) {
                            throwable.addSuppressed(throwable2);
                        }
                    }
                    throw throwable;
                }
                in.close();
            }
            return string;
        }
        finally {
            connection.disconnect();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void downloadApkToFile(String urlString, File target, UpdateDownloadState state) throws IOException {
        HttpURLConnection connection;
        state.connection = connection = (HttpURLConnection)new URL(urlString).openConnection();
        connection.setInstanceFollowRedirects(true);
        connection.setConnectTimeout(8000);
        connection.setReadTimeout(20000);
        connection.setRequestProperty("User-Agent", "PK-Music-Player-UpdateChecker");
        connection.setRequestProperty("Accept", "application/vnd.android.package-archive");
        int responseCode = connection.getResponseCode();
        if (responseCode < 200 || responseCode >= 300) {
            throw new IOException("HTTP " + responseCode + " while downloading APK");
        }
        long total = connection.getContentLengthLong();
        if (total > 0x10000000L) {
            throw new IOException("Update APK is too large");
        }
        long downloaded = 0L;
        state.totalBytes = total;
        try (InputStream in = connection.getInputStream();
             FileOutputStream out = new FileOutputStream(target);){
            int count;
            byte[] buffer = new byte[8192];
            while ((count = in.read(buffer)) != -1) {
                if (state.cancelled) {
                    throw new IOException("Download cancelled");
                }
                if ((downloaded += (long)count) > 0x10000000L) {
                    throw new IOException("Update APK is too large");
                }
                out.write(buffer, 0, count);
                int percent = total > 0L ? (int)(downloaded * 100L / total) : -1;
                if (percent == state.progress || percent >= 0 && percent % 2 != 0 && percent != 100) continue;
                state.progress = percent;
                UPDATE_UI_HANDLER.post(() -> {
                    MainActivity current = (MainActivity)((Object)((Object)activityRef.get()));
                    if (current != null && !current.activityDestroyed) {
                        current.updateDownloadProgress(percent, total);
                    }
                });
            }
        }
        finally {
            connection.disconnect();
            if (state.connection == connection) {
                state.connection = null;
            }
        }
        if (target.length() == 0L) {
            throw new IOException("Downloaded APK is empty");
        }
    }

    private static byte[] readAllBytes(InputStream in, int maxBytes) throws IOException {
        int count;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int total = 0;
        while ((count = in.read(buffer)) != -1) {
            if ((total += count) > maxBytes) {
                throw new IOException("Update response is too large");
            }
            out.write(buffer, 0, count);
        }
        return out.toByteArray();
    }

    private static String sha256OfFile(File file) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        try (FileInputStream in = new FileInputStream(file);){
            int count;
            byte[] buffer = new byte[8192];
            while ((count = ((InputStream)in).read(buffer)) != -1) {
                digest.update(buffer, 0, count);
            }
        }
        StringBuilder result = new StringBuilder();
        for (byte value : digest.digest()) {
            result.append(String.format(Locale.ROOT, "%02x", value));
        }
        return result.toString();
    }

    private static boolean apkHasTrustedCertificate(Context context, File apkFile) {
        try {
            int flags = Build.VERSION.SDK_INT >= Build.VERSION_CODES.P
                    ? PackageManager.GET_SIGNING_CERTIFICATES
                    : PackageManager.GET_SIGNATURES;
            android.content.pm.PackageInfo info = context.getPackageManager().getPackageArchiveInfo(apkFile.getAbsolutePath(), flags);
            if (info == null || !"com.rekans.pk".equals(info.packageName)) {
                return false;
            }
            android.content.pm.Signature[] signatures;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                android.content.pm.SigningInfo signingInfo = info.signingInfo;
                if (signingInfo == null) {
                    return false;
                }
                signatures = signingInfo.hasMultipleSigners()
                        ? signingInfo.getApkContentsSigners()
                        : signingInfo.getSigningCertificateHistory();
            } else {
                signatures = info.signatures;
            }
            if (signatures == null || signatures.length == 0) {
                return false;
            }
            for (android.content.pm.Signature signature : signatures) {
                MessageDigest digest = MessageDigest.getInstance("SHA-256");
                byte[] hash = digest.digest(signature.toByteArray());
                StringBuilder result = new StringBuilder();
                for (byte value : hash) {
                    result.append(String.format(Locale.ROOT, "%02x", value));
                }
                if (TRUSTED_UPDATE_CERT_SHA256.equalsIgnoreCase(result.toString())) {
                    return true;
                }
            }
            return false;
        }
        catch (Exception e) {
            return false;
        }
    }

    private static String readableError(Exception e) {
        String message = e.getMessage();
        return message == null || message.trim().isEmpty() ? e.getClass().getSimpleName() : message;
    }

    private void showSortPicker() {
        CharSequence[] options = new String[]{"Newest first", "Oldest first", "Title A-Z", "Artist A-Z"};
        this.trackDialog(new AlertDialog.Builder((Context)this).setTitle((CharSequence)"Sort songs").setSingleChoiceItems(options, this.sortSpinner.getSelectedItemPosition(), (dialog, which) -> {
            this.sortSpinner.setSelection(which, false);
            this.savedSortPosition = which;
            this.sortAndRenderSongs();
            dialog.dismiss();
        }).setNegativeButton((CharSequence)"Cancel", null).show());
    }

    private void showThemePicker() {
        CharSequence[] themes = new String[]{"Dark", "Light", "Purple Neon", "Red"};
        int selected = 0;
        for (int i = 0; i < themes.length; ++i) {
            if (!themes[i].equals(this.themeName)) continue;
            selected = i;
            break;
        }
        this.trackDialog(new AlertDialog.Builder((Context)this).setTitle((CharSequence)"App Theme").setSingleChoiceItems(themes, selected, (arg_0, arg_1) -> this.lambda$showThemePicker$67((String[])themes, arg_0, arg_1)).setNegativeButton((CharSequence)"Cancel", null).show());
    }

    private static String screenTag(View screen) {
        if (screen == null || !(screen.getTag() instanceof String)) {
            return "";
        }
        return (String)screen.getTag();
    }

    private View screenByTag(String tag) {
        if (tag == null || tag.isEmpty()) {
            return null;
        }
        switch (tag) {
            case "home": {
                return this.homeScreen;
            }
            case "browse": {
                return this.browseScreen;
            }
            case "songs": {
                return this.libraryScreen;
            }
            case "detail": {
                return this.detailScreen;
            }
            case "playlists": {
                return this.playlistsScreen;
            }
            case "settings": {
                return this.settingsScreen;
            }
            case "player": {
                return this.playerRoot;
            }
        }
        return null;
    }

    private static QueueSource queueSource(String name) {
        if (name != null) {
            try {
                return QueueSource.valueOf(name);
            }
            catch (IllegalArgumentException illegalArgumentException) {
                // empty catch block
            }
        }
        return QueueSource.LIBRARY;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void restoreDetailState(String title, String sourceName, boolean playActions, String groupMode, List<String> ids) {
        if (this.detailScreen == null) {
            return;
        }
        this.restoringDetailState = true;
        try {
            if (playActions) {
                this.showCategoryDetail(title, this.songsByIds(ids), MainActivity.queueSource(sourceName));
                return;
            }
            String string = this.detailGroupMode = groupMode == null ? "" : groupMode;
            if ("album".equals(this.detailGroupMode)) {
                this.showAlbumList();
            } else if ("artist".equals(this.detailGroupMode)) {
                this.showArtistList();
            } else {
                this.prepareDetailScreen(title == null ? "" : title, false);
            }
        }
        finally {
            this.restoringDetailState = false;
        }
    }

    private void restorePendingScreenState() {
        if (!this.pendingScreenRestore || this.activityDestroyed || this.screenContainer == null) {
            return;
        }
        this.pendingScreenRestore = false;
        View library = this.screenByTag(this.pendingLibraryScreenTag);
        if (library != null && library != this.playerRoot) {
            this.lastLibraryScreen = library;
        }
        if ("detail".equals(this.pendingScreenTag)) {
            this.showingPlayerScreen = false;
            this.restoreDetailState(this.pendingDetailTitle, this.pendingDetailSource, this.pendingDetailPlayActions, this.pendingDetailGroupMode, this.pendingDetailIds);
            return;
        }
        if ("player".equals(this.pendingScreenTag)) {
            this.showingPlayerScreen = true;
            this.showPlayerScreen();
            return;
        }
        View restored = this.screenByTag(this.pendingScreenTag);
        if (restored != null && restored != this.playerRoot) {
            this.showingPlayerScreen = false;
            this.showScreen(restored);
        } else if (this.showingPlayerScreen) {
            this.showPlayerScreen();
        } else {
            this.showScreen(this.lastLibraryScreen != null ? this.lastLibraryScreen : this.homeScreen);
        }
    }

    private void showSettings() {
        this.showLibraryDestination(this.settingsScreen);
    }

    private void loadSavedSettings() {
        SharedPreferences prefs = this.getSharedPreferences(PREFS_NAME, 0);
        this.playbackSpeed = prefs.getFloat(SPEED_KEY, 1.0f);
        if (this.playbackSpeed < 0.5f || this.playbackSpeed > 2.0f) {
            this.playbackSpeed = 1.0f;
        }
    }

    private void showPlaybackSpeedPicker() {
        float[] speeds = new float[]{0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f};
        CharSequence[] labels = new String[]{"0.5x", "0.75x", "Normal (1x)", "1.25x", "1.5x", "2x"};
        int selected = 0;
        for (int i = 0; i < speeds.length; ++i) {
            if (!(Math.abs(speeds[i] - this.playbackSpeed) < 0.01f)) continue;
            selected = i;
            break;
        }
        this.trackDialog(new AlertDialog.Builder((Context)this).setTitle((CharSequence)"Playback speed").setSingleChoiceItems(labels, selected, (arg_0, arg_1) -> this.lambda$showPlaybackSpeedPicker$68(speeds, (String[])labels, arg_0, arg_1)).setNegativeButton((CharSequence)"Cancel", null).show());
    }

    private void showSleepTimerPicker() {
        CharSequence[] options = new String[]{"5 minutes", "10 minutes", "15 minutes", "30 minutes", "45 minutes", "60 minutes", "Cancel timer"};
        String title = this.sleepTimerMinutes > 0 ? "Sleep timer (running)" : "Sleep timer";
        this.trackDialog(new AlertDialog.Builder((Context)this).setTitle((CharSequence)title).setItems(options, (dialog, which) -> {
            switch (which) {
                case 0: {
                    this.startSleepTimer(5);
                    break;
                }
                case 1: {
                    this.startSleepTimer(10);
                    break;
                }
                case 2: {
                    this.startSleepTimer(15);
                    break;
                }
                case 3: {
                    this.startSleepTimer(30);
                    break;
                }
                case 4: {
                    this.startSleepTimer(45);
                    break;
                }
                case 5: {
                    this.startSleepTimer(60);
                    break;
                }
                case 6: {
                    if (this.sleepTimerMinutes > 0) {
                        this.cancelSleepTimer();
                        this.toast("Sleep timer cancelled");
                        break;
                    }
                    this.toast("No sleep timer is running");
                    break;
                }
            }
        }).show());
    }

    private void startSleepTimer(int minutes) {
        this.sleepTimerMinutes = minutes;
        this.sleepTimerStartedAtMs = SystemClock.elapsedRealtime();
        this.handler.removeCallbacks(this.sleepTimerUpdater);
        this.handler.postDelayed(this.sleepTimerUpdater, 30000L);
        this.toast("Playback will stop in " + minutes + " minutes");
    }

    private void cancelSleepTimer() {
        this.sleepTimerMinutes = 0;
        this.sleepTimerStartedAtMs = 0L;
        this.handler.removeCallbacks(this.sleepTimerUpdater);
    }

    private void showAboutDialog() {
        this.trackDialog(new AlertDialog.Builder((Context)this).setTitle((CharSequence)"PK Music Player").setMessage((CharSequence)("Developed by rEKANS254\nContact: github.com/rEKANS254\nVersion: " + this.installedVersionName() + "\nTheme: " + this.themeName)).setPositiveButton((CharSequence)"OK", null).show());
    }

    private Button makeButton(String label) {
        Button button = new Button((Context)this);
        button.setText((CharSequence)label);
        button.setTextColor(-1);
        button.setTextSize(24.0f);
        button.setMinHeight(this.dp(64));
        GradientDrawable solidButton = new GradientDrawable();
        solidButton.setColor(this.RED);
        solidButton.setCornerRadius((float)this.dp(12));
        button.setBackground((Drawable)solidButton);
        button.setStateListAnimator(null);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(this.dp(92), this.dp(76));
        params.setMargins(this.dp(7), this.dp(5), this.dp(7), this.dp(5));
        button.setLayoutParams((ViewGroup.LayoutParams)params);
        return button;
    }

    private void connectPlaybackService() {
        SessionToken token = new SessionToken((Context)this, new ComponentName((Context)this, PlaybackService.class));
        this.controllerFuture = new MediaController.Builder((Context)this, token).buildAsync();
        this.controllerFuture.addListener(() -> {
            block9: {
                if (this.activityDestroyed || this.controllerFuture == null || this.controllerFuture.isCancelled() || !this.controllerFuture.isDone()) {
                    return;
                }
                try {
                    this.controller = (MediaController)this.controllerFuture.get();
                    if (this.activityDestroyed) {
                        return;
                    }
                    this.controller.addListener(this.playerListener);
                    this.suppressingPlaybackStateSave = true;
                    try {
                        this.controller.setRepeatMode(this.repeatMode);
                        this.controller.setShuffleModeEnabled(this.shuffleEnabled);
                        this.controller.setPlaybackParameters(new PlaybackParameters(this.playbackSpeed));
                    }
                    finally {
                        this.suppressingPlaybackStateSave = false;
                    }
                    if (this.controller.getCurrentMediaItem() != null) {
                        this.pendingPlaybackRestore = false;
                    }
                    this.updateNowPlaying();
                    this.updatePlayButton();
                    this.updateModeButtons();
                    this.tryRestorePlaybackState();
                }
                catch (Exception e) {
                    if (this.activityDestroyed) break block9;
                    this.toast("Could not connect the audio player: " + e.getMessage());
                }
            }
        }, this.mainThreadExecutor);
    }

    private String audioPermission() {
        if (Build.VERSION.SDK_INT >= 33) {
            return "android.permission.READ_MEDIA_AUDIO";
        }
        return "android.permission.READ_EXTERNAL_STORAGE";
    }

    private boolean hasAudioPermission() {
        return this.checkSelfPermission(this.audioPermission()) == 0;
    }

    private void requestAudioPermission() {
        this.requestPermissions(new String[]{this.audioPermission()}, 101);
    }

    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 101) {
            if (grantResults.length > 0 && grantResults[0] == 0) {
                this.setLibraryMessage("");
                this.loadSongs();
            } else if (this.shouldShowRequestPermissionRationale(this.audioPermission())) {
                this.showPermissionRationale("Music access needed", "PK Music Player needs audio access to list and play your songs. Open App settings to allow it.");
            } else {
                this.showPermissionRequired();
            }
            this.handler.postDelayed(this::requestNotificationPermissionIfNeeded, 400L);
        } else if (requestCode == 102 && (grantResults.length == 0 || grantResults[0] != 0)) {
            Log.w((String)TAG, (String)"Notification permission denied; media controls may be hidden");
            this.showPermissionRationale("Notifications off", "Background playback controls and update alerts are hidden. Open App settings if you want to enable notifications.");
        }
    }

    private void requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT < 33) {
            return;
        }
        if (this.checkSelfPermission("android.permission.POST_NOTIFICATIONS") == 0) {
            return;
        }
        this.requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 102);
    }

    private void browseFolders() {
        Intent intent = new Intent("android.intent.action.OPEN_DOCUMENT_TREE");
        intent.addFlags(65);
        try {
            this.startActivityForResult(intent, 202);
        }
        catch (Exception e) {
            this.toast("Could not open the folder picker.");
        }
    }

    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != 202 || resultCode != -1 || data == null || data.getData() == null) {
            return;
        }
        Uri treeUri = data.getData();
        try {
            this.getContentResolver().takePersistableUriPermission(treeUri, 1);
        }
        catch (Exception e) {
            Log.w((String)TAG, (String)"Could not persist folder permission", (Throwable)e);
        }
        this.loadFolderSongs(treeUri);
    }

    private Uri savedFolderUri() {
        String value = this.getSharedPreferences(PREFS_NAME, 0).getString(FOLDER_URI_KEY, "");
        if (value.isEmpty()) {
            return null;
        }
        try {
            return Uri.parse((String)value);
        }
        catch (Exception e) {
            return null;
        }
    }

    private void rememberFolderUri(Uri treeUri) {
        if (treeUri == null) {
            return;
        }
        this.getSharedPreferences(PREFS_NAME, 0).edit().putString(FOLDER_URI_KEY, treeUri.toString()).apply();
    }

    private boolean hasPersistedFolderPermission(Uri treeUri) {
        for (UriPermission permission2 : this.getContentResolver().getPersistedUriPermissions()) {
            if (!permission2.isReadPermission() || !treeUri.equals((Object)permission2.getUri())) continue;
            return true;
        }
        return false;
    }

    private boolean restoreSavedFolderLibrary() {
        Uri treeUri = this.savedFolderUri();
        if (treeUri == null || !this.hasPersistedFolderPermission(treeUri)) {
            return false;
        }
        try {
            ArrayList<SongInfo> cached = MainActivity.dedupeSongs(this.readSongCache());
            this.restoreLookupSongs.clear();
            this.restoreLookupSongs.addAll(cached);
        }
        catch (Exception e) {
            Log.w((String)TAG, (String)"Could not prepare folder restore lookup", (Throwable)e);
        }
        this.loadFolderSongs(treeUri, true);
        return true;
    }

    private void loadFolderSongs(Uri treeUri) {
        this.loadFolderSongs(treeUri, true);
    }

    private void loadFolderSongs(Uri treeUri, boolean restorePlayback) {
        if (this.activityDestroyed || treeUri == null) {
            return;
        }
        int generation = ++this.folderScanGeneration;
        ++this.scanGeneration;
        this.isScanning = false;
        this.songList.removeAllViews();
        this.songInfo.clear();
        this.songs.clear();
        this.visibleSongInfo.clear();
        this.folderReadFailed = false;
        this.baseQueueSource = QueueSource.FOLDER;
        this.activeQueueSource = QueueSource.FOLDER;
        this.rememberFolderUri(treeUri);
        this.setLibraryMessage("Scanning selected folder...");
        Log.d((String)TAG, (String)"Scanning selected folder");
        try {
            this.folderExecutor.execute(() -> {
                if (this.activityDestroyed || generation != this.folderScanGeneration) {
                    return;
                }
                ArrayList<SongInfo> found = new ArrayList<SongInfo>();
                HashSet<String> seen = new HashSet<String>();
                FolderScanStats stats = new FolderScanStats();
                try {
                    String rootId = DocumentsContract.getTreeDocumentId((Uri)treeUri);
                    this.collectFolderSongs(treeUri, rootId, 0, found, seen, stats);
                }
                catch (Exception e) {
                    ++stats.failedDocuments;
                    Log.w((String)TAG, (String)"Folder scan failed", (Throwable)e);
                }
                this.handler.post(() -> {
                    if (this.activityDestroyed || generation != this.folderScanGeneration) {
                        return;
                    }
                    this.folderReadFailed = stats.failedDocuments > 0;
                    ArrayList<SongInfo> unique = MainActivity.dedupeSongs(found);
                    this.songInfo.clear();
                    this.songInfo.addAll(unique);
                    this.sortAndRenderSongs();
                    this.restorePendingScreenState();
                    Log.d((String)TAG, (String)("Folder scan finished with " + unique.size() + " songs"));
                    if (found.isEmpty() && this.folderReadFailed) {
                        this.setActionableLibraryMessage("Could not read that folder. Tap to choose another.", v -> this.browseFolders());
                    } else if (this.folderReadFailed) {
                        this.setLibraryMessage("Some folders could not be read. Showing the songs that were found.");
                    } else if (stats.depthExceeded) {
                        this.setLibraryMessage("Very deeply nested folders were skipped.");
                    }
                    this.reconcileFolderQueue(unique, restorePlayback);
                });
            });
        }
        catch (RejectedExecutionException ignored) {
            this.setActionableLibraryMessage("Could not start the folder scan. Tap to try again.", v -> this.browseFolders());
        }
    }

    private void collectFolderSongs(Uri treeUri, String documentId, int depth, ArrayList<SongInfo> target, Set<String> seen, FolderScanStats stats) {
        if (depth > 12) {
            stats.depthExceeded = true;
            return;
        }
        if (this.activityDestroyed) {
            return;
        }
        Uri childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree((Uri)treeUri, (String)documentId);
        String[] projection = new String[]{"document_id", "_display_name", "mime_type"};
        try (Cursor cursor = this.getContentResolver().query(childrenUri, projection, null, null, null);){
            if (cursor == null) {
                ++stats.failedDocuments;
                Log.w((String)TAG, (String)("Folder provider returned no cursor: " + documentId));
                return;
            }
            int idCol = cursor.getColumnIndexOrThrow("document_id");
            int nameCol = cursor.getColumnIndexOrThrow("_display_name");
            int mimeCol = cursor.getColumnIndexOrThrow("mime_type");
            while (cursor.moveToNext()) {
                String childId = cursor.getString(idCol);
                String name = cursor.getString(nameCol);
                String mime = cursor.getString(mimeCol);
                if ("vnd.android.document/directory".equals(mime)) {
                    this.collectFolderSongs(treeUri, childId, depth + 1, target, seen, stats);
                    continue;
                }
                if (name == null || !this.isAudioFile(name, mime)) continue;
                Uri fileUri = DocumentsContract.buildDocumentUriUsingTree((Uri)treeUri, (String)childId);
                String title = name.replaceFirst("(?i)\\.(mp3|m4a|aac|wav|ogg|flac|opus|wma)$", "");
                if (title.trim().isEmpty()) {
                    title = "Unknown title";
                }
                String mediaId = fileUri.toString();
                String documentKey = QueueUtils.documentIdentity(treeUri.toString(), childId, childId);
                if (!seen.add(documentKey)) continue;
                MediaMetadata metadata = new MediaMetadata.Builder().setTitle((CharSequence)title).setArtist((CharSequence)"Unknown artist").setAlbumTitle((CharSequence)"Unknown album").build();
                MediaItem item = new MediaItem.Builder().setMediaId(mediaId).setUri(fileUri).setMediaMetadata(metadata).build();
                target.add(new SongInfo(item, title, "Unknown artist", "Unknown album", 0L, 0L, 0L, documentKey));
            }
        }
        catch (Exception e) {
            ++stats.failedDocuments;
            Log.w((String)TAG, (String)("Could not read folder document: " + documentId), (Throwable)e);
        }
    }

    private boolean isAudioFile(String name, String mime) {
        if (mime != null && mime.toLowerCase(Locale.ROOT).startsWith("audio/")) {
            return true;
        }
        String lower = name.toLowerCase(Locale.ROOT);
        return lower.endsWith(".mp3") || lower.endsWith(".m4a") || lower.endsWith(".aac") || lower.endsWith(".wav") || lower.endsWith(".ogg") || lower.endsWith(".flac") || lower.endsWith(".opus") || lower.endsWith(".wma");
    }

    private void saveSongCache(ArrayList<SongInfo> list, String signature) {
        StringBuilder data = new StringBuilder();
        for (SongInfo song : list) {
            String uri;
            String string = uri = song.item.localConfiguration == null ? null : song.item.localConfiguration.uri.toString();
            if (uri == null) continue;
            data.append(Base64.encodeToString((byte[])uri.getBytes(StandardCharsets.UTF_8), (int)2)).append("|");
            data.append(Base64.encodeToString((byte[])song.title.getBytes(StandardCharsets.UTF_8), (int)2)).append("|");
            data.append(Base64.encodeToString((byte[])song.artist.getBytes(StandardCharsets.UTF_8), (int)2)).append("|");
            data.append(Base64.encodeToString((byte[])song.album.getBytes(StandardCharsets.UTF_8), (int)2)).append("|");
            data.append(song.albumId).append("|").append(song.duration).append("|").append(song.dateAdded).append("|").append(Base64.encodeToString((byte[])song.identityKey.getBytes(StandardCharsets.UTF_8), (int)2)).append('\n');
        }
        this.getSharedPreferences(SONG_CACHE_PREFS, 0).edit().putString(SONG_CACHE_KEY, data.toString()).putInt(SONG_CACHE_VERSION_KEY, 3).putString(SONG_CACHE_SIGNATURE_KEY, signature == null ? "" : signature).remove(LEGACY_SONG_CACHE_KEY).remove(LEGACY_SIGNATURE_KEY_V1).remove(LEGACY_SIGNATURE_KEY_V2).apply();
    }

    private ArrayList<SongInfo> readSongCache() {
        ArrayList<SongInfo> unique;
        SharedPreferences prefs = this.getSharedPreferences(SONG_CACHE_PREFS, 0);
        String data = prefs.getString(SONG_CACHE_KEY, "");
        boolean legacy = QueueUtils.shouldUseLegacyCache(prefs.contains(SONG_CACHE_KEY), data);
        if (legacy) {
            data = prefs.getString(LEGACY_SONG_CACHE_KEY, "");
        }
        if (data.isEmpty()) {
            return new ArrayList<SongInfo>();
        }
        if (data.contains("\\n")) {
            Log.d((String)TAG, (String)"Migrating saved library with legacy record separators");
        }
        ArrayList<SongInfo> restored = new ArrayList<SongInfo>();
        int skipped = 0;
        for (String line : QueueUtils.parseRecords(data)) {
            try {
                String datePart;
                String durationPart;
                String album;
                String[] parts = line.split("\\|", -1);
                long albumId = 0L;
                String identityPart = "";
                if (legacy && parts.length == 5) {
                    album = "Unknown album";
                    durationPart = parts[3];
                    datePart = parts[4];
                } else if (!(legacy || parts.length != 7 && parts.length != 8)) {
                    album = new String(Base64.decode((String)parts[3], (int)2), StandardCharsets.UTF_8);
                    albumId = Long.parseLong(parts[4]);
                    durationPart = parts[5];
                    datePart = parts[6];
                    if (parts.length == 8) {
                        identityPart = new String(Base64.decode((String)parts[7], (int)2), StandardCharsets.UTF_8);
                    }
                } else {
                    ++skipped;
                    continue;
                }
                String uriText = new String(Base64.decode((String)parts[0], (int)2), StandardCharsets.UTF_8);
                String title = new String(Base64.decode((String)parts[1], (int)2), StandardCharsets.UTF_8);
                String artist = new String(Base64.decode((String)parts[2], (int)2), StandardCharsets.UTF_8);
                Uri uri = Uri.parse((String)uriText);
                MediaMetadata metadata = new MediaMetadata.Builder().setTitle((CharSequence)title).setArtist((CharSequence)artist).setAlbumTitle((CharSequence)album).build();
                MediaItem item = new MediaItem.Builder().setMediaId(uriText).setUri(uri).setMediaMetadata(metadata).build();
                String identity = identityPart.isEmpty() ? QueueUtils.identityFromUri(uriText) : identityPart;
                restored.add(new SongInfo(item, title, artist, album, albumId, Long.parseLong(durationPart), Long.parseLong(datePart), identity));
            }
            catch (Exception e) {
                ++skipped;
                Log.w((String)TAG, (String)"Skipping corrupt saved-library record", (Throwable)e);
            }
        }
        if (skipped > 0) {
            Log.w((String)TAG, (String)("Skipped " + skipped + " corrupt saved-library record(s)"));
        }
        if ((unique = MainActivity.dedupeSongs(restored)).size() != restored.size()) {
            Log.d((String)TAG, (String)("Dropped " + (restored.size() - unique.size()) + " duplicate saved-library record(s)"));
        }
        Log.d((String)TAG, (String)("Saved library records: " + unique.size()));
        return unique;
    }

    private void showRestoredSongs(ArrayList<SongInfo> restored, String status) {
        ArrayList<SongInfo> unique = MainActivity.dedupeSongs(restored);
        if (unique.isEmpty() || this.activityDestroyed) {
            return;
        }
        this.songInfo.clear();
        this.songInfo.addAll(unique);
        Log.d((String)TAG, (String)("Restored " + unique.size() + " songs from cache: " + status));
        this.sortAndRenderSongs();
        this.restorePendingScreenState();
        this.tryRestorePlaybackState();
    }

    private String savedLibrarySignature() {
        return this.getSharedPreferences(SONG_CACHE_PREFS, 0).getString(SONG_CACHE_SIGNATURE_KEY, "");
    }

    private MediaLibraryScan queryMediaLibrary() {
        Set names;
        MediaLibraryScan result = new MediaLibraryScan();
        LinkedHashSet<String> volumes = new LinkedHashSet<String>();
        volumes.add("external");
        if (Build.VERSION.SDK_INT >= 29 && (names = MediaStore.getExternalVolumeNames((Context)this)) != null) {
            volumes.addAll(names);
        }
        String[] projection = new String[]{"_id", "title", "artist", "album", "album_id", "duration", "date_added", "date_modified", "_display_name", "relative_path", "_data"};
        String selection = "is_music != 0";
        String order = "date_added DESC";
        HashSet<String> seenMediaIds = new HashSet<String>();
        HashSet<String> seenMediaPaths = new HashSet<String>();
        for (String volume : volumes) {
            Uri musicUri = MediaStore.Audio.Media.getContentUri((String)volume);
            try {
                Cursor cursor = this.getContentResolver().query(musicUri, projection, selection, null, order);
                try {
                    if (cursor == null) {
                        if ("external".equals(volume)) {
                            result.error = "Media library query returned no result";
                            continue;
                        }
                        Log.w((String)TAG, (String)("No result from media volume " + volume));
                        continue;
                    }
                    int idCol = cursor.getColumnIndexOrThrow("_id");
                    int titleCol = cursor.getColumnIndexOrThrow("title");
                    int artistCol = cursor.getColumnIndexOrThrow("artist");
                    int albumCol = cursor.getColumnIndexOrThrow("album");
                    int albumIdCol = cursor.getColumnIndexOrThrow("album_id");
                    int durationCol = cursor.getColumnIndexOrThrow("duration");
                    int dateCol = cursor.getColumnIndexOrThrow("date_added");
                    int modifiedCol = cursor.getColumnIndexOrThrow("date_modified");
                    int displayCol = cursor.getColumnIndexOrThrow("_display_name");
                    int relativePathCol = cursor.getColumnIndex("relative_path");
                    int dataCol = cursor.getColumnIndex("_data");
                    while (cursor.moveToNext()) {
                        QueueUtils.MediaRecord record;
                        long id;
                        long l = id = cursor.isNull(idCol) ? -1L : cursor.getLong(idCol);
                        if (id <= 0L) continue;
                        String title = cursor.getString(titleCol);
                        String artist = cursor.getString(artistCol);
                        String album = cursor.getString(albumCol);
                        long albumId = cursor.getLong(albumIdCol);
                        long duration = cursor.getLong(durationCol);
                        long dateAdded = cursor.getLong(dateCol);
                        title = QueueUtils.textOrFallback(title, "Unknown title");
                        artist = QueueUtils.textOrFallback(artist, "Unknown artist");
                        album = QueueUtils.textOrFallback(album, "Unknown album");
                        String relativePath = MainActivity.cursorText(cursor, relativePathCol);
                        String displayName = MainActivity.cursorText(cursor, displayCol);
                        if (relativePath.isEmpty()) {
                            String data = MainActivity.cursorText(cursor, dataCol);
                            int slash = data.lastIndexOf(47);
                            if (slash > 0) {
                                relativePath = data.substring(0, slash);
                                if (displayName.isEmpty()) {
                                    displayName = data.substring(slash + 1);
                                }
                            } else if (displayName.isEmpty() && !data.isEmpty()) {
                                displayName = data;
                            }
                        }
                        if (QueueUtils.isDuplicateMediaRecord(record = new QueueUtils.MediaRecord(volume, id, relativePath, displayName, title), seenMediaIds, seenMediaPaths)) {
                            Log.d((String)TAG, (String)("Skipping duplicate MediaStore row: " + record.identityKey()));
                            continue;
                        }
                        Uri uri = ContentUris.withAppendedId((Uri)musicUri, (long)id);
                        result.fingerprintRecords.add(MainActivity.joinFingerprintFields(record.identityKey(), title, artist, album, String.valueOf(albumId), String.valueOf(duration), String.valueOf(dateAdded), String.valueOf(cursor.getLong(modifiedCol))));
                        MediaMetadata metadata = new MediaMetadata.Builder().setTitle((CharSequence)title).setArtist((CharSequence)artist).setAlbumTitle((CharSequence)album).build();
                        MediaItem item = new MediaItem.Builder().setMediaId(uri.toString()).setUri(uri).setMediaMetadata(metadata).build();
                        result.songs.add(new SongInfo(item, title, artist, album, albumId, duration, dateAdded, record.identityKey()));
                    }
                }
                finally {
                    if (cursor == null) continue;
                    cursor.close();
                }
            }
            catch (Exception e) {
                Log.w((String)TAG, (String)("Could not scan media volume " + volume), (Throwable)e);
                if (result.error != null || !"external".equals(volume)) continue;
                result.error = MainActivity.readableError(e);
            }
        }
        result.signature = QueueUtils.fingerprintRecords(result.fingerprintRecords);
        return result;
    }

    private static String joinFingerprintFields(String ... fields) {
        StringBuilder builder = new StringBuilder();
        for (String field : fields) {
            if (builder.length() > 0) {
                builder.append('\u0001');
            }
            builder.append(field == null ? "\u0002" : field);
        }
        return builder.toString();
    }

    private void loadSongs() {
        this.loadSongs(false);
    }

    private void loadSongs(boolean forceRescan) {
        if (this.isScanning) {
            Log.d((String)TAG, (String)"Library scan already in progress");
            return;
        }
        this.isScanning = true;
        int generation = ++this.scanGeneration;
        this.clearArtworkCaches();
        Log.d((String)TAG, (String)"Loading music library");
        new Thread(() -> {
            ArrayList<SongInfo> cached = MainActivity.dedupeSongs(this.readSongCache());
            if (generation != this.scanGeneration || this.activityDestroyed) {
                return;
            }
            // Show cached library immediately on subsequent launches (no blocking rescan).
            if (!cached.isEmpty()) {
                this.handler.post(() -> {
                    if (generation == this.scanGeneration && !this.activityDestroyed) {
                        this.restoreLookupSongs.clear();
                        this.restoreLookupSongs.addAll(cached);
                        this.showRestoredSongs(cached, "Saved library loaded.");
                    }
                });
            } else {
                this.handler.post(() -> {
                    if (generation == this.scanGeneration && !this.activityDestroyed) {
                        this.setLibraryMessage("Scanning your music...");
                    }
                });
            }
            MediaLibraryScan scan = this.queryMediaLibrary();
            if (generation != this.scanGeneration || this.activityDestroyed) {
                return;
            }
            // On later launches, if cache exists and MediaStore signature matches, keep cached library.
            if (!forceRescan && scan.error == null && !cached.isEmpty() && scan.signature.equals(this.savedLibrarySignature())) {
                this.handler.post(() -> {
                    if (generation == this.scanGeneration && !this.activityDestroyed) {
                        this.isScanning = false;
                        this.setLibraryMessage("");
                        this.restoreLookupSongs.clear();
                        this.restoreLookupSongs.addAll(cached);
                        if (this.songInfo.isEmpty()) {
                            this.showRestoredSongs(cached, "signature match");
                        } else {
                            this.restorePendingScreenState();
                        }
                        Log.d((String)TAG, (String)"Saved library signature matches MediaStore");
                    }
                });
                return;
            }
            this.handler.post(() -> {
                if (generation != this.scanGeneration || this.activityDestroyed) {
                    return;
                }
                this.isScanning = false;
                if (scan.error == null) {
                    ArrayList<SongInfo> unique = MainActivity.dedupeSongs(scan.songs);
                    this.songInfo.clear();
                    this.songInfo.addAll(unique);
                    this.saveSongCache(unique, scan.signature);
                    this.baseQueueSource = QueueSource.LIBRARY;
                    this.setLibraryMessage("");
                    this.sortAndRenderSongs();
                    this.restorePendingScreenState();
                    this.tryRestorePlaybackState();
                    Log.d((String)TAG, (String)("Library scan finished with " + unique.size() + " songs"));
                } else if (!this.songInfo.isEmpty()) {
                    Log.w((String)TAG, (String)("Refresh failed, keeping saved library: " + scan.error));
                } else {
                    this.showLibraryScanError(scan.error);
                }
            });
        }, "PK-Music-Scanner").start();
    }

    private String queueSignature(List<MediaItem> items) {
        StringBuilder builder = new StringBuilder();
        for (MediaItem item : items) {
            builder.append(item.mediaId == null ? "" : item.mediaId);
            builder.append('\u0001');
        }
        return builder.toString();
    }

    private void loadPlaybackModes() {
        SharedPreferences prefs = this.getSharedPreferences(PLAYBACK_STATE_PREFS, 0);
        this.shuffleEnabled = prefs.getBoolean(PLAYBACK_SHUFFLE_KEY, false);
        this.repeatMode = prefs.getInt(PLAYBACK_REPEAT_KEY, 0);
        if (this.repeatMode != 0 && this.repeatMode != 1 && this.repeatMode != 2) {
            this.repeatMode = 0;
        }
        this.savedQueueIds = QueueUtils.deserializeIds(prefs.getString(PLAYBACK_QUEUE_KEY, ""));
        this.savedQueueIndex = prefs.getInt(PLAYBACK_INDEX_KEY, 0);
        this.savedQueuePosition = Math.max(0L, prefs.getLong(PLAYBACK_POSITION_KEY, 0L));
        this.savedQueueSource = prefs.getString(PLAYBACK_SOURCE_KEY, "");
    }

    private void savePlaybackState() {
        if (this.controller == null || this.suppressingPlaybackStateSave) {
            return;
        }
        if (this.pendingPlaybackRestore && this.currentQueueItems.isEmpty() && this.controller.getMediaItemCount() == 0) {
            return;
        }
        int count = this.controller.getMediaItemCount();
        ArrayList<String> ids = new ArrayList<String>();
        if (this.currentQueueItems.isEmpty()) {
            for (int i = 0; i < count; ++i) {
                MediaItem item = this.controller.getMediaItemAt(i);
                if (item == null || item.mediaId == null) continue;
                ids.add(item.mediaId);
            }
        } else {
            for (MediaItem item : this.currentQueueItems) {
                if (item == null || item.mediaId == null) continue;
                ids.add(item.mediaId);
            }
        }
        long position = Math.max(0L, this.controller.getCurrentPosition());
        this.getSharedPreferences(PLAYBACK_STATE_PREFS, 0).edit().putString(PLAYBACK_QUEUE_KEY, QueueUtils.serializeIds(ids)).putInt(PLAYBACK_INDEX_KEY, Math.max(0, this.controller.getCurrentMediaItemIndex())).putLong(PLAYBACK_POSITION_KEY, position).putString(PLAYBACK_SOURCE_KEY, this.currentQueueSource == null ? "" : this.currentQueueSource.name()).putBoolean(PLAYBACK_SHUFFLE_KEY, this.shuffleEnabled).putInt(PLAYBACK_REPEAT_KEY, this.repeatMode).apply();
        this.lastPersistedPositionMs = position;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void tryRestorePlaybackState() {
        if (!this.pendingPlaybackRestore || this.controller == null || this.songInfo.isEmpty()) {
            return;
        }
        if (this.controller.getCurrentMediaItem() != null || this.controller.getMediaItemCount() > 0) {
            this.pendingPlaybackRestore = false;
            return;
        }
        ArrayList<String> ids = this.savedQueueIds;
        if (ids.isEmpty()) {
            this.pendingPlaybackRestore = false;
            return;
        }
        HashMap<String, SongInfo> byId = new HashMap<String, SongInfo>();
        HashMap<Object, SongInfo> byIdentity = new HashMap<Object, SongInfo>();
        for (SongInfo info : this.libraryLookupSongs()) {
            Object identity;
            if (info.item == null) continue;
            if (info.item.mediaId != null) {
                byId.put(info.item.mediaId, info);
            }
            if (((String)(identity = MainActivity.identityWithoutPath(MainActivity.songIdentityKey(info)))).isEmpty()) continue;
            byIdentity.put(identity, info);
        }
        ArrayList<String> resolvedIds = new ArrayList<String>();
        HashSet<String> seenResolved = new HashSet<String>();
        for (String savedId : ids) {
            String resolved;
            Object info = (SongInfo)byId.get(savedId);
            if (info == null) {
                String identity = MainActivity.identityWithoutPath(QueueUtils.identityFromUri(savedId));
                info = (SongInfo)byIdentity.get(identity);
            }
            String string = resolved = info == null ? savedId : ((SongInfo)info).item.mediaId;
            if (resolved != null && !resolved.isEmpty() && !seenResolved.add(resolved)) {
                resolved = "";
            }
            resolvedIds.add(resolved);
        }
        ids = resolvedIds;
        QueueUtils.RestoredQueue restored = QueueUtils.restoreQueue(ids, byId.keySet(), this.savedQueueIndex);
        if (restored.ids.isEmpty()) {
            Log.d((String)TAG, (String)"Saved queue has no resolvable songs yet");
            return;
        }
        if (restored.skipped > 0) {
            Log.d((String)TAG, (String)("Skipped " + restored.skipped + " stale saved song id(s)"));
        }
        ArrayList<MediaItem> items = new ArrayList<MediaItem>();
        for (String id : restored.ids) {
            SongInfo info = (SongInfo)byId.get(id);
            if (info == null) continue;
            items.add(info.item);
        }
        int index = restored.index;
        long position = this.savedQueuePosition;
        String source = this.savedQueueSource;
        try {
            this.currentQueueSource = QueueSource.valueOf(source);
        }
        catch (Exception e) {
            this.currentQueueSource = QueueSource.LIBRARY;
        }
        this.currentQueueItems.clear();
        this.currentQueueItems.addAll(items);
        this.currentQueueSignature = this.queueSignature(items);
        this.suppressingPlaybackStateSave = true;
        try {
            this.controller.setMediaItems(items, index, position);
            this.controller.setShuffleModeEnabled(this.shuffleEnabled);
            this.controller.setRepeatMode(this.repeatMode);
        }
        finally {
            this.suppressingPlaybackStateSave = false;
        }
        this.pendingPlaybackRestore = false;
        this.updateNowPlaying();
        this.renderSongRows();
        Log.d((String)TAG, (String)("Restored playback queue with " + items.size() + " songs"));
    }

    private String currentMediaId() {
        if (this.controller == null || this.controller.getCurrentMediaItem() == null) {
            return null;
        }
        String id = this.controller.getCurrentMediaItem().mediaId;
        if (id != null && !id.isEmpty()) {
            return id;
        }
        return String.valueOf(this.controller.getCurrentMediaItemIndex());
    }

    private boolean isFavourite(String mediaId) {
        if (mediaId == null || mediaId.isEmpty()) {
            return false;
        }
        return this.getSharedPreferences(PREFS_NAME, 0).getBoolean("favorite_" + mediaId, false);
    }

    private boolean isFavourite(SongInfo info) {
        Set names;
        long mediaId;
        if (info == null || info.item == null) {
            return false;
        }
        if (this.isFavourite(info.item.mediaId)) {
            return true;
        }
        String[] identity = MainActivity.splitMediaIdentity(MainActivity.songIdentityKey(info));
        if (identity == null) {
            return false;
        }
        try {
            mediaId = Long.parseLong(identity[1]);
        }
        catch (NumberFormatException e) {
            return false;
        }
        LinkedHashSet<String> volumes = new LinkedHashSet<String>();
        volumes.add("external");
        if (Build.VERSION.SDK_INT >= 29 && (names = MediaStore.getExternalVolumeNames((Context)this)) != null) {
            volumes.addAll(names);
        }
        for (String volume : volumes) {
            Uri alias;
            if (!QueueUtils.normalizeVolume(volume).equals(identity[0]) || !this.isFavourite((alias = ContentUris.withAppendedId((Uri)MediaStore.Audio.Media.getContentUri((String)volume), (long)mediaId)).toString())) continue;
            return true;
        }
        return false;
    }

    private static String[] splitMediaIdentity(String key) {
        String base = MainActivity.identityWithoutPath(key);
        int marker = base.indexOf("|id=");
        if (marker <= 0) {
            return null;
        }
        String id = base.substring(marker + 4);
        if (id.isEmpty() || id.indexOf(124) >= 0) {
            return null;
        }
        return new String[]{base.substring(0, marker), id};
    }

    private void setFavourite(String mediaId, boolean favourite) {
        if (mediaId == null || mediaId.isEmpty()) {
            return;
        }
        this.getSharedPreferences(PREFS_NAME, 0).edit().putBoolean("favorite_" + mediaId, favourite).apply();
    }

    private void setFavourite(SongInfo info, boolean favourite) {
        if (info == null || info.item == null) {
            return;
        }
        this.setFavourite(info.item.mediaId, favourite);
    }

    private SongInfo currentSongInfo() {
        String id = this.currentMediaId();
        if (id == null) {
            return null;
        }
        String identity = QueueUtils.identityFromUri(id);
        for (SongInfo info : this.libraryLookupSongs()) {
            if (!id.equals(info.item.mediaId) && !MainActivity.sameMediaIdentity(identity, MainActivity.songIdentityKey(info))) continue;
            return info;
        }
        return null;
    }

    private void updateFavouriteButton() {
        if (this.favouriteButton == null) {
            return;
        }
        SongInfo current = this.currentSongInfo();
        boolean favourite = current != null ? this.isFavourite(current) : this.isFavourite(this.currentMediaId());
        this.favouriteButton.setImageResource(favourite ? R.drawable.ic_pk_favourite_filled : R.drawable.ic_pk_favourite);
        this.favouriteButton.setImageTintList(ColorStateList.valueOf((int)(favourite ? this.RED : this.WHITE)));
        try { NowPlayingUi.stylePillButton(this.favouriteButton, favourite); } catch (Throwable ignore) {}
    }

    private void toggleCurrentFavourite() {
        String id = this.currentMediaId();
        if (id == null) {
            this.toast("Choose a song first");
            return;
        }
        SongInfo current = this.currentSongInfo();
        boolean favourite = !(current == null ? this.isFavourite(id) : this.isFavourite(current));
        if (current != null) {
            this.setFavourite(current, favourite);
        } else {
            this.setFavourite(id, favourite);
        }
        this.updateFavouriteButton();
        this.refreshHomeData();
        this.refreshPlaylistsScreen();
        this.toast(favourite ? "Added to favourites" : "Removed from favourites");
    }

    private ArrayList<String> loadPlaylistNames() {
        String data = this.getSharedPreferences(PLAYLIST_PREFS, 0).getString(PLAYLIST_NAMES_KEY, "");
        ArrayList<String> names = new ArrayList<String>();
        for (String line : QueueUtils.parseRecords(data)) {
            try {
                names.add(new String(Base64.decode((String)line, (int)2), StandardCharsets.UTF_8));
            }
            catch (IllegalArgumentException e) {
                Log.w((String)TAG, (String)"Skipping corrupt playlist name", (Throwable)e);
            }
        }
        return names;
    }

    private void savePlaylistNames(ArrayList<String> names) {
        StringBuilder data = new StringBuilder();
        for (String name : names) {
            if (name == null || name.trim().isEmpty() || name.contains("\n")) continue;
            if (data.length() > 0) {
                data.append('\n');
            }
            data.append(Base64.encodeToString((byte[])name.getBytes(StandardCharsets.UTF_8), (int)2));
        }
        this.getSharedPreferences(PLAYLIST_PREFS, 0).edit().putString(PLAYLIST_NAMES_KEY, data.toString()).apply();
    }

    private String playlistStorageKey(String name) {
        String safeName = name == null ? "" : name;
        return PLAYLIST_ITEM_PREFIX + Base64.encodeToString((byte[])safeName.getBytes(StandardCharsets.UTF_8), (int)2);
    }

    private ArrayList<String> loadPlaylist(String name) {
        SharedPreferences prefs = this.getSharedPreferences(PLAYLIST_PREFS, 0);
        String data = prefs.getString(this.playlistStorageKey(name), null);
        if (data == null) {
            data = prefs.getString(name, "");
        }
        return QueueUtils.deserializeIds(data);
    }

    private void savePlaylist(String name, ArrayList<String> ids) {
        SharedPreferences.Editor editor = this.getSharedPreferences(PLAYLIST_PREFS, 0).edit();
        editor.putString(this.playlistStorageKey(name), QueueUtils.serializeIds(ids));
        if (!PLAYLIST_NAMES_KEY.equals(name)) {
            editor.remove(name);
        }
        editor.apply();
    }

    private void promptCreatePlaylist() {
        EditText input = new EditText((Context)this);
        input.setHint((CharSequence)"Playlist name");
        input.setSingleLine(true);
        input.setTextColor(-1);
        input.setHintTextColor(this.SECONDARY);
        input.setPadding(this.dp(12), this.dp(8), this.dp(12), this.dp(8));
        this.trackDialog(new AlertDialog.Builder((Context)this).setTitle((CharSequence)"New playlist").setView((View)input).setPositiveButton((CharSequence)"Create", (dialog, which) -> {
            String name = input.getText().toString().trim();
            if (name.isEmpty()) {
                this.toast("Enter a playlist name");
                return;
            }
            if (name.contains("\n")) {
                this.toast("Playlist names cannot contain line breaks");
                return;
            }
            ArrayList<String> names = this.loadPlaylistNames();
            if (names.contains(name)) {
                this.toast("A playlist with that name already exists");
                return;
            }
            names.add(name);
            this.savePlaylistNames(names);
            this.savePlaylist(name, new ArrayList<String>());
            this.refreshPlaylistsScreen();
            this.refreshHomeData();
            this.toast("Playlist created");
        }).setNegativeButton((CharSequence)"Cancel", null).show());
    }

    private void promptAddCurrentSongToPlaylist() {
        String id = this.currentMediaId();
        if (id == null) {
            this.toast("Choose a song first");
            return;
        }
        this.promptAddMediaIdToPlaylist(id);
    }

    private void promptAddMediaIdToPlaylist(String mediaId) {
        ArrayList<String> names = this.loadPlaylistNames();
        if (names.isEmpty()) {
            this.toast("Create a playlist first");
            return;
        }
        this.trackDialog(new AlertDialog.Builder((Context)this).setTitle((CharSequence)"Add to playlist").setItems(names.toArray(new CharSequence[0]), (dialog, which) -> {
            String name = (String)names.get(which);
            ArrayList<String> ids = this.loadPlaylist(name);
            if (!ids.contains(mediaId)) {
                ids.add(mediaId);
            }
            this.savePlaylist(name, ids);
            this.refreshPlaylistsScreen();
            this.refreshHomeData();
            this.toast("Added to " + name);
        }).show());
    }

    private void showPlaylistActions(String name) {
        CharSequence[] options = new String[]{"Play", "Add current song", "Rename", "Delete"};
        this.trackDialog(new AlertDialog.Builder((Context)this).setTitle((CharSequence)name).setItems(options, (dialog, which) -> {
            if (which == 0) {
                this.showPlaylistDetail(name);
            } else if (which == 1) {
                String id = this.currentMediaId();
                if (id == null) {
                    this.toast("Choose a song first");
                    return;
                }
                ArrayList<String> ids = this.loadPlaylist(name);
                if (!ids.contains(id)) {
                    ids.add(id);
                }
                this.savePlaylist(name, ids);
                this.refreshPlaylistsScreen();
                this.toast("Added to " + name);
            } else if (which == 2) {
                this.promptRenamePlaylist(name);
            } else if (which == 3) {
                this.confirmDeletePlaylist(name);
            }
        }).show());
    }

    private void promptRenamePlaylist(String oldName) {
        EditText input = new EditText((Context)this);
        input.setText((CharSequence)oldName);
        input.setSingleLine(true);
        input.setTextColor(-1);
        input.setPadding(this.dp(12), this.dp(8), this.dp(12), this.dp(8));
        this.trackDialog(new AlertDialog.Builder((Context)this).setTitle((CharSequence)"Rename playlist").setView((View)input).setPositiveButton((CharSequence)"Save", (dialog, which) -> {
            String newName = input.getText().toString().trim();
            if (newName.isEmpty() || newName.contains("\n")) {
                this.toast("Enter a valid playlist name");
                return;
            }
            if (newName.equals(oldName)) {
                return;
            }
            ArrayList<String> names = this.loadPlaylistNames();
            if (names.contains(newName)) {
                this.toast("A playlist with that name already exists");
                return;
            }
            ArrayList<String> ids = this.loadPlaylist(oldName);
            int index = names.indexOf(oldName);
            if (index >= 0) {
                names.set(index, newName);
            } else {
                names.add(newName);
            }
            this.savePlaylistNames(names);
            this.savePlaylist(newName, ids);
            this.deletePlaylistData(oldName, false);
            this.refreshPlaylistsScreen();
            this.refreshHomeData();
            this.toast("Playlist renamed");
        }).setNegativeButton((CharSequence)"Cancel", null).show());
    }

    private void confirmDeletePlaylist(String name) {
        this.trackDialog(new AlertDialog.Builder((Context)this).setTitle((CharSequence)("Delete " + name + "?")).setMessage((CharSequence)"This removes the playlist, not the song files.").setPositiveButton((CharSequence)"Delete", (dialog, which) -> {
            this.deletePlaylistData(name, true);
            this.refreshPlaylistsScreen();
            this.refreshHomeData();
            this.toast("Playlist deleted");
        }).setNegativeButton((CharSequence)"Cancel", null).show());
    }

    private void deletePlaylistData(String name, boolean removeFromNames) {
        SharedPreferences.Editor editor = this.getSharedPreferences(PLAYLIST_PREFS, 0).edit();
        editor.remove(this.playlistStorageKey(name));
        if (!PLAYLIST_NAMES_KEY.equals(name)) {
            editor.remove(name);
        }
        editor.apply();
        if (removeFromNames) {
            ArrayList<String> names = this.loadPlaylistNames();
            names.remove(name);
            this.savePlaylistNames(names);
        }
    }

    private ArrayList<String> loadRecentIds() {
        String data = this.getSharedPreferences(RECENT_PREFS, 0).getString(RECENT_KEY, "");
        return QueueUtils.deserializeIds(data);
    }

    private void saveRecentIds(ArrayList<String> ids) {
        ArrayList<String> bounded = new ArrayList<String>(ids);
        if (bounded.size() > 20) {
            bounded = new ArrayList<String>(bounded.subList(0, 20));
        }
        this.getSharedPreferences(RECENT_PREFS, 0).edit().putString(RECENT_KEY, QueueUtils.serializeIds(bounded)).apply();
    }

    private void recordRecentlyPlayed(String mediaId) {
        if (mediaId == null || mediaId.isEmpty()) {
            return;
        }
        ArrayList<String> ids = this.loadRecentIds();
        ids.remove(mediaId);
        ids.add(0, mediaId);
        this.saveRecentIds(ids);
        this.refreshHomeData();
        this.refreshPlaylistsScreen();
    }

    private void sortAndRenderSongs() {
        Comparator<SongInfo> comparator;
        int selected = this.sortSpinner == null ? 0 : this.sortSpinner.getSelectedItemPosition();
        switch (selected) {
            case 1: {
                comparator = (a, b) -> Long.compare(a.dateAdded, b.dateAdded);
                break;
            }
            case 2: {
                comparator = Comparator.comparing(a -> a.titleLower);
                break;
            }
            case 3: {
                comparator = Comparator.comparing(a -> a.artistLower);
                break;
            }
            default: {
                comparator = (a, b) -> Long.compare(b.dateAdded, a.dateAdded);
            }
        }
        ArrayList<SongInfo> unique = MainActivity.dedupeSongs(this.songInfo);
        if (unique.size() != this.songInfo.size()) {
            this.songInfo.clear();
            this.songInfo.addAll(unique);
        }
        Collections.sort(this.songInfo, comparator);
        this.songs.clear();
        for (SongInfo info : this.songInfo) {
            this.songs.add(info.item);
        }
        this.renderSongRows();
        this.refreshHomeData();
        this.refreshPlaylistsScreen();
    }

    private boolean isSongsListVisible() {
        return !this.activityDestroyed && !this.showingPlayerScreen && this.songList != null && this.currentScreen == this.libraryScreen && this.songList.getParent() != null;
    }

    private void refreshSongHighlights() {
        if (this.homeQuickPicksList == null && this.songList == null && this.detailList == null) return;
        boolean visible = this.currentScreen == this.homeScreen || this.currentScreen == this.libraryScreen || this.currentScreen == this.detailScreen;
        if (this.showingPlayerScreen || !visible) {
            this.stopEqualizerAnimationsInList(this.songList);
            this.stopEqualizerAnimationsInList(this.homeQuickPicksList);
            this.stopEqualizerAnimationsInList(this.detailList);
            return;
        }
        MediaItem current = this.controller == null ? null : this.controller.getCurrentMediaItem();
        String currentId = current == null ? null : current.mediaId;
        this.refreshSongHighlightsInList(this.songList, currentId);
        this.refreshSongHighlightsInList(this.homeQuickPicksList, currentId);
        this.refreshSongHighlightsInList(this.detailList, currentId);
    }

    private void refreshSongHighlightsInList(LinearLayout list, String currentId) {
        if (list == null) return;
        for (int i = 0; i < list.getChildCount(); ++i) {
            View row = list.getChildAt(i);
            Object tag = row.getTag();
            boolean isCurrent = false;
            if (currentId != null && tag instanceof String && ((String)tag).startsWith("song_row:")) {
                isCurrent = currentId.equals(((String)tag).substring("song_row:".length()));
            }
            this.applySongRowHighlight(row, isCurrent);
        }
    }

    private void applySongRowHighlight(View row, boolean isCurrent) {
        View cover;
        View title;
        View details;
        if (!(row instanceof LinearLayout)) {
            return;
        }
        LinearLayout container = (LinearLayout)row;
        GradientDrawable background = new GradientDrawable();
        background.setColor(isCurrent ? Color.rgb((int)58, (int)22, (int)31) : this.SURFACE);
        background.setCornerRadius((float)this.dp(15));
        if (isCurrent) {
            background.setStroke(this.dp(1), this.RED);
        }
        container.setBackground((Drawable)background);
        if (container.getChildCount() > 0 && (details = container.getChildAt(0)) instanceof LinearLayout && ((LinearLayout)details).getChildCount() > 0 && (title = ((LinearLayout)details).getChildAt(0)) instanceof TextView) {
            ((TextView)title).setTextColor(isCurrent ? Color.rgb((int)255, (int)48, (int)69) : this.WHITE);
        }
        // Find cover (ImageView) and eq indicator by tag regardless of index.
        for (int i = 0; i < container.getChildCount(); i++) {
            View child = container.getChildAt(i);
            if (child instanceof ImageView) {
                ImageView coverView = (ImageView)child;
                if (!(coverView.getDrawable() instanceof android.graphics.drawable.BitmapDrawable)) {
                    coverView.setImageTintList(ColorStateList.valueOf((int)(isCurrent ? this.RED : this.SECONDARY)));
                }
            } else if (child instanceof LinearLayout && "now_eq".equals(child.getTag())) {
                child.setVisibility(isCurrent ? 0 : 8);
                this.syncEqualizerIndicator((LinearLayout)child, isCurrent);
            }
        }
    }

    private LinearLayout makeEqualizerIndicator() {
        LinearLayout bars = new LinearLayout((Context)this);
        bars.setOrientation(0);
        bars.setGravity(80); // bottom
        bars.setPadding(0, 0, 0, 0);
        for (int i = 0; i < 3; i++) {
            View bar = new View((Context)this);
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(this.RED);
            bg.setCornerRadius((float)this.dp(2));
            bar.setBackground((Drawable)bg);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(this.dp(3), this.dp(6));
            lp.rightMargin = i < 2 ? this.dp(2) : 0;
            lp.gravity = 80;
            bars.addView(bar, (ViewGroup.LayoutParams)lp);
        }
        return bars;
    }

    private void stopEqualizerAnimationsInList(LinearLayout list) {
        if (list == null) return;
        for (int i = 0; i < list.getChildCount(); i++) {
            View row = list.getChildAt(i);
            if (!(row instanceof LinearLayout)) continue;
            LinearLayout container = (LinearLayout)row;
            for (int j = 0; j < container.getChildCount(); j++) {
                View child = container.getChildAt(j);
                if (child instanceof LinearLayout && "now_eq".equals(child.getTag())) {
                    this.syncEqualizerIndicator((LinearLayout)child, false);
                }
            }
        }
    }

    private void syncEqualizerIndicator(LinearLayout bars, boolean isCurrent) {
        if (bars == null) return;
        boolean playing = isCurrent && this.controller != null && this.controller.isPlaying()
                && this.currentScreen != null && !this.showingPlayerScreen && this.activityResumed;
        Object existing = bars.getTag(0x706B6571);
        if (existing instanceof ValueAnimator) {
            if (playing) {
                // Already animating this row: do not restart, otherwise the bars
                // get reset every refresh and never visibly move.
                if (!((ValueAnimator) existing).isStarted()) {
                    ((ValueAnimator) existing).start();
                }
                return;
            }
            ((ValueAnimator) existing).cancel();
            bars.setTag(0x706B6571, (Object) null);
        }
        int minH = this.dp(4);
        int maxH = this.dp(17);
        if (!playing) {
            int[] pausedHeights = new int[]{this.dp(7), this.dp(13), this.dp(9)};
            for (int i = 0; i < bars.getChildCount() && i < 3; i++) {
                View b = bars.getChildAt(i);
                ViewGroup.LayoutParams lp = b.getLayoutParams();
                if (lp != null) {
                    lp.height = isCurrent ? pausedHeights[i] : minH;
                    b.setLayoutParams(lp);
                }
                b.setAlpha(isCurrent ? 1.0f : 0f);
            }
            return;
        }
        final View bar0 = bars.getChildCount() > 0 ? bars.getChildAt(0) : null;
        final View bar1 = bars.getChildCount() > 1 ? bars.getChildAt(1) : null;
        final View bar2 = bars.getChildCount() > 2 ? bars.getChildAt(2) : null;
        for (int i = 0; i < bars.getChildCount() && i < 3; i++) {
            bars.getChildAt(i).setAlpha(1.0f);
        }
        ValueAnimator animator = ValueAnimator.ofFloat(0.0f, 6.2831855f);
        animator.setDuration(1180L);
        animator.setRepeatCount(ValueAnimator.INFINITE);
        animator.setRepeatMode(ValueAnimator.RESTART);
        animator.setInterpolator(new android.view.animation.LinearInterpolator());
        animator.addUpdateListener(animation -> {
            Object value = animation.getAnimatedValue();
            float phase = value instanceof Float ? ((Float) value).floatValue() : 0.0f;
            MainActivity.this.applyEqualizerBar(bar0, phase, 0.0f, minH, maxH);
            MainActivity.this.applyEqualizerBar(bar1, phase, 2.1f, minH, maxH);
            MainActivity.this.applyEqualizerBar(bar2, phase, 4.2f, minH, maxH);
        });
        animator.start();
        bars.setTag(0x706B6571, (Object) animator);
    }

    private void applyEqualizerBar(View bar, float phase, float offset, int minH, int maxH) {
        if (bar == null) return;
        float wave = (float) Math.sin(phase + offset);
        float secondary = (float) Math.sin(phase * 1.7f + offset * 1.3f) * 0.25f;
        float ratio = 0.5f + 0.5f * wave + secondary;
        ratio = Math.max(0.0f, Math.min(1.0f, ratio));
        int height = minH + Math.round((maxH - minH) * ratio);
        ViewGroup.LayoutParams lp = bar.getLayoutParams();
        if (lp != null && lp.height != height) {
            lp.height = height;
            bar.setLayoutParams(lp);
        }
    }

    private void renderSongRows() {
        Runnable[] renderBatch = new Runnable[1];
        if (this.songList == null || this.activityDestroyed) {
            return;
        }
        if (!this.isSongsListVisible()) {
            this.songRowsDirty = true;
            return;
        }
        this.songRowsDirty = false;
        int generation = ++this.songRenderGeneration;
        String query = this.searchInput == null ? "" : this.searchInput.getText().toString().trim().toLowerCase(Locale.ROOT);
        int scrollYToRestore = this.savedScrollY;
        this.savedScrollY = 0;
        this.visibleSongInfo.clear();
        this.activeQueueSource = query.isEmpty() ? this.baseQueueSource : QueueSource.SEARCH;
        this.stopEqualizerAnimationsInList(this.songList);
        this.songList.removeAllViews();
        int total = this.songInfo.size();
        int[] shown = new int[]{0};
        int batchSize = 40;
        renderBatch[0] = () -> {
            if (this.activityDestroyed || generation != this.songRenderGeneration || this.songList == null) {
                return;
            }
            int processed = 0;
            while (processed < 40 && shown[0] + processed < total) {
                int index = shown[0] + processed;
                SongInfo info = this.songInfo.get(index);
                if (query.isEmpty() || info.titleLower.contains(query) || info.artistLower.contains(query)) {
                    int collectionIndex = this.visibleSongInfo.size();
                    this.visibleSongInfo.add(info);
                    this.addSongRow(info, collectionIndex);
                    ++processed;
                    continue;
                }
                ++processed;
            }
            shown[0] = shown[0] + processed;
            if (shown[0] < total) {
                this.handler.post(renderBatch[0]);
                return;
            }
            int visibleCount = this.songList.getChildCount();
            this.countText.setText((CharSequence)(visibleCount + (visibleCount == 1 ? " song" : " songs")));
            if (!this.libraryMessage.isEmpty()) {
                this.applyLibraryMessage();
            } else if (total == 0) {
                this.setLibraryMessage("No songs found. If you just added music, use Refresh library.");
            } else if (visibleCount == 0) {
                this.setLibraryMessage("No songs match your search.");
            } else {
                this.setLibraryMessage("");
            }
            this.songList.post(() -> {
                if (!this.activityDestroyed && generation == this.songRenderGeneration && this.songList.getParent() instanceof ScrollView) {
                    ((ScrollView)this.songList.getParent()).scrollTo(0, scrollYToRestore);
                }
            });
        };
        this.handler.post(renderBatch[0]);
    }

    private void loadRowArtwork(ImageView view, SongInfo info) {
        if (view == null || info == null || this.activityDestroyed || this.artworkExecutor.isShutdown()) {
            return;
        }
        ArtworkContext context = this.resolveArtworkContext(info.item, info, null);
        if (context.key.isEmpty()) {
            return;
        }
        view.setTag((Object)context.key);
        Bitmap cached = (Bitmap)this.rowArtworkCache.get(context.key);
        if (cached != null) {
            this.applyRowArtwork(view, cached);
            return;
        }
        if (this.isArtworkMarkedUnavailable(context.key)) {
            return;
        }
        ArtworkContext request = context;
        int cacheGeneration = this.artworkCacheGeneration;
        try {
            this.artworkExecutor.execute(() -> {
                if (this.activityDestroyed || this.artworkExecutor.isShutdown()) {
                    return;
                }
                Bitmap full = this.loadArtworkBitmap(request);
                Bitmap result = this.scaleArtworkForRow(full);
                if (result != null && cacheGeneration == this.artworkCacheGeneration) {
                    this.rowArtworkCache.put(request.key, result);
                }
                this.artworkHandler.post(() -> {
                    if (this.activityDestroyed || cacheGeneration != this.artworkCacheGeneration || !request.key.equals(view.getTag())) {
                        return;
                    }
                    if (result != null) {
                        this.applyRowArtwork(view, result);
                    }
                });
            });
        }
        catch (RejectedExecutionException rejectedExecutionException) {
            // empty catch block
        }
    }

    private void applyRowArtwork(ImageView view, Bitmap bitmap) {
        if (view == null || !this.isValidArtworkBitmap(bitmap)) {
            return;
        }
        view.setPadding(0, 0, 0, 0);
        view.setScaleType(ImageView.ScaleType.FIT_CENTER);
        GradientDrawable tile = new GradientDrawable();
        tile.setColor(Color.rgb((int)26, (int)26, (int)32));
        tile.setCornerRadius((float)this.dp(10));
        view.setBackground((Drawable)tile);
        view.setImageTintList(null);
        view.setClipToOutline(true);
        view.setOutlineProvider(new ViewOutlineProvider(){
            public void getOutline(View target, Outline outline) {
                outline.setRoundRect(0, 0, target.getWidth(), target.getHeight(), (float)MainActivity.this.dp(10));
            }
        });
        view.setImageBitmap(bitmap);
    }

    private void addSongRow(SongInfo info, int collectionIndex) {
        this.addSongRow(this.songList, info, collectionIndex, this.visibleSongInfo, this.activeQueueSource);
    }

    private void addSongRow(LinearLayout container, SongInfo info, int collectionIndex, List<SongInfo> collection, QueueSource sourceType) {
        String title = (info == null || info.title == null || info.title.trim().isEmpty()) ? "Unknown title" : info.title;
        String artist = (info == null || info.artist == null || info.artist.trim().isEmpty()) ? "Unknown artist" : info.artist;
        long duration = info == null ? 0L : info.duration;
        LinearLayout row = new LinearLayout((Context)this);
        row.setOrientation(0);
        row.setGravity(16);
        row.setPadding(this.dp(14), this.dp(12), this.dp(14), this.dp(12));
        row.setMinimumHeight(this.dp(70));
        row.setElevation((float)this.dp(1));
        row.setTag((Object)("song_row:" + (info.item.mediaId == null ? String.valueOf(info.item.hashCode()) : info.item.mediaId)));
        boolean isCurrent = false;
        if (this.controller != null && this.controller.getCurrentMediaItem() != null) {
            String currentId = this.controller.getCurrentMediaItem().mediaId;
            String rowId = info.item.mediaId;
            isCurrent = currentId != null && currentId.equals(rowId);
        }
        GradientDrawable rowBackground = new GradientDrawable();
        rowBackground.setColor(isCurrent ? Color.rgb((int)58, (int)22, (int)31) : this.SURFACE);
        rowBackground.setCornerRadius((float)this.dp(15));
        if (isCurrent) {
            rowBackground.setStroke(this.dp(1), this.RED);
        }
        row.setBackground((Drawable)rowBackground);
        LinearLayout details = new LinearLayout((Context)this);
        details.setOrientation(1);
        TextView titleView = new TextView((Context)this);
        titleView.setText((CharSequence)title);
        titleView.setTextColor(isCurrent ? this.RED : this.WHITE);
        titleView.setTextSize(15.0f);
        titleView.setTypeface(Typeface.DEFAULT, 1);
        titleView.setMaxLines(1);
        titleView.setEllipsize(TextUtils.TruncateAt.END);
        titleView.setMinHeight(this.dp(20));
        TextView artistView = new TextView((Context)this);
        artistView.setText((CharSequence)(artist + "  \u2022  " + this.formatDuration(duration)));
        artistView.setTextColor(this.SECONDARY);
        artistView.setTextSize(12.0f);
        artistView.setMaxLines(1);
        ImageView cover = new ImageView((Context)this);
        cover.setScaleType(ImageView.ScaleType.CENTER_CROP);
        cover.setImageResource(R.drawable.ic_pk_songs);
        cover.setImageTintList(ColorStateList.valueOf((int)(isCurrent ? this.RED : this.SECONDARY)));
        cover.setPadding(this.dp(10), this.dp(10), this.dp(10), this.dp(10));
        GradientDrawable coverBackground = new GradientDrawable();
        coverBackground.setColor(isCurrent ? Color.rgb((int)75, (int)25, (int)38) : Color.rgb((int)38, (int)38, (int)48));
        coverBackground.setCornerRadius((float)this.dp(10));
        coverBackground.setStroke(this.dp(1), isCurrent ? this.RED : Color.rgb((int)65, (int)65, (int)75));
        cover.setBackground((Drawable)coverBackground);
        cover.setContentDescription((CharSequence)("Album artwork for " + title));
        details.addView((View)titleView);
        details.addView((View)artistView);
        row.addView((View)details, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(0, -2, 1.0f));

        LinearLayout eq = this.makeEqualizerIndicator();
        eq.setTag((Object)"now_eq");
        eq.setVisibility(isCurrent ? 0 : 8);
        LinearLayout.LayoutParams eqLp = new LinearLayout.LayoutParams(this.dp(18), this.dp(18));
        eqLp.rightMargin = this.dp(10);
        row.addView((View)eq, (ViewGroup.LayoutParams)eqLp);

        row.addView((View)cover, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(this.dp(46), this.dp(46)));
        this.loadRowArtwork(cover, info);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.bottomMargin = this.dp(9);
        container.addView((View)row, (ViewGroup.LayoutParams)params);
        row.setOnClickListener(v -> this.playCollection(collection, collectionIndex, sourceType));
        row.setOnLongClickListener(v -> {
            this.showSongActions(info, collection, collectionIndex, sourceType);
            return true;
        });
        this.syncEqualizerIndicator(eq, isCurrent);
    }

    private void showSongActions(SongInfo info, List<SongInfo> collection, int collectionIndex, QueueSource sourceType) {
        String id = info.item.mediaId;
        boolean currentlyFavourite = this.isFavourite(info);
        CharSequence[] options = new String[]{"Play now", currentlyFavourite ? "Remove from favourites" : "Add to favourites", "Add to playlist"};
        this.trackDialog(new AlertDialog.Builder((Context)this).setTitle((CharSequence)info.title).setItems(options, (dialog, which) -> {
            if (which == 0) {
                this.playCollection(collection, collectionIndex, sourceType);
            } else if (which == 1) {
                boolean newFavourite = !currentlyFavourite;
                this.setFavourite(info, newFavourite);
                this.updateFavouriteButton();
                this.refreshHomeData();
                this.refreshPlaylistsScreen();
                this.renderSongRows();
                this.toast(newFavourite ? "Added to favourites" : "Removed from favourites");
            } else if (which == 2) {
                this.promptAddMediaIdToPlaylist(id);
            }
        }).show());
    }

    private void playCollection(List<SongInfo> source, int selectedIndex, QueueSource sourceType) {
        if (this.controller == null) {
            this.toast("Audio player is still connecting. Try again.");
            return;
        }
        if (source == null || selectedIndex < 0 || selectedIndex >= source.size()) {
            return;
        }
        SongInfo selected = source.get(selectedIndex);
        ArrayList<SongInfo> unique = MainActivity.dedupeSongs(source);
        String selectedId = selected.item == null ? null : selected.item.mediaId;
        String selectedIdentity = MainActivity.identityWithoutPath(MainActivity.songIdentityKey(selected));
        for (SongInfo info : unique) {
            if (!MainActivity.sameMediaIdentity(selectedIdentity, MainActivity.songIdentityKey(info)) || info.item == null) continue;
            selectedId = info.item.mediaId;
            break;
        }
        ArrayList<String> orderedIds = QueueUtils.selectedFirst(this.collectionIds(unique), selectedId);
        HashMap<String, SongInfo> byId = new HashMap<String, SongInfo>();
        for (SongInfo info : unique) {
            if (info.item.mediaId == null) continue;
            byId.put(info.item.mediaId, info);
        }
        ArrayList<MediaItem> queue = new ArrayList<MediaItem>();
        for (String id : orderedIds) {
            SongInfo info = (SongInfo)byId.get(id);
            if (info == null) continue;
            queue.add(info.item);
        }
        if (queue.isEmpty()) {
            return;
        }
        this.currentQueueItems.clear();
        this.currentQueueItems.addAll(queue);
        this.currentQueueSource = sourceType;
        this.currentQueueSignature = this.queueSignature(queue);
        this.pendingPlaybackRestore = false;
        this.controller.setMediaItems(queue, 0, 0L);
        this.controller.prepare();
        this.controller.play();
        this.updateNowPlaying(queue.get(0));
        this.savePlaybackState();
        this.showPlayerScreen();
    }

    private boolean controllerQueueMatches(List<SongInfo> source) {
        String identity;
        if (this.controller == null || this.controller.getMediaItemCount() == 0) {
            return false;
        }
        HashSet<String> availableIds = new HashSet<String>();
        HashSet<String> availableIdentities = new HashSet<String>();
        for (SongInfo info : MainActivity.dedupeSongs(source)) {
            if (info.item == null) continue;
            if (info.item.mediaId != null) {
                availableIds.add(info.item.mediaId);
            }
            if ((identity = MainActivity.identityWithoutPath(MainActivity.songIdentityKey(info))).isEmpty()) continue;
            availableIdentities.add(identity);
        }
        if (availableIds.isEmpty()) {
            return false;
        }
        for (int i = 0; i < this.controller.getMediaItemCount(); ++i) {
            MediaItem item = this.controller.getMediaItemAt(i);
            if (item == null || item.mediaId == null) {
                return false;
            }
            identity = MainActivity.identityWithoutPath(QueueUtils.identityFromUri(item.mediaId));
            if (availableIds.contains(item.mediaId) || availableIdentities.contains(identity)) continue;
            return false;
        }
        return true;
    }

    private void adoptControllerQueue(QueueSource source) {
        if (this.controller == null) {
            return;
        }
        this.currentQueueItems.clear();
        for (int i = 0; i < this.controller.getMediaItemCount(); ++i) {
            MediaItem item = this.controller.getMediaItemAt(i);
            if (item == null) continue;
            this.currentQueueItems.add(item);
        }
        this.currentQueueSource = source;
        this.currentQueueSignature = this.queueSignature(this.currentQueueItems);
        this.pendingPlaybackRestore = false;
        this.savePlaybackState();
        this.updateNowPlaying();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void replaceQueueWithFolderSongs(List<SongInfo> source) {
        if (this.controller == null) {
            return;
        }
        ArrayList<MediaItem> items = new ArrayList<MediaItem>();
        HashSet<String> seen = new HashSet<String>();
        for (SongInfo info : MainActivity.dedupeSongs(source)) {
            String key;
            if (info.item == null || info.item.mediaId == null || !(key = MainActivity.identityWithoutPath(MainActivity.songIdentityKey(info))).isEmpty() && !seen.add(key)) continue;
            items.add(info.item);
        }
        boolean resume = this.controller.isPlaying();
        this.suppressingPlaybackStateSave = true;
        try {
            if (items.isEmpty()) {
                this.controller.clearMediaItems();
            } else {
                this.controller.setMediaItems(items, 0, 0L);
                if (resume) {
                    this.controller.play();
                }
            }
        }
        finally {
            this.suppressingPlaybackStateSave = false;
        }
        this.currentQueueItems.clear();
        this.currentQueueItems.addAll(items);
        this.currentQueueSource = QueueSource.FOLDER;
        this.currentQueueSignature = this.queueSignature(items);
        this.pendingPlaybackRestore = false;
        this.savePlaybackState();
        this.updateNowPlaying(items.isEmpty() ? null : items.get(0));
        this.renderSongRows();
    }

    private void reconcileFolderQueue(ArrayList<SongInfo> found, boolean restorePlayback) {
        if (this.controller == null) {
            return;
        }
        if (restorePlayback && this.pendingPlaybackRestore && !this.controllerQueueMatches(found)) {
            this.tryRestorePlaybackState();
        }
        if (this.controllerQueueMatches(found)) {
            this.adoptControllerQueue(QueueSource.FOLDER);
        } else {
            this.replaceQueueWithFolderSongs(found);
        }
    }

    private ArrayList<String> collectionIds(List<SongInfo> source) {
        ArrayList<String> ids = new ArrayList<String>();
        for (SongInfo info : source) {
            if (info.item.mediaId == null) continue;
            ids.add(info.item.mediaId);
        }
        return ids;
    }

    private ArrayList<SongInfo> songsByArtist(String artist) {
        String key = artist == null ? "" : artist.toLowerCase(Locale.ROOT);
        ArrayList<SongInfo> result = new ArrayList<SongInfo>();
        for (SongInfo info : MainActivity.dedupeSongs(this.songInfo)) {
            if (!info.artistLower.equals(key)) continue;
            result.add(info);
        }
        return result;
    }

    private ArrayList<SongInfo> songsByAlbum(String album) {
        String key = album == null ? "" : album.toLowerCase(Locale.ROOT);
        ArrayList<SongInfo> result = new ArrayList<SongInfo>();
        for (SongInfo info : MainActivity.dedupeSongs(this.songInfo)) {
            if (!info.albumLower.equals(key)) continue;
            result.add(info);
        }
        return result;
    }

    private ArrayList<SongInfo> libraryLookupSongs() {
        ArrayList<SongInfo> lookup = new ArrayList<SongInfo>(this.songInfo);
        lookup.addAll(this.restoreLookupSongs);
        return MainActivity.dedupeSongs(lookup);
    }

    private ArrayList<SongInfo> songsByIds(List<String> ids) {
        HashMap<String, SongInfo> byId = new HashMap<String, SongInfo>();
        HashMap<String, SongInfo> byIdentity = new HashMap<String, SongInfo>();
        for (SongInfo info : this.libraryLookupSongs()) {
            String identity;
            if (info.item == null) continue;
            if (info.item.mediaId != null) {
                byId.put(info.item.mediaId, info);
            }
            if ((identity = MainActivity.identityWithoutPath(MainActivity.songIdentityKey(info))).isEmpty()) continue;
            byIdentity.put(identity, info);
        }
        ArrayList<SongInfo> result = new ArrayList<SongInfo>();
        HashSet<String> seen = new HashSet<String>();
        if (ids == null) {
            return result;
        }
        for (String id : ids) {
            String key;
            SongInfo info = (SongInfo)byId.get(id);
            if (info == null) {
                String identity = MainActivity.identityWithoutPath(QueueUtils.identityFromUri(id));
                info = (SongInfo)byIdentity.get(identity);
            }
            if (info == null || !(key = MainActivity.identityWithoutPath(MainActivity.songIdentityKey(info))).isEmpty() && !seen.add(key)) continue;
            result.add(info);
        }
        return result;
    }

    private ArrayList<SongInfo> favouriteSongs() {
        ArrayList<SongInfo> result = new ArrayList<SongInfo>();
        HashSet<String> seen = new HashSet<String>();
        for (SongInfo info : this.libraryLookupSongs()) {
            String key;
            if (info.item == null || info.item.mediaId == null || !this.isFavourite(info) || !(key = MainActivity.identityWithoutPath(MainActivity.songIdentityKey(info))).isEmpty() && !seen.add(key)) continue;
            result.add(info);
        }
        return result;
    }

    private ArrayList<SongInfo> recentSongs() {
        return this.songsByIds(this.loadRecentIds());
    }

    private void updateNowPlaying() {
        this.updateNowPlaying(null);
    }

    private void updateNowPlaying(MediaItem preferredItem) {
        MediaItem item;
        item = preferredItem != null ? preferredItem : (this.controller == null ? null : this.controller.getCurrentMediaItem());
        if (item == null) {
            this.nowTitle.setText((CharSequence)"No song selected");
            this.nowTitle.setTextColor(this.WHITE);
            this.nowTitle.setVisibility(0);
            this.nowArtist.setText((CharSequence)"Choose a song from your library");
            this.nowArtist.setTextColor(this.SECONDARY);
            this.nowArtist.setVisibility(0);
            this.updateHomeNowPlaying(null);
            if (this.quoteText != null) {
                this.quoteText.setVisibility(4);
            }
            this.clearDisplayedArtwork();
            this.updateTitleMarquee();
            this.updatePlayButton();
            this.updateProgress();
            return;
        }
        MediaMetadata metadata = item.mediaMetadata;
        SongInfo localInfo = this.findSongInfoForItem(item);
        String title = this.displayTitle(metadata, localInfo);
        String artist = this.displayArtist(metadata, localInfo);
        this.nowTitle.setText((CharSequence)title);
        this.nowTitle.setTextColor(this.WHITE);
        this.nowTitle.setVisibility(0);
        this.nowTitle.invalidate();
        this.nowArtist.setText((CharSequence)artist);
        this.nowArtist.setTextColor(this.SECONDARY);
        this.nowArtist.setVisibility(0);
        this.updateHomeNowPlaying(item);
        this.updateAlbumArtwork(metadata, item);
        this.updateTitleMarquee();
        this.updatePlayButton();
        this.updateProgress();
    }

    private void updateHomeNowPlaying(MediaItem item) {
        if (this.homeNowPlaying == null || this.homeNowTitle == null) {
            return;
        }
        if (item == null) {
            this.homeNowTitle.setText((CharSequence)"No song selected");
            this.homeNowArtist.setText((CharSequence)"Choose a song from your library");
            this.homeNowPlaying.setVisibility(8);
            return;
        }
        MediaMetadata metadata = item.mediaMetadata;
        SongInfo localInfo = this.findSongInfoForItem(item);
        this.homeNowTitle.setText((CharSequence)this.displayTitle(metadata, localInfo));
        this.homeNowArtist.setText((CharSequence)this.displayArtist(metadata, localInfo));
        this.homeNowPlaying.setVisibility(0);
        boolean playing = this.controller != null && this.controller.isPlaying();
        this.homeNowIcon.setImageResource(playing ? R.drawable.ic_pk_pause : R.drawable.ic_pk_play);
        this.homeNowTitle.setMarqueeEnabled(playing && this.activityResumed && !this.activityDestroyed);
    }

    private String displayTitle(MediaMetadata metadata, SongInfo localInfo) {
        String fromMetadata = metadata == null ? "" : MainActivity.artworkText(metadata.title);
        if (!fromMetadata.isEmpty()) {
            return fromMetadata;
        }
        if (localInfo != null && localInfo.title != null) {
            String fromLibrary = MainActivity.artworkText(localInfo.title);
            if (!fromLibrary.isEmpty()) {
                return fromLibrary;
            }
        }
        if (localInfo != null && localInfo.item != null && localInfo.item.localConfiguration != null && localInfo.item.localConfiguration.uri != null) {
            String last = localInfo.item.localConfiguration.uri.getLastPathSegment();
            if (last != null) {
                last = last.trim();
                int slash = Math.max(last.lastIndexOf('/'), last.lastIndexOf(':'));
                if (slash >= 0 && slash + 1 < last.length()) last = last.substring(slash + 1);
                int dot = last.lastIndexOf('.');
                if (dot > 0) last = last.substring(0, dot);
                last = last.replace('_', ' ').replace('-', ' ').trim();
                if (!last.isEmpty()) return last;
            }
        }
        return "Unknown title";
    }

    private String displayArtist(MediaMetadata metadata, SongInfo localInfo) {
        String fromMetadata = metadata == null ? "" : MainActivity.artworkText(metadata.artist);
        if (!fromMetadata.isEmpty()) {
            return fromMetadata;
        }
        if (localInfo != null && localInfo.artist != null) {
            String fromLibrary = MainActivity.artworkText(localInfo.artist);
            if (!fromLibrary.isEmpty()) {
                return fromLibrary;
            }
        }
        return "Unknown artist";
    }

    private static String artworkText(CharSequence value) {
        if (value == null) {
            return "";
        }
        String text = value.toString().trim();
        if (text.isEmpty() || "<unknown>".equalsIgnoreCase(text) || "Unknown artist".equalsIgnoreCase(text) || "Unknown album".equalsIgnoreCase(text)) {
            return "";
        }
        return text;
    }

    private boolean isMediaStoreAudioUri(Uri uri) {
        if (uri == null || !"content".equalsIgnoreCase(uri.getScheme())) {
            return false;
        }
        String authority = uri.getAuthority();
        String path = uri.getPath();
        return authority != null && authority.contains("media") && path != null && path.contains("/audio/");
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    private AlbumIdentity queryAlbumIdentity(Uri mediaUri) {
        if (!this.isMediaStoreAudioUri(mediaUri)) {
            return null;
        }
        String[] projection = new String[]{"album_id", "album", "artist"};
        try (Cursor cursor = this.getContentResolver().query(mediaUri, projection, null, null, null);){
            if (cursor == null || !cursor.moveToFirst()) {
                AlbumIdentity albumIdentity2 = null;
                return albumIdentity2;
            }
            int albumIdCol = cursor.getColumnIndex("album_id");
            int albumCol = cursor.getColumnIndex("album");
            int artistCol = cursor.getColumnIndex("artist");
            long albumId = albumIdCol >= 0 && !cursor.isNull(albumIdCol) ? cursor.getLong(albumIdCol) : 0L;
            String album = albumCol >= 0 ? cursor.getString(albumCol) : null;
            String artist = artistCol >= 0 ? cursor.getString(artistCol) : null;
            AlbumIdentity albumIdentity = new AlbumIdentity(albumId, MainActivity.artworkText(album), MainActivity.artworkText(artist));
            return albumIdentity;
        }
        catch (Exception e) {
            Log.d((String)TAG, (String)("Could not read song album metadata: " + e.getMessage()));
            return null;
        }
    }

    private ArtworkContext resolveArtworkContext(MediaItem item, SongInfo local, MediaMetadata metadata) {
        MediaMetadata meta;
        String artist;
        String key = "";
        Uri mediaUri = null;
        if (local != null) {
            if (local.item.mediaId != null && !local.item.mediaId.isEmpty()) {
                key = local.item.mediaId;
            }
            if (local.item.localConfiguration != null) {
                mediaUri = local.item.localConfiguration.uri;
            }
        }
        if (key.isEmpty() && item != null && item.mediaId != null && !item.mediaId.isEmpty()) {
            key = item.mediaId;
        }
        if (mediaUri == null && item != null && item.localConfiguration != null) {
            mediaUri = item.localConfiguration.uri;
        }
        if (mediaUri == null && !key.isEmpty() && (key.startsWith("content://") || key.startsWith("file://"))) {
            try {
                mediaUri = Uri.parse((String)key);
            }
            catch (Exception ignored) {
                mediaUri = null;
            }
        }
        long albumId = local == null ? 0L : local.albumId;
        String album = local == null ? "" : local.album;
        String string = artist = local == null ? "" : local.artist;
        meta = metadata != null ? metadata : (item == null ? null : item.mediaMetadata);
        if (meta != null) {
            if (album.isEmpty()) {
                album = MainActivity.artworkText(meta.albumTitle);
            }
            if (artist.isEmpty()) {
                artist = MainActivity.artworkText(meta.artist);
            }
        }
        if (key.isEmpty() && mediaUri != null) {
            key = mediaUri.toString();
        }
        return new ArtworkContext(key, mediaUri, albumId, album, artist);
    }

    private Bitmap loadArtworkBitmap(ArtworkContext request) {
        if (request == null || request.key.isEmpty()) {
            return null;
        }
        int cacheGeneration = this.artworkCacheGeneration;
        Bitmap cached = (Bitmap)this.artworkBitmapCache.get(request.key);
        if (this.isValidArtworkBitmap(cached)) {
            return cached;
        }
        if (this.isArtworkMarkedUnavailable(request.key)) {
            return null;
        }
        long albumId = request.albumId;
        String album = request.album;
        String artist = request.artist;
        AlbumIdentity identity = this.queryAlbumIdentity(request.mediaUri);
        if (identity != null) {
            if (albumId <= 0L) {
                albumId = identity.albumId;
            }
            if (album.isEmpty()) {
                album = identity.album;
            }
            if (artist.isEmpty()) {
                artist = identity.artist;
            }
        }
        Bitmap bitmap = null;
        byte[] embedded = this.readEmbeddedArtworkBytes(request.mediaUri);
        if (embedded != null) {
            bitmap = this.decodeArtwork(embedded);
        }
        if (!this.isValidArtworkBitmap(bitmap)) {
            bitmap = this.readMediaStoreArtworkBitmap(request.mediaUri, albumId, album, artist);
        }
        if (this.isValidArtworkBitmap(bitmap)) {
            if (cacheGeneration == this.artworkCacheGeneration) {
                this.rowArtworkCache.remove(request.key);
                this.artworkBitmapCache.put(request.key, bitmap);
                this.artworkUnavailable.remove(request.key);
            }
            return bitmap;
        }
        if (cacheGeneration == this.artworkCacheGeneration) {
            this.markArtworkUnavailable(request.key);
        }
        return null;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private byte[] readEmbeddedArtworkBytes(Uri mediaUri) {
        if (mediaUri == null) {
            return null;
        }
        byte[] picture = this.retrieveEmbeddedPicture(mediaUri);
        if (picture == null) {
            picture = this.retrieveEmbeddedPictureFromDescriptor(mediaUri);
        }
        if (picture != null && picture.length > 0 && picture.length <= MAX_ARTWORK_BYTES) {
            return picture;
        }
        if (picture != null && picture.length > MAX_ARTWORK_BYTES) {
            Log.d((String)TAG, (String)("Embedded artwork too large: " + picture.length + " bytes"));
        }
        return null;
    }

    private byte[] retrieveEmbeddedPicture(Uri mediaUri) {
        MediaMetadataRetriever retriever = new MediaMetadataRetriever();
        try {
            retriever.setDataSource((Context)this, mediaUri);
            return retriever.getEmbeddedPicture();
        }
        catch (Exception | OutOfMemoryError e) {
            Log.d((String)TAG, (String)("No usable embedded artwork: " + e.getMessage()));
            return null;
        }
        finally {
            if (Build.VERSION.SDK_INT >= 24) {
                try {
                    retriever.release();
                }
                catch (Exception exception) {}
            }
        }
    }

    private byte[] retrieveEmbeddedPictureFromDescriptor(Uri mediaUri) {
        ParcelFileDescriptor descriptor = null;
        MediaMetadataRetriever retriever = new MediaMetadataRetriever();
        byte[] picture = null;
        try {
            descriptor = this.getContentResolver().openFileDescriptor(mediaUri, "r");
            if (descriptor == null) {
                return null;
            }
            retriever.setDataSource(descriptor.getFileDescriptor());
            picture = retriever.getEmbeddedPicture();
        }
        catch (Exception | OutOfMemoryError e) {
            Log.d((String)TAG, (String)("Descriptor artwork read failed: " + e.getMessage()));
            picture = null;
        }
        finally {
            try {
                retriever.release();
            }
            catch (Exception exception) {}
            if (descriptor != null) {
                try {
                    descriptor.close();
                }
                catch (Exception exception) {}
            }
        }
        return picture;
    }

    private Bitmap readMediaStoreArtworkBitmap(Uri mediaUri, long albumId, String album, String artist) {
        if (Build.VERSION.SDK_INT >= 29 && this.isMediaStoreAudioUri(mediaUri)) {
            try {
                Bitmap thumbnail = this.getContentResolver().loadThumbnail(mediaUri, new Size(MAX_ARTWORK_THUMBNAIL_SIZE, MAX_ARTWORK_THUMBNAIL_SIZE), null);
                if (this.isValidArtworkBitmap(thumbnail)) {
                    return thumbnail;
                }
            }
            catch (Exception | OutOfMemoryError e) {
                Log.d((String)TAG, (String)("MediaStore item artwork unavailable: " + e.getMessage()));
            }
        }
        String volume = MainActivity.mediaVolume(mediaUri);
        if (!this.albumMatches(volume, albumId, album, artist)) {
            return null;
        }
        Uri artUri = ContentUris.withAppendedId((Uri)Uri.parse((String)("content://media/" + volume + "/audio/albumart")), (long)albumId);
        return this.decodeArtwork(this.readArtworkBytes(artUri));
    }

    private static String mediaVolume(Uri mediaUri) {
        if (mediaUri == null) {
            return "external";
        }
        List<String> segments = mediaUri.getPathSegments();
        if (segments.size() >= 2 && "audio".equals(segments.get(1))) {
            String volume = segments.get(0);
            if (volume != null && !volume.isEmpty()) {
                return volume;
            }
        }
        return "external";
    }

    private boolean albumMatches(String volume, long albumId, String album, String artist) {
        if (albumId <= 0L) {
            return false;
        }
        Uri albumUri = ContentUris.withAppendedId((Uri)MediaStore.Audio.Albums.getContentUri((String)volume), (long)albumId);
        String[] projection = new String[]{"album", "artist"};
        try (Cursor cursor = this.getContentResolver().query(albumUri, projection, null, null, null);){
            if (cursor == null || !cursor.moveToFirst()) {
                return false;
            }
            int albumCol = cursor.getColumnIndex("album");
            int artistCol = cursor.getColumnIndex("artist");
            String storedAlbum = albumCol >= 0 ? cursor.getString(albumCol) : null;
            String storedArtist = artistCol >= 0 ? cursor.getString(artistCol) : null;
            String wantedAlbum = MainActivity.artworkText(album);
            String wantedArtist = MainActivity.artworkText(artist);
            if (!wantedAlbum.isEmpty() && !wantedAlbum.equalsIgnoreCase(MainActivity.artworkText(storedAlbum))) {
                return false;
            }
            if (!wantedArtist.isEmpty() && !wantedArtist.equalsIgnoreCase(MainActivity.artworkText(storedArtist))) {
                return false;
            }
            return true;
        }
        catch (Exception e) {
            Log.d((String)TAG, (String)("Could not validate album artwork owner: " + e.getMessage()));
            return false;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    private byte[] readArtworkBytes(Uri uri) {
        if (uri == null) {
            return null;
        }
        InputStream input = null;
        try {
            int read;
            input = this.getContentResolver().openInputStream(uri);
            if (input == null) {
                byte[] byArray = null;
                return byArray;
            }
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            int total = 0;
            while ((read = input.read(buffer)) != -1) {
                if (total + read > MAX_ARTWORK_BYTES) {
                    byte[] byArray = null;
                    return byArray;
                }
                output.write(buffer, 0, read);
                total += read;
            }
            byte[] byArray = total > 0 ? output.toByteArray() : null;
            return byArray;
        }
        catch (Exception | OutOfMemoryError e) {
            Log.d((String)TAG, (String)("Could not read artwork bytes: " + e.getMessage()));
            byte[] byArray = null;
            return byArray;
        }
        finally {
            if (input != null) {
                try {
                    input.close();
                }
                catch (Exception exception) {}
            }
        }
    }

    private boolean isValidArtworkBitmap(Bitmap bitmap) {
        return bitmap != null && !bitmap.isRecycled() && bitmap.getWidth() > 0 && bitmap.getHeight() > 0;
    }

    private Bitmap decodeArtwork(byte[] data) {
        if (data == null || data.length == 0) {
            return null;
        }
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeByteArray((byte[])data, (int)0, (int)data.length, (BitmapFactory.Options)bounds);
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
                return null;
            }
            int sample = 1;
            while (Math.max(bounds.outWidth, bounds.outHeight) / sample > MAX_DECODED_DIMENSION) {
                sample *= 2;
            }
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inSampleSize = sample;
            options.inPreferredConfig = Bitmap.Config.RGB_565;
            return BitmapFactory.decodeByteArray((byte[])data, (int)0, (int)data.length, (BitmapFactory.Options)options);
        }
        catch (OutOfMemoryError | RuntimeException e) {
            Log.d((String)TAG, (String)("Could not decode artwork: " + e.getMessage()));
            return null;
        }
    }

    private Bitmap scaleArtworkForRow(Bitmap source) {
        if (!this.isValidArtworkBitmap(source)) {
            return null;
        }
        int target = this.dp(96);
        if (source.getWidth() <= target && source.getHeight() <= target) {
            return source;
        }
        float ratio = Math.min((float)target / (float)source.getWidth(), (float)target / (float)source.getHeight());
        try {
            return Bitmap.createScaledBitmap((Bitmap)source, (int)Math.max(1, Math.round((float)source.getWidth() * ratio)), (int)Math.max(1, Math.round((float)source.getHeight() * ratio)), (boolean)true);
        }
        catch (OutOfMemoryError | RuntimeException e) {
            Log.d((String)TAG, (String)("Could not resize row artwork: " + e.getMessage()));
            return null;
        }
    }

    private void applyArtworkToView(ImageView view, TextView fallback, Bitmap bitmap) {
        if (view == null) {
            return;
        }
        if (this.isValidArtworkBitmap(bitmap)) {
            view.setImageBitmap(bitmap);
            if (fallback != null) {
                fallback.setVisibility(8);
            }
        } else {
            view.setImageDrawable(this.makeFallbackArtwork());
            if (fallback != null) {
                fallback.setVisibility(0);
            }
        }
    }

    private SongInfo findSongInfoForItem(MediaItem item) {
        if (item == null) {
            return null;
        }
        String mediaId = item.mediaId;
        Uri uri = item.localConfiguration == null ? null : item.localConfiguration.uri;
        for (SongInfo info : this.songInfo) {
            if (mediaId != null && mediaId.equals(info.item.mediaId)) {
                return info;
            }
            if (uri == null || info.item.localConfiguration == null || !uri.equals((Object)info.item.localConfiguration.uri)) continue;
            return info;
        }
        return null;
    }

    private void clearArtworkCaches() {
        ++this.artworkGeneration;
        ++this.artworkCacheGeneration;
        this.artworkBitmapCache.evictAll();
        this.rowArtworkCache.evictAll();
        this.artworkUnavailable.clear();
        this.displayedArtworkKey = "";
    }

    private void clearDisplayedArtwork() {
        ++this.artworkGeneration;
        this.displayedArtworkKey = "";
        this.applyArtworkToView(this.albumArtwork, this.artworkFallback, null);
    }

    private void updateAlbumArtwork(MediaMetadata metadata) {
        this.updateAlbumArtwork(metadata, null);
    }

    private void updateAlbumArtwork(MediaMetadata metadata, MediaItem sourceItem) {
        Bitmap cached;
        if (this.albumArtwork == null) {
            return;
        }
        int generation = ++this.artworkGeneration;
        MediaItem item = sourceItem != null ? sourceItem : (this.controller == null ? null : this.controller.getCurrentMediaItem());
        SongInfo local = this.findSongInfoForItem(item);
        ArtworkContext context = this.resolveArtworkContext(item, local, metadata);
        if (context.key.isEmpty()) {
            this.clearDisplayedArtwork();
            return;
        }
        if (!context.key.equals(this.displayedArtworkKey)) {
            this.displayedArtworkKey = context.key;
            this.applyArtworkToView(this.albumArtwork, this.artworkFallback, null);
        }
        if (this.isValidArtworkBitmap(cached = (Bitmap)this.artworkBitmapCache.get(context.key))) {
            this.applyArtworkToView(this.albumArtwork, this.artworkFallback, cached);
            return;
        }
        if (this.isArtworkMarkedUnavailable(context.key)) {
            this.applyArtworkToView(this.albumArtwork, this.artworkFallback, null);
            return;
        }
        ArtworkContext request = context;
        try {
            this.artworkExecutor.execute(() -> {
                if (this.activityDestroyed || this.artworkExecutor.isShutdown()) {
                    return;
                }
                Bitmap bitmap = this.loadArtworkBitmap(request);
                if (bitmap != null && generation == this.artworkGeneration) {
                    this.artworkBitmapCache.put(request.key, bitmap);
                }
                this.artworkHandler.post(() -> {
                    if (generation == this.artworkGeneration && !this.activityDestroyed) {
                        this.applyArtworkToView(this.albumArtwork, this.artworkFallback, bitmap);
                    }
                });
            });
        }
        catch (RejectedExecutionException rejectedExecutionException) {
            // empty catch block
        }
    }

    private GradientDrawable makeCircleDrawable(int fill, int stroke, int strokeWidth) {
        GradientDrawable drawable2 = new GradientDrawable();
        drawable2.setShape(1);
        drawable2.setColor(fill);
        if (strokeWidth > 0) {
            drawable2.setStroke(strokeWidth, stroke);
        }
        return drawable2;
    }

    private Drawable makeFallbackArtwork() {
        GradientDrawable fallback = new GradientDrawable();
        fallback.setShape(0);
        fallback.setColor(this.SURFACE);
        fallback.setCornerRadius((float)this.dp(20));
        fallback.setStroke(this.dp(1), Color.rgb((int)58, (int)58, (int)66));
        return fallback;
    }

    private void chooseQuoteForCurrentSong() {
        this.chooseQuoteForCurrentSong(null);
    }

    private void chooseQuoteForCurrentSong(MediaItem preferredItem) {
        MediaItem item;
        item = preferredItem != null ? preferredItem : (this.controller == null ? null : this.controller.getCurrentMediaItem());
        if (item == null || this.quoteText == null) {
            return;
        }
        String id = item.mediaId;
        if (id == null) {
            id = String.valueOf(item.hashCode());
        }
        if (id.equals(this.quoteSongId)) {
            return;
        }
        this.quoteSongId = id;
        int index = this.quoteRandom.nextInt(MUSIC_QUOTES.length);
        if (MUSIC_QUOTES.length > 1 && index == this.lastQuoteIndex) {
            index = (index + 1 + this.quoteRandom.nextInt(MUSIC_QUOTES.length - 1)) % MUSIC_QUOTES.length;
        }
        this.lastQuoteIndex = index;
        this.quoteText.setText((CharSequence)("\u201c" + MUSIC_QUOTES[index] + "\u201d"));
        this.quoteText.setVisibility(0);
    }

    private void updatePlayButton() {
        if (this.playButton != null) {
            boolean playing = this.controller != null && this.controller.getPlayWhenReady();
            this.playButton.setImageResource(playing ? R.drawable.ic_pk_pause : R.drawable.ic_pk_play);
            this.playButton.setImageTintList(ColorStateList.valueOf((int)this.WHITE));
            this.playButton.setContentDescription((CharSequence)(playing ? "Pause" : "Play"));
        }
    }

    private void updateProgress() {
        if (this.controller == null) {
            if (this.elapsedText != null) {
                this.elapsedText.setText((CharSequence)"0:00");
            }
            if (this.durationText != null) {
                this.durationText.setText((CharSequence)"0:00");
            }
            if (this.seekBar != null && !this.userSeeking) {
                this.seekBar.setProgress(0);
            }
            return;
        }
        long duration = this.controller.getDuration();
        long position = this.controller.getCurrentPosition();
        if (duration < 0L) {
            duration = 0L;
        }
        if (position < 0L) {
            position = 0L;
        }
        if (this.seekBar != null && !this.userSeeking) {
            this.seekBar.setProgress(duration > 0L ? (int)Math.min(1000.0, (double)position * 1000.0 / (double)duration) : 0);
        }
        if (this.elapsedText != null) {
            this.elapsedText.setText((CharSequence)this.formatDuration(position));
        }
        if (this.durationText != null) {
            this.durationText.setText((CharSequence)this.formatDuration(duration));
        }
        if (Math.abs(position - this.lastPersistedPositionMs) >= 5000L) {
            this.savePlaybackState();
        }
    }

    private void updateModeButtons() {
        if (this.shuffleButton == null || this.repeatButton == null) {
            return;
        }
        this.shuffleButton.setImageResource(R.drawable.ic_pk_shuffle);
        this.shuffleButton.setImageTintList(ColorStateList.valueOf((int)(this.shuffleEnabled ? this.RED : this.SECONDARY)));
        boolean repeatEnabled = this.repeatMode != 0;
        boolean repeatOne = this.repeatMode == 1;
        this.repeatButton.setImageResource(repeatOne ? R.drawable.ic_pk_repeat_one : R.drawable.ic_pk_repeat);
        this.repeatButton.setImageTintList(ColorStateList.valueOf((int)(repeatEnabled ? this.RED : this.SECONDARY)));
        this.repeatButton.setContentDescription((CharSequence)(repeatOne ? "Repeat one" : (repeatEnabled ? "Repeat all" : "Repeat")));
        try { NowPlayingUi.stylePillButton(this.shuffleButton, this.shuffleEnabled); } catch (Throwable ignore) {}
        try { NowPlayingUi.stylePillButton(this.repeatButton, repeatEnabled); } catch (Throwable ignore) {}
    }

    private String formatDuration(long milliseconds) {
        long seconds = Math.max(0L, milliseconds / 1000L);
        return String.format(Locale.getDefault(), "%d:%02d", seconds / 60L, seconds % 60L);
    }

    private int dp(int value) {
        return (int)((float)value * this.getResources().getDisplayMetrics().density + 0.5f);
    }

    private void setLibraryMessage(String message) {
        this.libraryMessage = message == null ? "" : message.trim();
        this.libraryMessageAction = null;
        this.applyLibraryMessage();
    }

    private void setActionableLibraryMessage(String message, View.OnClickListener action) {
        this.libraryMessage = message == null ? "" : message.trim();
        this.libraryMessageAction = action;
        this.applyLibraryMessage();
    }

    private void applyLibraryMessage() {
        if (this.statusText == null) {
            return;
        }
        if (this.libraryMessage.isEmpty()) {
            this.statusText.setText((CharSequence)"");
            this.statusText.setVisibility(4);
            this.statusText.setOnClickListener(null);
            return;
        }
        this.statusText.setText((CharSequence)this.libraryMessage);
        this.statusText.setVisibility(0);
        this.statusText.setOnClickListener(this.libraryMessageAction);
    }

    private void showPermissionRationale(String title, String message) {
        if (this.activityDestroyed) {
            return;
        }
        this.trackDialog(new AlertDialog.Builder((Context)this).setTitle((CharSequence)title).setMessage((CharSequence)message).setPositiveButton((CharSequence)"Open settings", (dialog, which) -> this.openAppSettings()).setNegativeButton((CharSequence)"Not now", null).show());
    }

    private void openAppSettings() {
        try {
            Intent intent = new Intent("android.settings.APPLICATION_DETAILS_SETTINGS", Uri.parse((String)("package:" + this.getPackageName())));
            intent.addFlags(0x10000000);
            this.startActivity(intent);
        }
        catch (Exception e) {
            Log.w((String)TAG, (String)"Could not open app settings", (Throwable)e);
            this.toast("Could not open App settings.");
        }
    }

    private void showPermissionRequired() {
        Log.w((String)TAG, (String)"Audio permission not granted");
        this.songInfo.clear();
        this.sortAndRenderSongs();
        this.refreshHomeData();
        this.setActionableLibraryMessage("Allow music access to load your songs. Tap to open App settings.", v -> this.openAppSettings());
    }

    private void showLibraryScanError(String error) {
        Log.w((String)TAG, (String)("Library scan failed: " + error));
        if (!this.songInfo.isEmpty()) {
            return;
        }
        this.setActionableLibraryMessage("Could not load your music. Tap to retry.", v -> this.loadSongs());
    }

    private void hideKeyboard() {
        View view = this.getCurrentFocus();
        if (view == null) {
            view = this.searchInput;
        }
        if (view == null) {
            return;
        }
        android.view.inputmethod.InputMethodManager imm = (android.view.inputmethod.InputMethodManager)this.getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
        view.clearFocus();
    }

    private void installPlayerGestures(View surface) {
        if (surface == null) {
            return;
        }
        final int touchSlop = ViewConfiguration.get((Context)this).getScaledTouchSlop();
        final int swipeThreshold = this.dp(72);
        final int volumeStep = Math.max(1, this.dp(28));
        surface.setOnTouchListener((v, event) -> {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN: {
                    this.handler.removeCallbacks(this.playbackLongPressRunnable);
                    this.playbackGestureDown = true;
                    this.playbackGestureVolumeActive = false;
                    this.playbackGestureHorizontal = false;
                    this.playbackGestureDownX = event.getX();
                    this.playbackGestureDownY = event.getY();
                    this.playbackGestureLastY = event.getY();
                    this.playbackGesturePointerId = event.getPointerId(0);
                    this.handler.postDelayed(this.playbackLongPressRunnable, 420L);
                    return false;
                }
                case MotionEvent.ACTION_MOVE: {
                    if (!this.playbackGestureDown) {
                        return false;
                    }
                    int pointerIndex = event.findPointerIndex(this.playbackGesturePointerId);
                    if (pointerIndex < 0) {
                        return false;
                    }
                    float x = event.getX(pointerIndex);
                    float y = event.getY(pointerIndex);
                    float dx = x - this.playbackGestureDownX;
                    float dy = y - this.playbackGestureDownY;
                    this.playbackGestureLastY = y;
                    if (this.playbackGestureVolumeActive) {
                        int steps = Math.round((this.playbackGestureVolumeAnchorY - y) / (float)volumeStep);
                        int delta = steps - this.playbackGestureVolumeSteps;
                        if (delta != 0) {
                            this.playbackGestureVolumeSteps = steps;
                            this.adjustMusicVolume(delta);
                        }
                        return true;
                    }
                    if (Math.abs(dx) > (float)touchSlop && Math.abs(dx) > Math.abs(dy) * 1.4f) {
                        this.playbackGestureHorizontal = true;
                        this.handler.removeCallbacks(this.playbackLongPressRunnable);
                        return true;
                    }
                    if (Math.abs(dx) > (float)touchSlop || Math.abs(dy) > (float)touchSlop) {
                        this.handler.removeCallbacks(this.playbackLongPressRunnable);
                    }
                    return false;
                }
                case MotionEvent.ACTION_UP: {
                    this.handler.removeCallbacks(this.playbackLongPressRunnable);
                    boolean wasVolume = this.playbackGestureVolumeActive;
                    boolean wasHorizontal = this.playbackGestureHorizontal;
                    float dx = event.getX() - this.playbackGestureDownX;
                    this.playbackGestureDown = false;
                    this.playbackGestureVolumeActive = false;
                    this.playbackGestureHorizontal = false;
                    this.playbackGesturePointerId = -1;
                    if (wasVolume) {
                        return true;
                    }
                    if (wasHorizontal && Math.abs(dx) >= (float)swipeThreshold) {
                        this.switchTrackBySwipe(dx < 0.0f);
                        return true;
                    }
                    return false;
                }
                case MotionEvent.ACTION_CANCEL: {
                    this.cancelPlaybackGestures();
                    return false;
                }
                default:
                    return false;
            }
        });
    }

    private void cancelPlaybackGestures() {
        this.handler.removeCallbacks(this.playbackLongPressRunnable);
        this.playbackGestureDown = false;
        this.playbackGestureVolumeActive = false;
        this.playbackGestureHorizontal = false;
        this.playbackGesturePointerId = -1;
    }

    private void adjustMusicVolume(int steps) {
        AudioManager audioManager = (AudioManager)this.getSystemService(Context.AUDIO_SERVICE);
        if (audioManager == null) {
            return;
        }
        int max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
        int current = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC);
        int target = Math.max(0, Math.min(max, current + steps));
        if (target != current) {
            try {
                audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0);
            }
            catch (RuntimeException e) {
                Log.w("PK", "Unable to change music volume", (Throwable)e);
            }
        }
        this.showMusicVolumeHud();
    }

    private void showMusicVolumeHud() {
        if (this.activityDestroyed) {
            return;
        }
        AudioManager audioManager = (AudioManager)this.getSystemService(Context.AUDIO_SERVICE);
        if (audioManager == null) {
            return;
        }
        int max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
        int current = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC);
        int percent = max <= 0 ? 0 : Math.round(current * 100.0f / (float)max);
        if (this.playbackVolumeToast == null) {
            this.playbackVolumeToast = Toast.makeText((Context)this, (CharSequence)"", Toast.LENGTH_SHORT);
        }
        this.playbackVolumeToast.setText((CharSequence)("Volume " + percent + "%"));
        this.playbackVolumeToast.show();
    }

    private void switchTrackBySwipe(boolean next) {
        if (this.controller == null || this.controller.getMediaItemCount() == 0) {
            this.toast("No song is playing");
            return;
        }
        if (next) {
            if (this.controller.isCommandAvailable(Player.COMMAND_SEEK_TO_NEXT_MEDIA_ITEM) && this.controller.getNextMediaItemIndex() != -1) {
                this.controller.seekToNextMediaItem();
                this.controller.play();
                this.updatePlayButton();
                this.updateProgress();
                this.savePlaybackState();
            } else {
                this.toast("End of queue");
            }
            return;
        }
        if (this.controller.getCurrentPosition() > 3000L && this.controller.isCommandAvailable(Player.COMMAND_SEEK_IN_CURRENT_MEDIA_ITEM)) {
            this.controller.seekTo(0L);
        } else if (this.controller.isCommandAvailable(Player.COMMAND_SEEK_TO_PREVIOUS_MEDIA_ITEM)) {
            this.controller.seekToPreviousMediaItem();
        } else if (this.controller.isCommandAvailable(Player.COMMAND_SEEK_IN_CURRENT_MEDIA_ITEM)) {
            this.controller.seekTo(0L);
        }
        this.updateProgress();
        this.savePlaybackState();
    }

    private void toast(String message) {
        Toast.makeText((Context)this, (CharSequence)message, (int)0).show();
    }

    protected void onDestroy() {
        this.activityDestroyed = true;
        this.cancelPlaybackGestures();
        if (this.playbackVolumeToast != null) {
            this.playbackVolumeToast.cancel();
            this.playbackVolumeToast = null;
        }
        if (this.nowTitle != null) {
            this.nowTitle.setMarqueeEnabled(false);
        }
        if (activityRef.get() == this) {
            activityRef.clear();
        }
        ++this.songRenderGeneration;
        ++this.folderScanGeneration;
        ++this.artworkGeneration;
        ++this.artworkCacheGeneration;
        this.stopEqualizerAnimationsInList(this.songList);
        this.stopEqualizerAnimationsInList(this.homeQuickPicksList);
        this.stopEqualizerAnimationsInList(this.detailList);
        this.handler.removeCallbacksAndMessages(null);
        this.artworkHandler.removeCallbacksAndMessages(null);
        this.artworkExecutor.shutdownNow();
        this.folderExecutor.shutdownNow();
        this.cancelSleepTimer();
        this.dismissAllDialogs();
        if (this.controller != null) {
            this.savePlaybackState();
            this.controller.removeListener(this.playerListener);
        }
        if (this.controllerFuture != null) {
            MediaController.releaseFuture(this.controllerFuture);
        }
        super.onDestroy();
    }

    private /* synthetic */ void lambda$showPlaybackSpeedPicker$68(float[] speeds, String[] labels, DialogInterface dialog, int which) {
        this.playbackSpeed = speeds[which];
        this.getSharedPreferences(PREFS_NAME, 0).edit().putFloat(SPEED_KEY, this.playbackSpeed).apply();
        if (this.controller != null) {
            this.controller.setPlaybackParameters(new PlaybackParameters(this.playbackSpeed));
        }
        this.toast("Playback speed: " + labels[which]);
        dialog.dismiss();
    }

    private /* synthetic */ void lambda$showThemePicker$67(String[] themes, DialogInterface dialog, int which) {
        String restoredTag;
        this.savedSearchQuery = this.searchInput == null ? "" : this.searchInput.getText().toString();
        int n = this.savedSortPosition = this.sortSpinner == null ? 0 : this.sortSpinner.getSelectedItemPosition();
        if (this.libraryScrollView != null) {
            this.savedScrollY = this.libraryScrollView.getScrollY();
        }
        if ((restoredTag = MainActivity.screenTag(this.currentScreen)).isEmpty()) {
            restoredTag = "home";
        }
        String detailTitleText = this.detailTitle == null ? "" : this.detailTitle.getText().toString();
        QueueSource detailSrc = this.detailSource;
        boolean detailActions = this.detailPlayActions;
        String detailGrp = this.detailGroupMode;
        ArrayList<String> detailIds = new ArrayList<String>();
        if (detailActions) {
            for (SongInfo info : this.detailSongs) {
                if (info.item.mediaId == null) continue;
                detailIds.add(info.item.mediaId);
            }
        }
        this.themeName = themes[which];
        this.getSharedPreferences(PREFS_NAME, 0).edit().putString(THEME_KEY, this.themeName).apply();
        this.applyThemeColors();
        this.buildScreen();
        if ("detail".equals(restoredTag)) {
            this.restoreDetailState(detailTitleText, detailSrc.name(), detailActions, detailGrp, detailIds);
        } else {
            View restored = this.screenByTag(restoredTag);
            this.showScreen(restored != null ? restored : this.homeScreen);
        }
        dialog.dismiss();
        this.toast(this.themeName + " theme applied");
    }

    static {
        UPDATE_UI_HANDLER = new Handler(Looper.getMainLooper());
        activityRef = new WeakReference<MainActivity>(null);
        MUSIC_QUOTES = new String[]{"Music heals what words cannot explain.", "Where words fail, music speaks.", "Let the music take you somewhere beautiful.", "Every song holds a memory.", "Life sounds better with music.", "Music is the soundtrack of the soul.", "Some feelings are best heard, not spoken.", "Turn the noise of life into a melody.", "A good song can change your whole day.", "Music connects hearts without saying a word.", "When in doubt, let the music play.", "Find your peace between the notes.", "A melody can say what the heart cannot.", "Music makes ordinary moments unforgettable.", "Let every beat remind you to keep going.", "Sometimes one song is all you need.", "Feel the rhythm, remember the moment.", "Music is a little piece of freedom.", "Your mood has a melody. Find it.", "Headphones on, worries down.", "The right song finds you at the right time.", "Collect moments, memories, and melodies.", "A song can bring yesterday back to life.", "Breathe in the beat and let go.", "Music gives silence a beautiful voice.", "Keep calm and let the rhythm flow.", "One playlist, a thousand feelings.", "Let your heart dance to its own rhythm.", "Music turns feelings into sound.", "Every beat is a reason to feel alive."};
    }

    private static enum QueueSource {
        LIBRARY,
        FOLDER,
        ARTIST,
        ALBUM,
        PLAYLIST,
        FAVOURITES,
        RECENT,
        SEARCH;

    }

    private static class SongInfo {
        final MediaItem item;
        final String title;
        final String artist;
        final String album;
        final long albumId;
        final String titleLower;
        final String artistLower;
        final String albumLower;
        final long duration;
        final long dateAdded;
        final String identityKey;

        SongInfo(MediaItem item, String title, String artist, long duration, long dateAdded) {
            this(item, title, artist, "", 0L, duration, dateAdded, null);
        }

        SongInfo(MediaItem item, String title, String artist, String album, long albumId, long duration, long dateAdded) {
            this(item, title, artist, album, albumId, duration, dateAdded, null);
        }

        SongInfo(MediaItem item, String title, String artist, String album, long albumId, long duration, long dateAdded, String identityKey) {
            this.item = item;
            this.title = QueueUtils.textOrFallback(title, "Unknown title");
            this.artist = QueueUtils.textOrFallback(artist, "Unknown artist");
            this.album = QueueUtils.textOrFallback(album, "Unknown album");
            this.albumId = albumId;
            this.titleLower = this.title.toLowerCase(Locale.ROOT);
            this.artistLower = this.artist.toLowerCase(Locale.ROOT);
            this.albumLower = this.album.toLowerCase(Locale.ROOT);
            this.duration = duration;
            this.dateAdded = dateAdded;
            this.identityKey = identityKey == null || identityKey.isEmpty() ? SongInfo.identityFromItem(item) : identityKey;
        }

        private static String identityFromItem(MediaItem item) {
            if (item == null) {
                return "";
            }
            String mediaId = item.mediaId;
            if (mediaId == null || mediaId.isEmpty()) {
                if (item.localConfiguration == null || item.localConfiguration.uri == null) {
                    return "";
                }
                mediaId = item.localConfiguration.uri.toString();
            }
            return QueueUtils.identityFromUri(mediaId);
        }
    }

    private class WaveformSeekBar
    extends SeekBar {
        private final Paint wavePaint;
        private final int[] heights;

        WaveformSeekBar(Context context) {
            super(context);
            this.wavePaint = new Paint(1);
            this.heights = new int[]{5, 8, 6, 12, 18, 10, 22, 14, 28, 17, 34, 20, 26, 15, 38, 24, 18, 30, 42, 23, 35, 16, 28, 44, 25, 36, 19, 30, 47, 24, 38, 18, 29, 40, 22, 33, 16, 26, 36, 20, 31, 14, 24, 34, 18, 27, 12, 21, 30, 16, 25, 10, 19, 27, 13, 22, 8, 16, 24, 11, 18, 7, 13, 20};
            this.setMax(1000);
            this.setLayerType(1, null);
        }

        protected synchronized void onDraw(Canvas canvas) {
            float w = this.getWidth();
            float h = this.getHeight();
            if (w <= 0.0f || h <= 0.0f) {
                return;
            }
            float centerY = h / 2.0f;
            float left = this.getPaddingLeft() + MainActivity.this.dp(4);
            float right = w - (float)this.getPaddingRight() - (float)MainActivity.this.dp(4);
            float usable = right - left;
            if (usable <= 0.0f) {
                return;
            }
            float progressX = left + usable * (float)this.getProgress() / (float)this.getMax();
            float step = usable / (float)this.heights.length;
            float barWidth = Math.max((float)MainActivity.this.dp(2), step * 0.42f);
            this.wavePaint.setStrokeWidth(barWidth);
            this.wavePaint.setStrokeCap(Paint.Cap.ROUND);
            for (int i = 0; i < this.heights.length; ++i) {
                float x = left + (float)i * step + step / 2.0f;
                float half = (float)MainActivity.this.dp(this.heights[i]) * 0.55f;
                half = Math.min(half, h * 0.42f);
                this.wavePaint.setColor(x <= progressX ? MainActivity.this.RED : MainActivity.this.SECONDARY);
                canvas.drawLine(x, centerY - half, x, centerY + half, this.wavePaint);
            }
            this.wavePaint.setColor(MainActivity.this.RED);
            canvas.drawCircle(progressX, centerY, (float)MainActivity.this.dp(7), this.wavePaint);
        }
    }

    private final class PlayerSizer
    implements ViewTreeObserver.OnPreDrawListener {
        private final View viewport;
        private final View artworkFrame;
        private final View artCard;
        private final TextView title;
        private final TextView artist;
        private final TextView fallback;
        private final FrameLayout cover;
        private final LinearLayout controls;
        private final ImageView previous;
        private final ImageView play;
        private final ImageView next;
        private final ImageView shuffle;
        private final ImageView repeat;
        private final LinearLayout.LayoutParams coverParams;
        private final LinearLayout.LayoutParams sideControl;
        private final LinearLayout.LayoutParams mainControl;
        private final LinearLayout.LayoutParams modeControl;
        private final LinearLayout.LayoutParams repeatControl;
        private final LinearLayout.LayoutParams controlParams;
        private int lastCover = -1;
        private int lastControlWidth = -1;
        private int lastMain = -1;
        private int lastSide = -1;
        private int lastMode = -1;

        PlayerSizer(View viewport, View artworkFrame, View artCard, TextView title, TextView artist, TextView fallback, FrameLayout cover, LinearLayout controls, ImageView previous, ImageView play, ImageView next, ImageView shuffle, ImageView repeat, LinearLayout.LayoutParams coverParams, LinearLayout.LayoutParams sideControl, LinearLayout.LayoutParams mainControl, LinearLayout.LayoutParams modeControl, LinearLayout.LayoutParams repeatControl, LinearLayout.LayoutParams controlParams) {
            this.viewport = viewport;
            this.artworkFrame = artworkFrame;
            this.artCard = artCard;
            this.title = title;
            this.artist = artist;
            this.fallback = fallback;
            this.cover = cover;
            this.controls = controls;
            this.previous = previous;
            this.play = play;
            this.next = next;
            this.shuffle = shuffle;
            this.repeat = repeat;
            this.coverParams = coverParams;
            this.sideControl = sideControl;
            this.mainControl = mainControl;
            this.modeControl = modeControl;
            this.repeatControl = repeatControl;
            this.controlParams = controlParams;
        }

        public boolean onPreDraw() {
            int viewportWidth = this.viewport.getWidth();
            int artWidth = this.artworkFrame.getWidth() - this.artCard.getPaddingLeft() - this.artCard.getPaddingRight() - MainActivity.this.dp(4);
            int artHeight = this.artworkFrame.getHeight() - this.artCard.getPaddingTop() - this.artCard.getPaddingBottom() - MainActivity.this.dp(4);
            if (viewportWidth <= 0 || artWidth <= 0 || artHeight <= 0) {
                return true;
            }
            float density = MainActivity.this.getResources().getDisplayMetrics().density;
            int coverDp = this.clamp(Math.round((float)Math.min(artWidth, artHeight) / density), 136, 304);
            int widthDp = Math.max(1, Math.round((float)viewportWidth / density));
            int controlGapDp = 3;
            int controlWidthDp = this.clamp(widthDp - 38 - 4 * controlGapDp, 252, 400);
            int main = this.clamp(Math.round((float)controlWidthDp * 0.28f), 76, 104);
            int side = this.clamp(Math.round((float)controlWidthDp * 0.2f), 52, 74);
            int mode = this.clamp(Math.round((float)controlWidthDp * 0.15f), 42, 58);
            if (coverDp == this.lastCover && controlWidthDp == this.lastControlWidth && main == this.lastMain && side == this.lastSide && mode == this.lastMode) {
                return true;
            }
            this.coverParams.width = MainActivity.this.dp(coverDp);
            this.coverParams.height = MainActivity.this.dp(coverDp);
            this.cover.setLayoutParams((ViewGroup.LayoutParams)this.coverParams);
            this.fallback.setTextSize(Math.max(56.0f, (float)coverDp / 3.2f));
            int sideHeight = Math.round((float)side * 1.08f);
            int modeHeight = Math.round((float)mode * 1.12f);
            this.sideControl.width = MainActivity.this.dp(side);
            this.sideControl.height = MainActivity.this.dp(sideHeight);
            this.mainControl.width = MainActivity.this.dp(main);
            this.mainControl.height = MainActivity.this.dp(main);
            this.modeControl.width = MainActivity.this.dp(mode);
            this.modeControl.height = MainActivity.this.dp(modeHeight);
            this.repeatControl.width = MainActivity.this.dp(mode);
            this.repeatControl.height = MainActivity.this.dp(modeHeight);
            this.previous.setLayoutParams((ViewGroup.LayoutParams)new LinearLayout.LayoutParams(this.sideControl));
            this.next.setLayoutParams((ViewGroup.LayoutParams)new LinearLayout.LayoutParams(this.sideControl));
            this.play.setLayoutParams((ViewGroup.LayoutParams)new LinearLayout.LayoutParams(this.mainControl));
            this.shuffle.setLayoutParams((ViewGroup.LayoutParams)new LinearLayout.LayoutParams(this.modeControl));
            this.repeat.setLayoutParams((ViewGroup.LayoutParams)new LinearLayout.LayoutParams(this.repeatControl));
            int sidePad = MainActivity.this.dp(Math.max(10, side / 5));
            int mainPad = MainActivity.this.dp(Math.max(10, main / 7));
            int modePad = MainActivity.this.dp(Math.max(6, mode / 6));
            this.previous.setPadding(sidePad, sidePad, sidePad, sidePad);
            this.next.setPadding(sidePad, sidePad, sidePad, sidePad);
            this.play.setPadding(mainPad, mainPad, mainPad, mainPad);
            this.shuffle.setPadding(modePad, modePad, modePad, modePad);
            this.repeat.setPadding(modePad, modePad, modePad, modePad);
            this.controlParams.height = MainActivity.this.dp(main + 12);
            this.controls.setLayoutParams((ViewGroup.LayoutParams)this.controlParams);
            this.title.setTextSize(Math.max(21.0f, Math.min(24.0f, (float)controlWidthDp / 16.0f)));
            this.artist.setTextSize(Math.max(13.0f, Math.min(16.0f, (float)controlWidthDp / 24.0f)));
            this.lastCover = coverDp;
            this.lastControlWidth = controlWidthDp;
            this.lastMain = main;
            this.lastSide = side;
            this.lastMode = mode;
            return true;
        }

        private int clamp(int value, int min, int max) {
            return Math.max(min, Math.min(max, value));
        }
    }

    private static class UpdateInfo {
        final String version;
        final String notes;
        final String apkUrl;
        final String checksumUrl;
        final String sha256;

        UpdateInfo(String version, String notes, String apkUrl, String checksumUrl, String sha256) {
            this.version = version;
            this.notes = notes;
            this.apkUrl = apkUrl;
            this.checksumUrl = checksumUrl;
            this.sha256 = sha256;
        }
    }

    private static class ReleaseAsset {
        final String name;
        final String url;

        ReleaseAsset(String name, String url) {
            this.name = name;
            this.url = url;
        }
    }

    private static class UpdateDownloadState {
        final UpdateInfo info;
        final File finalFile;
        final File partFile;
        volatile int progress = -1;
        volatile long totalBytes = -1L;
        volatile String error;
        volatile boolean cancelled = false;
        volatile boolean finished = false;
        volatile boolean resultHandled = false;
        volatile HttpURLConnection connection;

        UpdateDownloadState(UpdateInfo info, File finalFile, File partFile) {
            this.info = info;
            this.finalFile = finalFile;
            this.partFile = partFile;
        }
    }

    private static class FolderScanStats {
        int failedDocuments;
        boolean depthExceeded;

        private FolderScanStats() {
        }
    }

    private static class MediaLibraryScan {
        final ArrayList<SongInfo> songs = new ArrayList();
        final ArrayList<String> fingerprintRecords = new ArrayList();
        String signature = "";
        String error;

        private MediaLibraryScan() {
        }
    }

    private static class ArtworkContext {
        final String key;
        final Uri mediaUri;
        final long albumId;
        final String album;
        final String artist;

        ArtworkContext(String key, Uri mediaUri, long albumId, String album, String artist) {
            this.key = key == null ? "" : key;
            this.mediaUri = mediaUri;
            this.albumId = albumId;
            this.album = album == null ? "" : album;
            this.artist = artist == null ? "" : artist;
        }
    }

    private static class AlbumIdentity {
        final long albumId;
        final String album;
        final String artist;

        AlbumIdentity(long albumId, String album, String artist) {
            this.albumId = albumId;
            this.album = album == null ? "" : album;
            this.artist = artist == null ? "" : artist;
        }
    }
}
