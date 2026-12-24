package com.tengeer.springai.corefeatures.toolcalling.tools;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;

@Slf4j
public class BookingTools {

    @Tool(description = "预定航航", requiresConfirmation = true)
    String bookFlight(String flightNumber) {
        return "航班 " + flightNumber + " 预定成功！";
    }

    @Tool(description = "查询航班状态")
    String flightStatus(String flightNumber) {
        return "当前航班 " + flightNumber + " 状态为航行中！";
    }

}
