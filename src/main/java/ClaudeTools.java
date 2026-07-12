import com.openai.core.JsonValue;
import com.openai.models.FunctionDefinition;
import com.openai.models.FunctionParameters;
import com.openai.models.chat.completions.ChatCompletionTool;

import java.util.List;
import java.util.Map;

public class ClaudeTools {
    private static final FunctionParameters readParams = FunctionParameters.builder()
            .putAdditionalProperty("type", JsonValue.from("object"))
            .putAdditionalProperty("properties", JsonValue.from(Map.of(
                            "file_path", Map.of(
                                    "type", "string",
                                    "description", "The path to the file to read"
                            )
                    )))
            .putAdditionalProperty("required", JsonValue.from(List.of("file_path")))
            .build();

    public static ChatCompletionTool readTool = ChatCompletionTool.builder()
            .function(FunctionDefinition.builder()
                    .name("Read")
                    .description("Read and return the contents of a file")
                    .parameters(readParams)
                    .build())
            .build();

    public static final FunctionParameters writeParams = FunctionParameters.builder()
            .putAdditionalProperty("type", JsonValue.from("object"))
            .putAdditionalProperty("required", JsonValue.from(List.of("file_path", "content")))
            .putAdditionalProperty("properties", JsonValue.from(Map.of(
                            "file_path", Map.of(
                                    "type", "string",
                                    "description", "The path to the file to write to"
                            ))))
            .putAdditionalProperty("content", JsonValue.from(Map.of(
                    "type", "string",
                    "description", "The content to write to the file"
            )))
            .build();

    public static ChatCompletionTool writeTool = ChatCompletionTool.builder()
            .function(FunctionDefinition.builder()
                    .name("Write")
                    .description("Write the contents to a file")
                    .parameters(writeParams)
                    .build())
            .build();

    public static final FunctionParameters bashParams = FunctionParameters.builder()
            .putAdditionalProperty("type", JsonValue.from("object"))
            .putAdditionalProperty("required", JsonValue.from(List.of("command")))
            .putAdditionalProperty("properties", JsonValue.from(Map.of(
                    "command", Map.of(
                            "type", "string",
                            "description", "The command to execute"
                    ))))
            .build();

    public static ChatCompletionTool bashTool = ChatCompletionTool.builder()
            .function(FunctionDefinition.builder()
                    .name("Bash")
                    .description("Execute a shell command")
                    .parameters(bashParams)
                    .build())
            .build();
}
