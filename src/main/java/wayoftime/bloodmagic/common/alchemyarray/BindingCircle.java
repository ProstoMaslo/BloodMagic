package wayoftime.bloodmagic.common.alchemyarray;

/** Where the circles of the binding array are at a given time. The server places the lightning with it, the client draws with it. */
public final class BindingCircle
{
	public static final int numberOfSweeps = 5;
	public static final int startTime = 50;
	public static final int sweepTime = 40;
	public static final int inwardRotationTime = 50;
	public static final float arcLength = (float) Math.sqrt(2 * (2 * 2) - 2 * 2 * 2 * Math.cos(2 * Math.PI * 2 / 5));
	public static final float theta2 = (float) (18f * Math.PI / 180f);
	public static final int endTime = 300;

	private BindingCircle()
	{
	}

	/**
	 * Returns the center-to-center distance of this circle.
	 */
	public static float getDistanceOfCircle(int circle, float craftTime)
	{ // TODO Change this so it doesn't use angle, since it is a constant speed.
		double sweep = (craftTime - startTime) / sweepTime;
		if (sweep >= 0 && sweep < numberOfSweeps)
		{
			float offset = ((int) sweep) * sweepTime + startTime;
			float angle = getAngle(craftTime - offset, (int) sweep);
			float thetaPrime = (float) (Math.PI - theta2 - angle);
			// if(thetaPrime > 0 && thetaPrime < Math.PI) {
			return (float) (2 * Math.sin(theta2) / Math.sin(thetaPrime));
			// }
		} else if (sweep >= numberOfSweeps && craftTime < endTime)
		{
			return 2 - 2 * (craftTime - startTime - numberOfSweeps * sweepTime) / (endTime - startTime - numberOfSweeps * sweepTime);
		} else if (craftTime >= endTime)
		{
			return 0;
		}

		return 2;
	}

	public static float getAngleOfCircle(int circle, float craftTime)
	{
		if (circle >= 0 && circle <= 4)
		{
			float originalAngle = (float) (circle * 2 * Math.PI / 5d);

			double sweep = (craftTime - startTime) / sweepTime;
			if (sweep >= 0 && sweep < numberOfSweeps)
			{
				float offset = ((int) sweep) * sweepTime + startTime;
				originalAngle += 2 * Math.PI * 2 / 5 * (int) sweep + getAngle(craftTime - offset, (int) sweep);
			} else if (sweep >= numberOfSweeps)
			{
				originalAngle += 2 * Math.PI * 2 / 5 * numberOfSweeps + (craftTime - 5 * sweepTime - startTime) * 2 * Math.PI * 2 / 5 / sweepTime;
			}

			return originalAngle;
		}

		return 0;
	}

	public static float getAngle(float craftTime, int sweep)
	{
		float rDP = craftTime / sweepTime * arcLength;
		float rEnd = (float) Math.sqrt(rDP * rDP + 2 * 2 - 2 * rDP * 2 * Math.cos(theta2));
		return (float) (Math.acos((2 * 2 + rEnd * rEnd - rDP * rDP) / (2 * rEnd * 2)));
	}
}
