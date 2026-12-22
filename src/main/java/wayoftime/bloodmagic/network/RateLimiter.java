package wayoftime.bloodmagic.network;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * A token bucket for each sender: short bursts pass, a steady flood does not.
 */
public final class RateLimiter
{
	private final double burst;
	private final double perTick;
	private final Map<UUID, Bucket> buckets = new HashMap<>();

	/**
	 * @param burst   how many calls may come at once
	 * @param perTick how many are given back each tick
	 */
	public RateLimiter(double burst, double perTick)
	{
		this.burst = burst;
		this.perTick = perTick;
	}

	public synchronized boolean tryAcquire(UUID sender, long tick)
	{
		Bucket bucket = buckets.computeIfAbsent(sender, id -> new Bucket(burst, tick));
		// The clock of another dimension or a restarted server can be behind.
		long passed = Math.max(0, tick - bucket.lastTick);
		bucket.tokens = Math.min(burst, bucket.tokens + passed * perTick);
		bucket.lastTick = tick;

		if (bucket.tokens < 1)
			return false;

		bucket.tokens -= 1;
		return true;
	}

	public synchronized void forget(UUID sender)
	{
		buckets.remove(sender);
	}

	private static final class Bucket
	{
		private double tokens;
		private long lastTick;

		private Bucket(double tokens, long lastTick)
		{
			this.tokens = tokens;
			this.lastTick = lastTick;
		}
	}
}
