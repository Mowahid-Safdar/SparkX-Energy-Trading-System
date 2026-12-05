
package sparkX.ai;

import java.io.IOException;

public class PlatformSupportService {

    private final GroqService groqService;
    private final String participantRole;
    private final StringBuilder conversationHistory;

    private static final int MAX_HISTORY_LENGTH = 12000;

    public PlatformSupportService(String participantRole) {

        this.groqService = new GroqService();
        this.participantRole = participantRole;
        this.conversationHistory = new StringBuilder();
    }

    public String askQuestion(String question)
            throws IOException, InterruptedException {

        if (question == null || question.isBlank()) {
            return "Please enter a question.";
        }

        String prompt = buildPrompt(question);

        String response = groqService.generateResponse(prompt);

        conversationHistory
            .append("\nParticipant: ")
            .append(question)
            .append("\nPlatform Support: ")
            .append(response)
            .append("\n");

        trimHistory();

        return response;
    }

    private String buildPrompt(String question) {

        StringBuilder prompt = new StringBuilder();

        prompt.append("""
            You are the official Platform Support Assistant for
            SparkX Energy Trading System.

            Your purpose is to help platform participants understand
            how SparkX works and how to use its available features.

            IMPORTANT PLATFORM INFORMATION:

            SparkX is a Java-based peer-to-peer energy trading system.

            The platform has two participant roles:

            1. SELLER:
            - Configures a seller profile.
            - Provides information about energy source and generation.
            - Records generation capacity, operating hours and
              performance ratio.
            - Calculates generated energy using capacity multiplied
              by operating hours multiplied by performance ratio.
            - Publishes energy offers on the marketplace.
            - Sets a separate price for each published offer.
            - Can review sales and transaction history.

            2. BUYER:
            - Configures a buyer profile.
            - Specifies required energy units.
            - Sets a maximum acceptable price per unit.
            - Browses available marketplace offers.
            - Purchases energy offers within the configured demand
              and price limits.
            - Can review purchase and transaction history.

            GENERAL RULES:
            - Both buyers and sellers are platform participants.
            - Explain features in simple, professional language.
            - Give clear, step-by-step instructions when appropriate.
            - Never invent platform features or claim that an
              unsupported feature exists.
            - If a question concerns something not confirmed as
              available in SparkX, clearly say that you cannot
              confirm that feature.
            - Do not confuse the AI Energy Advisor with Platform
              Support. Your role is to explain platform usage,
              functionality and general procedures.
            - Do not invent account information, transaction
              records, marketplace availability or prices.
            - If a question requires access to live application
              data, explain that you cannot directly inspect it.
            - Stay focused on SparkX and its functionality.

            CURRENT PARTICIPANT ROLE: 
            """);

        prompt.append(participantRole);

        prompt.append("""

            Adapt your instructions to the participant's role.
            For example, explain publishing offers to sellers and
            purchasing offers to buyers.

            Previous conversation:
            """);

        prompt.append(conversationHistory);

        prompt.append("\n\nCurrent question:\n");
        prompt.append(question);

        prompt.append("""

            Answer the current question accurately and directly.
            Use numbered steps when explaining a procedure.
            """);

        return prompt.toString();
    }

    private void trimHistory() {

        if (conversationHistory.length() > MAX_HISTORY_LENGTH) {

            int removeUntil =
                conversationHistory.length() - MAX_HISTORY_LENGTH;

            int nextLine = conversationHistory.indexOf("\n", removeUntil);

            if (nextLine != -1) {
                conversationHistory.delete(0, nextLine + 1);
            }
        }
    }

    public void clearConversation() {
        conversationHistory.setLength(0);
    }
}
