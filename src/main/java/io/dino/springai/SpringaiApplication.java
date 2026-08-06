package io.dino.springai;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class SpringaiApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringaiApplication.class, args);
    }

    // ChatClient.Builder is auto-provided by the Spring AI starter.
    @Bean
    CommandLineRunner run(ChatClient.Builder builder) {
        return args -> {
            ChatClient chat = builder.build();

            String answer = chat.prompt()
                    .user("What time is it in Tokyo and in London right now, and what's the weather in each city?")
                    .tools(new AgentTools())   // hand the model the tools; Spring AI runs the loop
                    .call()
                    .content();

            System.out.println("\n=== FINAL ANSWER ===\n" + answer);
        };
    }
}
