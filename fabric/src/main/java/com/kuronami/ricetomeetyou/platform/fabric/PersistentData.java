package com.kuronami.ricetomeetyou.platform.fabric;

import com.kuronami.ricetomeetyou.RiceToMeetYou;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentTarget;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

/** NeoForge の Entity#getPersistentData と同じく、NBT としてセーブされるEntityごとの任意のデータ。 */
public final class PersistentData {

    public static final AttachmentType<CompoundTag> ATTACHMENT = AttachmentRegistry.<CompoundTag>builder()
            .persistent(CompoundTag.CODEC)
            .initializer(CompoundTag::new)
            .buildAndRegister(com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID, "persistent_data"));

    private PersistentData() {
    }

    /** 初期化時に呼び、アタッチメントを登録させてからゲームロジックが使えるようにする。 */
    public static void register() {
        ATTACHMENT.identifier();
    }

    public static CompoundTag get(Entity entity) {
        return ((AttachmentTarget) entity).getAttachedOrCreate(ATTACHMENT);
    }
}
