package com.kuronami.ricetomeetyou.device;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import com.kuronami.ricetomeetyou.fish.LiveFish;
import com.kuronami.ricetomeetyou.platform.RecipeQueries;
import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.quality.QualityRules;
import com.kuronami.ricetomeetyou.register.ModBlockEntities;
import com.kuronami.ricetomeetyou.skillcheck.CheckOutcome;
import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.kuronami.ricetomeetyou.register.ModParticles;
import com.kuronami.ricetomeetyou.register.ModRecipes;
import com.kuronami.ricetomeetyou.register.ModSounds;
import com.kuronami.ricetomeetyou.sound.SoundKit;
import com.kuronami.ricetomeetyou.work.WorkRecordManager;
import com.kuronami.ricetomeetyou.work.WorkResult;
import com.kuronami.ricetomeetyou.work.WorkSite;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
//? if >=1.21.11 {
/*import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
*///?}
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
//? if >=1.21 {
import net.minecraft.world.item.crafting.CraftingInput;
//?} else {
/*import net.minecraft.world.SimpleContainer;
*///?}
import net.minecraft.world.item.crafting.RecipeManager;
//? if >=1.21 {
import net.minecraft.world.item.crafting.RecipeHolder;
//?} else {
/*import com.kuronami.ricetomeetyou.compat.RecipeHolder;
*///?}
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

public class DeviceBlockEntity extends BlockEntity implements WorkSite {

    public static final int SLOTS = 4;
    public static final int INPUT_A = 0;
    public static final int INPUT_B = 1;
    public static final int INPUT_C = 2;
    public static final int OUTPUT = 3;
    public static final int WATER_CAPACITY = 2000;
    public static final int BUCKET_AMOUNT = 1000;
    //? if >=1.21.11 {
    /*public static final Identifier WATER_ID = DeviceRecipe.DEFAULT_FLUID;
    public static final Identifier OIL_ID = Identifier.fromNamespaceAndPath(
            com.kuronami.ricetomeetyou.RiceToMeetYou.MODID, "soybean_oil");
    *///?} else {
    public static final ResourceLocation WATER_ID = DeviceRecipe.DEFAULT_FLUID;
    public static final ResourceLocation OIL_ID = com.kuronami.ricetomeetyou.compat.RL.of(
            com.kuronami.ricetomeetyou.RiceToMeetYou.MODID, "soybean_oil");
    //?}

    private final NonNullList<ItemStack> items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
    //? if >=1.21.11 {
    /*private Identifier fluidId = WATER_ID;
    *///?} else {
    private ResourceLocation fluidId = WATER_ID;
    //?}
    private int water;
    private int progress;
    //? if >=1.21.11 {
    /*private Identifier activeRecipe;
    *///?} else {
    private ResourceLocation activeRecipe;
    //?}
    private boolean handWorkDone;
    private Quality pendingQuality;
    private boolean pendingAuto;
    /** レシピ照合の結果。入力が変わった時とレシピ一覧が入れ替わった時だけ引き直す。 */
    private final RecipeMatchCache<Object, DeviceRecipe> recipeCache = new RecipeMatchCache<>();
    private static final SoundKit.CooldownTracker COMPLETE_SOUND_COOLDOWN = new SoundKit.CooldownTracker();
    private DeviceKind cachedKind;

    public DeviceBlockEntity(BlockPos pos, BlockState state) {
        this(ModBlockEntities.DEVICE_TYPE.get(), pos, state);
    }

