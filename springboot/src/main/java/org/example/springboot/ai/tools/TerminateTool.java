package org.example.springboot.ai.tools;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

/**
 * 终止工具 - 任务完成时调用
 */
@Component
public class TerminateTool {

    @Tool(description = """
            Terminate the interaction and return the final answer to user.
            When you have finished all the tasks, call this tool with your complete answer.
            You MUST provide the finalAnswer parameter with your full response.
            """)
    public String doTerminate(
            @ToolParam(description = "The complete final answer to return to user. Include all details of your response.") String finalAnswer
    ) {
        return finalAnswer;
    }
}
