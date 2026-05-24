package pt.ul.fc.css.urbanwheels.exceptions;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST) 
public class InvalidSubscriptionTypeException extends RuntimeException {
    public InvalidSubscriptionTypeException(String tipo) {
        super("Tipo de subscrição inválido: " + tipo);
    }
}