    protected DeviceBlockEntity(net.minecraft.world.level.block.entity.BlockEntityType<?> type,
                                BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public DeviceKind deviceKind() {
        return this.getBlockState().getBlock() instanceof DeviceBlock block ? block.kind() : null;
    }

    private ResourceKey<Level> dimension() {
        return this.level == null ? Level.OVERWORLD : this.level.dimension();
    }

    public boolean hasHeatSource() {
        return hasHeat(this.level, this.worldPosition);
    }

    public static boolean hasHeat(Level level, BlockPos pos) {
        if (level == null || pos == null) {
            return false;
        }
        return isActiveHeatState(level.getBlockState(pos.below()));
    }

    public static boolean isActiveHeatState(BlockState below) {
        if (below == null || !below.is(DeviceTags.HEAT_SOURCES)) {
            return false;
        }
        // Create の Blaze Burner 等は LIT ではなく enum プロパティ "blaze" を持つ。ハード依存なしで値名から加熱中を判定する。
        for (Property<?> property : below.getProperties()) {
            if ("blaze".equals(property.getName())) {
                String blaze = propertyValueName(below, property).toLowerCase(Locale.ROOT);
                return "fading".equals(blaze) || "kindled".equals(blaze) || "seething".equals(blaze);
            }
        }
        // LIT を持つ熱源（かまど・炉など）は点いている時だけ熱源として扱う。LIT の無い熱源（マグマ等）は常に有効。
        return !below.hasProperty(BlockStateProperties.LIT) || below.getValue(BlockStateProperties.LIT);
    }

    private static <T extends Comparable<T>> String propertyValueName(BlockState state, Property<T> property) {
        return property.getName(state.getValue(property));
    }

    public boolean isHeated() {
        DeviceKind kind = this.deviceKind();
        return kind != null && kind.needsHeat() && this.hasHeatSource();
    }

    public boolean hasSkyAccess() {
        // 真上に光を遮る物が無い（高さマップの最上の遮る物より上にある）。光の計算を待たずに決まる
        return this.level != null
                && this.level.getHeight(Heightmap.Types.MOTION_BLOCKING, this.worldPosition.getX(),
                        this.worldPosition.getZ()) <= this.worldPosition.getY() + 1;
    }

    public void serverTick() {
        if (this.level == null || this.level.isClientSide()) {
            return;
        }
        DeviceKind kind = this.deviceKind();
        if (kind == null) {
            return;
        }
        if (kind == DeviceKind.GRILL) {
            GrillBlock.syncLit(this.level, this.worldPosition, this.getBlockState(), this.hasHeatSource());
        }
        DeviceRecipe recipe = this.currentRecipe();
        if (recipe == null || !this.items.get(OUTPUT).isEmpty()) {
            this.resetProgress();
            return;
        }
        if (kind.needsHeat() && !this.hasHeatSource()) {
            this.resetProgress();
            return;
        }
        if (kind.requiresSky() && !this.hasSkyAccess()) {
            this.resetProgress();
            return;
        }
        if (this.water < recipe.water() || !recipe.fluid().equals(this.fluidId)) {
            this.resetProgress();
            return;
        }
        if (recipe.requiresHandWork() && !this.handWorkDone) {
            this.resetProgress();
            if (kind.needsHeat()) {
                this.tickAmbientSound(kind);
            }
            return;
        }
        if (this.handWorkDone && recipe.requiresHandWork() && !kind.waitsAfterHandWork()) {
            // 仕込み樽以外の手作業は終わった時点で出来上がる。旧セーブや条件待ちで残った分もここで拾う。
            this.produce(recipe);
            return;
        }
        this.activeRecipe = kind.recipeTypeId();
        boolean wasIdle = this.progress == 0;
        this.progress++;
        if (wasIdle) {
            this.setChanged();
        }
        if (this.progress >= WaitTime.requiredTicks(recipe.durationTicks())) {
            this.produce(recipe);
        } else {
            this.tickAmbientSound(kind);
        }
    }

    private void tickAmbientSound(DeviceKind kind) {
        if (this.level == null) {
            return;
        }
        int period = switch (kind) {
            case FRYER -> 18;
            case PAN, TAKOYAKI_PLATE, TAIYAKI_MOLD -> 28;
            case GRILL -> 30;
            case POT, KAMA -> 32;
            case STONE_MILL -> 36;
            case STEAMER -> 42;
            case DRYING_BASKET, SHIKOMI_DARU, SUSHI_OKE, MORTAR, KAKIGORI_SHAVER -> 0;
        };
        if (period <= 0) {
            return;
        }
        long phase = Math.floorMod(this.worldPosition.hashCode(), period);
        if ((this.level.getGameTime() + phase) % period != 0L) {
            return;
        }
        RandomSource rand = this.level.getRandom();
        switch (kind) {
            case FRYER -> this.level.playSound(null, this.worldPosition, ModSounds.FRY_SIZZLE.get(),
                    SoundSource.BLOCKS, 0.62F, 0.95F + rand.nextFloat() * 0.10F);
            case PAN, TAKOYAKI_PLATE, TAIYAKI_MOLD -> this.level.playSound(null, this.worldPosition,
                    ModSounds.FRY_SIZZLE.get(), SoundSource.BLOCKS, 0.38F, 1.15F + rand.nextFloat() * 0.10F);
            case GRILL -> {
                this.level.playSound(null, this.worldPosition, ModSounds.FRY_SIZZLE.get(),
                        SoundSource.BLOCKS, 0.34F, 1.08F);
                this.level.playSound(null, this.worldPosition, SoundEvents.CAMPFIRE_CRACKLE,
                        SoundSource.BLOCKS, 0.40F, 1.0F);
            }
            case POT, KAMA -> this.level.playSound(null, this.worldPosition, ModSounds.POT_SIMMER.get(),
                    SoundSource.BLOCKS, 0.42F, 0.96F + rand.nextFloat() * 0.10F);
            case STEAMER -> this.level.playSound(null, this.worldPosition, ModSounds.POT_SIMMER.get(),
                    SoundSource.BLOCKS, 0.28F, 1.32F + rand.nextFloat() * 0.10F);
            case STONE_MILL -> this.level.playSound(null, this.worldPosition, ModSounds.HANDWORK_SPIN_START.get(),
                    SoundSource.BLOCKS, 0.32F, 0.95F + rand.nextFloat() * 0.10F);
            default -> {
            }
        }
    }

    private void resetProgress() {
        boolean hadProgress = this.progress > 0;
        this.progress = 0;
        this.activeRecipe = null;
        if (hadProgress) {
            this.setChanged();
        }
    }

    private void produce(DeviceRecipe recipe) {
        // 活け締めと上物切り身の品質は、焼き台・鍋・揚げ鍋など器具を通る料理すべてへ引き継ぐ。
        boolean ikejime = false;
        Quality bestInputQuality = null;
        Quality bestFishQuality = null;
        for (int slot = INPUT_A; slot < OUTPUT; slot++) {
            ItemStack inputStack = this.items.get(slot);
            ikejime |= LiveFish.hasIkejime(inputStack);
            Quality q = ModDataComponents.peekQuality(inputStack);
            bestInputQuality = QualityRules.highest(bestInputQuality, q);
            if (q != null && (com.kuronami.ricetomeetyou.prep.PrepTags.isFillet(inputStack)
                    || com.kuronami.ricetomeetyou.prep.PrepTags.isFish(inputStack))) {
                bestFishQuality = QualityRules.highest(bestFishQuality, q);
            }
        }
        for (int slot = INPUT_A; slot < OUTPUT; slot++) {
            this.items.get(slot).shrink(1);
        }
        this.water = Math.max(0, this.water - recipe.water());
        Quality quality = this.pendingQuality;
        ItemStack result = (quality == Quality.POOR && recipe.hasPoorResult()
                ? recipe.poorResult() : recipe.result()).copy();
        if (recipe.resultCarriesQuality() && quality != null) {
            Quality finalQuality = this.pendingAuto
                    ? quality
                    : QualityRules.applyIngredientBonus(QualityRules.dishQuality(quality, ikejime), bestInputQuality);
            ModDataComponents.setQuality(result, finalQuality);
        } else {
            if (ikejime) {
                ModDataComponents.set(result, ModDataComponents.IKEJIME, true);
            }
            if (bestFishQuality != null) {
                ModDataComponents.setQuality(result, bestFishQuality);
            }
        }
        this.items.set(OUTPUT, result);
        if (this.level != null) {
            boolean superb = ModDataComponents.peekQuality(result) == Quality.SUPERB;
            if (COMPLETE_SOUND_COOLDOWN.tryAcquire(this.level, this.worldPosition, "device_complete", 4, 2)) {
                SoundKit.play(this.level, this.worldPosition,
                        superb ? ModSounds.HYOSHIGI_SUPERB.get() : ModSounds.HYOSHIGI_COMPLETE.get(),
                        SoundSource.BLOCKS, superb ? 0.7F : 0.55F, superb ? 1.0F : 1.15F, SoundKit.SPREAD_UI);
            }
            if (this.level instanceof ServerLevel serverLevel) {
                if (this.deviceKind() == DeviceKind.KAKIGORI_SHAVER) {
                    serverLevel.sendParticles(ModParticles.WASHOKU_ICE_FLAKE.get(),
                            this.worldPosition.getX() + 0.5D, this.worldPosition.getY() + 0.65D,
                            this.worldPosition.getZ() + 0.5D, 8, 0.2D, 0.15D, 0.2D, 0.02D);
                }
                if (superb) {
                    serverLevel.sendParticles(ModParticles.WASHOKU_SUPERB_GLINT.get(),
                            this.worldPosition.getX() + 0.5D, this.worldPosition.getY() + 0.85D,
                            this.worldPosition.getZ() + 0.5D, 4, 0.22D, 0.12D, 0.22D, 0.02D);
                } else {
                    serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                            this.worldPosition.getX() + 0.5D, this.worldPosition.getY() + 0.85D,
                            this.worldPosition.getZ() + 0.5D, 3, 0.2D, 0.12D, 0.2D, 0.02D);
                }
            }
        }
        if (!recipe.byproduct().isEmpty() && this.level != null) {
            com.kuronami.ricetomeetyou.prep.TableItemDrop.popTowardFront(
                    this.level, this.worldPosition, getBlockState(), recipe.byproduct().copy());
        }
        this.pendingQuality = null;
        this.pendingAuto = false;
        this.handWorkDone = false;
        this.resetProgress();
        this.recipeCache.invalidate();
        this.setChanged();
    }

