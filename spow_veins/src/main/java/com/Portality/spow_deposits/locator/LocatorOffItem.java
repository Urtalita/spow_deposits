package com.Portality.spow_deposits.locator;
import com.Portality.spow_deposits.Spow_deposits;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

public class LocatorOffItem extends Item {
    public LocatorOffItem(Properties p_41383_) {
        super(p_41383_);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity p_41406_, int p_41407_, boolean isSelected) {
        super.inventoryTick(stack, level, p_41406_, p_41407_, isSelected);

        if(isSelected){
            if(p_41406_ instanceof Player player){
                player.setItemInHand(player.getUsedItemHand(), new ItemStack(Spow_deposits.LOCATOR.get()));
            }
        }
    }
}
