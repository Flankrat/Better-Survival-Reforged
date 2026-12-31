package com.mx.bettersurvival.gametest;

import com.mx.bettersurvival.BetterSurvival;
import com.mx.bettersurvival.config.ModConfig;
import com.mx.bettersurvival.enchantments.EducationEnchantment;
import com.mx.bettersurvival.init.ModEnchantments;
import com.mx.bettersurvival.items.BattleAxeItem;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.minecraftforge.registries.ForgeRegistries;

/** The disarm tags (filled by src/gametest/resources: wither skeletons, diamond hoes) and educationXpPerLevel. */
@GameTestHolder(BetterSurvival.MOD_ID)
@PrefixGameTestTemplate(false)
public class DisarmEducationTests {

    /** One battle axe hit with a certain disarm; says whether the target still holds its item. */
    private static boolean keepsItem(GameTestHelper h, EntityType<? extends Mob> type, Item held) {
        TestKit.Mock m = TestKit.player(h, 5, 1, 3, GameType.SURVIVAL, 0);
        double chance = ModConfig.COMMON.disarmBaseChance.get();
        try {
            ModConfig.COMMON.disarmBaseChance.set(1.0);
            Item axe = ForgeRegistries.ITEMS.getValues().stream().filter(i -> i instanceof BattleAxeItem).findFirst().orElseThrow();
            m.player().setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(axe));
            // a full-strength swing: the cooldown counter is protected, so it's set by reflection
            var ticker = LivingEntity.class.getDeclaredField("attackStrengthTicker");
            ticker.setAccessible(true);
            ticker.setInt(m.player(), 1000);
            Mob target = h.spawnWithNoFreeWill(type, 5, 1, 5);
            target.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(held));
            target.hurt(h.getLevel().damageSources().playerAttack(m.player()), 1.0F);
            boolean keeps = target.getMainHandItem().is(held);
            target.discard();
            return keeps;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        } finally {
            ModConfig.COMMON.disarmBaseChance.set(chance);
            TestKit.remove(h, m);
        }
    }

    @GameTest(template = "empty")
    public static void disarmTags(GameTestHelper h) {
        if (keepsItem(h, EntityType.ZOMBIE, Items.IRON_SWORD)) h.fail("a normal zombie wasn't disarmed");
        if (!keepsItem(h, EntityType.WITHER_SKELETON, Items.IRON_SWORD)) h.fail("an entity in disarm_immune was disarmed");
        if (!keepsItem(h, EntityType.ZOMBIE, Items.DIAMOND_HOE)) h.fail("an item in cannot_be_disarmed was knocked away");
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void educationPerLevel(GameTestHelper h) {
        TestKit.Mock m = TestKit.player(h, 5, 1, 3, GameType.SURVIVAL, 0);
        double perLevel = ModConfig.COMMON.educationXpPerLevel.get();
        try {
            Mob zombie = h.spawnWithNoFreeWill(EntityType.ZOMBIE, 5, 1, 5);
            expect(h, 1.0F, EducationEnchantment.getExpMultiplier(m.player(), zombie));   // not enchanted
            ItemStack sword = new ItemStack(Items.IRON_SWORD);
            sword.enchant(ModEnchantments.EDUCATION.get(), 3);
            m.player().setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, sword);
            expect(h, 2.5F, EducationEnchantment.getExpMultiplier(m.player(), zombie));   // default, as before the option
            ModConfig.COMMON.educationXpPerLevel.set(0.3);
            expect(h, 1.9F, EducationEnchantment.getExpMultiplier(m.player(), zombie));
        } finally {
            ModConfig.COMMON.educationXpPerLevel.set(perLevel);
            TestKit.remove(h, m);
        }
        h.succeed();
    }

    private static void expect(GameTestHelper h, float wanted, float got) {
        if (Math.abs(wanted - got) > 0.001F) h.fail("expected x" + wanted + " experience, got x" + got);
    }
}
