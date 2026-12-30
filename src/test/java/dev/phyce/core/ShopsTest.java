package dev.phyce.core;

import static org.junit.Assert.*;

import java.util.*;
import org.junit.Test;

public class ShopsTest {
	@Test public void everyDoorIsInAWallAndLooksAtTheStreet() {
		assertEquals(29, Shops.DOORS.size());
		for (Shops.Door d : Shops.DOORS) { int lx = d.x() - Math.floorDiv(d.x() + 50, 100) * 100, lz = d.z() - Math.floorDiv(d.z() + 50, 100) * 100; assertEquals(d.toString(), 34, Math.max(Math.abs(lx), Math.abs(lz))); assertEquals(1, Math.abs(d.nx()) + Math.abs(d.nz())); assertTrue(d.nx() * lx + d.nz() * lz == 34); }
	}
	@Test public void everythingForSaleExists() { for (var s : Shops.SHELVES) for (var h : s) for (var g : h.goods()) { assertNotNull(g.name(), Catalog.of(g.item())); assertTrue(g.price() > 0); } assertEquals("three sorts of shops", 3, Shops.SHELVES.size()); }
	@Test public void aDealerHasTheSameThingsAllDay() {
		assertEquals(12, Shops.DEALERS.size()); var a = Shops.dealer(3, 5); assertEquals(a, Shops.dealer(3, 5)); assertNotEquals(a, Shops.dealer(3, 6)); assertNotEquals(a, Shops.dealer(4, 5));
		assertEquals(List.of(9, 3, 5), a.stream().map(s -> s.goods().size()).toList()); assertEquals("nothing twice", 9, new HashSet<>(a.getFirst().goods()).size());
	}
}