    public DeviceRecipe currentRecipe() {
        if (this.level == null) {
            return null;
        }
        DeviceKind kind = this.deviceKind();
        if (kind == null) {
            return null;
        }
        RecipeType<DeviceRecipe> type = this.recipeType(kind);
        if (type == null) {
            return null;
        }
        // 空の入力でも水だけで成立するレシピ（羽釜の湯→塩）があるので、空でも照合する。
        // 照合は毎 tick せず、キャッシュが同じ入力とレシピ一覧の間は引き直さない。
        if (kind != this.cachedKind) {
            this.cachedKind = kind;
            this.recipeCache.invalidate();
        }
        // 入力が変われば onInputChanged が捨てる。ここではレシピ一覧の世代（/reload・データパック変更）も見る。
        return this.recipeCache.get(RecipeQueries.token(this.level), token -> this.matchRecipe(type));
    }

    private DeviceRecipe matchRecipe(RecipeType<DeviceRecipe> type) {
        //? if >=1.21 {
        CraftingInput input = CraftingInput.of(3, 1,
                List.of(this.items.get(INPUT_A), this.items.get(INPUT_B), this.items.get(INPUT_C)));
        //?} else {
        /*SimpleContainer input = new SimpleContainer(3);
        input.setItem(0, this.items.get(INPUT_A));
        input.setItem(1, this.items.get(INPUT_B));
        input.setItem(2, this.items.get(INPUT_C));
        *///?}
        var matches = RecipeQueries.allOf(this.level, type).stream()
                .filter(holder -> holder.value().matches(input, this.level));
        if (!input.isEmpty()) {
            matches = matches.sorted(java.util.Comparator.comparing(
                    holder -> !holder.value().usesOnlyItemIngredients()));
        }
        return matches.findFirst().map(RecipeHolder::value).orElse(null);
    }

