package pt.ul.fc.css.urbanwheels.exceptions.validators;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Implementação do validador responsável por verificar se um número
 * representa um mês válido (entre 1 e 12).
 *
 * <p>
 * Este validador é automaticamente invocado sempre que um parâmetro ou
 * campo anotado com {@link MesValido} precisa ser validado. Faz parte do
 * mecanismo de validação do Jakarta Bean Validation (JSR-380), integrado
 * ao Spring Boot.
 * </p>
 *
 * <p><strong>Funcionamento:</strong></p>
 * <ul>
 *     <li>Se o valor for {@code null}, a validação falha.</li>
 *     <li>Se o valor estiver fora do intervalo 1–12, a validação falha.</li>
 *     <li>Se estiver dentro do intervalo permitido, a validação é aprovada.</li>
 * </ul>
 *
 * <p>
 * A mensagem de erro retornada ao utilizador é definida na própria
 * anotação {@code @MesValido}, podendo ser personalizada se necessário.
 * </p>
 *
 * <p><strong>Exemplo de uso em um endpoint:</strong></p>
 * <pre>
 * {@code
 * @GetMapping("/mais-viagens/{mes}")
 * public ResponseEntity<?> topClientes(@PathVariable @MesValido Integer mes) {
 *     return ResponseEntity.ok(service.clientesComMaisViagens(mes));
 * }
 * }
 * </pre>
 *
 * <p>
 * Caso o mês seja inválido, uma {@code ConstraintViolationException} será
 * lançada e tratada pelo mecanismo de exceções global da aplicação, que
 * normalmente retorna um erro <strong>400 Bad Request</strong>.
 * </p>
 *
 * @see MesValido
 * @see jakarta.validation.ConstraintValidator
 */
public class MesValidoValidator implements ConstraintValidator<MesValido, Integer> {

    /**
     * Executa a validação do mês.
     *
     * @param mes valor a ser validado.
     * @param context contexto adicional (não utilizado neste validador).
     * @return {@code true} se o mês estiver entre 1 e 12, {@code false} caso contrário.
     */
    @Override
    public boolean isValid(Integer mes, ConstraintValidatorContext context) {
        if (mes == null) {
            return false;
        }
        return mes >= 1 && mes <= 12;
    }
}

