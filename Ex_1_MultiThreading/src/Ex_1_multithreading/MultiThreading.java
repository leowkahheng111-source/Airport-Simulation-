package Ex_1_multithreading;

public class MultiThreading {
    public static void main(String[] args) 
    {
        Sub_Process_1_Thread thread_1 = new Sub_Process_1_Thread();
        Sub_Process_2_Thread thread_2 = new Sub_Process_2_Thread();
        
        thread_1.setName("T1");
        thread_2.setName("T2");

        // Concurrent Execution
        thread_1.start();
        thread_2.start();
    }
}
