/*
 * Copyright (c) 2026 TeamMoeg
 *
 * This file is part of Frosted Heart.
 *
 * Frosted Heart is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3.
 *
 * Frosted Heart is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with Frosted Heart. If not, see <https://www.gnu.org/licenses/>.
 *
 */

package com.teammoeg.frostedheart.content.utility.corpse;

import java.util.List;

import com.teammoeg.frostedheart.bootstrap.common.FHBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;

public class CorpseBlock extends Block implements EntityBlock{
	public static final DirectionProperty FACING = DirectionProperty.create("facing",
			Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST);
	
	public CorpseBlock(Properties pProperties) {
		super(pProperties);
	}
	
	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING);
	}
	
	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return this.stateDefinition.any().setValue(FACING, context.getHorizontalDirection());
	}
	
	@Override
	public BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
		return FHBlockEntityTypes.CORPSE.get().create(pPos, pState);
	}
	
	@Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) {
            return InteractionResult.PASS;
        }
        CorpseBlockEntity blockEntity = (CorpseBlockEntity) level.getBlockEntity(pos);
        if (blockEntity.lootTable == null) return InteractionResult.PASS;
        ServerLevel serverLevel = (ServerLevel) level;
        LootTable lootTable = serverLevel.getServer().getLootData().getLootTable(blockEntity.lootTable);
        LootParams.Builder builder = new LootParams.Builder(serverLevel)
        		.withParameter(LootContextParams.TOOL, player.getItemInHand(hand))
        		.withParameter(LootContextParams.ORIGIN, pos.getCenter())
        		.withParameter(LootContextParams.BLOCK_STATE, state);
        List<ItemStack> loot = lootTable.getRandomItems(builder.create(LootContextParamSets.BLOCK));
        for (ItemStack item : loot) {
        	if (!player.addItem(item)) {
        		ItemEntity entity = new ItemEntity(level, pos.getX()+0.5, pos.getY()+0.5, pos.getZ()+0.5, item);
        		level.addFreshEntity(entity);
        	};
        }
        blockEntity.lootTable = null;
        blockEntity.syncData();
        return InteractionResult.SUCCESS;
    }
}
