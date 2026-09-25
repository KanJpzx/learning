package com.kanjpz.meowski.datagen;

import com.kanjpz.meowski.block.ModBlocks;
import com.kanjpz.meowski.item.ModItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.conditions.IConditionBuilder;

import java.util.concurrent.CompletableFuture;

public class ModRecipeProvider extends RecipeProvider implements IConditionBuilder {

    public ModRecipeProvider(
            PackOutput output,
            CompletableFuture<HolderLookup.Provider> registries
    ) {
        super(output, registries);
    }


    @Override
    protected void buildRecipes(RecipeOutput recipeOutput) {

        /*
         * =========================================================
         * WILLOW PLANKS
         * =========================================================
         *
         * Any willow log/wood variant:
         *
         * 1 log/wood -> 4 willow planks
         */

        ShapelessRecipeBuilder.shapeless(
                        RecipeCategory.BUILDING_BLOCKS,
                        ModBlocks.WILLOW_PLANKS.get(),
                        4
                )
                .requires(
                        Ingredient.of(
                                ModBlocks.WILLOW_LOG.get(),
                                ModBlocks.WILLOW_WOOD.get(),
                                ModBlocks.STRIPPED_WILLOW_LOG.get(),
                                ModBlocks.STRIPPED_WILLOW_WOOD.get()
                        )
                )
                .unlockedBy(
                        "has_willow_log",
                        has(ModBlocks.WILLOW_LOG.get())
                )
                .unlockedBy(
                        "has_willow_wood",
                        has(ModBlocks.WILLOW_WOOD.get())
                )
                .unlockedBy(
                        "has_stripped_willow_log",
                        has(ModBlocks.STRIPPED_WILLOW_LOG.get())
                )
                .unlockedBy(
                        "has_stripped_willow_wood",
                        has(ModBlocks.STRIPPED_WILLOW_WOOD.get())
                )
                .save(recipeOutput);


        /*
         * =========================================================
         * WILLOW WOOD
         * =========================================================
         *
         * LL
         * LL
         *
         * 4 logs -> 3 wood
         */

        ShapedRecipeBuilder.shaped(
                        RecipeCategory.BUILDING_BLOCKS,
                        ModBlocks.WILLOW_WOOD.get(),
                        3
                )
                .pattern("LL")
                .pattern("LL")
                .define('L', ModBlocks.WILLOW_LOG.get())
                .unlockedBy(
                        "has_willow_log",
                        has(ModBlocks.WILLOW_LOG.get())
                )
                .save(recipeOutput);


        /*
         * =========================================================
         * STRIPPED WILLOW WOOD
         * =========================================================
         *
         * LL
         * LL
         *
         * 4 stripped logs -> 3 stripped wood
         */

        ShapedRecipeBuilder.shaped(
                        RecipeCategory.BUILDING_BLOCKS,
                        ModBlocks.STRIPPED_WILLOW_WOOD.get(),
                        3
                )
                .pattern("LL")
                .pattern("LL")
                .define('L', ModBlocks.STRIPPED_WILLOW_LOG.get())
                .unlockedBy(
                        "has_stripped_willow_log",
                        has(ModBlocks.STRIPPED_WILLOW_LOG.get())
                )
                .save(recipeOutput);


        /*
         * =========================================================
         * WILLOW STAIRS
         * =========================================================
         *
         * P
         * PP
         * PPP
         *
         * 6 planks -> 4 stairs
         */

        ShapedRecipeBuilder.shaped(
                        RecipeCategory.BUILDING_BLOCKS,
                        ModBlocks.WILLOW_STAIRS.get(),
                        4
                )
                .pattern("P  ")
                .pattern("PP ")
                .pattern("PPP")
                .define('P', ModBlocks.WILLOW_PLANKS.get())
                .unlockedBy(
                        "has_willow_planks",
                        has(ModBlocks.WILLOW_PLANKS.get())
                )
                .save(recipeOutput);


        /*
         * =========================================================
         * WILLOW SLAB
         * =========================================================
         *
         * PPP
         *
         * 3 planks -> 6 slabs
         */

        ShapedRecipeBuilder.shaped(
                        RecipeCategory.BUILDING_BLOCKS,
                        ModBlocks.WILLOW_SLAB.get(),
                        6
                )
                .pattern("PPP")
                .define('P', ModBlocks.WILLOW_PLANKS.get())
                .unlockedBy(
                        "has_willow_planks",
                        has(ModBlocks.WILLOW_PLANKS.get())
                )
                .save(recipeOutput);


        /*
         * =========================================================
         * WILLOW FENCE
         * =========================================================
         *
         * P S P
         * P S P
         *
         * P = willow planks
         * S = stick
         *
         * -> 3 fences
         */

        ShapedRecipeBuilder.shaped(
                        RecipeCategory.BUILDING_BLOCKS,
                        ModBlocks.WILLOW_FENCE.get(),
                        3
                )
                .pattern("PSP")
                .pattern("PSP")
                .define('P', ModBlocks.WILLOW_PLANKS.get())
                .define('S', Items.STICK)
                .unlockedBy(
                        "has_willow_planks",
                        has(ModBlocks.WILLOW_PLANKS.get())
                )
                .save(recipeOutput);


        /*
         * =========================================================
         * WILLOW FENCE GATE
         * =========================================================
         *
         * S P S
         * S P S
         *
         * -> 1 fence gate
         */

        ShapedRecipeBuilder.shaped(
                        RecipeCategory.BUILDING_BLOCKS,
                        ModBlocks.WILLOW_FENCE_GATE.get()
                )
                .pattern("SPS")
                .pattern("SPS")
                .define('P', ModBlocks.WILLOW_PLANKS.get())
                .define('S', Items.STICK)
                .unlockedBy(
                        "has_willow_planks",
                        has(ModBlocks.WILLOW_PLANKS.get())
                )
                .save(recipeOutput);


        /*
         * =========================================================
         * WILLOW DOOR
         * =========================================================
         *
         * PP
         * PP
         * PP
         *
         * 6 planks -> 3 doors
         */

        ShapedRecipeBuilder.shaped(
                        RecipeCategory.BUILDING_BLOCKS,
                        ModBlocks.WILLOW_DOOR.get(),
                        3
                )
                .pattern("PP")
                .pattern("PP")
                .pattern("PP")
                .define('P', ModBlocks.WILLOW_PLANKS.get())
                .unlockedBy(
                        "has_willow_planks",
                        has(ModBlocks.WILLOW_PLANKS.get())
                )
                .save(recipeOutput);


        /*
         * =========================================================
         * WILLOW TRAPDOOR
         * =========================================================
         *
         * PPP
         * PPP
         *
         * 6 planks -> 2 trapdoors
         */

        ShapedRecipeBuilder.shaped(
                        RecipeCategory.BUILDING_BLOCKS,
                        ModBlocks.WILLOW_TRAPDOOR.get(),
                        2
                )
                .pattern("PPP")
                .pattern("PPP")
                .define('P', ModBlocks.WILLOW_PLANKS.get())
                .unlockedBy(
                        "has_willow_planks",
                        has(ModBlocks.WILLOW_PLANKS.get())
                )
                .save(recipeOutput);


        /*
         * =========================================================
         * WILLOW PRESSURE PLATE
         * =========================================================
         *
         * PP
         *
         * 2 planks -> 1 pressure plate
         */

        ShapedRecipeBuilder.shaped(
                        RecipeCategory.REDSTONE,
                        ModBlocks.WILLOW_PRESSURE_PLATE.get()
                )
                .pattern("PP")
                .define('P', ModBlocks.WILLOW_PLANKS.get())
                .unlockedBy(
                        "has_willow_planks",
                        has(ModBlocks.WILLOW_PLANKS.get())
                )
                .save(recipeOutput);


        /*
         * =========================================================
         * WILLOW BUTTON
         * =========================================================
         *
         * 1 plank -> 1 button
         */

        ShapelessRecipeBuilder.shapeless(
                        RecipeCategory.REDSTONE,
                        ModBlocks.WILLOW_BUTTON.get()
                )
                .requires(ModBlocks.WILLOW_PLANKS.get())
                .unlockedBy(
                        "has_willow_planks",
                        has(ModBlocks.WILLOW_PLANKS.get())
                )
                .save(recipeOutput);

        // ================= willow: signs & boats =================
        signBuilder(ModItems.WILLOW_SIGN.get(), Ingredient.of(ModBlocks.WILLOW_PLANKS.get()))
                .unlockedBy("has_willow_planks", has(ModBlocks.WILLOW_PLANKS.get()))
                .save(recipeOutput);
        hangingSign(recipeOutput, ModItems.WILLOW_HANGING_SIGN.get(), ModBlocks.STRIPPED_WILLOW_LOG.get());
        woodenBoat(recipeOutput, ModItems.WILLOW_BOAT.get(), ModBlocks.WILLOW_PLANKS.get());
        chestBoat(recipeOutput, ModItems.WILLOW_CHEST_BOAT.get(), ModItems.WILLOW_BOAT.get());

        // ================= swamp oak: full set =================
        swampOakRecipes(recipeOutput);
        pineRecipes(recipeOutput);
    }

