package exceptions;

public class TimetableClashException extends Exception {
    public TimetableClashException(String message) {
        super(message);
    }
}