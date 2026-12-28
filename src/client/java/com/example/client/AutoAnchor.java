package com.example.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class AutoAnchor {
    private static KeyMapping key;
    private static int step = 0;
    private static BlockPos anchorPos;

    public static void init() {
        key = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.voidx.autoanchor",
            InputConstants.KEY_V,
            // key V
            KeyMapping.Category.MISC));
        ClientTickEvents.END_CLIENT_TICK.register(AutoAnchor::tick);
    }

    private static int find(Minecraft mc, net.minecraft.world.item.Item item) {
        for (int i = 0; i < 9; i++) {
            if (mc.player.getInventory().getItem(i).is(item)) return i;
        }
        return -1;
    }

    private static void use(Minecraft mc, BlockHitResult hit) {
        mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, hit);
        mc.player.swing(InteractionHand.MAIN_HAND, true);
    }

    private static void tick(Minecraft mc) {
        if (mc.player == null || mc.level == null || mc.gameMode == null) return;

        if (step == 0) {
            if (!key.consumeClick()) return;
            if (!(mc.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) return;
            int a = find(mc, Items.RESPAWN_ANCHOR);
            if (a < 0) return;
            mc.player.getInventory().setSelectedSlot(a);
            use(mc, hit);
            anchorPos = hit.getBlockPos().relative(hit.getDirection());
            step = 1;
            return;
        }

        if (!mc.level.getBlockState(anchorPos).is(Blocks.RESPAWN_ANCHOR)) {
            step = 0;
            return;
        }
        BlockHitResult onAnchor = new BlockHitResult(
            Vec3.atCenterOf(anchorPos), net.minecraft.core.Direction.UP, anchorPos, false);

        if (step == 1) {
            int g = find(mc, Items.GLOWSTONE);
            if (g < 0) { step = 0; return; }
            mc.player.getInventory().setSelectedSlot(g);
            use(mc, onAnchor);
            step = 2;
        } else if (step == 2) {
            int other = -1;
            for (int i = 0; i < 9; i++) {
                if (!mc.player.getInventory().getItem(i).is(Items.GLOWSTONE)) { other = i; break; }
            }
            if (other < 0) { step = 0; return; }
            mc.player.getInventory().setSelectedSlot(other);
            use(mc, onAnchor);
            step = 0;
        }
    }
}
