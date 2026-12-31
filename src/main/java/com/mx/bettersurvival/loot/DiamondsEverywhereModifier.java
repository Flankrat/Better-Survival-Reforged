package com.mx.bettersurvival.loot;

import com.google.common.base.Suppliers;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mx.bettersurvival.init.ModEnchantments;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;
import org.jetbrains.annotations.NotNull;

import java.util.function.Supplier;

/**
 * Diamonds Everywhere: an ore mined with it has a 2% chance per level to drop a diamond as well, as in 1.12.
 * It's part of the ore's own drops, so a cancelled, creative or wrong-tool break gives none.
 */
public class DiamondsEverywhereModifier extends LootModifier {

    public static final Supplier<Codec<DiamondsEverywhereModifier>> CODEC = Suppliers
            .memoize(() -> RecordCodecBuilder.create(inst -> codecStart(inst).apply(inst, DiamondsEverywhereModifier::new)));

    private static final float CHANCE_PER_LEVEL = 0.02F;

    public DiamondsEverywhereModifier(LootItemCondition[] conditions) {
        super(conditions);
    }

    @Override
    protected @NotNull ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        BlockState state = context.getParamOrNull(LootContextParams.BLOCK_STATE);
        ItemStack tool = context.getParamOrNull(LootContextParams.TOOL);
        if (state == null || !state.is(Tags.Blocks.ORES))
            return generatedLoot;
        int level = ModEnchantments.level(ModEnchantments.DIAMONDS, tool);
        if (level <= 0)
            return generatedLoot;
        // an ore that drops itself (Silk Touch, ancient debris) could be placed and mined again for more diamonds
        Item self = state.getBlock().asItem();
        for (ItemStack drop : generatedLoot) {
            if (drop.is(self))
                return generatedLoot;
        }
        if (context.getRandom().nextFloat() < level * CHANCE_PER_LEVEL)
            generatedLoot.add(new ItemStack(Items.DIAMOND));
        return generatedLoot;
    }

    @Override
    public Codec<? extends IGlobalLootModifier> codec() {
        return CODEC.get();
    }
}
