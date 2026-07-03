package mystery_buding.live.recipe;

import mystery_buding.live.VoidSword;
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
            // 根据放入的数量一次性计算出结果 (每放入1个给64个)
            long totalResult = inputCount * 64L;
            // 限制在最大堆叠数 21亿 以内，防止数值溢出崩溃
            target.setCount((int) Math.min(2_100_000_000L, totalResult));
        }
        return target;
    }

    // 核心修复：拦截原版扣除逻辑，实现瞬间批量扣除
    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingContainer container) {
        // 先获取默认的剩余物品规则
        NonNullList<ItemStack> list = super.getRemainingItems(container);

        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack stack = container.getItem(i);
            if (!stack.isEmpty()) {
                if (stack.getItem() instanceof VoidSword) {
                    // 保证虚空剑一定不会被消耗，留在原位
                    if (list.get(i).isEmpty()) {
                        ItemStack swordCopy = stack.copy();
                        swordCopy.setCount(1);
                        list.set(i, swordCopy);
                    }
                } else {
                    // 【防卡死黑科技】
                    // 原版接下来会对这个物品执行 stack.shrink(1) 只扣除1个。
                    // 我们在这里直接把网格里物品的数量强行改成 1，
                    // 这样原版一扣，直接清零！从而一次合成就吃掉了这组十几万的物品，打断了致命的死循环。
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