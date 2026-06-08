package com.mycompany.airport_cpp;

import com.mycompany.airport_cpp.actors.ATC;
import com.mycompany.airport_cpp.actors.Plane;
import java.util.Random;

/**
 * AirportSimulation - Main class demonstrating multithreading concepts
 * 
 * Threading Concepts Demonstrated:
 * 1. Thread creation and lifecycle (Thread class, Runnable interface)
 * 2. Synchronization (synchronized blocks and methods)
 * 3. Wait/Notify pattern (producer-consumer problem)`
 * 4. Thread priority (emergency planes get priority)
 * 5. Mutual exclusion (runway, refuel truck)
 * 6. Parallel execution (supplies and refuel run concurrently)`
 * 7. Thread joining (waiting for threads to complete)
 * 
 * Simulation Rules:
 * - Max 3 planes on ground at once (capacity constraint)
 * - Only 1 plane can use runway at a time (mutual exclusion)
 * - Only 1 refuel truck available (resource contention)
 * - Emergency planes get priority over normal planes
 * - 3 gates available for docking
 */
public class AirportSimulation
{
    // ========== SHARED VARIABLES (accessed by multiple threads) ==========
    // These must be protected by synchronization to prevent race conditions
    
    public static int  PlanesOnGround  = 0;           // Current number of planes at airport
    public static int  MaxOnGround     = 3;           // Maximum capacity
    public static int  PassengersTotal = 0;           // Total passengers boarded (all planes)
    public static long MinWaitTime     = Long.MAX_VALUE;  // Shortest wait time
    public static long MaxWaitTime     = 0;           // Longest wait time
    public static long TotalWaitTime   = 0;           // Sum of all wait times
    public static int  PlanesServed    = 0;           // Total planes that completed journey

    // Emergency flag: true when emergency plane is waiting (normal planes must yield)
    public static boolean EmergencyWaiting = false;

    // Gates array: true = free, false = occupied
    public static boolean[] Gates = {true, true, true};

    // ========== LOCK OBJECTS (for synchronization) ==========
    // Each lock protects a specific shared resource or critical section
    
    public static Object RunwayLock      = new Object();  // Protects runway access (landing/takeoff)
    public static Object GroundLock      = new Object();  // Protects PlanesOnGround counter and wait/notify
    public static Object GateLock        = new Object();  // Protects Gates array
    public static Object StatsLock       = new Object();  // Protects statistics variables
    public static Object RefuelTruckLock = new Object();  // Ensures only 1 plane refuels at a time

    /**
     * Main method - sets up and runs the airport simulation
     * Creates 6 plane threads and 1 ATC thread, then waits for all to complete
     */
    public static void main(String[] args)
    {
        // Create ATC thread (runs independently, monitors airport)
        ATC atc = new ATC();
        Thread atcThread = new Thread(atc);
        atcThread.setName("ATC");
        atcThread.start();

        // Create 6 plane threads (5 normal + 1 emergency)
        Thread P1 = new Thread(new Plane(1, false, atc));
        Thread P2 = new Thread(new Plane(2, false, atc));
        Thread P3 = new Thread(new Plane(3, false, atc));
        Thread P4 = new Thread(new Plane(4, false, atc));
        Thread P5 = new Thread(new Plane(5, true,  atc));  // Emergency plane (fuel shortage)
        Thread P6 = new Thread(new Plane(6, false, atc));

        // Set thread names for easier debugging
        P1.setName("Plane-1");
        P2.setName("Plane-2");
        P3.setName("Plane-3");
        P4.setName("Plane-4");
        P5.setName("Plane-5");
        P6.setName("Plane-6");

        Random rand = new Random();

        // ========== SIMULATION TIMELINE ==========
        
        // Phase 1: First 3 planes arrive with random gaps (0-2 seconds)
        // This fills all 3 gates, demonstrating capacity constraint
        P1.start();
        try { Thread.sleep(rand.nextInt(2000)); } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
        P2.start();
        try { Thread.sleep(rand.nextInt(2000)); } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
        P3.start();

        // Phase 2: Wait for airport to fill up (4 seconds)
        try { Thread.sleep(4000); } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }

        // Phase 3: Plane-4 arrives when airport is full (must wait)
        P4.start();
        
        // Phase 4: Plane-6 arrives shortly after (also must wait)
        // Now both Plane-4 and Plane-6 are waiting for space
        try { Thread.sleep(rand.nextInt(500)); } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
        P6.start();

        // Phase 5: Emergency Plane-5 arrives (gets priority over waiting planes)
        // This demonstrates priority scheduling - emergency plane cuts in line
        try { Thread.sleep(500 + rand.nextInt(500)); } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
        P5.start();

        // Wait for all plane threads to complete their journey
        // join() blocks main thread until each plane thread finishes
        try
        {
            P1.join();
            P2.join();
            P3.join();
            P4.join();
            P5.join();
            P6.join();
        }
        catch (InterruptedException ex)
        {
            Thread.currentThread().interrupt();
        }

