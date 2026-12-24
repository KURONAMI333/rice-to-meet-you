package com.kuronami.ricetomeetyou.skillcheck;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.kuronami.ricetomeetyou.work.HandWorkType;

/**
 * 調理工程ごとに操作体験が異なる和風「調理プレート」ミニゲームの純Java状態機械。
 *
 * <p>特徴:
 * <ul>
 *   <li>ミスしても進捗は巻き戻らず、そのまま次の工程へ進む（評価のみ品質へ反映）。</li>
 *   <li>7種の手作業 {@link HandWorkType} を5つの手触りモード（挟み込み・リズム刻み・往復止め・押し離し・速度維持）へ割り当てる。</li>
 *   <li>最終的な結果リスト長はサーバーが開始時に決めた {@code stepCount} と常に一致する。</li>
 * </ul>
 */
public final class CookingPlateGame {

    public enum Mode {
        /** GRIP（握る・巻く・型抜き）: 左右から寄る2本の朱マーカーが中央で重なる瞬間に押す。 */
        PINCH,
        /** CUT / POUND（切る・搗く）: 流れるカーソルが並んだ目印を通過するリズムで押す。 */
        RHYTHM,
        /** TURN / MIX（返す・混ぜる）: 往復するカーソルを金帯の中で止める。 */
        SWEEP,
        /** LIFT（揚げる・引き上げる）: 押し続けて火/油ゲージを上げ、金帯の中で離す。 */
        HOLD_RELEASE,
        /** SPIN（回す・削る・挽く）: 連打で回転速度を適正帯へ保ち、区切りごとに判定。 */
        SPEED_KEEP
    }

    private static final float MAX_DT_SECONDS = 0.10F;
    private static final float STEP_COOLDOWN_SECONDS = 0.18F;

    // PINCH
    private static final float PINCH_SPEED = 0.48F;
    private static final float PINCH_MISS_LIMIT = 0.64F;
    private static final float PINCH_ZONE_HALF = 0.130F;
    private static final float PINCH_GREAT_HALF = 0.055F;

    // RHYTHM
    private static final float RHYTHM_GREAT_HALF = 0.050F;
    private static final float RHYTHM_GOOD_HALF = 0.115F;

    // SWEEP
    private static final float SWEEP_SPEED = 0.85F;
    private static final float SWEEP_ZONE_HALF = 0.135F;
    private static final float SWEEP_GREAT_HALF = 0.055F;
    private static final float SWEEP_TIMEOUT_SECONDS = 4.50F;

    // HOLD_RELEASE
    private static final float HOLD_RISE_SPEED = 0.78F;
    private static final float HOLD_DECAY_SPEED = 0.45F;
    private static final float HOLD_ARM_THRESHOLD = 0.06F;
    private static final float HOLD_ZONE_HALF = 0.125F;
    private static final float HOLD_GREAT_HALF = 0.050F;
    private static final float HOLD_TIMEOUT_SECONDS = 5.00F;

    // SPEED_KEEP
    private static final float SPIN_INITIAL_SPEED = 0.28F;
    private static final float SPIN_PUMP_BOOST = 0.16F;
    private static final float SPIN_DECAY_PER_SEC = 0.34F;
    private static final float SPIN_ZONE_CENTER = 0.62F;
    private static final float SPIN_ZONE_HALF = 0.170F;
    private static final float SPIN_GREAT_HALF = 0.080F;

    private final HandWorkType workType;
    private final Mode mode;
    private final int stepCount;
    private final Random random;
    private final List<CheckOutcome> outcomes = new ArrayList<>();
    private final List<Float> markers;
    private final float rhythmSpeed;
    private final float spinCheckpointDuration;

    private float cursorPos;
    private float sweepDir = 1.0F;
    private float zoneCenter = 0.5F;
    private float zoneHalfWidth = 0.13F;
    private float greatHalfWidth = 0.055F;
    private boolean holding;
    private boolean holdArmed;
    private float stepCooldown;
    private float stepElapsed;
    private float visualProgress;

    private CheckOutcome lastOutcome;
    private float lastHitAgeSeconds = 999.0F;
    private int greatStreak;
    private int stepEventCount;