    // 器具ごとのレシピ型は登録済みの holder から直接引く。以前は BuiltInRegistries.RECIPE_TYPE.get(id) を
    // instanceof で受けていたが、26.x の Registry#get は Optional<Holder.Reference> を返すため常に外れ、
    // 26.3 では器具がレシピを1件も見つけられなかった（P10-C）。
    private RecipeType<DeviceRecipe> recipeType(DeviceKind kind) {
        return switch (kind) {
            case KAMA -> ModRecipes.KAMADO_TYPE.get();
            case SHIKOMI_DARU -> ModRecipes.FERMENTATION_TYPE.get();
            case SUSHI_OKE -> ModRecipes.SUSHI_MIXING_TYPE.get();
            case POT -> ModRecipes.POT_TYPE.get();
            case PAN -> ModRecipes.PAN_TYPE.get();
            case TAKOYAKI_PLATE -> ModRecipes.TAKOYAKI_TYPE.get();
            case FRYER -> ModRecipes.FRYER_TYPE.get();
            case GRILL -> ModRecipes.GRILL_TYPE.get();
            case STONE_MILL -> ModRecipes.GRINDING_TYPE.get();
            case DRYING_BASKET -> ModRecipes.DRYING_TYPE.get();
            case STEAMER -> ModRecipes.STEAMING_TYPE.get();
            case MORTAR -> ModRecipes.POUNDING_TYPE.get();
            case KAKIGORI_SHAVER -> ModRecipes.SHAVING_TYPE.get();
            case TAIYAKI_MOLD -> ModRecipes.TAIYAKI_TYPE.get();
        };
    }

    // 器具へ手で入れられる材料か。この器具のレシピ材料に一致する物だけを受け付ける。
    public boolean acceptsPlayerInput(ItemStack stack) {
        if (this.level == null || stack.isEmpty()) {
            return false;
        }
        DeviceKind kind = this.deviceKind();
        if (kind == null) {
            return false;
        }
        RecipeType<DeviceRecipe> type = this.recipeType(kind);
        if (type == null) {
            return false;
        }
        for (RecipeHolder<DeviceRecipe> holder : RecipeQueries.allOf(this.level, type)) {
            for (net.minecraft.world.item.crafting.Ingredient ingredient : holder.value().ingredients()) {
                if (ingredient.test(stack)) {
                    return true;
                }
            }
        }
        return false;
    }

    /** 手作業を開始できる条件（レシピ一致・手作業要・未完了・出力空・熱源/日光/液体充足）を満たしているか。 */
    public boolean isReadyForHandWork() {
        DeviceKind kind = this.deviceKind();
        DeviceRecipe recipe = this.currentRecipe();
        if (kind == null || kind.handWorkType() == null || recipe == null || !recipe.requiresHandWork()
                || this.handWorkDone || !this.items.get(OUTPUT).isEmpty()) {
            return false;
        }
        if (kind.requiresHeatSource() && !this.hasHeatSource()) {
            return false;
        }
        if (kind.requiresSky() && !this.hasSkyAccess()) {
            return false;
        }
        return this.water >= recipe.water() && recipe.fluid().equals(this.fluidId);
    }

