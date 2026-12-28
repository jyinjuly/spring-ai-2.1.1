package com.tengeer.springai.corefeatures.toolcalling.tools;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;

@Slf4j
public class UserTools {

    @Tool(description = "Retrieve user information", returnDirect = true)
    String getUserInfo(Long id) {
        return "当前用户（id: " + id + "）姓名是张三，年龄23，籍贯河北石家庄。";
    }

}
