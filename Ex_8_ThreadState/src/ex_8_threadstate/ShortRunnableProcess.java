package ex_8_threadstate;
public class ShortRunnableProcess implements Runnable{
    
    public void run()
    {
        System.out.println(Thread.currentThread().getName() +
                ": Short Runnable Process been Fully Executed.");
    }
}
