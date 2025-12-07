package PA2;

import CharStackExceptions.*;

public class StackManager {

    // The Stack
    private static CharStack stack = new CharStack();

    private static final int NUM_ACQREL = 4; // Number of Producer/Consumer threads
    private static final int NUM_PROBERS = 1; // Number of threads dumping stack
    private static int iThreadSteps = 3;      // Number of steps they take

    // Since all 5 threads share the same stack, we need to make sure
    // only one thread can run pick() / push() / pop() / getAt() at a time
    // to prevent races and inconsistency

    // Semaphore declarations
    private static final Semaphore mutex = new Semaphore(1);

    // --- Task 4 synchronization ---
    private static final Semaphore doneMutex = new Semaphore(1);      // protect the counter
    private static final Semaphore consumersStart = new Semaphore(0); // gate the consumers
    private static int producersDone = 0;                             // number of finished producers

    // The main()
    public static void main(String[] argv) {

        // Some initial stats...
        try {
            System.out.println("Main thread starts executing.");
            System.out.println("Initial value of top = " + stack.getTop() + ".");
            System.out.println("Initial value of stack top = " + stack.pick() + ".");
            System.out.println("Main thread will now fork several threads.");
        } catch (CharStackEmptyException e) {
            System.out.println("Caught exception: StackCharEmptyException");
            System.out.println("Message : " + e.getMessage());
            System.out.println("Stack Trace : ");
            e.printStackTrace();
        }

        // The birth of threads
        Consumer ab1 = new Consumer();
        Consumer ab2 = new Consumer();
        System.out.println("Two Consumer threads have been created.");

        Producer rb1 = new Producer();
        Producer rb2 = new Producer();
        System.out.println("Two Producer threads have been created.");

        CharStackProber csp = new CharStackProber();
        System.out.println("One CharStackProber thread has been created.");

        // Start executing
        ab1.start();
        rb1.start();
        ab2.start();
        rb2.start();
        csp.start();

        // Wait by here for all forked threads to die
        try {
            ab1.join();
            ab2.join();
            rb1.join();
            rb2.join();
            csp.join();

            // Final stats
            System.out.println("System terminates normally.");
            System.out.println("Final value of top = " + stack.getTop() + ".");
            System.out.println("Final value of stack top = " + stack.pick() + ".");
            System.out.println("Final value of stack top-1 = " + stack.getAt(stack.getTop() - 1) + ".");
            System.out.println("Stack access count = " + stack.getAccessCounter());
        } catch (InterruptedException e) {
            System.out.println("Caught InterruptedException: " + e.getMessage());
            System.exit(1);
        } catch (Exception e) {
            System.out.println("Caught exception: " + e.getClass().getName());
            System.out.println("Message : " + e.getMessage());
            System.out.println("Stack Trace : ");
            e.printStackTrace();
        }
    }

    // =============================
    // Inner Consumer Thread Class
    // =============================
    static class Consumer extends BaseThread {
        private char copy; // last popped character

        public void run() {
            System.out.println("Consumer thread [TID=" + this.iTID + "] starts executing.");

            // Task 4: wait until BOTH producers have finished
            consumersStart.Wait();

            for (int i = 0; i < StackManager.iThreadSteps; i++) {
                try {
                    // Enter critical section to pop safely
                    mutex.Wait();
                    try {
                        copy = CharStack.pop();
                    } finally {
                        mutex.Signal();
                    }
                } catch (CharStackEmptyException e) {
                    System.out.println("Consumer thread [TID=" + this.iTID + "] pop failed: " + e.getMessage());
                    copy = '$'; // sentinel so the print below is defined
                }

                // Print outside the mutex to reduce contention
                System.out.println("Consumer thread [TID=" + this.iTID + "] pops character = " + copy);
            }

            System.out.println("Consumer thread [TID=" + this.iTID + "] terminates.");
        }
    }


    // =============================
    // Inner Producer Thread Class
    // =============================
    static class Producer extends BaseThread {
        private char block;

        public void run() {
            System.out.println("Producer thread [TID=" + this.iTID + "] starts executing.");

            for (int i = 0; i < StackManager.iThreadSteps; i++) {
                try {
                    // Enter critical section
                    mutex.Wait();
                    try {
                        char next;
                        try {
                            // Peek current top (may throw if empty)
                            char top = CharStack.pick();
                            next = (char)(top + 1);     // push next higher char
                        } catch (CharStackEmptyException e) {
                            next = 'a';                 // empty stack: start from 'a'
                        }

                        // Push and log (only on success)
                        CharStack.push(next);
                        this.block = next;
                        System.out.println("Producer thread [TID=" + this.iTID + "] pushes character = " + this.block);
                    } finally {
                        mutex.Signal(); // always release
                    }
                } catch (CharStackFullException e) {
                    System.out.println("Producer thread [TID=" + this.iTID + "] push failed: " + e.getMessage());
                }
            }

            // Task 4 barrier: when both producers finish, release both consumers
            doneMutex.Wait();
            try {
                producersDone++;
                if (producersDone == 2) {
                    consumersStart.Signal();
                    consumersStart.Signal();
                }
            } finally {
                doneMutex.Signal();
            }

            System.out.println("Producer thread [TID=" + this.iTID + "] terminates.");
        }
    }


    // ====================================
    // Inner CharStackProber Thread Class
    // ====================================
    static class CharStackProber extends BaseThread {
        public void run() {
            System.out.println("CharStackProber thread [TID=" + this.iTID + "] starts executing.");

            for (int i = 0; i < 2 * StackManager.iThreadSteps; i++) {
                mutex.Wait(); // lock so the snapshot is consistent
                try {
                    StringBuilder sb = new StringBuilder();
                    sb.append("Stack S = (");

                    int n = stack.getSize();
                    for (int j = 0; j < n; j++) {
                        char cell;
                        try {
                            cell = stack.getAt(j); // read-only access
                        } catch (CharStackInvalidAceessException e) {
                            cell = '$'; // fallback (shouldn’t occur)
                        }

                        sb.append('[').append(cell).append(']');
                        if (j != n - 1)
                            sb.append(',');
                    }

                    sb.append(')');
                    System.out.println(sb.toString()); // EXACT required format
                } finally {
                    mutex.Signal(); // always release
                }
            }
        }
    }
}
