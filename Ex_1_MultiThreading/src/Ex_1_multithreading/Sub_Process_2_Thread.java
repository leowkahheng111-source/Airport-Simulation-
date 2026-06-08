package Ex_1_multithreading;

public class Sub_Process_2_Thread extends Thread{
    
    @Override
    @SuppressWarnings("static-access")
    public void run()
    {
        // ********************************
        // SUB-PROCESS-2: This is the code-block that we want to assign to a thread.
        // ********************************
        for(int i=0; i<5;i++)
        {
            System.out.println(this.getName() + ": " + i);
            
            try {
                this.sleep(1000);
            } catch (InterruptedException ex) {
                }
        }
    }
}
