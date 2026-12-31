package com.mx.bettersurvival.combat;

import com.mx.bettersurvival.BetterSurvival;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Who and what a battle axe can't disarm. Both tags are empty unless a data pack fills them, so by default every
 * target can lose its weapon.
 */
public final class DisarmRules {

    /** Entity types that never lose their weapon, e.g. bosses. */
    public static final TagKey<EntityType<?>> IMMUNE =
            TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation(BetterSurvival.MOD_ID, "disarm_immune"));
    /** Items that are never knocked out of anyone's hand. */
    public static final TagKey<Item> KEPT =
            TagKey.create(Registries.ITEM, new ResourceLocation(BetterSurvival.MOD_ID, "cannot_be_disarmed"));

    private DisarmRules() {
    }

    public static boolean canDisarm(LivingEntity target, ItemStack weapon) {
        return !weapon.isEmpty() && !target.getType().is(IMMUNE) && !weapon.is(KEPT);
    }
}
