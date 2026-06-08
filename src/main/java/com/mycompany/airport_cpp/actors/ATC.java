package com.mycompany.airport_cpp.actors;

/**
 * ATC (Air Traffic Control) class - runs as a separate monitoring thread
 * 
 * Threading Concepts Used:
 * - volatile: ensures 'Running' variable changes are immediately visible to all threads
 * - synchronized methods: prevents multiple planes from getting permission simultaneously
 * 
 * Purpose: Grants landing/takeoff permissions and tracks total requests processed
 */
public class ATC implements Runnable
{
    // volatile keyword: ensures changes to 'Running' are immediately visible to ATC thread
    // Without volatile, thread might cache old value and never see the change
    private volatile boolean Running = true;
    private int RequestsProcessed = 0;

    /**
     * Called by main thread to signal ATC to shut down
     */
    public void StopATC()
    {
        Running = false;
    }

    /**
     * run() method - ATC monitoring loop
     * Runs continuously until all planes are done
     */
    @Override
    public void run()
    {
        System.out.println("ATC: ATC is now operational.");

        // Keep running until main thread calls StopATC()
        while (Running)
        {
            try
            {
                // Sleep briefly - simulates ATC monitoring activity
                Thread.sleep(300);
            }
            catch (InterruptedException ex)
            {
                Thread.currentThread().interrupt();
            }
        }

        System.out.println("ATC: ATC is shutting down.");
        System.out.println("ATC: Total requests processed: " + RequestsProcessed);
    }

    /**
     * Grant landing permission to a normal plane
     * synchronized: only 1 plane can call this at a time (thread-safe)
     */
    public synchronized void GrantLanding(int PlaneId)
    {
        RequestsProcessed++;
        System.out.println("ATC: Runway occupied by Plane-" + PlaneId + ".");
        System.out.println("ATC: Landing permission granted for Plane-" + PlaneId + ".");
    }

    /**
     * Grant emergency landing permission (priority handling)
     * synchronized: prevents race conditions when updating RequestsProcessed
     */
    public synchronized void GrantEmergencyLanding(int PlaneId)
    {
        RequestsProcessed++;
        System.out.println("ATC: Runway occupied by Plane-" + PlaneId + ".");
        System.out.println("ATC: EMERGENCY OVERRIDE - Plane-" + PlaneId + " granted priority landing!");
    }

    /**
     * Grant takeoff permission
     * synchronized: ensures thread-safe access to RequestsProcessed counter
     */
    public synchronized void GrantTakeoff(int PlaneId)
    {
        RequestsProcessed++;
        System.out.println("ATC: Takeoff permission granted for Plane-" + PlaneId + ".");
    }
}
