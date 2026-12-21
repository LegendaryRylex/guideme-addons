package dev.rylex.gmaddons.client.tag;

import guideme.compiler.PageCompiler;
import guideme.compiler.tags.BlockTagCompiler;
import guideme.document.block.LytBlockContainer;
import guideme.libs.mdast.mdx.model.MdxJsxElementFields;
import guideme.style.TextStyle;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public final class ItemStatsTag extends BlockTagCompiler {
    private static final DecimalFormat NUMBER = new DecimalFormat("0.##");
    private static final int SMELT_TICKS = 200;
    private static final List<Tool> TOOLS = List.of(
            new Tool(BlockTags.MINEABLE_WITH_PICKAXE, "pickaxe"),
            new Tool(BlockTags.MINEABLE_WITH_AXE, "axe"),
            new Tool(BlockTags.MINEABLE_WITH_SHOVEL, "shovel"),
            new Tool(BlockTags.MINEABLE_WITH_HOE, "hoe"));
    private static final List<Tool> TIERS = List.of(
            new Tool(BlockTags.NEEDS_DIAMOND_TOOL, "diamond"),
            new Tool(BlockTags.NEEDS_IRON_TOOL, "iron"),
            new Tool(BlockTags.NEEDS_STONE_TOOL, "stone"));

    private record Tool(TagKey<Block> tag, String name) {}

    private record Row(String label, String value) {}

    @Override
    public Set<String> getTagNames() {
        return Set.of("ItemStats");
    }

    @Override
    protected void compile(PageCompiler compiler, LytBlockContainer parent, MdxJsxElementFields el) {
        if (Attrs.string(compiler, el, "item") == null) {
            parent.appendError(compiler, "Missing item attribute", el);
            return;
        }
        ItemStack stack = Ui.item(compiler, parent, el, "item");
        if (stack == null) {
            return;
        }

        GmTable table = new GmTable();
        table.setGrid(Ui.line(Ui.BORDER, 1));
        table.setStretch(Boolean.TRUE.equals(Attrs.flag(compiler, parent, el, "fullWidth")));
        table.setMarginTop(5);
        table.setMarginBottom(5);

        int row = 0;
        String title = Attrs.string(compiler, el, "title");
        if (title == null) {
            title = stack.getHoverName().getString();
        }
        if (!title.isEmpty()) {
            GmBox header = cell(null);
            header.setBackground(Ui.CURRENT);
            header.setDirection(GmBox.Direction.ROW);
            header.setAlign(GmBox.Align.CENTER);
            header.setGap(4);
            header.append(GmIcon.item(stack, 16));
            header.append(Ui.text(title, TextStyle.builder().bold(true).build()));
            table.addCell(new GmTable.Cell(header, row++, 0, 1, 2, GmTable.VAlign.MIDDLE, null));
        }
        for (Row stat : rows(stack)) {
            table.addCell(new GmTable.Cell(cell(stat.label()), row, 0, 1, 1, GmTable.VAlign.TOP, null));
            table.addCell(new GmTable.Cell(cell(stat.value()), row, 1, 1, 1, GmTable.VAlign.TOP, null));
            row++;
        }
        parent.append(table);
    }

    private static GmBox cell(String text) {
        GmBox box = new GmBox();
        box.setPadding(3);
        if (text != null) {
            box.append(Ui.text(text));
        }
        return box;
    }

    private static List<Row> rows(ItemStack stack) {
        List<Row> rows = new ArrayList<>();
        rows.add(row("stack_size", Integer.toString(stack.getMaxStackSize())));
        if (stack.isDamageableItem()) {
            rows.add(row("durability", Integer.toString(stack.getMaxDamage())));
        }
        FoodProperties food = stack.get(DataComponents.FOOD);
        if (food != null) {
            rows.add(row("nutrition", Integer.toString(food.nutrition())));
            rows.add(row("saturation", NUMBER.format(food.saturation())));
        }
        ClientLevel level = Minecraft.getInstance().level;
        int burnTime = level == null ? 0 : stack.getBurnTime(RecipeType.SMELTING, level.fuelValues());
        if (burnTime > 0) {
            rows.add(row(
                    "fuel",
                    Ui.translate(
                            "gmaddons.item_stats.fuel_value",
                            NUMBER.format(burnTime / (double) SMELT_TICKS),
                            burnTime)));
        }
        if (stack.getItem() instanceof BlockItem blockItem) {
            Block block = blockItem.getBlock();
            BlockState state = block.defaultBlockState();
            float hardness = state.getDestroySpeed(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
            rows.add(row(
                    "hardness",
                    hardness < 0 ? Ui.translate("gmaddons.item_stats.unbreakable") : NUMBER.format(hardness)));
            rows.add(row("blast_resistance", NUMBER.format(block.getExplosionResistance())));
            String tool = tool(state);
            if (tool != null) {
                rows.add(row("tool", tool));
            }
            if (state.getLightEmission(EmptyBlockGetter.INSTANCE, BlockPos.ZERO) > 0) {
                rows.add(row(
                        "light", Integer.toString(state.getLightEmission(EmptyBlockGetter.INSTANCE, BlockPos.ZERO))));
            }
        }
        return rows;
    }

    private static String tool(BlockState state) {
        Holder<Block> block = state.typeHolder();
        Tool tool = null;
        for (Tool candidate : TOOLS) {
            if (block.is(candidate.tag())) {
                tool = candidate;
                break;
            }
        }
        if (tool == null) {
            return null;
        }
        String name = Ui.translate("gmaddons.item_stats.tool." + tool.name());
        if (!state.requiresCorrectToolForDrops()) {
            return name;
        }
        for (Tool tier : TIERS) {
            if (block.is(tier.tag())) {
                return Ui.translate(
                        "gmaddons.item_stats.tool_tier", Ui.translate("gmaddons.item_stats.tier." + tier.name()), name);
            }
        }
        return Ui.translate("gmaddons.item_stats.tool_required", name);
    }

    private static Row row(String key, String value) {
        return new Row(Ui.translate("gmaddons.item_stats." + key), value);
    }
}
