package dev.phyce.dealer.core;

import static org.junit.Assert.*;

import java.util.*;
import org.junit.*;

public class ScriptRunnerTest {
	private final List<String> log = Collections.synchronizedList(new ArrayList<>());
	private Script s;

	@After public void stop() { if (s != null) s.stop(); }

	@Test(timeout = 5000) public void runsUntilItWaitsAndPicksUpAgain() {
		s = new Script(me -> { log.add("a"); me.pause(); log.add("b"); });
		assertEquals(0, log.size());
		assertFalse(s.step(0.05)); assertEquals(List.of("a"), log);
		assertTrue(s.step(0.05)); assertEquals(List.of("a", "b"), log);
		assertTrue("stays finished", s.step(0.05));
	}

	@Test(timeout = 5000) public void waitingCountsTheTimeThatPassed() {
		s = new Script(me -> { double t = 0; while (t < 0.1) t += me.pause(); log.add("done"); });
		s.step(0.05); s.step(0.05); assertEquals(0, log.size()); s.step(0.05); assertEquals(1, log.size());
	}

	@Test(timeout = 5000) public void hostWorkRunsOnTheHostThread() {
		Thread host = Thread.currentThread();
		s = new Script(me -> log.add("" + (me.host(Thread::currentThread) == host) + (Thread.currentThread() == host)));
		assertTrue(s.step(0)); assertEquals(List.of("truefalse"), log);
	}

	@Test(timeout = 5000) public void stoppingEndsItWithoutRunningTheRest() {
		s = new Script(me -> { try { me.pause(); log.add("never"); } finally { log.add("cleaned"); } });
		s.step(0); s.stop(); assertEquals(List.of("cleaned"), log); assertTrue(s.step(0));
	}

	@Test(timeout = 5000) public void errorsReachTheHost() {
		s = new Script(me -> { throw new IllegalStateException("oh"); });
		assertEquals("oh", assertThrows(IllegalStateException.class, () -> s.step(0)).getMessage());
		s = new Script(me -> me.host(() -> { throw new IllegalStateException("host"); }));
		assertEquals("host", assertThrows(IllegalStateException.class, () -> s.step(0)).getMessage());
	}
}
