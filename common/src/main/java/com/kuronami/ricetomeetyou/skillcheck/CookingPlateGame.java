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
 *   <li>7種の手作業 {@link HandWorkType} を5つの手触りモードへ重み付き抽選で割り当てる（{@link #pickMode}）。</li>
 *   <li>各モードは当たり幅・速度・パターンが毎回変わる。特にリズムは逆走や変拍子を混ぜる。</li>
 *   <li>最終的な結果リスト長はサーバーが開始時に決めた {@code stepCount} と常に一致する。</li>
 * </ul>
 */
public final class CookingPlateGame {

    public enum Mode {
        /** 両側から寄る2本の朱マーカーが中央で重なる瞬間に押す。 */
        PINCH,
        /** 流れるカーソルが並んだ目印を通過するリズムで押す。 */
        RHYTHM,
        /** 振り子のように往復するカーソルを金帯の中で止める。 */
        SWEEP,
        /** 押し続けてゲージを上げ、揺れる金帯の中で離す。 */
        HOLD_RELEASE,
        /** 連打で回転速度を動く適正帯へ保ち、区切りごとに判定。 */
        SPEED_KEEP
    }

    /** SPEED_KEEP の適正帯が描く軌道。 */
    public enum SpinPath {
        WAVE,
        DRIFT,
        FLIP
    }

    private static final float MAX_DT_SECONDS = 0.10F;
    private static final float STEP_COOLDOWN_SECONDS = 0.08F;
    private static final float SWEEP_STEP_COOLDOWN_SECONDS = 0.06F;
    private static final float STEP_ACCEL_PER_STEP = 0.12F;
    private static final float MISS_SHAKE_SECONDS = 0.28F;
    private static final float GREAT_FLASH_SECONDS = 0.22F;

    // PINCH
    private static final float PINCH_MISS_LIMIT = 0.64F;
    private static final float PINCH_ZONE_HALF = 0.075F;
    private static final float PINCH_GREAT_HALF = 0.030F;
    private static final float PINCH_BASE_DURATION_SECONDS = 1.15F;
    private static final float PINCH_SPEED_MIN = 0.90F;
    private static final float PINCH_SPEED_SPAN = 0.28F;

    // RHYTHM
    private static final float RHYTHM_GREAT_HALF = 0.032F;
    private static final float RHYTHM_GOOD_HALF = 0.080F;
    private static final float RHYTHM_MIN_DURATION_SECONDS = 1.90F;
    private static final float RHYTHM_DURATION_SPAN_SECONDS = 0.80F;

    // SWEEP
    private static final float SWEEP_ZONE_HALF = 0.085F;
    private static final float SWEEP_GREAT_HALF = 0.044F;
    private static final float SWEEP_ROUND_TRIP_MIN = 1.35F;
    private static final float SWEEP_ROUND_TRIP_SPAN = 0.25F;

    // HOLD_RELEASE
    private static final float HOLD_RISE_SPEED = 0.55F;
    private static final float HOLD_RISE_ACCEL = 0.90F;
    private static final float HOLD_DECAY_SPEED = 0.45F;
    private static final float HOLD_ARM_THRESHOLD = 0.06F;
    private static final float HOLD_SLIDE = 0.035F;
    private static final float HOLD_ZONE_HALF = 0.080F;
    private static final float HOLD_GREAT_HALF = 0.032F;
    private static final float HOLD_TIMEOUT_SECONDS = 5.00F;
    private static final float HOLD_ZONE_MIN = 0.15F;
    private static final float HOLD_ZONE_MAX = 0.90F;

    // SPEED_KEEP
    private static final float SPIN_INITIAL_SPEED = 0.28F;
    private static final float SPIN_PUMP_BOOST = 0.16F;
    private static final float SPIN_DECAY_PER_SEC = 0.34F;
    private static final float SPIN_ZONE_HALF = 0.085F;
    private static final float SPIN_GREAT_HALF = 0.038F;
    private static final float SPIN_ZONE_MIN = 0.20F;
    private static final float SPIN_ZONE_MAX = 0.80F;

    private enum RhythmPattern {
        EVEN,
        FRONT_LOADED,
        BACK_LOADED,
        SYNCOPATION
    }

    private final HandWorkType workType;
    private final Mode mode;
    private final int stepCount;
    private final Random random;
    private final List<CheckOutcome> outcomes = new ArrayList<>();
    private final List<Float> markers;
    private final float rhythmSpeed;
    private final boolean rhythmReversed;
    private final float spinCheckpointDuration;

    private float cursorPos;
    private float zoneCenter = 0.5F;
    private float zoneHalfWidth = 0.13F;
    private float greatHalfWidth = 0.055F;
    private boolean holding;
    private boolean holdArmed;
    private float stepCooldown;
    private float stepElapsed;
    private float visualProgress;

    private float pinchDuration = PINCH_BASE_DURATION_SECONDS;

    private float sweepPhase;
    private float sweepRoundTripSeconds = SWEEP_ROUND_TRIP_MIN;
    private float sweepStartSign = 1.0F;

    private float holdZoneBase = 0.65F;
    private float holdZoneAmplitude;
    private float holdZoneSpeed;
    private float holdZoneDirection = 1.0F;
    private float holdZonePhase;
    private float holdElapsed;

    private SpinPath spinPath = SpinPath.WAVE;
    private float spinPhase;
    private float spinAmp;
    private float spinSpeed;
    private float spinDir = 1.0F;

    private CheckOutcome lastOutcome;
    private float lastHitAgeSeconds = 999.0F;
    private float missShakeSeconds;
    private float greatFlashSeconds;
    private int greatStreak;
    private int stepEventCount;

    public CookingPlateGame(HandWorkType type, int stepCount, long totalMillis, Random random) {
        this(type, null, stepCount, totalMillis, random);
    }

    public CookingPlateGame(HandWorkType type, Mode requestedMode, int stepCount, long totalMillis,
                            Random random) {
        this.workType = type != null ? type : HandWorkType.GRIP;
        Random rng = random != null ? random : new Random();
        this.random = rng;
        this.mode = requestedMode != null ? requestedMode : pickMode(this.workType, rng);
        this.stepCount = Math.max(1, stepCount);

        if (this.mode == Mode.RHYTHM) {
            this.rhythmReversed = rng.nextBoolean();
            this.markers = generateRhythmMarkers(this.stepCount, rng, this.rhythmReversed);
            float durationSec = RHYTHM_MIN_DURATION_SECONDS
                    + rng.nextFloat() * RHYTHM_DURATION_SPAN_SECONDS;
            this.rhythmSpeed = 1.0F / durationSec;
            this.spinCheckpointDuration = 1.0F;
            this.cursorPos = this.rhythmReversed ? 1.0F : 0.0F;
            this.zoneCenter = this.markers.get(0);
            this.zoneHalfWidth = RHYTHM_GOOD_HALF;
            this.greatHalfWidth = RHYTHM_GREAT_HALF;
        } else if (this.mode == Mode.PINCH) {
            this.rhythmReversed = false;
            this.markers = List.of();
            this.rhythmSpeed = 0.0F;
            this.spinCheckpointDuration = 1.0F;
            this.cursorPos = 0.0F;
            this.pinchDuration = nextPinchDuration();
            this.zoneCenter = 0.5F;
            this.zoneHalfWidth = PINCH_ZONE_HALF;
            this.greatHalfWidth = PINCH_GREAT_HALF;
        } else if (this.mode == Mode.SWEEP) {
            this.rhythmReversed = false;
            this.markers = List.of();
            this.rhythmSpeed = 0.0F;
            this.spinCheckpointDuration = 1.0F;
            this.zoneCenter = nextSweepZoneCenter(-1.0F);
            this.zoneHalfWidth = SWEEP_ZONE_HALF;
            this.greatHalfWidth = SWEEP_GREAT_HALF;
            resetSweepStep();
        } else if (this.mode == Mode.HOLD_RELEASE) {
            this.rhythmReversed = false;
            this.markers = List.of();
            this.rhythmSpeed = 0.0F;
            this.spinCheckpointDuration = 1.0F;
            this.cursorPos = 0.0F;
            this.zoneHalfWidth = HOLD_ZONE_HALF;
            this.greatHalfWidth = HOLD_GREAT_HALF;
            resetHoldZone();
        } else {
            this.rhythmReversed = false;
            this.markers = List.of();
            this.rhythmSpeed = 0.0F;
            float totalSec = Math.max(1.0F, totalMillis / 1000.0F);
            this.spinCheckpointDuration = Math.max(0.85F, Math.min(1.55F, (totalSec * 0.92F) / this.stepCount));
            this.cursorPos = SPIN_INITIAL_SPEED;
            this.zoneHalfWidth = SPIN_ZONE_HALF;
            this.greatHalfWidth = SPIN_GREAT_HALF;
            resetSpinZone();
        }
    }

    /** 各手作業の代表モード（表示や互換用）。実際の抽選は {@link #pickMode} を使う。 */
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

    /**
     * 手作業に応じたモードを重み付きで抽選する。
     * 主モード55%・副モード25%・第三モード20%。
     */
    public static Mode pickMode(HandWorkType type, Random random) {
        Random rng = random != null ? random : new Random();
        HandWorkType resolved = type != null ? type : HandWorkType.GRIP;
        Mode primary;
        Mode secondary;
        Mode tertiary;
        switch (resolved) {
            case CUT, POUND -> {
                primary = Mode.RHYTHM;
                secondary = Mode.PINCH;
                tertiary = Mode.SWEEP;
            }
            case GRIP -> {
                primary = Mode.PINCH;
                secondary = Mode.HOLD_RELEASE;
                tertiary = Mode.RHYTHM;
            }
            case TURN, MIX -> {
                primary = Mode.SWEEP;
                secondary = Mode.RHYTHM;
                tertiary = Mode.PINCH;
            }
            case LIFT -> {
                primary = Mode.HOLD_RELEASE;
                secondary = Mode.SPEED_KEEP;
                tertiary = Mode.SWEEP;
            }
            case SPIN -> {
                primary = Mode.SPEED_KEEP;
                secondary = Mode.RHYTHM;
                tertiary = Mode.SWEEP;
            }
            default -> {
                primary = modeFor(resolved);
                secondary = primary;
                tertiary = primary;
            }
        }
        int roll = rng.nextInt(100);
        if (roll < 55) {
            return primary;
        }
        if (roll < 80) {
            return secondary;
        }
        return tertiary;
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

    /** HOLD_RELEASE で離した瞬間に滑り着地する位置。 */
    public float releaseLandingPos() {
        return clamp01(this.cursorPos + HOLD_SLIDE);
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

    /** RHYTHM が右から左へ逆走するか。 */
    public boolean isReversed() {
        return this.rhythmReversed;
    }

    /** SPEED_KEEP の現在の帯軌道。 */
    public SpinPath spinPath() {
        return this.spinPath;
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

    /** MISS 後のシェイク残量（0.28秒から減衰）。 */
    public float missShakeSeconds() {
        return this.missShakeSeconds;
    }

    /** GREAT 後のフラッシュ残量（0.22秒から減衰）。 */
    public float greatFlashSeconds() {
        return this.greatFlashSeconds;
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
        this.missShakeSeconds = Math.max(0.0F, this.missShakeSeconds - dt);
        this.greatFlashSeconds = Math.max(0.0F, this.greatFlashSeconds - dt);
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
            case PINCH -> tickPinch();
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
            if (!this.holding) {
                this.holdElapsed = 0.0F;
            }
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
            case HOLD_RELEASE, SPEED_KEEP -> {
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
        this.holdElapsed = 0.0F;
        if (!wasHolding || isFinished() || this.stepCooldown > 0.0F || !this.holdArmed) {
            return;
        }
        float landing = releaseLandingPos();
        CheckOutcome out = gradeDistance(Math.abs(landing - this.zoneCenter),
                HOLD_GREAT_HALF, HOLD_ZONE_HALF);
        recordStep(out);
        prepareNextHold();
        updateVisualProgress();
    }

    private void tickPinch() {
        if (this.pinchDuration <= 0.0F) {
            return;
        }
        float t = this.stepElapsed / this.pinchDuration;
        if (t >= 1.0F) {
            this.cursorPos = PINCH_MISS_LIMIT;
            recordStep(CheckOutcome.MISS);
            prepareNextPinch();
            return;
        }
        this.cursorPos = PINCH_MISS_LIMIT * t * t;
    }

    private void tickRhythm(float dt) {
        float direction = this.rhythmReversed ? -1.0F : 1.0F;
        this.cursorPos = clamp01(this.cursorPos + direction * this.rhythmSpeed * dt);
        while (!isFinished()) {
            int idx = this.outcomes.size();
            float target = this.markers.get(idx);
            boolean past = this.rhythmReversed
                    ? this.cursorPos < target - RHYTHM_GOOD_HALF
                    : this.cursorPos > target + RHYTHM_GOOD_HALF;
            if (past) {
                recordStep(CheckOutcome.MISS);
                advanceRhythmZone();
            } else {
                break;
            }
        }
        boolean atEnd = this.rhythmReversed ? this.cursorPos <= 0.0F : this.cursorPos >= 1.0F;
        if (atEnd) {
            while (!isFinished()) {
                recordStep(CheckOutcome.MISS);
                advanceRhythmZone();
            }
        }
    }

    private void tickSweep(float dt) {
        this.sweepPhase += dt / this.sweepRoundTripSeconds;
        if (this.sweepPhase >= 1.0F) {
            this.cursorPos = sweepPosition(1.0F);
            recordStep(CheckOutcome.MISS);
            prepareNextSweep();
            return;
        }
        this.cursorPos = sweepPosition(this.sweepPhase);
    }

    private void tickHoldRelease(float dt) {
        this.holdZonePhase += this.holdZoneSpeed * dt;
        this.zoneCenter = holdZoneAt(this.holdZonePhase);
        if (this.holding) {
            this.holdElapsed += dt;
            float rise = HOLD_RISE_SPEED + HOLD_RISE_ACCEL * this.holdElapsed;
            this.cursorPos = Math.min(1.0F, this.cursorPos + rise * dt);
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
        tickSpinZone(dt);
        if (this.stepElapsed >= this.spinCheckpointDuration) {
            this.stepElapsed -= this.spinCheckpointDuration;
            CheckOutcome out = gradeDistance(Math.abs(this.cursorPos - this.zoneCenter),
                    SPIN_GREAT_HALF, SPIN_ZONE_HALF);
            recordStep(out);
            if (!isFinished()) {
                resetSpinZone();
            }
        }
    }

    private void recordStep(CheckOutcome outcome) {
        this.outcomes.add(outcome);
        this.lastOutcome = outcome;
        this.lastHitAgeSeconds = 0.0F;
        this.stepEventCount++;
        if (outcome == CheckOutcome.GREAT) {
            this.greatStreak++;
            this.greatFlashSeconds = GREAT_FLASH_SECONDS;
        } else {
            this.greatStreak = 0;
            if (outcome == CheckOutcome.MISS) {
                this.missShakeSeconds = MISS_SHAKE_SECONDS;
            }
        }
    }

    private float nextPinchDuration() {
        float speed = PINCH_SPEED_MIN + this.random.nextFloat() * PINCH_SPEED_SPAN;
        speed *= 1.0F + STEP_ACCEL_PER_STEP * this.outcomes.size();
        return PINCH_BASE_DURATION_SECONDS / speed;
    }

    private void prepareNextPinch() {
        this.stepElapsed = 0.0F;
        if (!isFinished()) {
            this.cursorPos = 0.0F;
            this.pinchDuration = nextPinchDuration();
            this.stepCooldown = STEP_COOLDOWN_SECONDS;
        }
    }

    private void advanceRhythmZone() {
        int next = this.outcomes.size();
        if (next < this.markers.size()) {
            this.zoneCenter = this.markers.get(next);
        }
    }

    private void resetSweepStep() {
        this.sweepPhase = 0.0F;
        this.sweepStartSign = this.random.nextBoolean() ? 1.0F : -1.0F;
        float base = SWEEP_ROUND_TRIP_MIN + this.random.nextFloat() * SWEEP_ROUND_TRIP_SPAN;
        this.sweepRoundTripSeconds = base / (1.0F + STEP_ACCEL_PER_STEP * this.outcomes.size());
        this.cursorPos = sweepPosition(0.0F);
    }

    private float sweepPosition(float phase) {
        return clamp01(0.5F + 0.5F * this.sweepStartSign
                * (float) Math.cos(phase * Math.PI * 2.0D));
    }

    private void prepareNextSweep() {
        this.stepElapsed = 0.0F;
        if (!isFinished()) {
            this.zoneCenter = nextSweepZoneCenter(this.zoneCenter);
            resetSweepStep();
            this.stepCooldown = SWEEP_STEP_COOLDOWN_SECONDS;
        }
    }

    private void resetHoldZone() {
        this.holdZoneBase = 0.58F + this.random.nextFloat() * 0.14F;
        this.holdZoneAmplitude = 0.06F + this.random.nextFloat() * 0.06F;
        this.holdZoneSpeed = 1.6F + this.random.nextFloat() * 1.0F;
        this.holdZoneDirection = this.random.nextBoolean() ? 1.0F : -1.0F;
        this.holdZonePhase = this.random.nextFloat() * (float) (Math.PI * 2.0D);
        this.zoneCenter = holdZoneAt(this.holdZonePhase);
    }

    private float holdZoneAt(float phase) {
        return clampRange(this.holdZoneBase + this.holdZoneDirection * this.holdZoneAmplitude
                * (float) Math.sin(phase), HOLD_ZONE_MIN, HOLD_ZONE_MAX);
    }

    private void prepareNextHold() {
        this.stepElapsed = 0.0F;
        this.holdElapsed = 0.0F;
        this.holding = false;
        this.holdArmed = false;
        if (!isFinished()) {
            this.cursorPos = 0.0F;
            resetHoldZone();
            this.stepCooldown = STEP_COOLDOWN_SECONDS;
        }
    }

    private void resetSpinZone() {
        SpinPath[] paths = SpinPath.values();
        this.spinPath = paths[this.random.nextInt(paths.length)];
        switch (this.spinPath) {
            case WAVE -> {
                this.spinSpeed = 1.1F + this.random.nextFloat() * 0.8F;
                this.spinAmp = 0.22F + this.random.nextFloat() * 0.08F;
                this.spinPhase = this.random.nextFloat() * (float) (Math.PI * 2.0D);
                this.zoneCenter = waveZoneAt(this.spinPhase);
            }
            case DRIFT -> {
                this.spinDir = this.random.nextBoolean() ? 1.0F : -1.0F;
                this.spinSpeed = 0.14F + this.random.nextFloat() * 0.08F;
                this.spinPhase = this.random.nextBoolean() ? 0.28F : 0.72F;
                this.zoneCenter = this.spinPhase;
            }
            case FLIP -> {
                this.spinAmp = 0.22F;
                this.spinSpeed = 1.0F / (1.8F + this.random.nextFloat() * 0.8F);
                this.spinPhase = this.random.nextFloat();
                this.zoneCenter = flipZoneAt(this.spinPhase);
            }
        }
    }

    private float waveZoneAt(float phase) {
        return clampRange(0.5F + this.spinAmp * (float) Math.sin(phase), SPIN_ZONE_MIN, SPIN_ZONE_MAX);
    }

    private float flipZoneAt(float phase) {
        float p = phase - (float) Math.floor(phase);
        float tri = p < 0.5F ? p * 4.0F - 1.0F : 3.0F - p * 4.0F;
        return clampRange(0.5F + this.spinAmp * tri, SPIN_ZONE_MIN, SPIN_ZONE_MAX);
    }

    private void tickSpinZone(float dt) {
        switch (this.spinPath) {
            case WAVE -> {
                this.spinPhase += this.spinSpeed * dt;
                this.zoneCenter = waveZoneAt(this.spinPhase);
            }
            case DRIFT -> {
                this.spinPhase += this.spinDir * this.spinSpeed * dt;
                if (this.spinPhase >= 0.72F) {
                    this.spinPhase = 0.72F;
                    this.spinDir = -1.0F;
                } else if (this.spinPhase <= 0.28F) {
                    this.spinPhase = 0.28F;
                    this.spinDir = 1.0F;
                }
                this.zoneCenter = this.spinPhase;
            }
            case FLIP -> {
                this.spinPhase += this.spinSpeed * dt;
                this.spinPhase -= (float) Math.floor(this.spinPhase);
                this.zoneCenter = flipZoneAt(this.spinPhase);
            }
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

    private void updateVisualProgress() {
        float target;
        if (isFinished()) {
            target = 1.0F;
        } else if (this.mode == Mode.RHYTHM) {
            target = clamp01(this.rhythmReversed ? 1.0F - this.cursorPos : this.cursorPos);
        } else {
            float stepFrac = switch (this.mode) {
                case PINCH -> clamp01(this.cursorPos / 0.5F);
                case SWEEP -> clamp01(this.stepElapsed / Math.max(0.01F, this.sweepRoundTripSeconds));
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

    private static List<Float> generateRhythmMarkers(int count, Random random, boolean reversed) {
        float min = 0.22F;
        float max = 0.88F;
        if (count <= 1) {
            float single = 0.42F + random.nextFloat() * 0.26F;
            return List.of(reversed ? 1.0F - single : single);
        }
        RhythmPattern[] patterns = RhythmPattern.values();
        RhythmPattern pattern = patterns[random.nextInt(patterns.length)];
        int gapCount = count - 1;
        float[] weights = new float[gapCount];
        float totalWeight = 0.0F;
        for (int i = 0; i < gapCount; i++) {
            float w = switch (pattern) {
                case EVEN -> 1.0F;
                case FRONT_LOADED -> i + 1.0F;
                case BACK_LOADED -> count - i;
                case SYNCOPATION -> (i % 2 == 0) ? 1.6F : 0.6F;
            };
            weights[i] = w;
            totalWeight += w;
        }
        float[] positions = new float[count];
        positions[0] = min;
        for (int i = 1; i < count; i++) {
            positions[i] = positions[i - 1] + (max - min) * (weights[i - 1] / totalWeight);
        }
        List<Float> list = new ArrayList<>(count);
        if (reversed) {
            for (int i = 0; i < count; i++) {
                list.add(1.0F - positions[i]);
            }
        } else {
            for (int i = 0; i < count; i++) {
                list.add(positions[i]);
            }
        }
        return List.copyOf(list);
    }

    private static float clamp01(float value) {
        return Math.max(0.0F, Math.min(1.0F, value));
    }

    private static float clampRange(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }
}
