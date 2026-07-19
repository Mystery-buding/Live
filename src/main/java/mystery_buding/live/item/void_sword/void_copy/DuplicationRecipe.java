package mystery_buding.live.item.void_sword.void_copy;

import mystery_buding.live.item.void_sword.VoidSword;
import mystery_buding.live.item.void_sword.recipe.LiveRecipes;
import net.minecraft.core.NonNullList;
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

    // 智能批量输出
    @Override
    public ItemStack assemble(CraftingContainer container, RegistryAccess registryAccess) {
        ItemStack target = ItemStack.EMPTY;
        long inputCount = 0;

        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack stack = container.getItem(i);
            if (!stack.isEmpty() && !(stack.getItem() instanceof VoidSword)) {
                target = stack.copy();
                inputCount = stack.getCount(); // 获取当前格子里的实际数量
                break;
            }
        }

        if (!target.isEmpty()) {
            long totalResult = inputCount * 64L;
            target.setCount((int) Math.min(2_100_000_000L, totalResult));
        }
        return target;
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingContainer container) {
        NonNullList<ItemStack> list = super.getRemainingItems(container);

        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack stack = container.getItem(i);
            if (!stack.isEmpty()) {
                if (stack.getItem() instanceof VoidSword) {
                    if (list.get(i).isEmpty()) {
                        ItemStack swordCopy = stack.copy();
                        swordCopy.setCount(1);
                        list.set(i, swordCopy);
                    }
                } else {
                    stack.setCount(1);
                }
            }
        }
        return list;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return LiveRecipes.DUPLICATION_RECIPE.get();
    }
}