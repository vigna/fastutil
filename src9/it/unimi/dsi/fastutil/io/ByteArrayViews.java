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

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.nio.ByteOrder;

/** Big-endian access to primitive values stored in a byte array.
 *
 * <p>This is the Java 9+ implementation; the base copy performs the same accesses byte by byte.
 */
final class ByteArrayViews {
	private static final VarHandle SHORT = MethodHandles.byteArrayViewVarHandle(short[].class, ByteOrder.BIG_ENDIAN),
			INT = MethodHandles.byteArrayViewVarHandle(int[].class, ByteOrder.BIG_ENDIAN),
			LONG = MethodHandles.byteArrayViewVarHandle(long[].class, ByteOrder.BIG_ENDIAN),
			FLOAT = MethodHandles.byteArrayViewVarHandle(float[].class, ByteOrder.BIG_ENDIAN),
			DOUBLE = MethodHandles.byteArrayViewVarHandle(double[].class, ByteOrder.BIG_ENDIAN);

	private ByteArrayViews() {}

	static short getShort(final byte[] array, final int p) {
		return (short)SHORT.get(array, p);
	}

	static int getInt(final byte[] array, final int p) {
		return (int)INT.get(array, p);
	}

	static long getLong(final byte[] array, final int p) {
		return (long)LONG.get(array, p);
	}

	static float getFloat(final byte[] array, final int p) {
		return (float)FLOAT.get(array, p);
	}

	static double getDouble(final byte[] array, final int p) {
		return (double)DOUBLE.get(array, p);
	}

	static void setShort(final byte[] array, final int p, final short value) {
		SHORT.set(array, p, value);
	}

	static void setInt(final byte[] array, final int p, final int value) {
		INT.set(array, p, value);
	}

	static void setLong(final byte[] array, final int p, final long value) {
		LONG.set(array, p, value);
	}
}
