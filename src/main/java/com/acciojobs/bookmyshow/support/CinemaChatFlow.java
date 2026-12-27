package com.acciojobs.bookmyshow.support;

import com.acciojobs.bookmyshow.support.tool.ShowTimeTools;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.bsc.langgraph4j.CompiledGraph;
import org.bsc.langgraph4j.GraphStateException;
import org.bsc.langgraph4j.StateGraph;
import org.bsc.langgraph4j.action.AsyncEdgeAction;
import org.bsc.langgraph4j.state.AgentState;
import org.springframework.ai.chat.messages.*;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.ollama.api.OllamaChatOptions;
import org.springframework.ai.support.ToolCallbacks;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.stereotype.Service;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.bsc.langgraph4j.GraphDefinition.END;
import static org.bsc.langgraph4j.GraphDefinition.START;
import static org.bsc.langgraph4j.action.AsyncEdgeAction.edge_async;
import static org.bsc.langgraph4j.action.AsyncNodeAction.node_async;

@Service
public class CinemaChatFlow {
    // AGENT --> WE WILL USE FOR OUR CHAT
    // USER --> REQUEST --> CHAT MODEL
    private final ChatModel model;

    //LIST OF TOOLs --> LIST OF TOOLS AVAILABLE
    private final List<ToolCallback> tools;

    private final CompiledGraph<AgentState> graph;

    public CinemaChatFlow(ChatModel model, ShowTimeTools tool) throws GraphStateException {
        this.model = model;
        this.tools = List.of(ToolCallbacks.from(tool));

        this.graph = new StateGraph<AgentState>(AgentState::new)
                .addNode("model", node_async(this::callModel))
                .addNode("tools", node_async(this::runTool))
                .addNode("reply", node_async(this::finish))
                .addEdge(START, "model")
                .addConditionalEdges("model",
                        edge_async(state -> state.<ToolRequest>value("pending").isPresent()
                && state.<ToolResult>value("toolResult").isEmpty() ? "tools" : "reply"),
                        Map.of("tools", "tools", "reply", "reply"))
                .addEdge("tools", "model")
                .addEdge("reply", END)
                .compile();
    }

    private record ToolRequest(String id, String name, String arguments) implements Serializable{};

    private record ToolResult(ToolRequest request, String output) implements Serializable {};

    public record Turn(@NotBlank @Size(max = 500) String question, @NotBlank @Size(max = 8000) String answer) implements Serializable{};

    public record Response(String answer, List<String> path) {};

    //AGENT --> WE WILL BE CALLED EVERYTIME WHEN USER ASKS A QUESTION / TOOL RETURNS A RESPONSE
    private Map<String, Object> callModel(AgentState state){

        //ALL MESSAGES IN CURRENT CONTEXT
        List<Message> messages = new ArrayList<>();

        messages.add(new SystemMessage("""
                You are the BookMyShow assistant. Use a registered tool for catalogue facts.
                When asked to list all moves, call listMovies.
                Use previous turns to resolve follow-up questions.
                Never invent catalogue data. After receiving tool results, use them to answer the user's question.
                """));

        //ADD ALL THE CHAT HISTORY
        for(Turn turn : state.<List<Turn>>value("history").orElse(List.of())){
            messages.add(new UserMessage(turn.question()));
            messages.add(new AssistantMessage(turn.answer()));
        }

        //ADDING USER'S CURRENT QUESTION
        messages.add(new UserMessage(state.<String>value("question").orElseThrow()));

        ToolResult result = state.<ToolResult>value("toolResult").orElse(null);
        if(result!=null){
            ToolRequest call = result.request();
            messages.add(AssistantMessage.builder().content("").toolCalls(
                    List.of(new AssistantMessage.ToolCall(call.id(), "function", call.name(), call.arguments()))).build());

            messages.add(ToolResponseMessage.builder()
                    .responses(List.of(new ToolResponseMessage.ToolResponse(call.id(), call.name(), result.output()))).build());
        }

        OllamaChatOptions options = OllamaChatOptions.builder()
                .model(model.getOptions().getModel())
                .disableThinking().temperature(0.0).numPredict(350)
                .toolCallbacks(result == null ? tools : List.of())
                .build();

        AssistantMessage response = model.call(new Prompt(messages, options)).getResult().getOutput();

        // USER -- TOOL RESPONSE
        // AGENT
        if(result == null && response.hasToolCalls()){
            AssistantMessage.ToolCall call = response.getToolCalls().getFirst();

            return Map.of("pending",
                    new ToolRequest(call.id(), call.name(), call.arguments()), "path", step(state, "Model"));
        }

        return Map.of("answer", response.getText() == null ? "" : response.getText(), "path", step(state, "Model"));
    }

    private Map<String, Object> runTool(AgentState state){
        ToolRequest request = state.<ToolRequest>value("pending").orElseThrow();

        ToolContext context = new ToolContext(Map.of("customerId", state.<Long>value("customerId").orElseThrow()));

        String output = tools.stream()
                .filter(tool -> tool.getToolDefinition().name().equals(request.name()))
                .findFirst()
                .map(tool -> tool.call(request.arguments(), context))
                .orElse("{\"error\" : \"Tool unavailable\"");

        return Map.of("toolResult", new ToolResult(request, output), "path", step(state, "Tool : " + request.name()));
    }

    private Map<String, Object> finish(AgentState state){
        String answer = state.<String>value("answer").orElse("");

        return Map.of("answer", answer.isBlank() ? "I couldn't complete the lookup." : answer, "path", step(state,"Reply"));
    }

    private static List<String> step(AgentState state, String name){
        List<String> path = new ArrayList<>(state.<List<String>>value("path").orElse(List.of()));
        path.add(name);
        return path;
    }

    public Response ask(String question, List<Turn> history, long customerId){
        AgentState state = graph.invoke(Map.of("question", question, "history", List.copyOf(history), "customerId", customerId))
                .orElseThrow();
        return new Response(state.<String>value("answer").orElseThrow(), state.<List<String>>value("path").orElseThrow());
    }
}
