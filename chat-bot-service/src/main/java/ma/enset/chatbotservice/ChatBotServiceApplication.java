package ma.enset.chatbotservice;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.List;

@SpringBootApplication
public class ChatBotServiceApplication {
    private static final String SYSTEM_PROMPT = """
            Tu es l'assistant d'une banque. Tu aides le client à consulter ses bénéficiaires et ses virements
            en appelant les outils MCP disponibles (partie lecture des micro-services métier).
            Règles :
            - Utilise toujours les outils pour lire les données ; n'invente jamais un bénéficiaire, un RIB, un montant ou un état.
            - Tu ne peux pas créer, modifier ni annuler un virement : indique au client d'utiliser l'interface web.
            - Les montants sont en DH. Réponds brièvement, dans la langue du client.
            """;

    public static void main(String[] args) {
        SpringApplication.run(ChatBotServiceApplication.class, args);
    }

    @Bean
    ChatClient chatClient(ChatClient.Builder builder, List<ToolCallbackProvider> mcpTools, ChatMemory chatMemory) {
        return builder
                .defaultSystem(SYSTEM_PROMPT)
                .defaultToolCallbacks(mcpTools.toArray(ToolCallbackProvider[]::new))
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .build();
    }
}