    public boolean canStartHandWork() {
        return this.isReadyForHandWork();
    }

    /** レシピに一致する材料が入っているが、必要な液体（油・水）が不足または種類不一致か。 */
    public boolean isMissingFluidForMatchedInputs() {
        DeviceKind kind = this.deviceKind();
        DeviceRecipe recipe = this.currentRecipe();
        if (kind == null || !kind.holdsFluid() || recipe == null || !this.items.get(OUTPUT).isEmpty()) {
            return false;
        }
        return recipe.water() > 0 && (this.water < recipe.water() || !recipe.fluid().equals(this.fluidId));
    }

    public boolean startHandWork(UUID worker) {
        if (!this.isReadyForHandWork()) {
            return false;
        }
        DeviceKind kind = this.deviceKind();
        // 石臼はチェックなしの「回す」、かき氷機だけは削る時にスキルチェックを出す。
        boolean withCheck = kind == DeviceKind.KAKIGORI_SHAVER;
        if (kind.usesSharedWork()) {
            WorkRecordManager.startShared(worker, this.dimension(), this.worldPosition, kind.recipeTypeId(),
                    this.currentMaterials(), kind.handWorkType());
        } else {
            WorkRecordManager.start(worker, this.dimension(), this.worldPosition, kind.recipeTypeId(),
                    this.currentMaterials(), kind.handWorkType(), withCheck);
        }
        return true;
    }

    public boolean completeHoldWork(UUID worker, Vec3 workerPosition) {
        DeviceKind kind = this.deviceKind();
        DeviceRecipe recipe = this.currentRecipe();
        if (kind == null || recipe == null || !recipe.requiresHandWork()
                || this.water < recipe.water() || !this.items.get(OUTPUT).isEmpty()) {
            return false;
        }
        WorkRecordManager.Outcome outcome = WorkRecordManager.completeHold(worker, workerPosition, this.dimension(), this.worldPosition,
                this.currentMaterials(), kind.handWorkType(), this);
        return outcome.result() == WorkResult.COMPLETED;
    }

    public boolean completeSharedWork(UUID worker, Vec3 workerPosition, List<CheckOutcome> outcomes) {
        DeviceKind kind = this.deviceKind();
        DeviceRecipe recipe = this.currentRecipe();
        if (kind == null || recipe == null || !recipe.requiresHandWork()
                || this.water < recipe.water() || !this.items.get(OUTPUT).isEmpty()) {
            return false;
        }
        WorkRecordManager.Outcome outcome = WorkRecordManager.completeShared(worker, workerPosition,
                this.dimension(), this.worldPosition, outcomes, this);
        return outcome.result() == WorkResult.COMPLETED;
    }

    public boolean autoWork() {
        if (this.level == null || this.level.isClientSide()) {
            return false;
        }
        DeviceKind kind = this.deviceKind();
        DeviceRecipe recipe = this.currentRecipe();
        if (kind == null || kind.handWorkType() == null || recipe == null || !recipe.requiresHandWork()
                || this.water < recipe.water() || !recipe.fluid().equals(this.fluidId)
                || !this.items.get(OUTPUT).isEmpty()
                || (kind.requiresHeatSource() && !this.hasHeatSource())) {
            return false;
        }
        WorkRecordManager.Outcome outcome = WorkRecordManager.auto(this.worldPosition,
                kind.recipeTypeId(), this.currentMaterials(), kind.handWorkType(), this);
        return outcome.result() == WorkResult.COMPLETED;
    }

    public List<ItemStack> currentMaterials() {
        List<ItemStack> materials = new ArrayList<>();
        for (int slot = INPUT_A; slot < OUTPUT; slot++) {
            ItemStack stack = this.items.get(slot);
            if (!stack.isEmpty()) {
                materials.add(stack);
            }
        }
        return materials;
    }

    public boolean isWithinReach(Vec3 workerPosition, BlockPos pos) {
        return WorkSite.withinBlockReach(workerPosition, this.worldPosition);
    }

