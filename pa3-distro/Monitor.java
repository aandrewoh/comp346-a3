/**
 * Class Monitor
 * To synchronize dining philosophers.
 *
 * @author Serguei A. Mokhov, mokhov@cs.concordia.ca
 */
public class Monitor
{
	/*
	 * ------------
	 * Data members
	 * ------------
	 */

	// Number of philosophers
	private final int numberOfPhilosophers;

	// State of each chopstick (true if available, false if in use)
	private final boolean[] chopstickAvailable;

	// States of philosophers: THINKING, HUNGRY, EATING
	private enum State { THINKING, HUNGRY, EATING }
	private final State[] philState;

	// Someone is currently talking
	private boolean someoneIsTalking = false;

	/**
	 * Constructor
	 */
	public Monitor(int piNumberOfPhilosophers)
	{
		// Set number of philosophers and initialize arrays
		this.numberOfPhilosophers = piNumberOfPhilosophers;
		this.chopstickAvailable = new boolean[piNumberOfPhilosophers];
		this.philState = new State[piNumberOfPhilosophers];

		// Initialize all chopsticks as available and all philosophers as thinking
		for(int i = 0; i < numberOfPhilosophers; i++)
		{
			chopstickAvailable[i] = true;
			philState[i] = State.THINKING;
		}
	}

	/*
	 * -------------------------------
	 * User-defined monitor procedures
	 * -------------------------------
	 */

	/**
	 * Grants request (returns) to eat when both chopsticks/forks are available.
	 * Else forces the philosopher to wait()
	 */
	public synchronized void pickUp(final int piTID)
	{
		int philosopherID = piTID - 1; // Adjust for 0-indexed array

		// Set state to hungry
		philState[philosopherID] = State.HUNGRY;

		// Try to get both chopsticks
		while(!canEat(philosopherID))
		{
			try
			{
				// Wait until notified that chopsticks may be available
				wait();
			}
			catch(InterruptedException e)
			{
				System.err.println("Monitor.pickUp(): " + e);
				System.exit(1);
			}
		}

		// Take chopsticks
		int leftChopstick = philosopherID;
		int rightChopstick = (philosopherID + 1) % numberOfPhilosophers;

		chopstickAvailable[leftChopstick] = false;
		chopstickAvailable[rightChopstick] = false;

		// Set state to eating
		philState[philosopherID] = State.EATING;
	}

	/**
	 * When a given philosopher's done eating, they put the chopsticks/forks down
	 * and let others know they are available.
	 */
	public synchronized void putDown(final int piTID)
	{
		int philosopherID = piTID - 1; // Adjust for 0-indexed array

		// Release chopsticks
		int leftChopstick = philosopherID;
		int rightChopstick = (philosopherID + 1) % numberOfPhilosophers;

		chopstickAvailable[leftChopstick] = true;
		chopstickAvailable[rightChopstick] = true;

		// Set state back to thinking
		philState[philosopherID] = State.THINKING;

		// Notify all waiting philosophers that resources might be available
		notifyAll();
	}

	/**
	 * Only one philopher at a time is allowed to philosophy
	 * (while she is not eating).
	 */
	public synchronized void requestTalk(final int piTID)
	{
		// Wait until no one else is talking
		while(someoneIsTalking)
		{
			try
			{
				wait();
			}
			catch(InterruptedException e)
			{
				System.err.println("Monitor.requestTalk(): " + e);
				System.exit(1);
			}
		}

		// Set talking flag
		someoneIsTalking = true;
	}

	/**
	 * When one philosopher is done talking stuff, others
	 * can feel free to start talking.
	 */
	public synchronized void endTalk(final int piTID)
	{
		// Release talking flag
		someoneIsTalking = false;

		// Notify all waiting philosophers
		notifyAll();
	}

	/**
	 * Helper method to check if a philosopher can eat
	 * (both chopsticks are available)
	 */
	private boolean canEat(int philosopherID)
	{
		// Get chopstick indices
		int leftChopstick = philosopherID;
		int rightChopstick = (philosopherID + 1) % numberOfPhilosophers;

		// Check if both chopsticks are available
		return chopstickAvailable[leftChopstick] && chopstickAvailable[rightChopstick];
	}
}

// EOF