    private void swampOakRecipes(RecipeOutput out) {
        var planks = ModBlocks.SWAMP_OAK_PLANKS.get();
        var planksIngredient = Ingredient.of(planks);
        var hasPlanks = has(planks);

        // any swamp oak log/wood (stripped or not) -> 4 planks
        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, planks, 4)
                .requires(Ingredient.of(
                        ModBlocks.SWAMP_OAK_LOG.get(), ModBlocks.SWAMP_OAK_WOOD.get(),
                        ModBlocks.STRIPPED_SWAMP_OAK_LOG.get(), ModBlocks.STRIPPED_SWAMP_OAK_WOOD.get()))
                .unlockedBy("has_swamp_oak_log", has(ModBlocks.SWAMP_OAK_LOG.get()))
                .save(out);

        woodFromLogs(out, ModBlocks.SWAMP_OAK_WOOD.get(), ModBlocks.SWAMP_OAK_LOG.get());
        woodFromLogs(out, ModBlocks.STRIPPED_SWAMP_OAK_WOOD.get(), ModBlocks.STRIPPED_SWAMP_OAK_LOG.get());

        stairBuilder(ModBlocks.SWAMP_OAK_STAIRS.get(), planksIngredient).unlockedBy("has_planks", hasPlanks).save(out);
        slab(out, RecipeCategory.BUILDING_BLOCKS, ModBlocks.SWAMP_OAK_SLAB.get(), planks);
        fenceBuilder(ModBlocks.SWAMP_OAK_FENCE.get(), planksIngredient).unlockedBy("has_planks", hasPlanks).save(out);
        fenceGateBuilder(ModBlocks.SWAMP_OAK_FENCE_GATE.get(), planksIngredient).unlockedBy("has_planks", hasPlanks).save(out);
        doorBuilder(ModBlocks.SWAMP_OAK_DOOR.get(), planksIngredient).unlockedBy("has_planks", hasPlanks).save(out);
        trapdoorBuilder(ModBlocks.SWAMP_OAK_TRAPDOOR.get(), planksIngredient).unlockedBy("has_planks", hasPlanks).save(out);
        pressurePlate(out, ModBlocks.SWAMP_OAK_PRESSURE_PLATE.get(), planks);
        buttonBuilder(ModBlocks.SWAMP_OAK_BUTTON.get(), planksIngredient).unlockedBy("has_planks", hasPlanks).save(out);

