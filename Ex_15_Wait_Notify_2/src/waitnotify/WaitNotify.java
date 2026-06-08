/*
This example we have 3 items; a counter, a printer, and an incrementer. 
Both of the printer and the incrementer will be starting together.
The printer will wait for the incrementer to finish its job, only by then;
the printer going to print the counter's value.
*/
package waitnotify;

import java.util.ArrayList;
import java.util.List;

public class WaitNotify 
{
    // Attributes
    // Creating a shared list
    public static List<Integer> sharedList = new ArrayList<>();

    public static void main(String[] args) 
    {
        sharedList.add(0);
        Printing_Process P1 = new Printing_Process();
        Increment_Process P2 = new Increment_Process();
        
        Thread T1 = new Thread(P1);
        Thread T2 = new Thread(P2);
        
        T1.start();
        T2.start();
    }
    
}
