package threadspriority;
public class ThreadsPriority {
    public static void main(String[] args) 
    {
        Runnable_Process_1 P1 = new Runnable_Process_1();
        Runnable_Process_2 P2 = new Runnable_Process_2();
        Runnable_Process_3 P3 = new Runnable_Process_3();
        Runnable_Process_4 P4 = new Runnable_Process_4();
        
        Thread T1 = new Thread(P1);
        Thread T2 = new Thread(P2);
        Thread T3 = new Thread(P3);
        Thread T4 = new Thread(P4);
        
        // Setting Thread Priorities DOES ONT MEAN they will run in the specific order of the priority values.
        // In other words, the highest Priority thread, does not necessarily means it would run first.
        // The thread execution order depends on the Operating System scheduling mechanism.
        // The Priority just to INFLUENCE the Operating system Scheduler deciding the order in which threads are executed.
        T1.setPriority(1);
        T2.setPriority(Thread.MAX_PRIORITY);
        T3.setPriority(Thread.MIN_PRIORITY);
        T4.setPriority(5);
        
        
        T1.start();
        T2.start();
        T3.start();
        T4.start();
    }
    
}
