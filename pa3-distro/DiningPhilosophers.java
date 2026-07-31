/**
 * Class DiningPhilosophers
 * The main starter.
 *
 * @author Serguei A. Mokhov, mokhov@cs.concordia.ca
 */
public class DiningPhilosophers
{
	/**
	 * This default may be overridden from the command line
	 */
	public static final int DEFAULT_NUMBER_OF_PHILOSOPHERS = 4;

	/**
	 * Dining steps to take
	 * Not to be changed for this assignment
	 */
	public static final int DINING_STEPS = 10;

	/**
	 * Monitor for synchronization
	 */
	public static Monitor soMonitor = null;

	/**
	 * Main system starts up right here
	 */
	public static void main(String[] argv)
	{
		try
		{
			/*
			 * TODO:
			 * Should be settable from the command line
			 * or the default if no arguments supplied.
			 */
			int iPhilosophers = DEFAULT_NUMBER_OF_PHILOSOPHERS;

			// Check if command line argument exists
			if(argv.length > 0)
			{
				try
				{
					// Parse the command line argument
					int inputValue = Integer.parseInt(argv[0]);

					// Check if the value is positive
					if(inputValue > 0)
					{
						iPhilosophers = inputValue;
					}
					else
					{
						System.err.println("\"" + argv[0] + "\" is not a positive decimal integer");
						System.err.println("Usage: java DiningPhilosophers [NUMBER_OF_PHILOSOPHERS]");
						System.exit(1);
					}
				}
				catch(NumberFormatException e)
				{
					// Invalid format - not an integer
					System.err.println("\"" + argv[0] + "\" is not a positive decimal integer");
					System.err.println("Usage: java DiningPhilosophers [NUMBER_OF_PHILOSOPHERS]");
					System.exit(1);
				}
			}

			// Make the monitor aware of how many philosophers there are
			soMonitor = new Monitor(iPhilosophers);

			// Space for all the philosophers
			Philosopher[] aoPhilosophers = new Philosopher[iPhilosophers];

			// Let 'em sit down
			for(int j = 0; j < iPhilosophers; j++)
			{
				aoPhilosophers[j] = new Philosopher();
				aoPhilosophers[j].start();
			}

			System.out.println
					(
							iPhilosophers +
									" philosopher(s) came in for a dinner."
					);

			// Main waits for all its children to die...
			// I mean, philosophers to finish their dinner.
			for(int j = 0; j < iPhilosophers; j++)
				aoPhilosophers[j].join();

			System.out.println("All philosophers have left. System terminates normally.");
		}
		catch(InterruptedException e)
		{
			System.err.println("main():");
			reportException(e);
			System.exit(1);
		}
	} // main()

	/**
	 * Outputs exception information to STDERR
	 * @param poException Exception object to dump to STDERR
	 */
	public static void reportException(Exception poException)
	{
		System.err.println("Caught exception : " + poException.getClass().getName());
		System.err.println("Message          : " + poException.getMessage());
		System.err.println("Stack Trace      : ");
		poException.printStackTrace(System.err);
	}
}