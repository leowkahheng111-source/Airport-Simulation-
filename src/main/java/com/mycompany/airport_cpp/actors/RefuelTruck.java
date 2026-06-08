package com.mycompany.airport_cpp.actors;

import static com.mycompany.airport_cpp.AirportSimulation.RefuelTruckLock;

/**
 * RefuelTruck class - represents the single refuel truck at the airport
 * 
 * Threading Concepts Used:
 * - synchronized block: ensures only 1 plane can refuel at a time
 * - Resource contention: multiple planes compete for the single refuel truck
 * 
 * Key Point: Only 1 refuel truck exists, so planes must queue and wait their turn
 */
public class RefuelTruck implements Runnable
{
    // Attributes
    int PlaneId;  // Which plane this refuel operation is for

    // Constructor
    public RefuelTruck(int PlaneId)
    {
        this.PlaneId = PlaneId;
    }

    /**
     * run() method - refuel operation
     * Runs as a separate thread spawned by each plane
     */
    @Override
    public void run()
    {
        // CRITICAL SECTION: Only 1 plane can refuel at a time
        // synchronized(RefuelTruckLock) ensures mutual exclusion
        // If truck is busy, this thread waits until lock is released
        synchronized (RefuelTruckLock)
        {
            System.out.println(Thread.currentThread().getName() + ": Refuel truck arrived at Plane-" + PlaneId + ".");
            // Simulate refueling time (2 seconds)
            try { Thread.sleep(2000); } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
            System.out.println(Thread.currentThread().getName() + ": Refueling complete for Plane-" + PlaneId + ".");
        } // Lock released here - next plane can start refueling
    }
}
