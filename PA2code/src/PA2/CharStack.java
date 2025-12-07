package PA2;

// Our own exceptions
import CharStackExceptions.*;

class CharStack {

    /* Some class constants. */
    public static final int MIN_SIZE = 7;      // Minimum stack size
    public static final int MAX_SIZE = 32;     // # of letters in the English alphabet + 6
    public static final int DEFAULT_SIZE = 10; // Default stack size

    /* Class variables */
    private static int iSize = DEFAULT_SIZE;
    private static int iTop = 3; // stack[0:9] with four defined values
    private static char[] aCharStack = new char[] { 'a', 'b', 'c', 'd', '$', '$', '$', '$', '$', '$' };

    // Count how many times the stack is accessed (for StackManager's print)
    private static int accessCounter = 0;

    // Default constructor
    public CharStack() {
        // Just do nothing
    }

    // Constructor with supplied size
    public CharStack(int piSize) throws CharStackInvalidSizeException {
        if (piSize < MIN_SIZE || piSize > MAX_SIZE)
            throw new CharStackInvalidSizeException(piSize);

        if (piSize != DEFAULT_SIZE) {
            this.aCharStack = new char[piSize];

            // Fill in with letters of the alphabet and keep 6 free blocks
            int letters = Math.max(0, piSize - 6);
            for (int i = 0; i < letters; i++) {
                aCharStack[i] = (char) ('a' + i);
            }

            for (int i = 1; i <= 6 && piSize - i >= 0; i++) {
                aCharStack[piSize - i] = '$';
            }

            this.iTop = letters - 1; // index of last letter; -1 means empty
            this.iSize = piSize;
        }
    }

    /* Picks a value from the top without modifying the stack */
    public static char pick() throws CharStackEmptyException {
        accessCounter++;
        if (iTop == -1)
            throw new CharStackEmptyException();
        return aCharStack[iTop];
    }

    /* Returns arbitrary value from the stack array */
    public char getAt(int piPosition) throws CharStackInvalidAceessException {
        accessCounter++;
        if (piPosition < 0 || piPosition >= iSize)
            throw new CharStackInvalidAceessException();
        return this.aCharStack[piPosition];
    }

    /* Standard push operation */
    public static void push(char pcChar) throws CharStackFullException {
        accessCounter++;
        if (iTop == iSize - 1)
            throw new CharStackFullException();
        aCharStack[++iTop] = pcChar;
    }

    /* Standard pop operation */
    public static char pop() throws CharStackEmptyException {
        accessCounter++;
        if (iTop == -1)
            throw new CharStackEmptyException();
        char cChar = aCharStack[iTop];
        aCharStack[iTop--] = '$'; // Leave prev. value undefined
        return cChar;
    }

    /* Getters */
    public int getSize() {
        return this.iSize;
    }

    public int getTop() {
        return this.iTop;
    }

    public static int getAccessCounter() {
        return accessCounter;
    }
}
