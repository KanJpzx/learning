package com.kanjpz.meowski.block.custom;

import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

/**
 * The plants that can hold snow layers inside them ({@link SnowyPlantBlock}).
 * The name is also the vanilla block model used to draw it (minecraft:block/&lt;name&gt;).
 * To support another one-block-tall plant, add it here; datagen picks it up automatically.
 */
public enum SnowyPlant implements StringRepresentable {
    SHORT_GRASS("short_grass", () -> Blocks.SHORT_GRASS),
    FERN("fern", () -> Blocks.FERN),
    DANDELION("dandelion", () -> Blocks.DANDELION),
    POPPY("poppy", () -> Blocks.POPPY),
    BLUE_ORCHID("blue_orchid", () -> Blocks.BLUE_ORCHID),
    ALLIUM("allium", () -> Blocks.ALLIUM),
    AZURE_BLUET("azure_bluet", () -> Blocks.AZURE_BLUET),
    RED_TULIP("red_tulip", () -> Blocks.RED_TULIP),
    ORANGE_TULIP("orange_tulip", () -> Blocks.ORANGE_TULIP),
    WHITE_TULIP("white_tulip", () -> Blocks.WHITE_TULIP),
    PINK_TULIP("pink_tulip", () -> Blocks.PINK_TULIP),
    OXEYE_DAISY("oxeye_daisy", () -> Blocks.OXEYE_DAISY),
    CORNFLOWER("cornflower", () -> Blocks.CORNFLOWER),
    LILY_OF_THE_VALLEY("lily_of_the_valley", () -> Blocks.LILY_OF_THE_VALLEY);

    private final String name;
    private final Supplier<Block> block;

    SnowyPlant(String name, Supplier<Block> block) {
        this.name = name;
        this.block = block;
    }

    public Block block() {
        return block.get();
    }

    /** true for grass/fern — their model is tinted with the biome grass color. */
    public boolean isTinted() {
        return this == SHORT_GRASS || this == FERN;
    }

    @Override
    public String getSerializedName() {
        return name;
    }

    /** The snowy version of this plant block, or null if it can't hold snow. */
    @Nullable
    public static SnowyPlant fromBlock(Block block) {
        for (SnowyPlant plant : values()) {
            if (plant.block() == block) return plant;
        }
        return null;
    }
}
