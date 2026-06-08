package ex_18_wait_notify_3;

import static ex_18_wait_notify_3.Ex_9_Wait_Notify_2.data;

public class DataConsumer implements Runnable{

    @Override
    public void run()
    {
        try {
            synchronized (data) {
                // Consumer waits until data is produced
                while (data.isConsumed()) {
                    System.out.println("Consumer is waiting for data to be produced...");
                    data.wait(); // Release the lock and wait for notification
                }

                // Consume data
                System.out.println("Consumer is consuming data: " + data.getData());
                Thread.sleep(1000); // Simulate data consumption time
                data.setData(null);

                // Notify the producer thread
                data.notify();
                System.out.println("Consumer has consumed data and notified producer");
            }
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}
