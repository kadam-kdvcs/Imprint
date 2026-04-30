package org.kdvcs.imprint.datagen;

import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.data.GlobalLootModifierProvider;
import net.minecraftforge.common.loot.LootTableIdCondition;
import org.kdvcs.imprint.Imprint;
import org.kdvcs.imprint.init.ModItems;
import org.kdvcs.imprint.loot.AddItemModifier;

public class GlobalLootModifiersProvider extends GlobalLootModifierProvider {
    public GlobalLootModifiersProvider(PackOutput output) {
        super(output, Imprint.MODID);
    }

    @Override
    protected void start() {

        //BLAZE
        add("blaze_imprint_fragment", new AddItemModifier(
                new LootItemCondition[] {
                        new LootTableIdCondition.Builder(new ResourceLocation("entities/blaze")).build()
                },
                ModItems.BLAZE_IMPRINT_FRAGMENT.get(),
                0.28f,
                1,
                2,
                0.07f,
                0.22f
        ));

        //ZOMBIE
        add("zombie_imprint_fragment", new AddItemModifier(
                new LootItemCondition[] {
                        new LootTableIdCondition.Builder(new ResourceLocation("entities/zombie")).build()
                },
                ModItems.ZOMBIE_IMPRINT_FRAGMENT.get(),
                0.22f,
                1,
                2,
                0.07f,
                0.21f
        ));

        //WITHER SKELETON
        add("wither_skeleton_imprint_fragment", new AddItemModifier(
                new LootItemCondition[] {
                        new LootTableIdCondition.Builder(new ResourceLocation("entities/wither_skeleton")).build()
                },
                ModItems.WITHER_SKELETON_IMPRINT_FRAGMENT.get(),
                0.32f,
                1,
                2,
                0.07f,
                0.22f
        ));

        //SHULKER
        add("shulker_imprint_fragment", new AddItemModifier(
                new LootItemCondition[] {
                        new LootTableIdCondition.Builder(new ResourceLocation("entities/shulker")).build()
                },
                ModItems.SHULKER_IMPRINT_FRAGMENT.get(),
                0.72f,
                1,
                2,
                0.05f,
                0.25f
        ));

        //WITHER SKELETON
        add("wither_skeleton_imprint_fragment", new AddItemModifier(
                new LootItemCondition[] {
                        new LootTableIdCondition.Builder(new ResourceLocation("entities/wither_skeleton")).build()
                },
                ModItems.WITHER_SKELETON_IMPRINT_FRAGMENT.get(),
                0.32f,
                1,
                1,
                0.07f,
                0.22f
        ));

        //SKELETON
        add("skeleton_imprint_fragment", new AddItemModifier(
                new LootItemCondition[] {
                        new LootTableIdCondition.Builder(new ResourceLocation("entities/skeleton")).build()
                },
                ModItems.SKELETON_IMPRINT_FRAGMENT.get(),
                0.22f,
                1,
                2,
                0.06f,
                0.20f
        ));

        //GHAST
        add("ghast_imprint_fragment", new AddItemModifier(
                new LootItemCondition[] {
                        new LootTableIdCondition.Builder(new ResourceLocation("entities/ghast")).build()
                },
                ModItems.GHAST_IMPRINT_FRAGMENT.get(),
                0.78f,
                1,
                2,
                0.10f,
                0.30f
        ));

        //CREEPER
        add("creeper_imprint_fragment", new AddItemModifier(
                new LootItemCondition[] {
                        new LootTableIdCondition.Builder(new ResourceLocation("entities/creeper")).build()
                },
                ModItems.CREEPER_IMPRINT_FRAGMENT.get(),
                0.24f,
                1,
                1,
                0.07f,
                0.22f
        ));
    }
}
