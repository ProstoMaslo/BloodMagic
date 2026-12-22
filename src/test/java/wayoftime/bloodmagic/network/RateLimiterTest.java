package wayoftime.bloodmagic.network;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class RateLimiterTest
{
	private final UUID alice = new UUID(1, 1), bob = new UUID(2, 2);

	@Test
	void letsABurstThroughAndStopsAFlood()
	{
		RateLimiter limiter = new RateLimiter(5, 1);
		int passed = 0;
		for (int i = 0; i < 100; i++)
			passed += limiter.tryAcquire(alice, 0) ? 1 : 0;
		assertEquals(5, passed);
	}

	@Test
	void givesCallsBackOverTime()
	{
		RateLimiter limiter = new RateLimiter(2, 0.5);
		assertTrue(limiter.tryAcquire(alice, 0));
		assertTrue(limiter.tryAcquire(alice, 0));
		assertFalse(limiter.tryAcquire(alice, 1));
		assertTrue(limiter.tryAcquire(alice, 2));
	}

	@Test
	void oneSenderDoesNotUseUpAnothersCalls()
	{
		RateLimiter limiter = new RateLimiter(1, 0);
		assertTrue(limiter.tryAcquire(alice, 0));
		assertFalse(limiter.tryAcquire(alice, 0));
		assertTrue(limiter.tryAcquire(bob, 0));
	}

	@Test
	void aClockThatGoesBackGivesNothingAway()
	{
		RateLimiter limiter = new RateLimiter(1, 1);
		assertTrue(limiter.tryAcquire(alice, 1000));
		assertFalse(limiter.tryAcquire(alice, 0));
	}
}
