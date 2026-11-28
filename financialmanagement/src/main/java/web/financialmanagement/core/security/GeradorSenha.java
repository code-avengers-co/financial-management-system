package web.financialmanagement.core.security;

import java.util.Scanner;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;

public class GeradorSenha {
    public static void main(String[] args) {
        try (Scanner entrada = new Scanner(System.in)) {
            System.out.print("Digite a senha: ");
            String senha = entrada.nextLine();
            var encoder = Argon2PasswordEncoder.defaultsForSpringSecurity_v5_8();
            String hash = encoder.encode(senha);
            System.out.println("Hash para o BD:\n{argon2}" + hash);
        }
    }
}
