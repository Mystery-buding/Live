package mystery_buding.live.recipe;

import mystery_buding.live.VoidSword;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

public class DuplicationRecipe extends CustomRecipe {

    public DuplicationRecipe(ResourceLocation id, CraftingBookCategory category) {
        super(id, category);
    }

    @Override
    public boolean matches(CraftingContainer container, Level level) {
        boolean foundSword = false;
        boolean foundTarget = false;

        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack stack = container.getItem(i);
            if (!stack.isEmpty()) {
                if (stack.getItem() instanceof VoidSword) {
                    if (foundSword) return false;
                    foundSword = true;
                } else {
                    if (foundTarget) return false;
                    foundTarget = true;
                }
            }
        }
        return foundSword && foundTarget;
    }

    // 输出64个物品
    @Override
    public ItemStack assemble(CraftingContainer container, RegistryAccess registryAccess) {
        ItemStack target = ItemStack.EMPTY;
        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack stack = container.getItem(i);
            if (!stack.isEmpty() && !(stack.getItem() instanceof VoidSword)) {
                target = stack.copy();
                break;
            }
        }

        if (!target.isEmpty()) {
            // 强制设为64个
            target.setCount(64);
        }
        return target;
    }

    // 合成检测
    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return LiveRecipes.DUPLICATION_RECIPE.get();
    }
}