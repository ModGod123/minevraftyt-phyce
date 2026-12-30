package dev.phyce.dealer.core;

import java.util.concurrent.Semaphore;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Lets the story be written top to bottom, as in the original, while the game keeps ticking.
 * The body has its own thread, but it and the host never run at the same time.
 */
public final class Script {
	private static final class Stop extends Error { Stop() { super(null, null, false, false); } }

	private final Semaphore bodyGo = new Semaphore(0), hostGo = new Semaphore(0);
	private final Consumer<Script> body;
	private Thread thread;
	private double dt;
	private Runnable job;
	private Throwable error;
	private boolean stopped, finished;

	public Script(Consumer<Script> body) { this.body = body; }

	/** Runs the body until it next waits. Returns true once it has ended. */
	public boolean step(double seconds) {
		if (finished) return true;
		dt = seconds;
		if (thread == null) { thread = new Thread(this::run, "phyce-story"); thread.setDaemon(true); thread.start(); }
		bodyGo.release();
		for (hostGo.acquireUninterruptibly(); job != null; hostGo.acquireUninterruptibly()) { job.run(); job = null; bodyGo.release(); }
		if (error != null) { Throwable e = error; error = null; if (e instanceof RuntimeException r) throw r; throw (Error) e; }
		return finished;
	}

	/** Ends the body where it stands. */
	public void stop() {
		if (thread == null) finished = true;
		if (finished) return;
		stopped = true;
		bodyGo.release(); hostGo.acquireUninterruptibly();
	}

	private void run() {
		bodyGo.acquireUninterruptibly();
		try { body.accept(this); } catch (Stop e) { /* asked to */ } catch (Throwable e) { error = e; }
		finished = true; hostGo.release();
	}

	private void hand() {
		if (stopped) throw new Stop();
		hostGo.release(); bodyGo.acquireUninterruptibly();
		if (stopped) throw new Stop();
	}

	/** For the body: waits for the next step and returns the seconds that passed. */
	public double pause() { hand(); return dt; }

	/** For the body: does something on the host's thread, now. Anything that touches the Minecraft world needs this. */
	public <T> T host(Supplier<T> what) {
		Object[] out = new Object[1]; RuntimeException[] failed = new RuntimeException[1];
		job = () -> { try { out[0] = what.get(); } catch (RuntimeException e) { failed[0] = e; } };
		hand();
		if (failed[0] != null) throw failed[0];
		@SuppressWarnings("unchecked") T t = (T) out[0];
		return t;
	}
}