        // All planes done - shut down ATC and wait for it to finish
        atc.StopATC();
        try { atcThread.join(); } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }

        // Print final statistics report
        PrintFinalReport();
    }

    /**
     * Assign first available gate to a plane
     * synchronized: prevents race condition where 2 planes get same gate
     * 
     * @param PlaneId - ID of plane requesting gate
     * @return gate number (1-3) or -1 if no gates available
     */
    public static int AssignGate(int PlaneId)
    {
        synchronized (GateLock)  // Only 1 thread can execute this block at a time
        {
            // Search for first free gate
            for (int i = 0; i < Gates.length; i++)
            {
                if (Gates[i])  // Gate is free
                {
                    Gates[i] = false;  // Mark as occupied
                    System.out.println("ATC: Gate-" + (i+1) + " assigned to Plane-" + PlaneId + ".");
                    return i + 1;  // Return gate number (1-indexed)
                }
            }
        }
        return -1;  // No gates available (shouldn't happen in this simulation)
    }

    /**
     * Release gate after plane undocks
     * synchronized: ensures thread-safe update to Gates array
     * 
     * @param GateNumber - gate to release (1-3)
     */
    public static void ReleaseGate(int GateNumber)
    {
        synchronized (GateLock)
        {
            Gates[GateNumber - 1] = true;  // Mark gate as free (convert to 0-indexed)
        }
    }

    /**
     * Block plane until airport has space (wait/notify pattern)
     * This demonstrates the classic producer-consumer synchronization problem
     * 
     * Key Threading Concepts:
     * - wait(): releases lock and blocks thread until notified
     * - notifyAll(): wakes up all waiting threads (called in PlaneExited)
     * - Priority scheduling: emergency planes skip ahead of normal planes
     * 
     * @param PlaneId - ID of plane requesting landing
     * @param Emergency - true if this is an emergency plane (gets priority)
     */
    public static void WaitForLandingClearance(int PlaneId, boolean Emergency)
    {
        synchronized (GroundLock)  // Must hold lock to call wait()
        {
            // Set emergency flag so normal planes know to yield
            if (Emergency)
                EmergencyWaiting = true;

            // Deny landing if airport is full (only for normal planes)
            if (PlanesOnGround >= MaxOnGround && !Emergency)
                System.out.println("ATC: Landing denied for Plane-" + PlaneId + ". Airport at full capacity.");

            // FirstWait flag: prevents duplicate "waiting" messages
            // Without this, message prints every time thread wakes up and checks condition
            boolean FirstWait = true;
            
            // Wait loop: thread blocks here until condition is satisfied
            // Condition: airport must have space AND no emergency plane waiting (if normal plane)
            while (PlanesOnGround >= MaxOnGround || (!Emergency && EmergencyWaiting))
            {
                // Print waiting message only once (not on every wake-up)
                if (FirstWait)
                {
                    if (Emergency)
                        System.out.println("Plane-" + PlaneId + ": Awaiting emergency landing clearance.");
                    else
                        System.out.println("Plane-" + PlaneId + ": Waiting for airport space...");
                    FirstWait = false;
                }

                // wait() releases GroundLock and blocks this thread
                // Thread wakes up when another thread calls notifyAll() on GroundLock
                try { GroundLock.wait(); } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
            }
            // Loop exits when condition is satisfied (space available)

            // Clear emergency flag after emergency plane gets clearance
            if (Emergency)
                EmergencyWaiting = false;

            // Increment counter - plane is now on ground
            PlanesOnGround++;
        }  // Lock released here
    }

    /**
     * Called when plane leaves airport - wakes up waiting planes
     * This is the "producer" side of the producer-consumer pattern
     * 
     * @see WaitForLandingClearance for the "consumer" side
     */
    public static void PlaneExited()
    {
        synchronized (GroundLock)
        {
            PlanesOnGround--;  // Decrement counter - space now available
            
            // notifyAll() wakes up ALL threads waiting on GroundLock
            // Each woken thread re-checks the while condition in WaitForLandingClearance
            // Only threads whose condition is satisfied will proceed
            GroundLock.notifyAll();
        }
    }

    /**
     * Update statistics when a plane finishes its journey
     * synchronized: prevents race conditions when multiple planes update stats simultaneously
     * 
     * @param WaitMs - how long plane waited before landing (milliseconds)
     * @param Boarded - number of passengers that boarded this plane
     */
    public static void RecordStats(long WaitMs, int Boarded)
    {
        synchronized (StatsLock)  // Protect shared statistics variables
        {
            PlanesServed++;
            PassengersTotal += Boarded;
            TotalWaitTime   += WaitMs;
            if (WaitMs < MinWaitTime) MinWaitTime = WaitMs;
            if (WaitMs > MaxWaitTime) MaxWaitTime = WaitMs;
        }
    }

    /**
     * Print final statistics after all planes complete their journey
     * Called by main thread after all plane threads have joined
     */
    public static void PrintFinalReport()
    {
        System.out.println("\n========== ATC: FINAL STATISTICS REPORT ==========");

        // Sanity check: verify all gates are empty (no planes left behind)
        boolean AllEmpty = true;
        for (boolean g : Gates)
            if (!g) AllEmpty = false;

        if (AllEmpty)
            System.out.println("ATC: Sanity Check - All gates are empty. OK.");
        else
            System.out.println("ATC: WARNING - Some gates still occupied!");

        // Print statistics
        if (PlanesServed > 0)
        {
            System.out.println("ATC: Total Planes Served     : " + PlanesServed);
            System.out.println("ATC: Total Passengers Boarded: " + PassengersTotal);
            System.out.println("ATC: Min Waiting Time        : " + MinWaitTime + " ms");
            System.out.println("ATC: Max Waiting Time        : " + MaxWaitTime + " ms");
            System.out.println("ATC: Avg Waiting Time        : " + (TotalWaitTime / PlanesServed) + " ms");
        }
        else
        {
            System.out.println("ATC: No planes were served.");
        }
        System.out.println("===================================================");
    }
}
