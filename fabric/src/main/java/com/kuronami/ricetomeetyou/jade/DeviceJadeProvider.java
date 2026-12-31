package com.kuronami.ricetomeetyou.jade;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.device.DeviceBlockEntity;
import com.kuronami.ricetomeetyou.device.DeviceKind;
import com.kuronami.ricetomeetyou.device.DeviceRecipe;
import com.kuronami.ricetomeetyou.device.WaitTime;

import net.minecraft.ChatFormatting;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
//? if >=1.21.11 {
/* import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.world.item.ItemStack;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.TooltipPosition;
import snownee.jade.api.ui.BoxStyle;
//? if >=26.1 {
/*import snownee.jade.api.ui.JadeUI;
import snownee.jade.api.view.ProgressView;
*///?} else {
import snownee.jade.api.ui.IElementHelper;
//?}

/** 器具12種。完成品・液体の量・熱と日光の不足・進み具合を出す。 */
public final class DeviceJadeProvider implements IServerDataProvider<BlockAccessor>, IBlockComponentProvider {

    public static final DeviceJadeProvider INSTANCE = new DeviceJadeProvider();

    //? if >=1.21.11 {
    /* private static final Identifier UID = Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "device");
    *///?} else if >=1.21 {
    private static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath(RiceToMeetYou.MODID, "device");
    //?} else {
    /*private static final ResourceLocation UID = com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID, "device");
    *///?}
    private static final String OUTPUT = "washokuOutput";
    private static final String FLUID = "washokuFluid";
    private static final String FLUID_CAPACITY = "washokuFluidCapacity";
    private static final String FLUID_ID = "washokuFluidId";
    private static final String NO_HEAT = "washokuNoHeat";
    private static final String NO_SKY = "washokuNoSky";
    private static final String MISSING_FLUID = "washokuMissingFluid";
    private static final String HAND_WORK_READY = "washokuHandWorkReady";
    private static final String PROGRESS = "washokuProgress";
    private static final String PERCENT = "washokuPercent";

    private DeviceJadeProvider() {
    }

    /** Jade 標準の minecraft:fluid_storage（BODY + 1000）より後に実行し、未登録油の空タンクバーを除去する。 */
    @Override
    public int getDefaultPriority() {
        return TooltipPosition.BODY + 1001;
    }

    @Override
    //? if >=1.21.11 {
    /* public Identifier getUid() {
    *///?} else {
    public ResourceLocation getUid() {
    //?}
        return UID;
    }

