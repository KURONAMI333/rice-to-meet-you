package com.kuronami.ricetomeetyou.work;

import java.util.List;

import com.kuronami.ricetomeetyou.skillcheck.CheckOutcome;

/**
 * サーバーが知っている情報だけで、手作業の完了申告があり得るかを検査する。
 *
 * <p>サーバーは開始時に針の数と配置を作って送っており、開始時刻も覚えている。正直なクライアントは
 * 針の数だけ結果を返し、全針を終えるまでに {@link #shortestWaitMillis} の下限以上の時間がかかる。
 * サーバーの時計はクライアントの時計より必ず後（開始はパケット送信の前）なので、この下限を下回る
 * 申告は物理的にあり得ない。通信の遅れは経過時間を増やす方向にしか効かないが、針表示の組み立ての
 * 遅れを見込んで {@link #TOLERANCE_MILLIS} だけ緩める。
 *
 * <p>これで防げるのは「針を待たずに・数と合わない結果を送る」改造。待ち時間を守って全部 GREAT を
 * 送る改造は防げない（結果そのものはサーバーが再計算していない）。
 */
public final class WorkSubmissionCheck {

    /** クライアントの針表示からサーバー着信までの遅れを見込む許容幅。 */
    public static final long TOLERANCE_MILLIS = 250L;

    /** GREAT 1回で進む割合。クライアント側の前進もこの1定数を使う（サーバーと食い違うと正直な申告が弾かれる）。 */
    public static final float GREAT_ADVANCE_FRACTION = 0.02F;

    private WorkSubmissionCheck() {
    }

    public static long shortestWaitMillis(int needleCount, long totalMillis) {
        if (needleCount <= 0) {
            return 0L;
        }
        long base = Math.max(400L * needleCount, Math.round(Math.max(1L, totalMillis) * 0.35D));
        return Math.max(0L, base - TOLERANCE_MILLIS);
    }

    public static boolean plausible(int needleCount, long totalMillis, long startedMillis,
                                    List<CheckOutcome> outcomes, long nowMillis) {
        if (outcomes == null || outcomes.size() != needleCount) {
            return false;
        }
        for (CheckOutcome outcome : outcomes) {
            if (outcome == null) {
                return false;
            }
        }
        if (needleCount <= 0) {
            return true;
        }
        return nowMillis - startedMillis >= shortestWaitMillis(needleCount, totalMillis);
    }
}