        signBuilder(ModItems.SWAMP_OAK_SIGN.get(), planksIngredient).unlockedBy("has_planks", hasPlanks).save(out);
        hangingSign(out, ModItems.SWAMP_OAK_HANGING_SIGN.get(), ModBlocks.STRIPPED_SWAMP_OAK_LOG.get());
        woodenBoat(out, ModItems.SWAMP_OAK_BOAT.get(), planks);
        chestBoat(out, ModItems.SWAMP_OAK_CHEST_BOAT.get(), ModItems.SWAMP_OAK_BOAT.get());
    }
    private void pineRecipes(RecipeOutput out) {
        var planks = ModBlocks.PINE_PLANKS.get();
        var planksIngredient = Ingredient.of(planks);
        var hasPlanks = has(planks);

        // any pine log/wood (stripped or not) -> 4 planks
        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, planks, 4)
                .requires(Ingredient.of(
                        ModBlocks.PINE_LOG.get(), ModBlocks.PINE_WOOD.get(),
                        ModBlocks.STRIPPED_PINE_LOG.get(), ModBlocks.STRIPPED_PINE_WOOD.get()))
                .unlockedBy("has_pine_log", has(ModBlocks.PINE_LOG.get()))
                .save(out);

        woodFromLogs(out, ModBlocks.PINE_WOOD.get(), ModBlocks.PINE_LOG.get());
        woodFromLogs(out, ModBlocks.STRIPPED_PINE_WOOD.get(), ModBlocks.STRIPPED_PINE_LOG.get());

        stairBuilder(ModBlocks.PINE_STAIRS.get(), planksIngredient).unlockedBy("has_planks", hasPlanks).save(out);
        slab(out, RecipeCategory.BUILDING_BLOCKS, ModBlocks.PINE_SLAB.get(), planks);
        fenceBuilder(ModBlocks.PINE_FENCE.get(), planksIngredient).unlockedBy("has_planks", hasPlanks).save(out);
        fenceGateBuilder(ModBlocks.PINE_FENCE_GATE.get(), planksIngredient).unlockedBy("has_planks", hasPlanks).save(out);
        doorBuilder(ModBlocks.PINE_DOOR.get(), planksIngredient).unlockedBy("has_planks", hasPlanks).save(out);
        trapdoorBuilder(ModBlocks.PINE_TRAPDOOR.get(), planksIngredient).unlockedBy("has_planks", hasPlanks).save(out);
        pressurePlate(out, ModBlocks.PINE_PRESSURE_PLATE.get(), planks);
        buttonBuilder(ModBlocks.PINE_BUTTON.get(), planksIngredient).unlockedBy("has_planks", hasPlanks).save(out);

        signBuilder(ModItems.PINE_SIGN.get(), planksIngredient).unlockedBy("has_planks", hasPlanks).save(out);
        hangingSign(out, ModItems.PINE_HANGING_SIGN.get(), ModBlocks.STRIPPED_PINE_LOG.get());
        woodenBoat(out, ModItems.PINE_BOAT.get(), planks);
        chestBoat(out, ModItems.PINE_CHEST_BOAT.get(), ModItems.PINE_BOAT.get());
    }
}
