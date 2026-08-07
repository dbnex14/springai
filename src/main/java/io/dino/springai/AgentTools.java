package io.dino.springai;

// @Tool marks a method as callable BY THE MODEL. At startup, Spring AI reflects
// over these annotations and auto-generates the JSON "function declarations"
// sent to Gemini — the exact thing declareTool() built by hand in MiniAgent.
import org.springframework.ai.tool.annotation.Tool;

// @ToolParam describes a parameter to the model. The description is not just
// documentation — the MODEL READS IT to decide what value to pass. Clear
// descriptions here directly improve how correctly the model calls your tool.
import org.springframework.ai.tool.annotation.ToolParam;

import java.time.ZoneId;
import java.time.ZonedDateTime;

// A plain class — no Spring annotation needed. We hand an instance to .tools().
// Each @Tool method is a "capability" the model MAY use; it is not forced to.
// Given a time-only question, getWeather below would simply never be called.
public class AgentTools {

    // The 'description' is the model's ONLY clue about when to use this tool.
    // Treat it like a prompt: specific, unambiguous wording = better tool choices.
    @Tool(description = "Get the current time for an IANA timezone like Asia/Tokyo")
    String getTimeInZone(
            @ToolParam(description = "IANA timezone id, e.g. Asia/Tokyo") String timezone) {
        System.out.println("   [tool ran: getTimeInZone(" + timezone + ")]");  // proof it fired
        // Spring AI automatically converts our String return value back into a
        // tool result and hands it to the model — no manual JSON building.
        return ZonedDateTime.now(ZoneId.of(timezone)).toString();
    }

    // A second tool. Because BOTH are declared, the model must CHOOSE which one
    // (or both) each part of a question needs. That choice is the "intelligence"
    // in tool calling — your job is only to describe and implement the tools.
    @Tool(description = "Get the current weather for a city")
    String getWeather(
            @ToolParam(description = "city name") String city) {
        System.out.println("   [tool ran: getWeather(" + city + ")]");
        return "18C and cloudy in " + city;  // hardcoded — the model relays it as-is
    }
}