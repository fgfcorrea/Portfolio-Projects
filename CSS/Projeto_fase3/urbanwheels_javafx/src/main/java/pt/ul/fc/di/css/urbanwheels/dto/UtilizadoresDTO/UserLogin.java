package pt.ul.fc.di.css.urbanwheels.dto.UtilizadoresDTO;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class UserLogin {

     public record LoginUserDTO(

            
            @NotBlank(message = "O email não pode estar vazio.")
            @Email(message = "O email informado é inválido.")
            String email,

            @NotBlank(message = "A password não pode estar vazia.")
            String password

    ) {}

}
