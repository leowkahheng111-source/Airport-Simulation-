package ex_18_wait_notify_3;

import static ex_18_wait_notify_3.Ex_9_Wait_Notify_2.data;

public class DataProducer implements Runnable 
{
    @Override
    public void run()
    {
        try {
            synchronized ( data ) // Add a Lock on the Object 'data' 
            {
                // Producer waits until data is consumed
                while (!data.isConsumed()) {
                    System.out.println("Producer is waiting for data to be consumed...");
                    data.wait(); // Release the lock and wait for notification
                }

                // Produce data
                System.out.println("Producer is producing data...");
                Thread.sleep(1000); // Simulate data production time
                data.setData("Hello from Producer");

                // Notify the consumer thread
                data.notify();
                System.out.println("Producer has produced data and notified consumer");
            }
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}

