/*
 * Copyright (C) 2017-2026 Sebastiano Vigna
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

package it.unimi.dsi.fastutil.ints;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.junit.Test;

import it.unimi.dsi.fastutil.ints.Int2IntMap.Entry;
import it.unimi.dsi.fastutil.objects.ObjectBidirectionalIterator;
import it.unimi.dsi.fastutil.objects.ObjectIterable;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import it.unimi.dsi.fastutil.objects.ObjectSortedSet;
import it.unimi.dsi.fastutil.objects.ObjectSpliterator;

public class Int2IntMapsTest {

	@SuppressWarnings("boxing")
	@Test
	public void testSingletonMapEqualsShouldCheckTheTypeOfParamters() {
		final Int2IntMap map = Int2IntMaps.singleton(1, 2);
		assertFalse(map.equals(Collections.singletonMap(null, 2)));
		assertFalse(map.equals(Collections.singletonMap(1, null)));
		assertFalse(map.equals(Collections.singletonMap("foo", 2)));
		assertFalse(map.equals(Collections.singletonMap(1, "foo")));
	}

	@Test
	public void testToArrayShouldNullElementAfterLastEntry() {
		final Int2IntMap map = Int2IntMaps.EMPTY_MAP;
		final Object[] values = new Object[] { "test" };
		map.int2IntEntrySet().toArray(values);
		assertNull(values[0]);
	}

	@Test
	public void testReadingDefaultReturnValueFromUnmodifiableMap() {
		final Int2IntMap map = Int2IntMaps.unmodifiable(Int2IntMaps.EMPTY_MAP);
		assert(map.defaultReturnValue() == 0);
	}

	@Test
	public void testUnmodifiableEntriesAreLive() {
		final Int2IntMap map = new Int2IntOpenHashMap();
		map.put(1, 2);
		final Int2IntMap view = Int2IntMaps.unmodifiable(map);
		final Entry entry = view.int2IntEntrySet().iterator().next();
		assertThrows(UnsupportedOperationException.class, () -> entry.setValue(3));
		final Map<Integer, Integer> boxed = view;
		assertThrows(UnsupportedOperationException.class, () -> boxed.entrySet().iterator().next().setValue(Integer.valueOf(3)));
		assertEquals(2, map.get(1));
		map.put(1, 4);
		assertEquals(4, entry.getIntValue());
		assertEquals(map.int2IntEntrySet(), view.int2IntEntrySet());
		assertEquals(map.int2IntEntrySet().hashCode(), view.int2IntEntrySet().hashCode());
	}

	@Test
	public void testUnmodifiableEntriesInBulkOperations() {
		final Int2IntMap map = new Int2IntOpenHashMap();
		map.put(1, 2);
		final ObjectSet<Entry> entries = Int2IntMaps.unmodifiable(map).int2IntEntrySet();
		assertThrows(UnsupportedOperationException.class, () -> ((Entry)entries.toArray()[0]).setValue(3));
		assertThrows(UnsupportedOperationException.class, () -> entries.toArray(new Entry[0])[0].setValue(3));
		entries.forEach(e -> assertThrows(UnsupportedOperationException.class, () -> e.setValue(3)));
		entries.stream().forEach(e -> assertThrows(UnsupportedOperationException.class, () -> e.setValue(3)));
		assertEquals(2, map.get(1));
	}

	@Test
	public void testUnmodifiableEntrySpliteratorSkipAfterSplit() {
		final Int2IntMap map = new Int2IntArrayMap();
		for (int key = 0; key < 4; key++) map.put(key, key);
		final ObjectSet<Entry> entries = Int2IntMaps.unmodifiable(map).int2IntEntrySet();
		final ObjectSpliterator<Entry> suffix = entries.spliterator();
		final ObjectSpliterator<Entry> prefix = suffix.trySplit();
		assertNotNull(prefix);
		prefix.forEachRemaining(e -> assertThrows(UnsupportedOperationException.class, () -> e.setValue(10)));
		assertEquals(2L, suffix.estimateSize());
		assertEquals(1L, suffix.skip(1));
		assertEquals(1L, suffix.estimateSize());
		assertTrue(suffix.tryAdvance(e -> {
			assertEquals(3, e.getIntKey());
			assertThrows(UnsupportedOperationException.class, () -> e.setValue(10));
		}));

		map.clear();
		map.put(1, 1);
		final ObjectSpliterator<Entry> single = entries.spliterator();
		assertNull(single.trySplit());
		assertEquals(1L, single.skip(1));
		assertEquals(0L, single.estimateSize());
	}

	@Test
	public void testUnmodifiableSortedEntries() {
		final Int2IntSortedMap map = new Int2IntAVLTreeMap();
		map.put(1, 2);
		map.put(2, 3);
		map.put(3, 4);
		final ObjectSortedSet<Entry> entries = Int2IntSortedMaps.unmodifiable(map).int2IntEntrySet();
		assertSame(entries.comparator(), entries.spliterator().getComparator());
		final ObjectBidirectionalIterator<Entry> i = entries.iterator(entries.first());
		assertThrows(UnsupportedOperationException.class, () -> i.next().setValue(0));
		assertThrows(UnsupportedOperationException.class, () -> i.previous().setValue(0));
		assertThrows(UnsupportedOperationException.class, () -> entries.first().setValue(0));
		assertThrows(UnsupportedOperationException.class, () -> entries.last().setValue(0));
		assertThrows(UnsupportedOperationException.class, () -> entries.subSet(entries.first(), entries.last()).last().setValue(0));
		assertEquals(3, map.get(2));
	}

	@Test
	public void testFastIteratorHelpers() {
		final Int2IntMap m = new Int2IntOpenHashMap();
		m.put(0, 0);
		m.put(1, 1);
		ObjectIterator<Entry> fastIterator = Int2IntMaps.fastIterator(m);
		Entry e = fastIterator.next();
		assertSame(e, fastIterator.next());

		final ObjectIterable<Entry> fastIterable = Int2IntMaps.fastIterable(m);
		fastIterator = fastIterable.iterator();
		e = fastIterator.next();
		assertSame(e, fastIterator.next());

		final Set<Entry> s = new HashSet<>();
		Int2IntMaps.fastIterable(m).forEach(s::add);
		assertEquals(1, s.size()); // Should be always the same entry, mutated
	}

	@SuppressWarnings({ "boxing", "deprecation" })
	@Test
	public void testSingletonContainsValueNull() {
		final Int2IntMap m = Int2IntMaps.singleton(1, 2);
		assertFalse(m.containsValue(null));
	}
}
