package thebetweenlands.client.particle;

import thebetweenlands.api.particle.DataHelper;
import thebetweenlands.api.particle.ParticleArgs;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.function.Consumer;

@SuppressWarnings("unused")
public abstract class ParticleFactory<F extends ParticleFactory<?, T>, T extends ParticleOptions> implements ParticleProvider<T> {


	public static class ImmutableParticleArgs {
		public final ClientLevel level;
		public final double x, y, z, motionX, motionY, motionZ;
		public final float scale;
		public final float r, g, b, a;
		public final DataHelper data;

		public ImmutableParticleArgs(ClientLevel level, double x, double y, double z, ParticleArgs<?> builder) {
			this.level = level;
			this.x = x;
			this.y = y;
			this.z = z;
			this.motionX = builder.motionX;
			this.motionY = builder.motionY;
			this.motionZ = builder.motionZ;
			this.scale = builder.scale;
			this.r = builder.r;
			this.g = builder.g;
			this.b = builder.b;
			this.a = builder.a;
			this.data = new DataHelper(builder.data);
		}
	}


	private final ParticleArgs<?> baseArgs;
	private final ParticleArgs<?> defaultArgs;

	public ParticleFactory() {
		this.baseArgs = ParticleArgs.create();
		this.setBaseArguments(this.baseArgs);
		this.defaultArgs = ParticleArgs.create();
	}

	@Nullable
	protected final Particle getParticle(T type, ImmutableParticleArgs args) {
		Particle particle = this.createParticle(type, args);
		if (particle != null) {
			particle.setColor(args.r, args.g, args.b);
			particle.setAlpha(args.a);
			return particle;
		}
		return null;
	}

	@Nullable
	@Override
	public Particle createParticle(T type, ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
		return this.create(type, level, x, y, z, ParticleArgs.create().withMotion(xSpeed, ySpeed, zSpeed));
	}

	@Nullable
	protected abstract Particle createParticle(T type, ImmutableParticleArgs args);


	protected void setBaseArguments(ParticleArgs<?> args) {
	}

	protected void setDefaultArguments(ClientLevel level, double x, double y, double z, ParticleArgs<?> args) {
	}

	public static final class BaseArgsBuilder<F extends ParticleFactory<?, ?>, B extends ParticleArgs<?>, C extends ParticleOptions> extends ParticleArgs<B> {
		private final ParticleFactory<?, ?> factory;

		private BaseArgsBuilder(ParticleFactory<?, ?> factory) {
			super();
			this.factory = factory;
		}

		private static <F extends ParticleFactory<?, ?>, B extends ParticleArgs<?>, C extends ParticleOptions> BaseArgsBuilder<F, B, C> create(ParticleFactory<?, ?> factory) {
			return new BaseArgsBuilder<>(factory);
		}

		@SuppressWarnings("unchecked")
		public F buildBaseArgs() {
			ParticleArgs<?> container = ParticleArgs.create();
			//Fill with arguments from the builder
			container = this.combineArgs(container);
			//Fill with base arguments from factory
			container = this.factory.baseArgs.combineArgs(container);
			if (container.isMotionSet())
				this.factory.baseArgs.withMotion(container.getMotionX(), container.getMotionY(), container.getMotionZ());
			if (container.isColorSet())
				this.factory.baseArgs.withColor(container.getColor());
			if (container.isScaleSet())
				this.factory.baseArgs.withScale(container.getScale());
			if (container.isDataSet()) {
				this.factory.baseArgs.withData(container.data);
			}
			return (F) this.factory;
		}
	}

	private final BaseArgsBuilder<F, BaseArgsBuilder<F, ?, T>, T> baseArgsBuilder = BaseArgsBuilder.create(this);

	public BaseArgsBuilder<F, BaseArgsBuilder<F, ?, T>, T> getBaseArgsBuilder() {
		this.baseArgsBuilder.reset();
		return this.baseArgsBuilder;
	}

	@Nullable
	public final Particle create(T type, ClientLevel level, double x, double y, double z, @Nullable ParticleArgs<?> args) {
		if (args == null)
			args = ParticleArgs.get();
		this.defaultArgs.reset();
		this.setDefaultArguments(level, x, y, z, this.defaultArgs);
		args.resetContainer();
		this.defaultArgs.resetContainer();
		boolean hasActualDefaults = this.defaultArgs.isColorSet() || this.defaultArgs.isMotionSet() || this.defaultArgs.isScaleSet() || this.defaultArgs.isDataSet();
		if (hasActualDefaults) {
			args = this.baseArgs.combineArgs(this.defaultArgs).combineArgs(args);
		} else {
			args = this.baseArgs.combineArgs(args);
		}
		return this.getParticle(type, new ImmutableParticleArgs(level, x, y, z, args));
	}
}