public class OutOfRangeException extends Exception {
    private int lineNumber;

    public OutOfRangeException(int line, String msg) {
        super("第 " + line + " 行坐标越界: " + msg);
        this.lineNumber = line;
    }

    public int getLineNumber() {
        return lineNumber;
    }
}