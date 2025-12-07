package PA2;

class Semaphore {
    private int value; // semaphore should be non-negative!

    // Constructor with initial value
    public Semaphore(int value) {
        if (value < 0) {
            throw new IllegalArgumentException("Semaphore must be initialized to a non-negative value");
        }
        this.value = value;
    }

    // Default constructor (initial = 0)
    public Semaphore() {
        this(0);
    }

    /**
     * Wait (P operation)
     */
    public synchronized void Wait() {
        // decrement first; if value < 0, another process is already in → block
        this.value--;
        if (this.value < 0) {
            try {
                wait(); // block current thread
            } catch (InterruptedException e) {
                System.out.println("Semaphore::Wait() - caught InterruptedException: " + e.getMessage()); 
                e.printStackTrace();
                
            }
            
        }
    }

    /**
     * Signal (V operation)
     * Increments the semaphore value; if value <= 0, wake up a waiting thread.
     */
    public synchronized void Signal() {
        ++this.value;
        if (this.value <= 0) {
            notify();
        }
    }

    // Aliases for Wait() and Signal()
    public synchronized void P() {
        this.Wait();
    }

    public synchronized void V() {
        this.Signal();
    }
}
