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
 *   <li>時間切れによる自動ミスを全モードで廃止。押すまでループし続け、プレイヤーのタイミングで狙える。</li>
 *   <li>全5モードの許容時間幅を揃えた（GREAT ≒ ±0.033秒・GOOD ≒ ±0.075秒）ハイテンポ調整。運による極端な難度差を無くしつつ、目押しの爽快感と手応えを両立する。</li>
 *   <li>ミスしても進捗は巻き戻らず、そのまま次の工程へ進む（評価のみ品質へ反映）。</li>
 *   <li>7種の手作業 {@link HandWorkType} を5つの手触りモードへ重み付き抽選で割り当てる（{@link #pickMode}）。</li>
 *   <li>最終的な結果リスト長はサーバーが開始時に決めた {@code stepCount} と常に一致する。</li>
 * </ul>
 */
public final class CookingPlateGame {

    public enum Mode {
        /** 両側から寄る2本の朱マーカーが中央で重なる瞬間に押す（押すまで往復ループ）。 */
        PINCH,
        /** 往復するカーソルが現在の目印を通過する瞬間に押す（押すまで往復ループ）。 */
        RHYTHM,
        /** 等速往復するカーソルを金帯の中で止める（押すまで往復ループ）。 */
        SWEEP,
        /** 押し続けてゲージを動かし、揺れる金帯の中で離す（時間切れ無し・端で折り返す）。 */
        HOLD_RELEASE,
        /** 初回入力から開始し、連打で針を適正帯へ保って区切りごとに判定。 */
        SPEED_KEEP
    }

    /** SPEED_KEEP の適正帯が描く軌道。 */
    public enum SpinPath {
        WAVE,
        DRIFT,
        FLIP
    }

    private static final float MAX_DT_SECONDS = 0.10F;
    private static final float STEP_COOLDOWN_SECONDS = 0.07F;
    private static final float SWEEP_STEP_COOLDOWN_SECONDS = 0.05F;
    private static final float STEP_ACCEL_PER_STEP = 0.06F;
    private static final float MISS_SHAKE_SECONDS = 0.28F;
    private static final float GREAT_FLASH_SECONDS = 0.22F;

    // PINCH: p sweeps 0.04 <-> 0.58 at ~1.32/s (half-trip ~0.41s, round-trip ~0.82s)
    // GREAT ±0.042 (~±0.032s), GOOD ±0.095 (~±0.072s)
    private static final float PINCH_MIN = 0.04F;
    private static final float PINCH_MAX = 0.58F;
    private static final float PINCH_ZONE_HALF = 0.095F;
    private static final float PINCH_GREAT_HALF = 0.042F;
    private static final float PINCH_BASE_SPEED = 1.24F;
    private static final float PINCH_SPEED_SPAN = 0.16F;

    // RHYTHM: cursor bounces 0.0 <-> 1.0 at ~1.28/s (one-way ~0.78s)
    // GREAT ±0.042 (~±0.033s), GOOD ±0.095 (~±0.074s)
    private static final float RHYTHM_GREAT_HALF = 0.042F;
    private static final float RHYTHM_GOOD_HALF = 0.095F;
    private static final float RHYTHM_SPEED_MIN = 1.20F;
    private static final float RHYTHM_SPEED_SPAN = 0.16F;

    // SWEEP: constant-speed triangle wave 0.0 <-> 1.0 at ~1.30/s (one-way ~0.77s)
    // GREAT ±0.043 (~±0.033s), GOOD ±0.096 (~±0.074s)
    private static final float SWEEP_ZONE_HALF = 0.096F;
    private static final float SWEEP_GREAT_HALF = 0.043F;
    private static final float SWEEP_SPEED_MIN = 1.22F;
    private static final float SWEEP_SPEED_SPAN = 0.16F;

    // HOLD_RELEASE: snappy smooth bounce 0.0 <-> 1.0 while held (~1.22/s), brisk decay when released
    // GREAT ±0.043 (~±0.035s), GOOD ±0.096 (~±0.079s)
    private static final float HOLD_MOVE_SPEED = 1.22F;
    private static final float HOLD_DECAY_SPEED = 0.78F;
    private static final float HOLD_ARM_THRESHOLD = 0.05F;
    private static final float HOLD_SLIDE = 0.024F;
    private static final float HOLD_ZONE_HALF = 0.096F;
    private static final float HOLD_GREAT_HALF = 0.043F;
    private static final float HOLD_ZONE_MIN = 0.22F;
    private static final float HOLD_ZONE_MAX = 0.84F;

    // SPEED_KEEP: starts checkpoint timer only after first press so player is never blindsided
    private static final float SPIN_INITIAL_SPEED = 0.30F;
    private static final float SPIN_PUMP_BOOST = 0.16F;
    private static final float SPIN_DECAY_PER_SEC = 0.38F;
    private static final float SPIN_ZONE_HALF = 0.100F;
    private static final float SPIN_GREAT_HALF = 0.045F;
    private static final float SPIN_ZONE_MIN = 0.24F;
    private static final float SPIN_ZONE_MAX = 0.76F;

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
    private float zoneHalfWidth = 0.10F;
    private float greatHalfWidth = 0.045F;
    private boolean holding;
    private boolean holdArmed;
    private float stepCooldown;
    private float stepElapsed;
    private float visualProgress;

    private float pinchSpeed = PINCH_BASE_SPEED;
    private float pinchDir = 1.0F;

    private float rhythmDir = 1.0F;

    private float sweepSpeed = SWEEP_SPEED_MIN;
    private float sweepDir = 1.0F;

    private float holdDir = 1.0F;
    private float holdZoneBase = 0.62F;
    private float holdZoneAmplitude;
    private float holdZoneSpeed;
    private float holdZoneDirection = 1.0F;
    private float holdZonePhase;

    private SpinPath spinPath = SpinPath.WAVE;
    private float spinPhase;
    private float spinAmp;
    private float spinSpeed;
    private float spinDir = 1.0F;
    private boolean spinStarted;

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
            this.rhythmDir = this.rhythmReversed ? -1.0F : 1.0F;
            this.markers = generateRhythmMarkers(this.stepCount, rng, this.rhythmReversed);
            this.rhythmSpeed = RHYTHM_SPEED_MIN + rng.nextFloat() * RHYTHM_SPEED_SPAN;
            this.spinCheckpointDuration = 1.25F;
            this.cursorPos = this.rhythmReversed ? 1.0F : 0.0F;
            this.zoneCenter = this.markers.get(0);
            this.zoneHalfWidth = RHYTHM_GOOD_HALF;
            this.greatHalfWidth = RHYTHM_GREAT_HALF;
        } else if (this.mode == Mode.PINCH) {
            this.rhythmReversed = false;
            this.markers = List.of();
            this.rhythmSpeed = 0.0F;
            this.spinCheckpointDuration = 1.25F;
            this.cursorPos = PINCH_MIN;
            this.pinchDir = 1.0F;
            this.pinchSpeed = nextPinchSpeed();
            this.zoneCenter = 0.5F;
            this.zoneHalfWidth = PINCH_ZONE_HALF;
            this.greatHalfWidth = PINCH_GREAT_HALF;
        } else if (this.mode == Mode.SWEEP) {
            this.rhythmReversed = false;
            this.markers = List.of();
            this.rhythmSpeed = 0.0F;
            this.spinCheckpointDuration = 1.25F;
            this.zoneCenter = nextSweepZoneCenter(-1.0F);
            this.zoneHalfWidth = SWEEP_ZONE_HALF;
            this.greatHalfWidth = SWEEP_GREAT_HALF;
            resetSweepStep();
        } else if (this.mode == Mode.HOLD_RELEASE) {
            this.rhythmReversed = false;
            this.markers = List.of();
            this.rhythmSpeed = 0.0F;
            this.spinCheckpointDuration = 1.25F;
            this.cursorPos = 0.0F;
            this.holdDir = 1.0F;
            this.zoneHalfWidth = HOLD_ZONE_HALF;
            this.greatHalfWidth = HOLD_GREAT_HALF;
            resetHoldZone();
        } else {
            this.rhythmReversed = false;
            this.markers = List.of();
            this.rhythmSpeed = 0.0F;
            float totalSec = Math.max(1.2F, totalMillis / 1000.0F);
            this.spinCheckpointDuration = Math.max(1.15F, Math.min(1.60F, (totalSec * 0.95F) / this.stepCount));
            this.cursorPos = SPIN_INITIAL_SPEED;
            this.zoneHalfWidth = SPIN_ZONE_HALF;
            this.greatHalfWidth = SPIN_GREAT_HALF;
            this.spinStarted = false;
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

    public boolean isSpinStarted() {
        return this.spinStarted;
    }

    public float cursorPos() {
        return this.cursorPos;
    }

    /** HOLD_RELEASE で離した瞬間に滑り着地する位置。 */
    public float releaseLandingPos() {
        return clamp01(this.cursorPos + this.holdDir * HOLD_SLIDE);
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

    /** RHYTHM が右から左へ逆走開始するか。 */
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
        if (this.mode != Mode.SPEED_KEEP || !this.spinStarted || this.spinCheckpointDuration <= 0.0F) {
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
            this.spinStarted = true;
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

    private void tickPinch(float dt) {
        this.stepElapsed += dt;
        this.cursorPos += this.pinchDir * this.pinchSpeed * dt;
        if (this.cursorPos >= PINCH_MAX) {
            this.cursorPos = PINCH_MAX - (this.cursorPos - PINCH_MAX);
            this.pinchDir = -1.0F;
        } else if (this.cursorPos <= PINCH_MIN) {
            this.cursorPos = PINCH_MIN + (PINCH_MIN - this.cursorPos);
            this.pinchDir = 1.0F;
        }
        this.cursorPos = clampRange(this.cursorPos, PINCH_MIN, PINCH_MAX);
    }

    private void tickRhythm(float dt) {
        this.stepElapsed += dt;
        float speed = this.rhythmSpeed * (1.0F + STEP_ACCEL_PER_STEP * this.outcomes.size());
        this.cursorPos += this.rhythmDir * speed * dt;
        if (this.cursorPos >= 1.0F) {
            this.cursorPos = 1.0F - (this.cursorPos - 1.0F);
            this.rhythmDir = -1.0F;
        } else if (this.cursorPos <= 0.0F) {
            this.cursorPos = -this.cursorPos;
            this.rhythmDir = 1.0F;
        }
        this.cursorPos = clamp01(this.cursorPos);
    }

    private void tickSweep(float dt) {
        this.stepElapsed += dt;
        this.cursorPos += this.sweepDir * this.sweepSpeed * dt;
        if (this.cursorPos >= 1.0F) {
            this.cursorPos = 1.0F - (this.cursorPos - 1.0F);
            this.sweepDir = -1.0F;
        } else if (this.cursorPos <= 0.0F) {
            this.cursorPos = -this.cursorPos;
            this.sweepDir = 1.0F;
        }
        this.cursorPos = clamp01(this.cursorPos);
    }

    private void tickHoldRelease(float dt) {
        this.holdZonePhase += this.holdZoneSpeed * dt;
        this.zoneCenter = holdZoneAt(this.holdZonePhase);
        if (this.holding) {
            this.cursorPos += this.holdDir * HOLD_MOVE_SPEED * dt;
            if (this.cursorPos >= 1.0F) {
                this.cursorPos = 1.0F - (this.cursorPos - 1.0F);
                this.holdDir = -1.0F;
            } else if (this.cursorPos <= 0.0F) {
                this.cursorPos = -this.cursorPos;
                this.holdDir = 1.0F;
            }
            this.cursorPos = clamp01(this.cursorPos);
            if (this.cursorPos >= HOLD_ARM_THRESHOLD) {
                this.holdArmed = true;
            }
        } else if (this.cursorPos > 0.0F) {
            this.cursorPos = Math.max(0.0F, this.cursorPos - HOLD_DECAY_SPEED * dt);
            this.holdDir = 1.0F;
        }
    }

    private void tickSpeedKeep(float dt) {
        tickSpinZone(dt);
        if (!this.spinStarted) {
            return;
        }
        this.stepElapsed += dt;
        this.cursorPos = Math.max(0.0F, this.cursorPos - SPIN_DECAY_PER_SEC * dt);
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

    private float nextPinchSpeed() {
        float base = PINCH_BASE_SPEED + this.random.nextFloat() * PINCH_SPEED_SPAN;
        return base * (1.0F + STEP_ACCEL_PER_STEP * this.outcomes.size());
    }

    private void prepareNextPinch() {
        this.stepElapsed = 0.0F;
        if (!isFinished()) {
            this.cursorPos = PINCH_MIN;
            this.pinchDir = 1.0F;
            this.pinchSpeed = nextPinchSpeed();
            this.stepCooldown = STEP_COOLDOWN_SECONDS;
        }
    }

    private void advanceRhythmZone() {
        int next = this.outcomes.size();
        if (next < this.markers.size()) {
            this.zoneCenter = this.markers.get(next);
            this.stepCooldown = SWEEP_STEP_COOLDOWN_SECONDS;
        }
    }

    private void resetSweepStep() {
        this.sweepDir = this.random.nextBoolean() ? 1.0F : -1.0F;
        this.cursorPos = this.sweepDir > 0.0F ? 0.0F : 1.0F;
        float base = SWEEP_SPEED_MIN + this.random.nextFloat() * SWEEP_SPEED_SPAN;
        this.sweepSpeed = base * (1.0F + STEP_ACCEL_PER_STEP * this.outcomes.size());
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
        this.holdZoneBase = 0.52F + this.random.nextFloat() * 0.18F;
        this.holdZoneAmplitude = 0.05F + this.random.nextFloat() * 0.04F;
        this.holdZoneSpeed = 1.45F + this.random.nextFloat() * 0.75F;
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
        this.holding = false;
        this.holdArmed = false;
        this.holdDir = 1.0F;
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
                this.spinSpeed = 1.15F + this.random.nextFloat() * 0.55F;
                this.spinAmp = 0.16F + this.random.nextFloat() * 0.06F;
                this.spinPhase = this.random.nextFloat() * (float) (Math.PI * 2.0D);
                this.zoneCenter = waveZoneAt(this.spinPhase);
            }
            case DRIFT -> {
                this.spinDir = this.random.nextBoolean() ? 1.0F : -1.0F;
                this.spinSpeed = 0.17F + this.random.nextFloat() * 0.07F;
                this.spinPhase = this.random.nextBoolean() ? 0.34F : 0.66F;
                this.zoneCenter = this.spinPhase;
            }
            case FLIP -> {
                this.spinAmp = 0.16F;
                this.spinSpeed = 1.0F / (1.7F + this.random.nextFloat() * 0.5F);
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
                if (this.spinPhase >= 0.68F) {
                    this.spinPhase = 0.68F;
                    this.spinDir = -1.0F;
                } else if (this.spinPhase <= 0.32F) {
                    this.spinPhase = 0.32F;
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
            float candidate = 0.24F + this.random.nextFloat() * 0.52F;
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
        } else {
            float stepFrac = switch (this.mode) {
                case SPEED_KEEP -> stepTimerFraction();
                case HOLD_RELEASE -> this.holding ? clamp01(this.cursorPos) * 0.5F : 0.0F;
                default -> 0.0F;
            };
            target = clamp01((this.outcomes.size() + stepFrac * 0.85F) / (float) this.stepCount);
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
        float max = 0.84F;
        if (count <= 1) {
            float single = 0.40F + random.nextFloat() * 0.24F;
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
                case SYNCOPATION -> (i % 2 == 0) ? 1.5F : 0.7F;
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
