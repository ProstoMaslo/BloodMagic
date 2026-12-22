package wayoftime.bloodmagic.entity.projectile;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import wayoftime.bloodmagic.common.block.BloodMagicBlocks;
import wayoftime.bloodmagic.common.item.BloodMagicItems;
import wayoftime.bloodmagic.common.registries.BloodMagicEntityTypes;
import wayoftime.bloodmagic.util.helper.BlockProtectionHelper;

public class EntityBloodLight extends ThrowableItemProjectile
{
	public EntityBloodLight(EntityType<EntityBloodLight> p_i50159_1_, Level p_i50159_2_)
	{
		super(p_i50159_1_, p_i50159_2_);
	}

	public EntityBloodLight(Level worldIn, LivingEntity throwerIn)
	{
		super(BloodMagicEntityTypes.BLOOD_LIGHT.getEntityType(), throwerIn, worldIn);
	}

	public EntityBloodLight(Level worldIn, double x, double y, double z)
	{
		super(BloodMagicEntityTypes.BLOOD_LIGHT.getEntityType(), x, y, z, worldIn);
	}

	protected Item getDefaultItem()
	{
		return BloodMagicItems.REAGENT_BLOOD_LIGHT.get();
	}

	@Override
	public void tick()
	{
		super.tick();
		if (this.level().isClientSide || this.isRemoved())
			return;

		HitResult hit = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
		if (hit instanceof BlockHitResult blockHit && hit.getType() == HitResult.Type.BLOCK)
		{
			BlockPos pos = blockHit.getBlockPos().relative(blockHit.getDirection());
			BlockState state = this.level().getBlockState(pos);
			if (state.isAir() || state.is(BlockTags.FIRE) || state.canBeReplaced())
				BlockProtectionHelper.tryPlaceBlock(this.level(), pos, BloodMagicBlocks.BLOOD_LIGHT.get().defaultBlockState(), this.getOwner());
			this.discard();
		} else if (this.tickCount > 200)
		{
			// It has no gravity, so one that hits nothing would fly on for ever and keep loading chunks.
			this.discard();
		}
	}

	protected double getDefaultGravity()
	{
		return 0;
	}

	@OnlyIn(Dist.CLIENT)
	private ParticleOptions makeParticle()
	{
		ItemStack itemstack = this.getItem();
		return (ParticleOptions) (itemstack.isEmpty() ? ParticleTypes.LAVA
				: new ItemParticleOption(ParticleTypes.ITEM, itemstack));
	}


	@OnlyIn(Dist.CLIENT)
	public void handleEntityEvent(byte id)
	{
		if (id == 3)
		{
			ParticleOptions iparticledata = this.makeParticle();

			for (int i = 0; i < 8; ++i)
			{
				this.level().addParticle(iparticledata, this.getX(), this.getY(), this.getZ(), 0.0D, 0.0D, 0.0D);
			}
		}
	}
}