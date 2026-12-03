package com.loopers.support.time;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

/** API 응답 시각 형식: 2026-12-01T09:00:00+09:00 */
public final class Times {

    public static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");
    private static final DateTimeFormatter ISO = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssXXX");

    private Times() {
    }

    public static String iso(ZonedDateTime t) {
        return t == null ? null : t.withZoneSameInstant(SEOUL).format(ISO);
    }

    public static String iso(Instant t) {
        return t == null ? null : ZonedDateTime.ofInstant(t, SEOUL).format(ISO);
    }
}
