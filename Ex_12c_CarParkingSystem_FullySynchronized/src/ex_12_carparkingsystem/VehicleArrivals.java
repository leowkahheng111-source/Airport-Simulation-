package ex_12_carparkingsystem;

import static ex_12_carparkingsystem.Ex_12_CarParkingSystem.*;

public class VehicleArrivals implements Runnable
{
    AutoGate AG;
    int Arrived_Vehicles;
    
    VehicleArrivals(AutoGate ag)
    {
        this.AG = ag;
    }
    
    @Override
    public void run()
    {
        synchronized(this)
        {
            while (counter >0)    // Counter of vehicles yet to arrive out of 200 vehicles
            {
                Arrived_Vehicles = (int) (Math.random()*2);
               
                // Update the number of arriving vehicles counter.
                synchronized((Object)counter)
                {
                    // Accessing a shared resource makes it a critical section.
                    DecreaseCounter(Arrived_Vehicles);
                }
                
                synchronized(AG)
                {
                    AG.Q = AG.Q + Arrived_Vehicles;
                }

                try {
                    Thread.sleep(50);
                } catch (InterruptedException ex) {
                }
            }
            
        }
    }
}
