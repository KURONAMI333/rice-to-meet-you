package com.kuronami.ricetomeetyou.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.kuronami.ricetomeetyou.loot.FabricLootModifiers;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;

/** NeoForge の LootModifier は生成された一覧を後処理する。バニラの同じ場所で同じ6本を呼ぶ。 */
@Mixin(LootTable.class)
public abstract class FabricLootTableMixin {

    @Inject(method = "getRandomItems(Lnet/minecraft/world/level/storage/loot/LootContext;)"
            + "Lit/unimi/dsi/fastutil/objects/ObjectArrayList;", at = @At("RETURN"))
    private void riceToMeetYouModifyLoot(LootContext context,
                                         CallbackInfoReturnable<ObjectArrayList<ItemStack>> cir) {
        FabricLootModifiers.apply(cir.getReturnValue(), context, (LootTable) (Object) this);
    }
}
