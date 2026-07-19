package mystery_buding.live.item.void_sword.recipe;

import mystery_buding.live.item.void_sword.VoidSword;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

public class InfStoneRecipe extends CustomRecipe {

    public InfStoneRecipe(ResourceLocation id, CraftingBookCategory category) {
        super(id, category);
    }

    @Override
    public boolean matches(CraftingContainer container, Level level) {
        boolean foundSword = false;
        boolean foundWater = false;
        boolean foundLava = false;

        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack stack = container.getItem(i);
            if (stack.isEmpty()) continue;

            if (stack.getItem() instanceof VoidSword) {
                if (foundSword) return false;
                foundSword = true;
            } else if (stack.is(Items.WATER_BUCKET)) {
                if (foundWater) return false;
                foundWater = true;
            } else if (stack.is(Items.LAVA_BUCKET)) {
                if (foundLava) return false;
                foundLava = true;
            } else {
                // 出现其它物品，不匹配
                return false;
            }
        }
        return foundSword && foundWater && foundLava;
    }

    @Override
    public ItemStack assemble(CraftingContainer container, RegistryAccess registryAccess) {
        return new ItemStack(Items.COBBLESTONE, 1);
    }

    @Override
    public ItemStack getResultItem(RegistryAccess registryAccess) {
        return new ItemStack(Items.COBBLESTONE, 1);
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 3;
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingContainer container) {
        NonNullList<ItemStack> remaining = NonNullList.withSize(container.getContainerSize(), ItemStack.EMPTY);
        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack stack = container.getItem(i);
            if (!stack.isEmpty()) {
                remaining.set(i, stack.copy());
            }
        }
        return remaining;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return LiveRecipes.INF_STONE_RECIPE.get();
    }
}
