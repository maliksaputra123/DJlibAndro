package com.djlibandro.ui.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertSame
import org.junit.Test

class ListStateStoreTest {

    @Test
    fun testListStateStoreKeySameReturnsSameObject() {
        var factoryCallCount = 0
        val store = ListStateStore<Long?> {
            factoryCallCount++
            Any()
        }

        val obj1: Any = store.get(100L)
        val obj2: Any = store.get(100L)

        // Kunci sama -> objek sama (referensi identik)
        assertSame(obj1, obj2)
        assertEquals(1, factoryCallCount)
    }

    @Test
    fun testListStateStoreDifferentKeyReturnsDifferentObject() {
        var factoryCallCount = 0
        val store = ListStateStore<Long?> {
            factoryCallCount++
            Any()
        }

        val objA: Any = store.get(1L)
        val objB: Any = store.get(2L)
        val objNull: Any = store.get(null)

        // Kunci beda -> objek beda
        assertNotSame(objA, objB)
        assertNotSame(objA, objNull)
        assertNotSame(objB, objNull)
        assertEquals(3, factoryCallCount)
    }

    @Test
    fun testFactoryCalledOncePerKey() {
        var callCount = 0
        val store = ListStateStore<String> {
            callCount++
            StringBuilder("item_$callCount")
        }

        val firstGet: StringBuilder = store.get("key1")
        val secondGet: StringBuilder = store.get("key1")
        val thirdGet: StringBuilder = store.get("key1")

        assertEquals(1, callCount)
        assertSame(firstGet, secondGet)
        assertSame(secondGet, thirdGet)

        val anotherKey: StringBuilder = store.get("key2")
        assertEquals(2, callCount)
        assertNotSame(firstGet, anotherKey)
    }
}