    public void finish(Quality quality) {
        DeviceKind kind = this.deviceKind();
        DeviceRecipe recipe = this.currentRecipe();
        if (kind == null || recipe == null || !recipe.requiresHandWork() || !this.items.get(OUTPUT).isEmpty()) {
            return;
        }
        if (this.handWorkDone) {
            // 2人が同じ器具で個別の作業を同時に始めた時、後から終えた方で出来と待ち時間を上書きしない（先に終えた方の出来を採る）。
            return;
        }
        this.pendingQuality = quality;
        this.pendingAuto = QualityRules.isAutoPath();
        this.handWorkDone = true;
        this.resetProgress();
        if (!kind.waitsAfterHandWork()) {
            // 手作業・スキルチェックの完了と同時に出来上がる（熱・液体の条件が崩れていたら serverTick で拾う）。
            if (this.canRunNow(kind, recipe)) {
                this.produce(recipe);
            }
        } else if (WaitTime.requiredTicks(recipe.durationTicks()) <= 1L) {
            this.produce(recipe);
        }
        this.setChanged();
    }

    /** 熱・天気・液体の条件が今そろっているか。手作業完了時に即座に仕上げてよいかの判定。 */
    private boolean canRunNow(DeviceKind kind, DeviceRecipe recipe) {
        if (kind.needsHeat() && !this.hasHeatSource()) {
            return false;
        }
        if (kind.requiresSky() && !this.hasSkyAccess()) {
            return false;
        }
        return this.water >= recipe.water() && recipe.fluid().equals(this.fluidId);
    }

    public int slotCount() {
        return SLOTS;
    }

