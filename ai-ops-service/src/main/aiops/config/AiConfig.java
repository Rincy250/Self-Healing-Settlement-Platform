package in.codekerdos.aiops.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Base ChatClient bean, same shape as week-03-ai-risk-service's AiConfig.
 * The tool-calling ChatClient used for diagnosis is built per-call in
 * AiOpsService via chatClient.mutate()...tools(...) — see AiOpsDiagnosticTools
 * for the @Tool-annotated methods registered there.
 */
@Configuration
public class AiConfig {

    @Bean
    public ChatClient chatClient(ChatModel chatModel) {
        return ChatClient.builder(chatModel).build();
    }
}
