package ex_18_wait_notify_3;

public class Data 
{
    // Attributes
    private String data;
    private boolean consumed = true;

    public synchronized String getData() {
        return data;
    }

    public synchronized void setData(String data) {
        this.data = data;
        this.consumed = data == null;
    }

    public synchronized boolean isConsumed() {
        return consumed;
    }
}