    public CookingPlateGame(HandWorkType type, int stepCount, long totalMillis, Random random) {
        this.workType = type != null ? type : HandWorkType.GRIP;
        this.mode = modeFor(this.workType);
        this.stepCount = Math.max(1, stepCount);
        this.random = random != null ? random : new Random();

        if (this.mode == Mode.RHYTHM) {
            this.markers = generateRhythmMarkers(this.stepCount, this.random);
            float targetSec = Math.max(1.8F, (totalMillis / 1000.0F) * 0.85F);
            float durationSec = Math.max(this.stepCount * 0.95F, Math.min(4.6F, targetSec));
            this.rhythmSpeed = 1.0F / durationSec;
            this.spinCheckpointDuration = 1.0F;
            this.cursorPos = 0.0F;
            this.zoneCenter = this.markers.get(0);
            this.zoneHalfWidth = RHYTHM_GOOD_HALF;
            this.greatHalfWidth = RHYTHM_GREAT_HALF;
        } else if (this.mode == Mode.PINCH) {
            this.markers = List.of();
            this.rhythmSpeed = 0.0F;
            this.spinCheckpointDuration = 1.0F;
            this.cursorPos = 0.0F;
            this.zoneCenter = 0.5F;
            this.zoneHalfWidth = PINCH_ZONE_HALF;
            this.greatHalfWidth = PINCH_GREAT_HALF;
        } else if (this.mode == Mode.SWEEP) {
            this.markers = List.of();
            this.rhythmSpeed = 0.0F;
            this.spinCheckpointDuration = 1.0F;
            this.cursorPos = 0.08F;
            this.sweepDir = 1.0F;
            this.zoneCenter = nextSweepZoneCenter(-1.0F);
            this.zoneHalfWidth = SWEEP_ZONE_HALF;
            this.greatHalfWidth = SWEEP_GREAT_HALF;
        } else if (this.mode == Mode.HOLD_RELEASE) {
            this.markers = List.of();
            this.rhythmSpeed = 0.0F;
            this.spinCheckpointDuration = 1.0F;
            this.cursorPos = 0.0F;
            this.zoneCenter = nextHoldZoneCenter();
            this.zoneHalfWidth = HOLD_ZONE_HALF;
            this.greatHalfWidth = HOLD_GREAT_HALF;
        } else {
            // SPEED_KEEP
            this.markers = List.of();
            this.rhythmSpeed = 0.0F;
            float totalSec = Math.max(1.0F, totalMillis / 1000.0F);
            this.spinCheckpointDuration = Math.max(0.85F, Math.min(1.55F, (totalSec * 0.92F) / this.stepCount));
            this.cursorPos = SPIN_INITIAL_SPEED;
            this.zoneCenter = SPIN_ZONE_CENTER;
            this.zoneHalfWidth = SPIN_ZONE_HALF;
            this.greatHalfWidth = SPIN_GREAT_HALF;
        }
    }

    public static Mode modeFor(HandWorkType type) {
        if (type == null) {
            return Mode.PINCH;
        }
        return switch (type) {
            case GRIP -> Mode.PINCH;
            case CUT, POUND -> Mode.RHYTHM;
            case TURN, MIX -> Mode.SWEEP;
            case LIFT -> Mode.HOLD_RELEASE;
            case SPIN -> Mode.SPEED_KEEP;
        };
    }

    public HandWorkType workType() {
        return this.workType;
    }

    public Mode mode() {
        return this.mode;
    }

    public int stepCount() {
        return this.stepCount;
    }

    public int completedSteps() {
        return this.outcomes.size();
    }

    public List<CheckOutcome> outcomes() {
        return List.copyOf(this.outcomes);
    }

    public List<CheckOutcome> finalOutcomesForServer() {
        List<CheckOutcome> result = new ArrayList<>(this.stepCount);
        for (int i = 0; i < this.stepCount; i++) {
            result.add(i < this.outcomes.size() ? this.outcomes.get(i) : CheckOutcome.MISS);
        }
        return List.copyOf(result);
    }

    public boolean isFinished() {
        return this.outcomes.size() >= this.stepCount;
    }

    public boolean isHolding() {
        return this.holding;
    }

    public float cursorPos() {
        return this.cursorPos;
    }

    public float zoneCenter() {
        return this.zoneCenter;
    }

    public float zoneHalfWidth() {
        return this.zoneHalfWidth;
    }

    public float greatHalfWidth() {
        return this.greatHalfWidth;
    }

    public List<Float> markers() {
        return this.markers;
    }

    public float visualProgress() {
        return this.visualProgress;
    }

    public CheckOutcome lastOutcome() {
        return this.lastOutcome;
    }

    public float lastHitAgeSeconds() {
        return this.lastHitAgeSeconds;
    }

    public int greatStreak() {
        return this.greatStreak;
    }

    public int stepEventCount() {
        return this.stepEventCount;
    }

    public float stepTimerFraction() {
        if (this.mode != Mode.SPEED_KEEP || this.spinCheckpointDuration <= 0.0F) {
            return 0.0F;
        }
        return clamp01(this.stepElapsed / this.spinCheckpointDuration);
    }