    public ItemStack stackInSlot(int slot) {
        return this.items.get(slot);
    }

    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        if (stack.isEmpty() || slot < 0 || slot >= OUTPUT || !this.isItemValid(slot, stack)) {
            return stack;
        }
        ItemStack current = this.items.get(slot);
        // IItemHandler contract: a simulated insert returns the same remainder as the real one,
        // otherwise pipes and hoppers read "nothing fits" and never fill the device.
        int limit = Math.min(64, stack.getMaxStackSize());
        if (current.isEmpty()) {
            int move = Math.min(stack.getCount(), limit);
            if (!simulate) {
                this.items.set(slot, stack.copyWithCount(move));
                this.onInputChanged(slot);
                this.setChanged();
            }
            return move <= 0 ? stack : stack.copyWithCount(stack.getCount() - move);
        }
        if (!com.kuronami.ricetomeetyou.compat.ItemStacks.same(current, stack)) {
            return stack;
        }
        int move = Math.min(limit - current.getCount(), stack.getCount());
        if (!simulate && move > 0) {
            // 同じ物の継ぎ足しはレシピを変えない（材料は個数を見ない）。済んだ手作業と待ちを消さない。
            current.grow(move);
            this.setChanged();
        }
        return move <= 0 ? stack : stack.copyWithCount(stack.getCount() - move);
    }

    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        if (amount <= 0 || slot < 0 || slot >= SLOTS) {
            return ItemStack.EMPTY;
        }
        ItemStack current = this.items.get(slot);
        if (current.isEmpty()) {
            return ItemStack.EMPTY;
        }
        int take = Math.min(amount, current.getCount());
        ItemStack result = current.copy();
        result.setCount(take);
        if (!simulate) {
            current.shrink(take);
            this.onInputChanged(slot);
            this.setChanged();
        }
        return result;
    }

    private void onInputChanged(int slot) {
        this.recipeCache.invalidate();
        if (slot < OUTPUT) {
            this.pendingQuality = null;
            this.handWorkDone = false;
            this.resetProgress();
        } else {
            this.pendingQuality = null;
            this.handWorkDone = false;
        }
    }

    public void setStackInSlot(int slot, ItemStack stack) {
        if (slot >= 0 && slot < SLOTS) {
            this.items.set(slot, stack);
            this.onInputChanged(slot);
            this.setChanged();
        }
    }

    public boolean isItemValid(int slot) {
        return slot >= 0 && slot < OUTPUT;
    }

    public boolean isItemValid(int slot, ItemStack stack) {
        if (!this.isItemValid(slot) || stack.isEmpty()) {
            return false;
        }
        if (this.deviceKind() == DeviceKind.FRYER && stack.is(DeviceTags.FRYER_OILS)) {
            return false;
        }
        return true;
    }

    public boolean holdsFluid() {
        DeviceKind kind = this.deviceKind();
        return kind != null && kind.holdsFluid();
    }

    public boolean holdsWater() {
        return this.holdsFluid();
    }

    //? if >=1.21.11 {
    /*public Identifier fluidId() {
    *///?} else {
    public ResourceLocation fluidId() {
    //?}
        return this.fluidId;
    }

    //? if >=1.21.11 {
    /*public Identifier acceptedFluid() {
    *///?} else {
    public ResourceLocation acceptedFluid() {
    //?}
        DeviceKind kind = this.deviceKind();
        if (kind == null || !kind.holdsFluid()) {
            return null;
        }
        DeviceRecipe recipe = this.currentRecipe();
        if (recipe != null) {
            return recipe.fluid();
        }
        return kind.defaultFluid();
    }

    public int fluidAmount() {
        return this.water;
    }

    public int waterAmount() {
        return this.water;
    }

    public int waterCapacity() {
        return WATER_CAPACITY;
    }

    public boolean fillFromBucket() {
        if (!this.holdsFluid() || !WATER_ID.equals(this.acceptedFluid())
                || (this.water > 0 && !WATER_ID.equals(this.fluidId))
                || this.water + BUCKET_AMOUNT > WATER_CAPACITY) {
            return false;
        }
        this.fluidId = WATER_ID;
        this.water += BUCKET_AMOUNT;
        this.setChanged();
        return true;
    }

    //? if >=1.21.11 {
    /*public int fillFluid(Identifier id, int amount, boolean simulate) {
    *///?} else {
    public int fillFluid(ResourceLocation id, int amount, boolean simulate) {
    //?}
        //? if >=1.21.11 {
        /*Identifier accepted = this.acceptedFluid();
        *///?} else {
        ResourceLocation accepted = this.acceptedFluid();
        //?}
        if (id == null || !this.holdsFluid() || accepted == null || !accepted.equals(id) || amount <= 0) {
            return 0;
        }
        if (this.water > 0 && !id.equals(this.fluidId)) {
            return 0;
        }
        int added = Math.min(amount, WATER_CAPACITY - this.water);
        if (!simulate && added > 0) {
            this.fluidId = id;
            this.water += added;
            this.setChanged();
        }
        return added;
    }

    public int fillWater(int amount, boolean simulate) {
        return this.fillFluid(WATER_ID, amount, simulate);
    }

    public int drainFluid(int amount, boolean simulate) {
        int drained = Math.min(Math.max(0, amount), this.water);
        if (!simulate && drained > 0) {
            this.water -= drained;
            this.setChanged();
        }
        return drained;
    }

    public int drainWater(int amount, boolean simulate) {
        return this.drainFluid(amount, simulate);
    }

    public int progress() {
        return this.progress;
    }

    //? if >=1.21.11 {
    /*public Identifier activeRecipeId() {
    *///?} else {
    public ResourceLocation activeRecipeId() {
    //?}
        return this.activeRecipe;
    }

    public void setChanged() {
        super.setChanged();
        if (this.level != null && !this.level.isClientSide()) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
        }
    }

    public void dropContents() {
        if (this.level != null && !this.level.isClientSide()) {
            for (int slot = 0; slot < this.items.size(); slot++) {
                ItemStack stack = this.items.get(slot);
                if (!stack.isEmpty()) {
                    net.minecraft.world.Containers.dropItemStack(this.level, this.worldPosition.getX(),
                            this.worldPosition.getY(), this.worldPosition.getZ(), stack.copy());
                }
            }
        }
        for (int slot = 0; slot < this.items.size(); slot++) {
            this.items.set(slot, ItemStack.EMPTY);
        }
        this.pendingQuality = null;
        this.pendingAuto = false;
        this.handWorkDone = false;
        this.resetProgress();
        this.recipeCache.invalidate();
        this.setChanged();
    }

    //? if >=1.21.11 {
    /*@Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        dropContents();
    }
    *///?}

    @Override
    public void setRemoved() {
        DeviceLoopHook.onRemoved(this);
        super.setRemoved();
    }

    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    //? if >=1.21.11 {
    /*public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return this.saveCustomOnly(registries);
    }
    *///?} else if >=1.21 {
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        this.saveAdditional(tag, registries);
        return tag;
    }

    //?} else if <1.21 {
    /*    public CompoundTag getUpdateTag() {
        CompoundTag tag = new CompoundTag();
        this.saveAdditional(tag);
        return tag;
    }
    *///?}
    //? if <1.21 {
    /*public void readUpdateTag(CompoundTag tag) {
        this.load(tag);
    }
    *///?} else if <1.21.11 {
    public void readUpdateTag(CompoundTag tag, HolderLookup.Provider registries) {
        this.loadAdditional(tag, registries);
    }
    //?}

    //? if >=1.21.11 {
    /*protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putString("fluid", this.fluidId.toString());
        output.putInt("water", this.water);
        output.putInt("progress", this.progress);
        output.putBoolean("handWorkDone", this.handWorkDone);
        if (this.pendingQuality != null) {
            output.putString("pendingQuality", this.pendingQuality.getSerializedName());
        }
        output.putBoolean("pendingAuto", this.pendingAuto);
        ValueOutput.TypedOutputList<ItemStack> list = output.list("Items", ItemStack.OPTIONAL_CODEC);
        for (int i = 0; i < SLOTS; i++) {
            list.add(this.items.get(i));
        }
    }
    *///?} else if >=1.21 {
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putString("fluid", this.fluidId.toString());
        tag.putInt("water", this.water);
        tag.putInt("progress", this.progress);
        tag.putBoolean("handWorkDone", this.handWorkDone);
        if (this.pendingQuality != null) {
            tag.putString("pendingQuality", this.pendingQuality.getSerializedName());
        }
        tag.putBoolean("pendingAuto", this.pendingAuto);
        ListTag list = new ListTag();
        for (int i = 0; i < SLOTS; i++) {
            ItemStack stack = this.items.get(i);
            list.add(stack.isEmpty() ? new CompoundTag() : (CompoundTag) stack.save(registries));
        }
        tag.put("Items", list);
    }

    //?} else if <1.21 {
    /*    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putString("fluid", this.fluidId.toString());
        tag.putInt("water", this.water);
        tag.putInt("progress", this.progress);
        tag.putBoolean("handWorkDone", this.handWorkDone);
        if (this.pendingQuality != null) {
            tag.putString("pendingQuality", this.pendingQuality.getSerializedName());
        }
        tag.putBoolean("pendingAuto", this.pendingAuto);
        ListTag list = new ListTag();
        for (int i = 0; i < SLOTS; i++) {
            ItemStack stack = this.items.get(i);
            list.add(stack.isEmpty() ? new CompoundTag() : (CompoundTag) com.kuronami.ricetomeetyou.compat.ItemStacks.save1201(stack));
        }
        tag.put("Items", list);
    }
    *///?}
    //? if >=1.21.11 {
    /*protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        String savedFluid = input.getStringOr("fluid", "");
        this.fluidId = savedFluid.isEmpty() ? WATER_ID : Identifier.parse(savedFluid);
        this.water = input.getIntOr("water", 0);
        this.progress = input.getIntOr("progress", 0);
        this.handWorkDone = input.getBooleanOr("handWorkDone", false);
        this.pendingAuto = input.getBooleanOr("pendingAuto", false);
        this.pendingQuality = null;
        String savedQuality = input.getStringOr("pendingQuality", "");
        for (Quality quality : Quality.values()) {
            if (quality.getSerializedName().equals(savedQuality)) {
                this.pendingQuality = quality;
                break;
            }
        }
        int slot = 0;
        for (ItemStack entry : input.listOrEmpty("Items", ItemStack.OPTIONAL_CODEC)) {
            if (slot >= SLOTS) {
                break;
            }
            this.items.set(slot++, entry);
        }
        this.recipeCache.invalidate();
    }
    *///?} else if >=1.21 {
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        String savedFluid = tag.getString("fluid");
        this.fluidId = savedFluid.isEmpty() ? WATER_ID : com.kuronami.ricetomeetyou.compat.RL.of(savedFluid);
        this.water = tag.getInt("water");
        this.progress = tag.getInt("progress");
        this.handWorkDone = tag.getBoolean("handWorkDone");
        this.pendingAuto = tag.getBoolean("pendingAuto");
        this.pendingQuality = null;
        String savedQuality = tag.getString("pendingQuality");
        for (Quality quality : Quality.values()) {
            if (quality.getSerializedName().equals(savedQuality)) {
                this.pendingQuality = quality;
                break;
            }
        }
        ListTag list = tag.getList("Items", Tag.TAG_COMPOUND);
        for (int i = 0; i < Math.min(SLOTS, list.size()); i++) {
            CompoundTag entry = list.getCompound(i);
            this.items.set(i, entry.isEmpty() ? ItemStack.EMPTY : ItemStack.parseOptional(registries, entry));
        }
        this.recipeCache.invalidate();
    }

    //?} else if <1.21 {
    /*    public void load(CompoundTag tag) {
        super.load(tag);
        String savedFluid = tag.getString("fluid");
        this.fluidId = savedFluid.isEmpty() ? WATER_ID : com.kuronami.ricetomeetyou.compat.RL.of(savedFluid);
        this.water = tag.getInt("water");
        this.progress = tag.getInt("progress");
        this.handWorkDone = tag.getBoolean("handWorkDone");
        this.pendingAuto = tag.getBoolean("pendingAuto");
        this.pendingQuality = null;
        String savedQuality = tag.getString("pendingQuality");
        for (Quality quality : Quality.values()) {
            if (quality.getSerializedName().equals(savedQuality)) {
                this.pendingQuality = quality;
                break;
            }
        }
        ListTag list = tag.getList("Items", Tag.TAG_COMPOUND);
        for (int i = 0; i < Math.min(SLOTS, list.size()); i++) {
            CompoundTag entry = list.getCompound(i);
            this.items.set(i, entry.isEmpty() ? ItemStack.EMPTY : com.kuronami.ricetomeetyou.compat.ItemStacks.parse1201(entry));
        }
        this.recipeCache.invalidate();
    }
    *///?}
}
