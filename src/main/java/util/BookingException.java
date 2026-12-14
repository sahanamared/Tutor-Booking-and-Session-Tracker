package util;

/** Business-rule violation (double booking, invalid status change ...). The message is safe to show to users. */
public class BookingException extends Exception {
    private static final long serialVersionUID = 1L;
    public BookingException(String message) { super(message); }
}
