package ex_16_wait_notifyAll;

import static ex_16_wait_notifyAll.Ex_16_Wait_NotifyAll.X;
import static jdk.nashorn.internal.objects.NativeMath.random;

public class Runnable_Process_3 implements Runnable
{
    @Override
    public void run()
    {
        System.out.println(Thread.currentThread().getName() +": Waiting !");
        try {
            synchronized(X)
            {
                X.wait();
//                Thread.yield();
                Thread.sleep((int) (Math.random()*3000)); // Simulate some Random time

//                Thread.sleep(10000);
                System.out.println(Thread.currentThread().getName() +": Executed.");
            }
        } catch (InterruptedException ex) {
        }
    }
}
