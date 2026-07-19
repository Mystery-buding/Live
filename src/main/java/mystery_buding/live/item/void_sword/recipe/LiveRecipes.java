package mystery_buding.live.item.void_sword.recipe;

import mystery_buding.live.item.void_sword.void_copy.DuplicationRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class LiveRecipes {
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, "live");

    public static final RegistryObject<RecipeSerializer<DuplicationRecipe>> DUPLICATION_RECIPE =
            SERIALIZERS.register("duplication", () -> new SimpleCraftingRecipeSerializer<>(DuplicationRecipe::new));

    public static final RegistryObject<RecipeSerializer<InfStoneRecipe>> INF_STONE_RECIPE =
            SERIALIZERS.register("inf_stone", () -> new SimpleCraftingRecipeSerializer<>(InfStoneRecipe::new));

    public static final RegistryObject<RecipeSerializer<InfObsidianRecipe>> INF_OBSIDIAN_RECIPE =
            SERIALIZERS.register("inf_obsidian", () -> new SimpleCraftingRecipeSerializer<>(InfObsidianRecipe::new));

    public static void register(IEventBus eventBus) {
        SERIALIZERS.register(eventBus);
    }
}