package io.dino.springai;

// ChatClient is Spring AI's high-level entry point for talking to ANY model.
// It's provider-agnostic: the same ChatClient code works whether the model
// behind it is Gemini, OpenAI, Anthropic, etc. The provider is chosen by which
// starter is on your classpath + your application.properties — NOT by this code.
import org.springframework.ai.chat.client.ChatClient;

// CommandLineRunner: a Spring Boot hook that runs ONCE, automatically, right
// after the application context finishes starting. We use it instead of putting
// logic in main() because our code needs Spring-managed beans (the ChatClient
// builder), and those only exist after Spring has started.
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication  // enables Spring Boot auto-configuration — this is what
// detects the google-genai starter and auto-builds a
// ready-to-use ChatClient.Builder bean for us.
public class SpringaiApplication {

    public static void main(String[] args) {
        // Boots Spring, which triggers auto-configuration, which wires up the
        // Gemini model + ChatClient behind the scenes, then runs the bean below.
        SpringApplication.run(SpringaiApplication.class, args);
    }

    // A @Bean method: Spring calls this and manages the result. The parameter
    // (ChatClient.Builder) is DEPENDENCY INJECTION — Spring sees we need a
    // builder and hands us the auto-configured one. We never construct it or an
    // HTTP client ourselves; that's the framework's job.
    @Bean
    CommandLineRunner run(ChatClient.Builder builder) {
        return args -> {                       // this lambda IS the CommandLineRunner
            ChatClient chat = builder.build();  // finalize a usable client

            // This fluent chain is the whole agent, expressed declaratively:
            String answer = chat.prompt()                 // start a request
                    .user("What time is it in Tokyo and in London right now, " +
                            "and what's the weather in each city?")  // the question
                    .tools(new AgentTools())   // <-- hand the model the tools.
                    // Behind this ONE line, Spring AI:
                    //   1. reads the @Tool annotations
                    //      and generates the tool
                    //      declarations (the JSON you
                    //      wrote by hand in MiniAgent),
                    //   2. runs the ENTIRE agent loop
                    //      (call model, run requested
                    //      tools, feed results back,
                    //      repeat) inside .call(),
                    //   3. preserves Gemini's
                    //      thought_signature via the
                    //      native SDK so multi-turn
                    //      tool calls succeed.
                    .call()                    // execute — the hidden loop runs here
                    .content();                // extract the final text answer

            System.out.println("\n=== FINAL ANSWER ===\n" + answer);
        };
    }
}