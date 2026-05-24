package pt.ul.fc.css.urbanwheels.exceptions.validators;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

/**
 * Validação personalizada para garantir que um valor numérico representa
 * um mês válido do calendário (entre 1 e 12).
 *
 * <p>
 * Esta anotação pode ser utilizada em parâmetros de métodos de controllers
 * (por exemplo, em endpoints REST), ou em campos de DTOs, garantindo que
 * o valor recebido está dentro do intervalo correto antes que a lógica da
 * aplicação seja executada.
 * </p>
 *
 * <p><strong>Exemplo de uso:</strong></p>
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
 * O processo de validação é executado automaticamente pelo mecanismo de Bean
 * Validation do Jakarta Validation (JSR-380). Sempre que Spring Boot encontra
 * esta anotação, ele invoca a classe {@link MesValidoValidator}, que contém
 * a lógica que determina se o mês é válido.
 * </p>
 *
 * <p>
 * Caso o valor seja inválido (menor que 1 ou maior que 12), uma
 * {@code ConstraintViolationException} é lançada e capturada pelo
 * {@code @ControllerAdvice}, que devolve uma resposta HTTP adequada ao cliente,
 * normalmente com status <strong>400 Bad Request</strong>.
 * </p>
 *
 * <p><strong>Objetivos desta anotação:</strong></p>
 * <ul>
 *     <li>Evitar que valores inválidos sigam para o serviço.</li>
 *     <li>Centralizar a regra de validação de meses.</li>
 *     <li>Melhorar a legibilidade e robustez dos controladores.</li>
 *     <li>Fornecer mensagens de erro mais amigáveis e consistentes.</li>
 * </ul>
 *
 * @author Gabriel
 * @version 1.0
 * @see MesValidoValidator
 */
@Target({ ElementType.PARAMETER, ElementType.FIELD })
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Constraint(validatedBy = MesValidoValidator.class)
public @interface MesValido {

    /**
     * Mensagem padrão retornada quando a validação falha.
     */
    String message() default "O mês deve estar entre 1 e 12";

    /**
     * Grupos de validação
     */
    Class<?>[] groups() default {};

    /**
     * Payload permite carregar metadados na validação.
     */
    Class<? extends Payload>[] payload() default {};
}
