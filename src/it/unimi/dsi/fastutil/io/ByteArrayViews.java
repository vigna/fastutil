/*
 * Copyright (C) 2005-2025 Sebastiano Vigna
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package it.unimi.dsi.fastutil.io;

/** Big-endian access to primitive values stored in a byte array.
 *
 * <p>This is the Java 8 implementation; the {@code META-INF/versions/9} copy performs the same
 * accesses with {@link java.lang.invoke.MethodHandles#byteArrayViewVarHandle(Class, java.nio.ByteOrder)}.
 * A {@code char} is read and written as a {@code short}, and a {@code float} is written through
 * {@link #setInt} because {@link java.io.DataOutput#writeFloat(float)} canonicalizes NaN.
 */
final class ByteArrayViews {
	private ByteArrayViews() {}

	static short getShort(final byte[] array, final int p) {
		return (short)((array[p] << 8)|(array[p + 1] & 0xFF));
	}

	static int getInt(final byte[] array, final int p) {
		return (array[p] << 24) | ((array[p + 1] & 0xFF) << 16) | ((array[p + 2] & 0xFF) << 8) | (array[p + 3] & 0xFF);
	}

	static long getLong(final byte[] array, final int p) {
		return ((long)array[p] << 56) | ((long)(array[p + 1] & 0xFF) << 48) | ((long)(array[p + 2] & 0xFF) << 40) | ((long)(array[p + 3] & 0xFF) << 32)
				| ((long)(array[p + 4] & 0xFF) << 24) | ((long)(array[p + 5] & 0xFF) << 16) | ((long)(array[p + 6] & 0xFF) << 8) | (array[p + 7] & 0xFFL);
	}

	static float getFloat(final byte[] array, final int p) {
		return Float.intBitsToFloat(getInt(array, p));
	}

	static double getDouble(final byte[] array, final int p) {
		return Double.longBitsToDouble(getLong(array, p));
	}

	static void setShort(final byte[] array, final int p, final short value) {
		array[p] = (byte)(value >> 8);
		array[p + 1] = (byte)value;
	}

	static void setInt(final byte[] array, final int p, final int value) {
		array[p] = (byte)(value >> 24);
		array[p + 1] = (byte)(value >> 16);
		array[p + 2] = (byte)(value >> 8);
		array[p + 3] = (byte)value;
	}

	static void setLong(final byte[] array, final int p, final long value) {
		array[p] = (byte)(value >> 56);
		array[p + 1] = (byte)(value >> 48);
		array[p + 2] = (byte)(value >> 40);
		array[p + 3] = (byte)(value >> 32);
		array[p + 4] = (byte)(value >> 24);
		array[p + 5] = (byte)(value >> 16);
		array[p + 6] = (byte)(value >> 8);
		array[p + 7] = (byte)value;
	}
}
