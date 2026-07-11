import com.openai.models.chat.completions.ChatCompletion;
import com.openai.models.chat.completions.ChatCompletionMessageToolCall;

import java.io.IOException;
import java.util.List;

public class Main {
    public static void main(String[] args) throws IOException {
        ClaudeLLM model = new ClaudeLLM(args);

        boolean toContinue = true;
        while (toContinue) {
            ChatCompletion response = model.chat(List.of(ClaudeTools.readTool));
            List<ChatCompletionMessageToolCall> toolCalls = ClaudeUtils.getToolCallFromResponse(response);

            if (toolCalls.isEmpty()) {
                toContinue = false;
                System.out.println(response.choices().getFirst().message().content().get());
            } else {
                model.addAssistantMessage(toolCalls);

                for (ChatCompletionMessageToolCall toolCall : toolCalls) {
                    String id = ClaudeUtils.getIdFromToolCall(toolCall);
                    String content = ClaudeUtils.processReadToolCall(toolCall);

                    model.addToolMessage(id, content);
                }
            }
        }
    }
}
