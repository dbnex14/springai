package io.dino.springai;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import java.time.ZoneId;
import java.time.ZonedDateTime;

// Each @Tool method is a capability the model may call. Compare this to
// MiniAgent's declareTool() JSON: the annotation REPLACES all that hand-built
// JSON — Spring AI reads the annotation and generates the declaration for you.
public class AgentTools {

    @Tool(description = "Get the current time for an IANA timezone like Asia/Tokyo")
    String getTimeInZone(@ToolParam(description = "IANA timezone id, e.g. Asia/Tokyo") String timezone) {
        System.out.println("   [tool ran: getTimeInZone(" + timezone + ")]");
        return ZonedDateTime.now(ZoneId.of(timezone)).toString();
    }

    @Tool(description = "Get the current weather for a city")
    String getWeather(@ToolParam(description = "city name") String city) {
        System.out.println("   [tool ran: getWeather(" + city + ")]");
        return "18C and cloudy in " + city;
    }
}