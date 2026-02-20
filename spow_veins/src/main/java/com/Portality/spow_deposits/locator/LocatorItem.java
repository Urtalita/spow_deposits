package com.Portality.spow_deposits.locator;
import com.Portality.spow_deposits.AntiXray.CheckResultPacket;
import com.Portality.spow_deposits.AntiXray.NetworkHandler;
import com.Portality.spow_deposits.OreTypes;
import com.Portality.spow_deposits.Spow_deposits;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.phys.Vec3;

public class LocatorItem extends Item {
    public LocatorItem(Properties p_41383_) {
        super(p_41383_);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide()){
            int radius = 10;

            Holder<Biome> biomeHolder = level.getBiome(player.getOnPos());
            if(level.isDay()){
                radius = 9;
            }
            if(level.isRaining()){
                radius = 8;
            }
            if(level.isThundering()){
                radius = 7;
            }
            if (biomeHolder.is(BiomeTags.IS_OCEAN)) {
                radius = 6;
            }

            NetworkHandler.INSTANCE.sendToServer(new LocatorToServerPacket(radius));
        }

        player.getCooldowns().addCooldown(this, 140);
        player.getCooldowns().addCooldown(Spow_deposits.LOCATOR_OFF.get(), 140);

        level.playSound(player, player.getOnPos(), SoundEvents.BEACON_ACTIVATE, SoundSource.AMBIENT, 0.2f, 1);
        return super.use(level, player, hand);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity p_41406_, int slotIndex, boolean isSelected) {
        super.inventoryTick(stack, level, p_41406_, slotIndex, isSelected);

        if(slotIndex == 40){
            return;
        }

        if(!(p_41406_ instanceof Player player)) return;

        if(!isSelected){
            player.getInventory().setItem(slotIndex, new ItemStack(Spow_deposits.LOCATOR_OFF.get()));
        }
    }
}
