package ex_18_wait_notify_3;


public class Ex_9_Wait_Notify_2 
{
    static Data data = new Data();

    public static void main(String[] args) 
    {
        // Defining a Runnable Process: Data PRoducer
        DataProducer DP = new DataProducer();

        // Defining Thread_1 to handle The first Runnable Process
        Thread producerThread = new Thread(DP); 

        // Defining a Runnable Process: Data Consumer
        DataConsumer DC = new DataConsumer();
        
        // Defining Thread_2 to handle The second Runnable Process
        Thread consumerThread = new Thread(DC);

        // Start the threads
        producerThread.start();
        consumerThread.start();    
    }
}