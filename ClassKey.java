// Class Display - Kav94
package com.kav94.class_display.book;

import net.minecraft.client.resource.language.I18n;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

// pool id for spell engine books, item id for anything else
public record ClassKey(Identifier id) {
    private static final String BOOK_DIR = "spell_book/";

    public static ClassKey of(ItemStack book) {
        Identifier pool = SpellEngineLink.poolOf(book);
        return new ClassKey(pool != null ? pool : Registries.ITEM.getId(book.getItem()));
    }

    public String shortName() {
        String path = id.getPath();
        return path.startsWith(BOOK_DIR) ? path.substring(BOOK_DIR.length()) : path;
    }

    public String langKey() {
        return "class_display.class." + id.getNamespace() + "." + shortName();
    }

    public Text title() {
        String key = langKey();
        return I18n.hasTranslation(key) ? Text.translatable(key) : null;
    }
}
