package pt.ulusofona.deisi.drsuiagen.rockPaperScissors;

import java.io.IOException;
import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;

public class LLMRockPaperScsissors {

    LLMInteractionEngine engine;

    LLMRockPaperScsissors(LLMInteractionEngine engine) {
        this.engine = engine;
    }

    int askUserForChoice() {

        int option;

        do {
            System.out.println("Jogador, escolha a sua opção:");
            System.out.println("1) Pedra");
            System.out.println("2) Papel");
            System.out.println("3) Tesoura");

            option = Utils.readCharFromKeyboard();
        }
        while (option < 1 || option > 3);

        return option;
    }

    // TODO: this keeps making requests if the LLM is not cooperative.
    // At some point we should just give up...
    int askLLMForChoice() throws IOException, NoSuchAlgorithmException, InterruptedException, KeyManagementException {

        boolean inputOk = false;

        int option;

        do {
            String prompt = null;
            prompt = "Escolhe um destes 3 números: 1, 2 ou 3. Devolve apenas o número, sem pontuação.";

            String jsonResponse = engine.sendPrompt(prompt);

            option = Integer.parseInt(JSONUtils.getJsonString(jsonResponse, "text"));

            if(option >= 1 && option <= 3) {
                inputOk = true;
            }
        }
        while(!inputOk);

        return option;
    }

    String askLLMWhoWon(String userOption, String llmOption) throws IOException, NoSuchAlgorithmException, InterruptedException, KeyManagementException {
        String prompt = "Jogo de Pedra/Papel/Tesoura: o jogador 1 (Humano) escolheu " + userOption;
        prompt += " enquanto que o jogador 2 (GPT-4-Turbo) escolheu " + llmOption;
        prompt += "Quem ganhou o jogo? Responde apenas com o nome do jogador e sem pontuação.";
        String jsonResponse = engine.sendPrompt(prompt);
        return JSONUtils.getJsonString(jsonResponse, "text");
    }

    String translateOption(int option) {
        if(option == 1) {
            return "Pedra";
        }
        else if(option == 2) {
            return "Papel";
        }
        else {
            return "Tesoura";
        }
    }

    void execute() throws IOException, NoSuchAlgorithmException, InterruptedException, KeyManagementException {

        int userOption = askUserForChoice();

        System.out.println("<O computador/LLM está a pensar...>");
        int llmOption = askLLMForChoice();

        String translatedUserOption = translateOption(userOption);
        String translatedLLMOption = translateOption(llmOption);

        String result = askLLMWhoWon(translatedUserOption, translatedLLMOption);

        System.out.println("Jogador 1 (Humano) escolheu: " + translatedUserOption);
        System.out.println("Jogador 2 (Computador/LLM) escolheu: " + translatedLLMOption);
        System.out.println("Vencedor: " + result);
    }

}
