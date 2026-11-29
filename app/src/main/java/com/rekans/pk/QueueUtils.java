/*
 * Decompiled with CFR 0.152.
 */
package com.rekans.pk;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public final class QueueUtils {
    private QueueUtils() {
    }

    public static ArrayList<String> selectedFirst(List<String> source, String selectedId) {
        ArrayList<String> unique = QueueUtils.dedupe(source);
        int index = QueueUtils.indexOf(unique, selectedId);
        if (index <= 0) {
            return unique;
        }
        ArrayList<String> ordered = new ArrayList<String>(unique.subList(index, unique.size()));
        ordered.addAll(unique.subList(0, index));
        return ordered;
    }

    public static ArrayList<String> dedupe(List<String> ids) {
        LinkedHashSet<String> unique = new LinkedHashSet<String>();
        if (ids != null) {
            for (String id : ids) {
                if (id == null || id.isEmpty()) continue;
                unique.add(id);
            }
        }
        return new ArrayList<String>(unique);
    }

    public static int indexOf(List<String> ids, String id) {
        if (ids == null || id == null) {
            return -1;
        }
        for (int i = 0; i < ids.size(); ++i) {
            if (!id.equals(ids.get(i))) continue;
            return i;
        }
        return -1;
    }

    public static String serializeIds(List<String> ids) {
        StringBuilder data = new StringBuilder();
        for (String id : QueueUtils.dedupe(ids)) {
            if (id.contains("\n")) continue;
            if (data.length() > 0) {
                data.append('\n');
            }
            data.append(id);
        }
        return data.toString();
    }

    public static ArrayList<String> deserializeIds(String data) {
        ArrayList<String> ids = new ArrayList<String>();
        if (data == null || data.isEmpty()) {
            return ids;
        }
        for (String line : data.split("\\n", -1)) {
            if (line.isEmpty()) continue;
            ids.add(line);
        }
        return ids;
    }

    public static String normalizeRecordSeparators(String data) {
        if (data == null) {
            return "";
        }
        return data.replace("\\n", "\n");
    }

    public static ArrayList<String> parseRecords(String data) {
        ArrayList<String> records = new ArrayList<String>();
        String normalized = QueueUtils.normalizeRecordSeparators(data);
        if (normalized.isEmpty()) {
            return records;
        }
        for (String line : normalized.split("\\n", -1)) {
            if (line.isEmpty()) continue;
            records.add(line);
        }
        return records;
    }

    public static RestoredQueue restoreQueue(List<String> savedIds, Set<String> availableIds, int savedIndex) {
        ArrayList<String> kept = new ArrayList<String>();
        int keptBeforeIndex = 0;
        int skipped = 0;
        if (savedIds != null) {
            for (int i = 0; i < savedIds.size(); ++i) {
                String id = savedIds.get(i);
                if (id == null || id.isEmpty() || availableIds == null || !availableIds.contains(id)) {
                    ++skipped;
                    continue;
                }
                if (i < savedIndex) {
                    ++keptBeforeIndex;
                }
                kept.add(id);
            }
        }
        int index = kept.isEmpty() ? 0 : Math.min(keptBeforeIndex, kept.size() - 1);
        return new RestoredQueue(kept, index, skipped);
    }

    public static String normalizeVolume(String volume) {
        if (volume == null || volume.trim().isEmpty()) {
            return "unknown";
        }
        String value = volume.trim().toLowerCase(Locale.ROOT);
        if ("external".equals(value) || "external_primary".equals(value)) {
            return "primary";
        }
        return value;
    }

    public static String canonicalPath(String relativePath, String displayName) {
        String path = relativePath == null ? "" : relativePath.trim().replace('\\', '/');
        String name = displayName == null ? "" : displayName.trim().replace('\\', '/');
        path = path.replaceFirst("^/storage/emulated/[^/]+/", "");
        path = path.replaceFirst("^/storage/[^/]+/", "");
        path = path.replaceFirst("^(/mnt)?/sdcard/", "");
        path = path.toLowerCase(Locale.ROOT);
        name = name.toLowerCase(Locale.ROOT);
        while (path.startsWith("/")) {
            path = path.substring(1);
        }
        while (path.endsWith("/")) {
            path = path.substring(0, path.length() - 1);
        }
        if (!name.isEmpty()) {
            while (name.startsWith("/")) {
                name = name.substring(1);
            }
            if (path.isEmpty()) {
                path = name;
            } else if (!path.equals(name) && !path.endsWith("/" + name)) {
                path = path + "/" + name;
            }
        }
        return path;
    }

    public static boolean isDuplicateMediaRecord(MediaRecord record, Set<String> seenIds, Set<String> seenPaths) {
        boolean duplicate;
        if (record == null) {
            return true;
        }
        String idKey = record.idKey();
        String pathKey = record.pathKey();
        boolean hasId = record.mediaId > 0L;
        boolean hasPath = !pathKey.endsWith("path=");
        boolean bl = duplicate = hasId && seenIds.contains(idKey);
        if (hasPath && seenPaths.contains(pathKey)) {
            duplicate = true;
        }
        if (!duplicate) {
            if (hasId) {
                seenIds.add(idKey);
            }
            if (hasPath) {
                seenPaths.add(pathKey);
            }
        }
        return duplicate;
    }

    public static ArrayList<MediaRecord> dedupeMediaRecords(List<MediaRecord> records) {
        ArrayList<MediaRecord> kept = new ArrayList<MediaRecord>();
        HashSet<String> ids = new HashSet<String>();
        HashSet<String> paths = new HashSet<String>();
        if (records == null) {
            return kept;
        }
        for (MediaRecord record : records) {
            if (QueueUtils.isDuplicateMediaRecord(record, ids, paths)) continue;
            kept.add(record);
        }
        return kept;
    }

    public static String documentIdentity(String treeUri, String documentId, String relativePath) {
        return "saf|" + (treeUri == null ? "" : treeUri) + "|id=" + (documentId == null ? "" : documentId) + "|path=" + QueueUtils.canonicalPath(relativePath, "");
    }

    public static ArrayList<String> dedupeKeys(List<String> keys) {
        ArrayList<String> kept = new ArrayList<String>();
        LinkedHashSet<String> seen = new LinkedHashSet<String>();
        if (keys == null) {
            return kept;
        }
        for (String key : keys) {
            if (key == null || key.isEmpty() || !seen.add(key)) continue;
            kept.add(key);
        }
        return kept;
    }

    public static String identityFromUri(String uriText) {
        if (uriText == null || uriText.trim().isEmpty()) {
            return "";
        }
        String value = uriText.trim();
        String volume = "unknown";
        long mediaId = -1L;
        int authorityEnd = value.indexOf(47, value.indexOf("://") + 3);
        if (authorityEnd >= 0 && authorityEnd + 1 < value.length()) {
            String last;
            String[] segments = value.substring(authorityEnd + 1).split("/");
            if (segments.length > 0) {
                volume = segments[0];
            }
            if ((last = segments[segments.length - 1]).matches("\\d+")) {
                try {
                    mediaId = Long.parseLong(last);
                }
                catch (NumberFormatException ignored) {
                    mediaId = -1L;
                }
            }
        }
        if (mediaId >= 0L) {
            return QueueUtils.normalizeVolume(volume) + "|id=" + mediaId + "|path=";
        }
        return "uri|" + value.toLowerCase(Locale.ROOT);
    }

    public static String textOrFallback(String value, String fallback) {
        if (value == null) {
            return fallback;
        }
        String trimmed = value.trim();
        if (trimmed.isEmpty() || "<unknown>".equalsIgnoreCase(trimmed)) {
            return fallback;
        }
        return trimmed;
    }

    public static boolean shouldUseLegacyCache(boolean v2KeyPresent, String v2Data) {
        return !v2KeyPresent && (v2Data == null || v2Data.isEmpty());
    }

    public static String fingerprintRecords(List<String> records) {
        ArrayList<String> sorted = new ArrayList<String>();
        if (records != null) {
            for (String string : records) {
                if (string == null) continue;
                sorted.add(string);
            }
        }
        Collections.sort(sorted);
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            for (String string : sorted) {
                digest.update(string.getBytes(StandardCharsets.UTF_8));
                digest.update((byte)10);
            }
            StringBuilder stringBuilder = new StringBuilder("v3|");
            for (byte value : digest.digest()) {
                stringBuilder.append(String.format(Locale.ROOT, "%02x", value));
            }
            return stringBuilder.toString();
        }
        catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is unavailable", e);
        }
    }

    public static final class RestoredQueue {
        public final ArrayList<String> ids;
        public final int index;
        public final int skipped;

        RestoredQueue(ArrayList<String> ids, int index, int skipped) {
            this.ids = ids;
            this.index = index;
            this.skipped = skipped;
        }
    }

    public static final class MediaRecord {
        public final String volume;
        public final long mediaId;
        public final String relativePath;
        public final String displayName;
        public final String title;

        public MediaRecord(String volume, long mediaId, String relativePath, String displayName, String title) {
            this.volume = volume;
            this.mediaId = mediaId;
            this.relativePath = relativePath;
            this.displayName = displayName;
            this.title = title;
        }

        public String idKey() {
            return QueueUtils.normalizeVolume(this.volume) + "|id=" + this.mediaId;
        }

        public String pathKey() {
            String path = QueueUtils.canonicalPath(this.relativePath, this.displayName);
            return QueueUtils.normalizeVolume(this.volume) + "|path=" + path;
        }

        public String identityKey() {
            if (this.mediaId > 0L) {
                return this.idKey() + "|path=" + QueueUtils.canonicalPath(this.relativePath, this.displayName);
            }
            return this.pathKey();
        }
    }
}
