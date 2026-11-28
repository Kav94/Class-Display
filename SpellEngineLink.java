// Class Display - Kav94
package com.kav94.class_display.book;

import net.minecraft.component.ComponentType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;

import java.lang.reflect.Method;
import java.util.List;

// everything here is reflection on purpose, so the mod never hard-depends on spell engine
public final class SpellEngineLink {
    private static final Identifier CONTAINER_COMPONENT = Identifier.of("spell_engine", "spell_container");
    private static final Identifier BOOK_ITEM = Identifier.of("spell_engine", "spell_book");
    private static final TagKey<net.minecraft.item.Item> BOOK_TAG = TagKey.of(RegistryKeys.ITEM, Identifier.of("spell_engine", "spell_books"));

    private static Method trinketLookup;
    private static boolean trinketLookupDead;
    private static Method poolGetter;
    private static boolean poolGetterDead;

    private SpellEngineLink() {
    }

    public static boolean isBook(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        Identifier id = Registries.ITEM.getId(stack.getItem());
        return id.equals(BOOK_ITEM) || id.getPath().contains("spell_book") || stack.isIn(BOOK_TAG);
    }

    public static ItemStack equippedBook(PlayerEntity player) {
        if (player == null) {
            return null;
        }
        ItemStack fromSlot = fromTrinkets(player);
        if (fromSlot != null) {
            return fromSlot;
        }
        ItemStack offHand = player.getOffHandStack();
        return isBook(offHand) ? offHand : null;
    }

    private static ItemStack fromTrinkets(PlayerEntity player) {
        if (trinketLookupDead) {
            return null;
        }
        try {
            if (trinketLookup == null) {
                Class<?> helper = Class.forName("net.spell_engine.fabric.compat.trinkets.TrinketsCompat");
                if (!(Boolean) helper.getMethod("isEnabled").invoke(null)) {
                    trinketLookupDead = true;
                    return null;
                }
                trinketLookup = helper.getMethod("getEquippedStacks", PlayerEntity.class);
            }
            if (trinketLookup.invoke(null, player) instanceof List<?> stacks) {
                for (Object o : stacks) {
                    if (o instanceof ItemStack s && isBook(s)) {
                        return s;
                    }
                }
            }
        } catch (Throwable t) {
            trinketLookupDead = true;
        }
        return null;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static Identifier poolOf(ItemStack stack) {
        if (poolGetterDead || stack == null || stack.isEmpty()) {
            return null;
        }
        try {
            ComponentType type = Registries.DATA_COMPONENT_TYPE.get(CONTAINER_COMPONENT);
            Object container = type == null ? null : stack.get(type);
            if (container == null) {
                return null;
            }
            if (poolGetter == null) {
                poolGetter = container.getClass().getMethod("pool");
            }
            return poolGetter.invoke(container) instanceof String s && !s.isBlank() ? Identifier.tryParse(s.trim()) : null;
        } catch (Throwable t) {
            poolGetterDead = true;
            return null;
        }
    }
}
