/*
 * Copyright (c) 2014-2026 Wurst-Imperium and contributors.
 *
 * This source code is subject to the terms of the GNU General Public
 * License, version 3. If a copy of the GPL was not distributed with this
 * file, You can obtain one at: https://www.gnu.org/licenses/gpl-3.0.txt
 */
package net.wurstclient.mixin.antiwaterpush;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.world.entity.Entity;
import net.wurstclient.WurstClient;

@Mixin(Entity.class)
public abstract class EntityMixin
{
	/**
	 * Prevents fluid currents from pushing the local player while AntiWaterPush
	 * is enabled.
	 *
	 * NeoForge 26.1.2 rewrote Entity.updateFluidInteraction() to call
	 * IEntityExtension.isPushedByFluid(FluidType), whose default implementation
	 * delegates to Entity.isPushedByFluid(). Injecting at the head of
	 * isPushedByFluid() therefore restores the original Fabric behaviour.
	 */
	@Inject(method = "isPushedByFluid()Z", at = @At("HEAD"),
		cancellable = true)
	private void onIsPushedByFluid(CallbackInfoReturnable<Boolean> cir)
	{
		Entity self = (Entity)(Object)this;
		if(self == WurstClient.MC.player
			&& WurstClient.INSTANCE.getHax().antiWaterPushHack.isEnabled())
			cir.setReturnValue(false);
	}
}
