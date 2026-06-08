package com.mycompany.airport_cpp.actors;

import com.mycompany.airport_cpp.AirportSimulation;
import static com.mycompany.airport_cpp.AirportSimulation.*;

/**
 * Plane class - represents a single plane thread in the airport simulation
 * Each plane goes through: Landing → Gate → Disembark → Service → Embark → Takeoff
 * 
 * Threading Concepts Used:
 * - Implements Runnable: allows this class to run as a separate thread
 * - synchronized blocks: ensures only 1 plane uses runway at a time
 * - wait/notify: planes wait when airport is full, wake up when space available
 * - Thread.join(): parent thread waits for child threads (supplies/refuel) to finish
 */
public class Plane implements Runnable
{
    // Attributes
    int     PlaneId;      // Unique identifier for this plane
    boolean Emergency;    // True if this plane has fuel shortage (gets priority)
    ATC     Atc;          // Reference to Air Traffic Control

    // Constructor
    public Plane(int PlaneId, boolean Emergency, ATC Atc)
    {
        this.PlaneId   = PlaneId;
        this.Emergency = Emergency;
        this.Atc       = Atc;
    }

    /**
     * run() method - executed when thread starts
     * This is the main lifecycle of a plane from arrival to departure
     */
    @Override
    public void run()
    {
        // Random number of passengers arriving (1-50)
        int  InboundPassengers = (int)(Math.random() * 50) + 1;
        long WaitStart         = System.currentTimeMillis();

        // STEP 1: Request landing permission
        System.out.println("Plane-" + PlaneId + ": Requesting Landing.");
        if (Emergency)
            System.out.println("Plane-" + PlaneId + ": FUEL SHORTAGE! Requesting Emergency Landing!");

        // STEP 2: Wait if airport is full (max 3 planes on ground)
        // This uses wait/notify pattern - thread blocks here if no space
        AirportSimulation.WaitForLandingClearance(PlaneId, Emergency);

        // Calculate how long plane waited before landing
        long WaitTime = System.currentTimeMillis() - WaitStart;
        
        // Show wait time if plane had to wait (more than 100ms)
        if (WaitTime > 100)
            System.out.println("ATC: Plane-" + PlaneId + " waited " + WaitTime + " ms before landing.");

        // STEP 3: Land on runway — CRITICAL SECTION (only 1 plane at a time)
        // synchronized(RunwayLock) ensures mutual exclusion - only 1 thread enters at a time
        synchronized (RunwayLock)
        {
            if (Emergency)
                Atc.GrantEmergencyLanding(PlaneId);
            else
                Atc.GrantLanding(PlaneId);
            System.out.println("Plane-" + PlaneId + ": Landing.");
            try { Thread.sleep(1000); } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
            System.out.println("Plane-" + PlaneId + ": Landed.");
            // Runway released AFTER landing completes (correct sequencing)
            System.out.println("ATC: Runway released by Plane-" + PlaneId + ".");
        } // Lock automatically released here - next plane can use runway

        // STEP 4: Coast to gate and dock
        // AssignGate() is synchronized internally to prevent race conditions
        int Gate = AirportSimulation.AssignGate(PlaneId);
        System.out.println("Plane-" + PlaneId + ": Coasting to Gate-" + Gate + ".");
        try { Thread.sleep(500); } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
        System.out.println("Plane-" + PlaneId + ": Docked at Gate-" + Gate + ".");

        // STEP 5: Disembark passengers first (must happen before servicing)
        String disembarkWord = InboundPassengers == 1 ? "passenger" : "passengers";
        System.out.println("Plane-" + PlaneId + "-Disembark: " + InboundPassengers + " " + disembarkWord + " disembarking from Plane-" + PlaneId + ".");
        try { Thread.sleep(1000); } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
        System.out.println("Plane-" + PlaneId + "-Disembark: All " + disembarkWord + " disembarked from Plane-" + PlaneId + ".");

        // STEP 6: Service plane - Supplies and Refuel run CONCURRENTLY (parallel threads)
        // This demonstrates thread creation and parallel execution
        Thread SuppliesThread = new Thread(new Supplies(PlaneId));
        Thread RefuelThread   = new Thread(new RefuelTruck(PlaneId));

        SuppliesThread.setName("Plane-" + PlaneId + "-Supplies");
        RefuelThread  .setName("Plane-" + PlaneId + "-Refuel");

        // Start both threads - they run in parallel
        SuppliesThread.start();
        RefuelThread  .start();

        // join() makes this plane thread WAIT until both service threads finish
        // This ensures plane doesn't depart before servicing is complete
        try
        {
            SuppliesThread.join();  // Wait for supplies to finish
            RefuelThread  .join();  // Wait for refuel to finish
        } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }

        // STEP 7: Board new passengers (after servicing complete)
        int OutboundPassengers = (int)(Math.random() * 50) + 1;
        String embarkWord = OutboundPassengers == 1 ? "passenger" : "passengers";
        System.out.println("Plane-" + PlaneId + "-Embark: " + OutboundPassengers + " " + embarkWord + " embarking onto Plane-" + PlaneId + ".");
        try { Thread.sleep(1000); } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
        System.out.println("Plane-" + PlaneId + "-Embark: All " + OutboundPassengers + " " + embarkWord + " boarded Plane-" + PlaneId + ".");

        // STEP 8: Undock and coast back to runway
        System.out.println("Plane-" + PlaneId + ": Undocking from Gate-" + Gate + ".");
        AirportSimulation.ReleaseGate(Gate);  // Free up gate for other planes
        System.out.println("Plane-" + PlaneId + ": Coasting to Runway.");
        try { Thread.sleep(500); } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }

        // STEP 9: Take off — CRITICAL SECTION (only 1 plane at a time)
        // Same runway lock used for landing - prevents collision
        synchronized (RunwayLock)
        {
            System.out.println("Plane-" + PlaneId + ": Requesting takeoff.");
            Atc.GrantTakeoff(PlaneId);
            System.out.println("Plane-" + PlaneId + ": Taking off.");
            try { Thread.sleep(1000); } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
            // Runway released AFTER takeoff completes (correct sequencing)
            System.out.println("ATC: Runway released by Plane-" + PlaneId + ".");
        } // Lock released - next plane can use runway

        // STEP 10: Plane leaves airport - notify waiting planes
        // This calls notifyAll() to wake up planes waiting for space
        AirportSimulation.PlaneExited();
        System.out.println("Plane-" + PlaneId + ": Has left the airport.");

        // STEP 11: Record statistics (synchronized to prevent race conditions)
        AirportSimulation.RecordStats(WaitTime, OutboundPassengers);
    }
}
