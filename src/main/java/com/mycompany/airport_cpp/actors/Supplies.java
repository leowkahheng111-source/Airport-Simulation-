package com.mycompany.airport_cpp.actors;

/**
 * Supplies class - cleans plane and refills food/supplies
 * 
 * Threading Concepts Used:
 * - Parallel execution: runs concurrently with RefuelTruck (no synchronization needed)
 * - Independent operations: each plane has its own supplies crew (no resource contention)
 * 
 * Key Point: Unlike RefuelTruck, supplies operations can happen in parallel
 * because each plane can have its own supplies crew working simultaneously
 */
public class Supplies implements Runnable
{
    // Attributes
    int PlaneId;  // Which plane this supplies operation is for

    // Constructor
    public Supplies(int PlaneId)
    {
        this.PlaneId = PlaneId;
    }

    /**
     * run() method - supplies and cleaning operation
     * Runs as a separate thread spawned by each plane
     * NO synchronization needed - multiple supplies crews can work in parallel
     */
    @Override
    public void run()
    {
        System.out.println(Thread.currentThread().getName() + ": Refilling food/supplies and cleaning Plane-" + PlaneId + ".");
        // Simulate supplies/cleaning time (1.5 seconds)
        try { Thread.sleep(1500); } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
        System.out.println(Thread.currentThread().getName() + ": Supplies and cleaning done for Plane-" + PlaneId + ".");
    }
}