    public void tick(float dtSeconds) {
        if (Float.isNaN(dtSeconds) || Float.isInfinite(dtSeconds) || dtSeconds <= 0.0F) {
            return;
        }
        float dt = Math.min(MAX_DT_SECONDS, dtSeconds);
        if (this.lastOutcome != null) {
            this.lastHitAgeSeconds = Math.min(999.0F, this.lastHitAgeSeconds + dt);
        }
        if (isFinished()) {
            this.visualProgress = 1.0F;
            return;
        }
        if (this.stepCooldown > 0.0F) {
            this.stepCooldown = Math.max(0.0F, this.stepCooldown - dt);
            updateVisualProgress();
            return;
        }

        this.stepElapsed += dt;
        switch (this.mode) {
            case PINCH -> tickPinch(dt);
            case RHYTHM -> tickRhythm(dt);
            case SWEEP -> tickSweep(dt);
            case HOLD_RELEASE -> tickHoldRelease(dt);
            case SPEED_KEEP -> tickSpeedKeep(dt);
        }
        updateVisualProgress();
    }

    public void onPress() {
        if (isFinished()) {
            return;
        }
        if (this.mode == Mode.SPEED_KEEP) {
            this.cursorPos = Math.min(1.0F, this.cursorPos + SPIN_PUMP_BOOST);
            return;
        }
        if (this.mode == Mode.HOLD_RELEASE) {
            this.holding = true;
            return;
        }
        if (this.stepCooldown > 0.0F) {
            return;
        }
        switch (this.mode) {
            case PINCH -> {
                CheckOutcome out = gradeDistance(Math.abs(0.5F - this.cursorPos), PINCH_GREAT_HALF, PINCH_ZONE_HALF);
                recordStep(out);
                prepareNextPinch();
            }
            case RHYTHM -> {
                int idx = this.outcomes.size();
                if (idx < this.markers.size()) {
                    float target = this.markers.get(idx);
                    CheckOutcome out = gradeDistance(Math.abs(this.cursorPos - target),
                            RHYTHM_GREAT_HALF, RHYTHM_GOOD_HALF);
                    recordStep(out);
                    advanceRhythmZone();
                }
            }
            case SWEEP -> {
                CheckOutcome out = gradeDistance(Math.abs(this.cursorPos - this.zoneCenter),
                        SWEEP_GREAT_HALF, SWEEP_ZONE_HALF);
                recordStep(out);
                prepareNextSweep();
            }
            case HOLD_RELEASE -> {
                this.holding = true;
            }
            case SPEED_KEEP -> {
                // handled above
            }
        }
        updateVisualProgress();
    }

    public void onRelease() {
        if (this.mode != Mode.HOLD_RELEASE) {
            return;
        }
        boolean wasHolding = this.holding;
        this.holding = false;
        if (!wasHolding || isFinished() || this.stepCooldown > 0.0F || !this.holdArmed) {
            return;
        }
        CheckOutcome out = gradeDistance(Math.abs(this.cursorPos - this.zoneCenter),
                HOLD_GREAT_HALF, HOLD_ZONE_HALF);
        recordStep(out);
        prepareNextHold();
        updateVisualProgress();
    }

    private void tickPinch(float dt) {
        this.cursorPos += PINCH_SPEED * dt;
        if (this.cursorPos >= PINCH_MISS_LIMIT) {
            recordStep(CheckOutcome.MISS);
            prepareNextPinch();
        }
    }

    private void tickRhythm(float dt) {
        this.cursorPos = Math.min(1.0F, this.cursorPos + this.rhythmSpeed * dt);
        while (!isFinished()) {
            int idx = this.outcomes.size();
            float target = this.markers.get(idx);
            if (this.cursorPos > target + RHYTHM_GOOD_HALF) {
                recordStep(CheckOutcome.MISS);
                advanceRhythmZone();
            } else {
                break;
            }
        }
        if (this.cursorPos >= 1.0F) {
            while (!isFinished()) {
                recordStep(CheckOutcome.MISS);
            }
        }
    }

    private void tickSweep(float dt) {
        this.cursorPos += this.sweepDir * SWEEP_SPEED * dt;
        if (this.cursorPos >= 1.0F) {
            this.cursorPos = 1.0F - (this.cursorPos - 1.0F);
            this.sweepDir = -1.0F;
        } else if (this.cursorPos <= 0.0F) {
            this.cursorPos = -this.cursorPos;
            this.sweepDir = 1.0F;
        }
        this.cursorPos = clamp01(this.cursorPos);
        if (this.stepElapsed >= SWEEP_TIMEOUT_SECONDS) {
            recordStep(CheckOutcome.MISS);
            prepareNextSweep();
        }
    }

