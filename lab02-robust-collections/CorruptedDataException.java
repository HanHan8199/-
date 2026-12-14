public class CorruptedDataException extends Exception {
    private int lineNumber;

    public CorruptedDataException(int line, String msg) {
        super("第 " + line + " 行数据解析失败: " + msg);
        this.lineNumber = line;
    }

    public int getLineNumber() {
        return lineNumber;
    }
}
