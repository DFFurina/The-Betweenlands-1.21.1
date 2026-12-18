package thebetweenlands.api.particle;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.function.Consumer;

import javax.annotation.Nullable;

import net.minecraft.world.phys.Vec3;

public class ParticleArgs<T extends ParticleArgs<?>> implements Consumer<ParticleArgs<?>> {
	public static final Object EMPTY_ARG = new Object();

		public static final class ArgumentDataBuilder<T extends ParticleArgs<?>> {
			public int highestIndex = 0;
			public final Map<Integer, Object> setArgs;
			public final T args;

			public ArgumentDataBuilder(T args) {
				this.setArgs = new HashMap<>();
				this.args = args;
			}

			public ArgumentDataBuilder<T> setData(int index, Object... data) {
				if (index + data.length - 1 > this.highestIndex)
					this.highestIndex = index + data.length - 1;
				for (int i = 0; i < data.length; i++)
					this.setArgs.put(index + i, data[i]);
				return this;
			}

			public ArgumentDataBuilder<T> setEmpty(int index) {
				return this.setData(index, EMPTY_ARG);
			}

			public T buildData() {
				Object[] data = new Object[this.highestIndex + 1];
				Arrays.fill(data, EMPTY_ARG);
				Iterator<Map.Entry<Integer, Object>> dataIT = this.setArgs.entrySet().iterator();
				Map.Entry<Integer, Object> entry;
				while (dataIT.hasNext()) {
					entry = dataIT.next();
					data[entry.getKey()] = entry.getValue();
				}
				this.args.withData(data);
				return this.args;
			}
		}

		public static final ThreadLocal<ParticleArgs<?>> BUILDERS = ThreadLocal.withInitial(ParticleArgs::create);

		public static final Object[] NO_DATA = new Object[0];

		public boolean motionSet = false;
		public double motionX, motionY, motionZ;
		public boolean scaleSet = false;
		public float scale = 1.0F;
		public boolean colorSet = false;
		public float r, g, b, a = 1.0F;
		public Object[] data = NO_DATA;
		public boolean dataSet = false;

		@Nullable
		public ParticleArgs<?> container;

		public ParticleArgs() {
			this.reset();
		}

		public static <F extends ParticleArgs<?>> ParticleArgs<F> create() {
			return new ParticleArgs<>();
		}

		public ParticleArgs(ParticleArgs<?> args) {
			this.motionSet = args.motionSet;
			this.motionX = args.motionX;
			this.motionY = args.motionY;
			this.motionZ = args.motionZ;
			this.scaleSet = args.scaleSet;
			this.scale = args.scale;
			this.colorSet = args.colorSet;
			this.r = args.r;
			this.g = args.g;
			this.b = args.b;
			this.a = args.a;
			if (args.data != NO_DATA || args.data.length != 0) {
				this.data = new Object[args.data.length];
				System.arraycopy(args.data, 0, this.data, 0, this.data.length);
			}
			this.dataSet = args.dataSet;
			this.container = args.container;
		}

		public static <F extends ParticleArgs<?>> ParticleArgs<F> copy(ParticleArgs<?> args) {
			return new ParticleArgs<>(args);
		}

		public final void reset() {
			this.motionX = 0;
			this.motionY = 0;
			this.motionZ = 0;
			this.scale = 1;
			this.r = this.g = this.b = this.a = 1.0F;
			this.data = NO_DATA;
			this.dataSet = false;
			this.motionSet = false;
			this.scaleSet = false;
			this.colorSet = false;
			this.resetContainer();
		}

		public final void resetContainer() {
			if (this.container != null) {
				this.container.motionX = this.motionX;
				this.container.motionY = this.motionY;
				this.container.motionZ = this.motionZ;
				this.container.scale = this.scale;
				this.container.r = this.r;
				this.container.g = this.g;
				this.container.b = this.b;
				this.container.a = this.a;
				this.container.data = this.data;
				this.container.dataSet = this.dataSet;
				this.container.motionSet = this.motionSet;
				this.container.scaleSet = this.scaleSet;
				this.container.colorSet = this.colorSet;
			}
		}

