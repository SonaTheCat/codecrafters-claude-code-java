import com.openai.client.OpenAIClient;
import com.openai.client.okhttp.OpenAIOkHttpClient;
import com.openai.models.chat.completions.*;

import java.util.ArrayList;
import java.util.List;

public class ClaudeLLM {
    private final String api_key = System.getenv("OPENROUTER_API_KEY");
    private String base_url = System.getenv("OPENROUTER_BASE_URL");
    private OpenAIClient client;

    private List<ChatCompletionMessageParam> msg_history = new ArrayList<>();

    public ClaudeLLM(String[] initialMsg) {
        validate(initialMsg);

        configure_open_ai();
        addUserMessage(initialMsg[1]);
    }

    public void addUserMessage(String msg) {
        ChatCompletionUserMessageParam userMsg = ChatCompletionUserMessageParam.builder()
                .content(msg)
                .build();

        msg_history.add(ChatCompletionMessageParam.ofUser(userMsg));
    }

    public void addAssistantMessage(List<ChatCompletionMessageToolCall> toolCalls) {
        ChatCompletionAssistantMessageParam userMsg = ChatCompletionAssistantMessageParam.builder()
                .toolCalls(toolCalls)
                .build();

        msg_history.add(ChatCompletionMessageParam.ofAssistant(userMsg));
    }

    public void addToolMessage(String toolCallId, String content) {
        ChatCompletionToolMessageParam userMsg = ChatCompletionToolMessageParam.builder()
                .toolCallId(toolCallId)
                .content(content)
                .build();

        msg_history.add(ChatCompletionMessageParam.ofTool(userMsg));
    }

    public ChatCompletion chat(List<ChatCompletionTool> tools) {
        return client.chat().completions().create(
                ChatCompletionCreateParams.builder()
                        .model("anthropic/claude-haiku-4.5")
                        .messages(msg_history)
                        .tools(tools)
                        .build()
        );
    }

    private void validate(String[] msg) {
        if (msg.length < 2 || !"-p".equals(msg[0])) {
            System.err.println("Usage: program -p <prompt>");
            System.exit(1);
        }
    }

    private void configure_open_ai() {
        if ((base_url == null) || (base_url.isEmpty())) {
            base_url = "https://openrouter.ai/api/v1";
        }

        if (api_key == null || api_key.isEmpty()) {
            throw new RuntimeException("OPENROUTER_API_KEY is not set");
        }

        client = OpenAIOkHttpClient.builder()
                .apiKey(api_key)
                .baseUrl(base_url)
                .build();
    }
}
