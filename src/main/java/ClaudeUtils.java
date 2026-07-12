import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.openai.models.chat.completions.ChatCompletion;
import com.openai.models.chat.completions.ChatCompletionMessageToolCall;
import com.openai.models.chat.completions.ChatCompletionTool;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ClaudeUtils {
    private static final ObjectMapper mapper = new ObjectMapper();

    public static List<ChatCompletionMessageToolCall> getToolCallFromResponse(ChatCompletion response) {
        List<ChatCompletionMessageToolCall> toolCalls = new ArrayList<>();

        for (ChatCompletion.Choice choice : response.choices()) {
            choice.message().toolCalls().ifPresent((toolCalls::addAll));
        }

        return toolCalls;
    }

    public static String getIdFromToolCall(ChatCompletionMessageToolCall toolCall) {
        return toolCall.id();
    }

    public static String processReadToolCall(ChatCompletionMessageToolCall toolCall) throws IOException {
        JsonNode node = mapper.readTree(toolCall.function().arguments());
        String filePath = node.get("file_path").asText();
        return Files.readString(Path.of(filePath));
    }

    public static void processWriteToolCall(ChatCompletionMessageToolCall toolCall) throws IOException {
        JsonNode node = mapper.readTree(toolCall.function().arguments());
        String filePath = node.get("file_path").asText();
        String content = node.get("content").asText();

        Files.write(
                Path.of(filePath),
                content.getBytes()
        );
    }

    public static String processBashToolCall(ChatCompletionMessageToolCall toolCall) throws IOException, InterruptedException {
        JsonNode node = mapper.readTree(toolCall.function().arguments());
        String command = node.get("command").asText();

        ProcessBuilder pb = new ProcessBuilder("bash", "-c", command);
        pb.redirectErrorStream(true);

        Process process = pb.start();

        StringBuilder output = new StringBuilder();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream()))) {

            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line).append('\n');
            }
        }

        process.waitFor();

        return output.toString();
    }
}
