package waitnotify;

import static waitnotify.WaitNotify.sharedList;

public class Printing_Process implements Runnable
{

    @Override
    public void run() 
    {
        synchronized(sharedList)
        {
            try {
                    System.out.println(Thread.currentThread().getName() +" Printing thread is waiting...");
                    sharedList.wait();
                    // The rest of the function will not be executed till a NOTIFICATION rise up.
                    System.out.println(Thread.currentThread().getName() + " Executed: " + sharedList.get(0));
            } 
            catch (InterruptedException ex){
            }
        }
    }

}