		@SuppressWarnings("unchecked")
		public final T accept(Consumer<ParticleArgs<?>> consumer) {
			consumer.accept(this);
			return (T) this;
		}

		@SuppressWarnings("unchecked")
		public final T withMotion(double motionX, double motionY, double motionZ) {
			this.motionX = motionX;
			this.motionY = motionY;
			this.motionZ = motionZ;
			this.motionSet = true;
			return (T) this;
		}

		public final T withMotion(Vec3 motion) {
			return this.withMotion(motion.x(), motion.y(), motion.z());
		}

		@SuppressWarnings("unchecked")
		public final T withScale(float scale) {
			this.scale = scale;
			this.scaleSet = true;
			return (T) this;
		}

		@SuppressWarnings("unchecked")
		public final T withColor(float r, float g, float b, float a) {
			this.r = r;
			this.g = g;
			this.b = b;
			this.a = a;
			this.colorSet = true;
			return (T) this;
		}

		public final T withColor(int color) {
			return this.withColor((color >> 16 & 0xff) / 255F, (color >> 8 & 0xff) / 255F, (color & 0xff) / 255F, (color >> 24 & 0xff) / 255F);
		}

		public final T withColor(float alpha, int color) {
			return this.withColor((color >> 16 & 0xff) / 255F, (color >> 8 & 0xff) / 255F, (color & 0xff) / 255F, alpha);
		}

		public final T withColor(float[] color) {
			return this.withColor(color[0], color[1], color[2], color[3]);
		}

		@SuppressWarnings("unchecked")
		public final T withData(@Nullable Object... data) {
			if (data == null || data.length == 0)
				data = NO_DATA;
			this.data = data;
			this.dataSet = true;
			return (T) this;
		}

		@SuppressWarnings("unchecked")
		public final ArgumentDataBuilder<T> withDataBuilder() {
			return new ArgumentDataBuilder<>((T) this);
		}

		public final double getMotionX() {
			return this.motionX;
		}

		public final double getMotionY() {
			return this.motionY;
		}

		public final double getMotionZ() {
			return this.motionZ;
		}

		public final boolean isMotionSet() {
			return this.motionSet;
		}

		public final float getScale() {
			return this.scale;
		}

		public final boolean isScaleSet() {
			return this.scaleSet;
		}

		public final float[] getColor() {
			return new float[]{this.r, this.g, this.b, this.a};
		}

		public final boolean isColorSet() {
			return this.colorSet;
		}

		public final DataHelper getData() {
			return new DataHelper(this.data);
		}

		public final boolean isDataSet() {
			return this.dataSet;
		}

		public static ParticleArgs<?> get() {
			ParticleArgs<?> args = BUILDERS.get();
			args.reset();
			return args;
		}

		public final ParticleArgs<?> combineArgs(ParticleArgs<?> args) {
			ParticleArgs<?> container = args.container;
			if (container == null)
				container = args.container = ParticleArgs.copy(args);
			if (!container.isMotionSet()) {
				container.withMotion(this.getMotionX(), this.getMotionY(), this.getMotionZ());
			}
			if (!container.isColorSet()) {
				container.withColor(this.getColor());
			}
			if (!container.isScaleSet()) {
				container.withScale(this.getScale());
			}
			if (this.isDataSet()) {
				Object[] initialAdditionalArgs = container.data;
				Object[] defaultArgs = this.data;
				Object[] additionalArgs = container.data;
				if (defaultArgs.length > initialAdditionalArgs.length) {
					container.withData(additionalArgs = new Object[defaultArgs.length]);
				}
				for (int i = 0; i < additionalArgs.length; i++) {
					if (i < initialAdditionalArgs.length) {
						if (initialAdditionalArgs[i] == EMPTY_ARG) {
							if (i >= defaultArgs.length)
								additionalArgs[i] = null;
							else
								additionalArgs[i] = defaultArgs[i];
						} else
							additionalArgs[i] = initialAdditionalArgs[i];
					} else {
						additionalArgs[i] = defaultArgs[i];
					}
				}
			}
			return container;
		}

		@Override
		public final void accept(ParticleArgs<?> defaultArgs) {
			defaultArgs.combineArgs(this);
		}
	}
