package pt.ul.fc.css.urbanwheels.exceptions;

public class InvalidCredentialsException extends RuntimeException {
    public InvalidCredentialsException() {
        super("Email ou password inválidos.");
    }
}