    @Override
    public void appendServerData(CompoundTag data, BlockAccessor accessor) {
        if (!(accessor.getBlockEntity() instanceof DeviceBlockEntity device)) {
            return;
        }
        DeviceKind kind = device.deviceKind();
        if (kind == null) {
            return;
        }
        HolderLookup.Provider registries = accessor.getLevel().registryAccess();
        if (kind.holdsFluid()) {
            data.putInt(FLUID, device.fluidAmount());
            data.putInt(FLUID_CAPACITY, device.waterCapacity());
            data.putString(FLUID_ID, device.fluidAmount() > 0
                    ? device.fluidId().toString()
                    : (kind.defaultFluid() == null ? "" : kind.defaultFluid().toString()));
            data.remove("minecraft:fluid_storage");
            data.remove("JadeFluidStorage");
        }
        int progress = device.progress();
        DeviceRecipe recipe = device.currentRecipe();
        // 熱・日光の不足は作業中だけ出す。何も入れていない器具に「熱なし」を出しても直しようがない。
        boolean working = !device.currentMaterials().isEmpty() || (progress > 0 && recipe != null);
        if (working && kind.needsHeat() && !device.hasHeatSource()) {
            data.putBoolean(NO_HEAT, true);
        }
        if (working && kind.requiresSky() && !device.hasSkyAccess()) {
            data.putBoolean(NO_SKY, true);
        }
        if (device.isMissingFluidForMatchedInputs() && recipe != null) {
            data.putString(MISSING_FLUID, DeviceBlockEntity.OIL_ID.equals(recipe.fluid()) ? "oil" : "water");
        }
        if (device.isReadyForHandWork()) {
            data.putInt(HAND_WORK_READY, kind == DeviceKind.POT ? 2 : 1);
        }
        JadeStacks.put(data, OUTPUT, device.stackInSlot(DeviceBlockEntity.OUTPUT), registries);
        boolean instantHandWork = recipe != null && recipe.requiresHandWork()
                && kind.handWorkType() != null && !kind.waitsAfterHandWork();
        if (progress > 0 && recipe != null && !instantHandWork) {
            long required = WaitTime.requiredTicks(recipe.durationTicks());
            float fraction = Math.min(1.0F, (float) progress / (float) required);
            data.putFloat(PROGRESS, fraction);
            data.putInt(PERCENT, Math.round(fraction * 100.0F));
        }
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        CompoundTag data = accessor.getServerData();
        HolderLookup.Provider registries = accessor.getLevel().registryAccess();
        ItemStack output = JadeStacks.get(data, OUTPUT, registries);
        if (!output.isEmpty()) {
            tooltip.add(JadeStacks.name(output));
        }
        //? if >=26.1 {
        /* if (data.contains(FLUID)) {
            data.remove("minecraft:fluid_storage");
            data.remove("JadeFluidStorage");
            tooltip.remove(Identifier.fromNamespaceAndPath("minecraft", "fluid_storage"));
            tooltip.add(Component.translatable(fluidKey(data.getStringOr(FLUID_ID, "")))
                    .append(Component.literal(": " + data.getIntOr(FLUID, 0) + " / " + data.getIntOr(FLUID_CAPACITY, 0) + " mB")
                            .withStyle(ChatFormatting.GRAY)));
        }
        if (data.getBooleanOr(NO_HEAT, false)) {
            tooltip.add(Component.translatable("jade.rice_to_meet_you.no_heat").withStyle(ChatFormatting.GRAY));
        }
        if (data.getBooleanOr(NO_SKY, false)) {
            tooltip.add(Component.translatable("jade.rice_to_meet_you.no_sunlight").withStyle(ChatFormatting.GRAY));
        }
        String missingFluid26 = data.getStringOr(MISSING_FLUID, "");
        if ("oil".equals(missingFluid26)) {
            tooltip.add(Component.translatable("jade.rice_to_meet_you.no_oil").withStyle(ChatFormatting.GRAY));
        } else if ("water".equals(missingFluid26)) {
            tooltip.add(Component.translatable("jade.rice_to_meet_you.no_water").withStyle(ChatFormatting.GRAY));
        }
        int handWorkReady26 = data.getIntOr(HAND_WORK_READY, 0);
        if (handWorkReady26 == 1) {
            tooltip.add(Component.translatable("jade.rice_to_meet_you.hand_work_ready").withStyle(ChatFormatting.GOLD));
        } else if (handWorkReady26 == 2) {
            tooltip.add(Component.translatable("jade.rice_to_meet_you.strainer_ready").withStyle(ChatFormatting.GOLD));
        }
        if (data.contains(PROGRESS)) {
            ProgressView view = new ProgressView(ProgressView.Part.of(data.getFloat(PROGRESS).orElse(0F), 0xFFC97B22),
                    Component.literal(data.getIntOr(PERCENT, 0) + "%").withStyle(ChatFormatting.WHITE),
                    JadeUI.progressStyle(), BoxStyle.nestedBox());
            tooltip.add(JadeUI.progress(view));
        }
        *///?} else {
        if (data.contains(FLUID)) {
            data.remove("minecraft:fluid_storage");
            data.remove("JadeFluidStorage");
            //? if >=1.21 {
            tooltip.remove(ResourceLocation.fromNamespaceAndPath("minecraft", "fluid_storage"));
            //?} else {
            /*tooltip.remove(new ResourceLocation("minecraft", "fluid_storage"));
            *///?}
            tooltip.add(Component.translatable(fluidKey(data.getString(FLUID_ID)))
                    .append(Component.literal(": " + data.getInt(FLUID) + " / " + data.getInt(FLUID_CAPACITY) + " mB")
                            .withStyle(ChatFormatting.GRAY)));
        }
        if (data.getBoolean(NO_HEAT)) {
            tooltip.add(Component.translatable("jade.rice_to_meet_you.no_heat").withStyle(ChatFormatting.GRAY));
        }
        if (data.getBoolean(NO_SKY)) {
            tooltip.add(Component.translatable("jade.rice_to_meet_you.no_sunlight").withStyle(ChatFormatting.GRAY));
        }
        String missingFluid = data.getString(MISSING_FLUID);
        if ("oil".equals(missingFluid)) {
            tooltip.add(Component.translatable("jade.rice_to_meet_you.no_oil").withStyle(ChatFormatting.GRAY));
        } else if ("water".equals(missingFluid)) {
            tooltip.add(Component.translatable("jade.rice_to_meet_you.no_water").withStyle(ChatFormatting.GRAY));
        }
        int handWorkReady = data.getInt(HAND_WORK_READY);
        if (handWorkReady == 1) {
            tooltip.add(Component.translatable("jade.rice_to_meet_you.hand_work_ready").withStyle(ChatFormatting.GOLD));
        } else if (handWorkReady == 2) {
            tooltip.add(Component.translatable("jade.rice_to_meet_you.strainer_ready").withStyle(ChatFormatting.GOLD));
        }
        if (data.contains(PROGRESS)) {
            IElementHelper helper = IElementHelper.get();
            //? if >=1.21 {
            tooltip.add(helper.progress(data.getFloat(PROGRESS), Component.literal(data.getInt(PERCENT) + "%").withStyle(ChatFormatting.WHITE),
                    helper.progressStyle().color(0xFFC97B22, 0xFF9C5914).textColor(0xFFFFFFFF), BoxStyle.getNestedBox(), false));
            //?} else {
            /*tooltip.add(helper.progress(data.getFloat(PROGRESS), Component.literal(data.getInt(PERCENT) + "%").withStyle(ChatFormatting.WHITE),
                    helper.progressStyle().color(0xFFC97B22, 0xFF9C5914).textColor(0xFFFFFFFF), BoxStyle.DEFAULT, false));
            *///?}
        }
        //?}
    }

    private static String fluidKey(String fluidId) {
        if ((RiceToMeetYou.MODID + ":soybean_oil").equals(fluidId)) {
            return "jade.rice_to_meet_you.fluid.soybean_oil";
        }
        if ("minecraft:water".equals(fluidId)) {
            return "jade.rice_to_meet_you.fluid.water";
        }
        return "jade.rice_to_meet_you.fluid";
    }
}