    private void tickHoldRelease(float dt) {
        if (this.holding) {
            this.cursorPos = Math.min(1.0F, this.cursorPos + HOLD_RISE_SPEED * dt);
            if (this.cursorPos >= HOLD_ARM_THRESHOLD) {
                this.holdArmed = true;
            }
            if (this.cursorPos >= 1.0F) {
                this.holding = false;
                recordStep(CheckOutcome.MISS);
                prepareNextHold();
                return;
            }
        } else if (this.cursorPos > 0.0F) {
            this.cursorPos = Math.max(0.0F, this.cursorPos - HOLD_DECAY_SPEED * dt);
        }
        if (this.stepElapsed >= HOLD_TIMEOUT_SECONDS) {
            this.holding = false;
            recordStep(CheckOutcome.MISS);
            prepareNextHold();
        }
    }

    private void tickSpeedKeep(float dt) {
        this.cursorPos = Math.max(0.0F, this.cursorPos - SPIN_DECAY_PER_SEC * dt);
        if (this.stepElapsed >= this.spinCheckpointDuration) {
            this.stepElapsed -= this.spinCheckpointDuration;
            CheckOutcome out = gradeDistance(Math.abs(this.cursorPos - SPIN_ZONE_CENTER),
                    SPIN_GREAT_HALF, SPIN_ZONE_HALF);
            recordStep(out);
        }
    }

    private void recordStep(CheckOutcome outcome) {
        this.outcomes.add(outcome);
        this.lastOutcome = outcome;
        this.lastHitAgeSeconds = 0.0F;
        this.stepEventCount++;
        if (outcome == CheckOutcome.GREAT) {
            this.greatStreak++;
        } else {
            this.greatStreak = 0;
        }
    }

    private void prepareNextPinch() {
        this.stepElapsed = 0.0F;
        if (!isFinished()) {
            this.cursorPos = 0.0F;
            this.stepCooldown = STEP_COOLDOWN_SECONDS;
        }
    }

    private void advanceRhythmZone() {
        int next = this.outcomes.size();
        if (next < this.markers.size()) {
            this.zoneCenter = this.markers.get(next);
        }
    }

    private void prepareNextSweep() {
        this.stepElapsed = 0.0F;
        if (!isFinished()) {
            this.zoneCenter = nextSweepZoneCenter(this.zoneCenter);
            this.stepCooldown = STEP_COOLDOWN_SECONDS;
        }
    }

    private void prepareNextHold() {
        this.stepElapsed = 0.0F;
        this.holding = false;
        this.holdArmed = false;
        if (!isFinished()) {
            this.cursorPos = 0.0F;
            this.zoneCenter = nextHoldZoneCenter();
            this.stepCooldown = STEP_COOLDOWN_SECONDS;
        }
    }

    private float nextSweepZoneCenter(float previous) {
        for (int attempt = 0; attempt < 8; attempt++) {
            float candidate = 0.25F + this.random.nextFloat() * 0.50F;
            if (previous < 0.0F || Math.abs(candidate - previous) >= 0.18F) {
                return candidate;
            }
        }
        return previous < 0.5F ? 0.70F : 0.30F;
    }

    private float nextHoldZoneCenter() {
        return 0.58F + this.random.nextFloat() * 0.20F;
    }

    private void updateVisualProgress() {
        float target;
        if (isFinished()) {
            target = 1.0F;
        } else if (this.mode == Mode.RHYTHM) {
            target = clamp01(this.cursorPos);
        } else {
            float stepFrac = switch (this.mode) {
                case PINCH -> clamp01(this.cursorPos / 0.5F);
                case SWEEP -> clamp01(this.stepElapsed / 1.4F);
                case HOLD_RELEASE -> clamp01(this.cursorPos);
                case SPEED_KEEP -> stepTimerFraction();
                case RHYTHM -> 0.0F;
            };
            target = clamp01((this.outcomes.size() + stepFrac * 0.92F) / (float) this.stepCount);
        }
        if (target > this.visualProgress) {
            this.visualProgress = target;
        }
    }

    private static CheckOutcome gradeDistance(float dist, float greatHalf, float goodHalf) {
        if (dist <= greatHalf) {
            return CheckOutcome.GREAT;
        }
        if (dist <= goodHalf) {
            return CheckOutcome.GOOD;
        }
        return CheckOutcome.MISS;
    }

    private static List<Float> generateRhythmMarkers(int count, Random random) {
        if (count <= 1) {
            return List.of(0.42F + random.nextFloat() * 0.26F);
        }
        float min = 0.22F;
        float max = 0.88F;
        float band = (max - min) / count;
        List<Float> list = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            float lo = min + band * i + band * 0.25F;
            float hi = min + band * i + band * 0.75F;
            list.add(lo + random.nextFloat() * (hi - lo));
        }
        return List.copyOf(list);
    }

    private static float clamp01(float value) {
        return Math.max(0.0F, Math.min(1.0F, value));
    }
}
