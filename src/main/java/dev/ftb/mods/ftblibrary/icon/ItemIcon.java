package dev.ftb.mods.ftblibrary.icon;

import java.util.Objects;

import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.JsonToNBT;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;

import org.jspecify.annotations.Nullable;

import dev.ftb.mods.ftblibrary.FTBLibrary;
import dev.ftb.mods.ftblibrary.client.icon.IconRenderer;
import dev.ftb.mods.ftblibrary.client.icon.ItemIconRenderer;
import dev.ftb.mods.ftblibrary.util.Lazy;

/**
 * An item drawn as an icon. Upstream keeps an {@code ItemStackTemplate} (item, count, component patch); here it is the
 * 1.7.10 equivalent: item, count, metadata (the "damage" of the string form) and NBT, copied into a fresh stack when
 * needed. String form: {@code item:<id> [count [meta [nbt]]]}, as upstream writes it.
 */
public class ItemIcon extends Icon<ItemIcon> implements IResourceIcon {

    private final Template stack;

    private ItemIcon(Template is) {
        stack = is;
    }

    /** The parts of an item stack an icon needs; {@link #create()} makes a new stack each time. */
    public record Template(Item item, int count, int meta, @Nullable NBTTagCompound tag) {

        public static Template of(ItemStack stack) {
            NBTTagCompound tag = stack.getTagCompound();
            return new Template(
                stack.getItem(),
                stack.stackSize,
                stack.getItemDamage(),
                tag == null ? null : (NBTTagCompound) tag.copy());
        }

        public ItemStack create() {
            ItemStack s = new ItemStack(item, count, meta);
            if (tag != null) {
                s.setTagCompound((NBTTagCompound) tag.copy());
            }
            return s;
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof Template t && item == t.item
                && count == t.count
                && meta == t.meta
                && Objects.equals(tag, t.tag);
        }

        @Override
        public int hashCode() {
            return Objects.hash(Item.getIdFromItem(item), count, meta, tag);
        }
    }

    public static ItemIcon ofTemplate(Template stack) {
        return new ItemIcon(stack);
    }

    public static Icon<?> ofItemStack(ItemStack stack) {
        if (stack == null || stack.getItem() == null) {
            return empty();
        } else if (stack.getItem() instanceof CustomIconItem c) {
            return c.getCustomIcon(stack);
        }

        return new ItemIcon(Template.of(stack));
    }

    public static Icon<?> ofItem(Item item) {
        return item == null ? empty() : new ItemIcon(new Template(item, 1, 0, null));
    }

    private static Item barrier() {
        // 1.7.10 has no barrier block: the missing-item stand-in is bedrock, as obviously "not right".
        return Item.getItemFromBlock(Blocks.bedrock);
    }

    public static Icon<?> parse(String lazyStackString) {
        if (lazyStackString.isEmpty()) {
            return empty();
        }

        return new LazyIcon(Lazy.of(() -> {
            var fields = lazyStackString.split(" ", 4);
            Object found = Item.itemRegistry.getObject(fields[0]);
            Item item = found instanceof Item i ? i : barrier();
            int count = fields.length >= 2 && !fields[1].equals("1") ? Integer.parseInt(fields[1]) : 1;
            int meta = fields.length >= 3 ? Integer.parseInt(fields[2]) : 0;

            NBTTagCompound tag = null;
            if (fields.length >= 4 && !fields[3].equals("null")) {
                try {
                    NBTBase parsed = JsonToNBT.func_150315_a(fields[3]);
                    if (parsed instanceof NBTTagCompound c) {
                        tag = c;
                    }
                } catch (Exception ex) {
                    FTBLibrary.LOGGER.error("can't parse NBT for item icon: {} ({})", lazyStackString, ex.getMessage());
                }
            }

            return new ItemIcon(new Template(item, count, meta, tag));
        })) {

            @Override
            public String toString() {
                return "item:" + lazyStackString;
            }
        };
    }

    public Template getStack() {
        return stack;
    }

    public String toString() {
        var builder = new StringBuilder("item:");
        builder.append(Item.itemRegistry.getNameForObject(stack.item()));
        var count = stack.count();
        var damage = stack.meta();
        var nbt = stack.tag();

        if (count > 1 || damage > 0 || nbt != null) {
            builder.append(' ')
                .append(count);
        }
        if (damage > 0 || nbt != null) {
            builder.append(' ')
                .append(damage);
        }
        if (nbt != null) {
            builder.append(' ')
                .append(nbt);
        }

        return builder.toString();
    }

    public int hashCode() {
        return getStack().hashCode();
    }

    public boolean equals(Object o) {
        return o == this || o instanceof ItemIcon && getStack().equals(((ItemIcon) o).getStack());
    }

    @Override
    @Nullable
    public Object getIngredient() {
        return getStack().create();
    }

    @Override
    public IconRenderer<ItemIcon> getRenderer() {
        return ItemIconRenderer.INSTANCE;
    }

    @Override
    public ResourceLocation getResourceId() {
        return new ResourceLocation(Item.itemRegistry.getNameForObject(stack.item()));
    }
}
