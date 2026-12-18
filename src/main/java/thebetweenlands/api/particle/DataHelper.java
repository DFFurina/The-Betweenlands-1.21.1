package thebetweenlands.api.particle;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.function.Consumer;

import javax.annotation.Nullable;

import net.minecraft.world.phys.Vec3;

public final class DataHelper {
		private final Object[] data;

		public DataHelper(Object[] data) {
			this.data = data;
		}

		public Object[] getAll() {
			Object[] arr = new Object[this.data.length];
			System.arraycopy(this.data, 0, arr, 0, arr.length);
			return arr;
		}

		@SuppressWarnings("unchecked")
		public <T> T getObject(Class<T> type, int index) {
			return (T) this.data[index];
		}

		@SuppressWarnings("unchecked")
		public <T> T[] getObjectArray(Class<T> type, int index) {
			return (T[]) this.data[index];
		}

		public Object getObject(int index) {
			return this.getObject(Object.class, index);
		}

		public Object[] getObjectArray(int index) {
			return this.getObjectArray(Object.class, index);
		}

		public byte getByte(int index) {
			return this.getObject(Number.class, index).byteValue();
		}

		public short getShort(int index) {
			return this.getObject(Number.class, index).shortValue();
		}

		public int getInt(int index) {
			return this.getObject(Number.class, index).intValue();
		}

		public long getLong(int index) {
			return this.getObject(Number.class, index).longValue();
		}

		public float getFloat(int index) {
			return this.getObject(Number.class, index).floatValue();
		}

		public double getDouble(int index) {
			return this.getObject(Number.class, index).doubleValue();
		}

		public boolean getBool(int index) {
			return this.getObject(Boolean.class, index);
		}

		public char getChar(int index) {
			return this.getObject(Character.class, index);
		}

		public byte[] getByteArray(int index) {
			return (byte[]) this.getObject(index);
		}

		public short[] getShortArray(int index) {
			return (short[]) this.getObject(index);
		}

		public int[] getIntArray(int index) {
			return (int[]) this.getObject(index);
		}

		public long[] getLongArray(int index) {
			return (long[]) this.getObject(index);
		}

		public float[] getFloatArray(int index) {
			return (float[]) this.getObject(index);
		}

		public double[] getDoubleArray(int index) {
			return (double[]) this.getObject(index);
		}

		public boolean[] getBoolArray(int index) {
			return (boolean[]) this.getObject(index);
		}

		public char[] getCharArray(int index) {
			return (char[]) this.getObject(index);
		}
	}
