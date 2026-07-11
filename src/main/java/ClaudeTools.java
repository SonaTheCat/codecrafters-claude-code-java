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
                    ))
            )
            .putAdditionalProperty("required", JsonValue.from(List.of("file_path"))
            )
            .build();

    public static ChatCompletionTool readTool = ChatCompletionTool.builder()
            .function(FunctionDefinition.builder()
                    .name("Read")
                    .description("Read and return the contents of a file")
                    .parameters(readParams)
                    .build())
            .build();
}
