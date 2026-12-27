"use strict";

(function () {
    const launcher = document.getElementById("help-chat-open");
    const panel = document.getElementById("help-chat-panel");
    const close = document.getElementById("help-chat-close");
    const log = document.getElementById("help-chat-log");
    const signIn = document.getElementById("help-chat-signin");
    const form = document.getElementById("help-chat-form");
    const input = document.getElementById("help-chat-question");
    const send = document.getElementById("help-chat-send");
    const history = [];
    const workflow = document.getElementById("help-workflow");
    const nodes = document.getElementById("help-workflow-nodes");
    const stepTitle = document.getElementById("help-workflow-step-title");
    const stepDetail = document.getElementById("help-workflow-step-detail");
    const stepInput = document.getElementById("help-workflow-step-input");
    const stepOutput = document.getElementById("help-workflow-step-output");

    function setOpen(open) {
        panel.hidden = !open;
        launcher.setAttribute("aria-expanded", String(open));
        if (open) {
            signIn.hidden = Boolean(sessionStorage.getItem("bms-access-token"));
            (signIn.hidden ? input : signIn.querySelector("a")).focus();
        } else {
            launcher.focus();
        }
    }

    function addMessage(text, isCustomer) {
        const bubble = document.createElement("p");
        bubble.className = isCustomer ? "help-chat-bubble help-chat-user" : "help-chat-bubble";
        bubble.textContent = text;
        log.appendChild(bubble);
        log.scrollTop = log.scrollHeight;
        return bubble;
    }

    function formatPayload(value) {
        if (typeof value !== "string") return JSON.stringify(value, null, 2);
        try { return JSON.stringify(JSON.parse(value), null, 2); }
        catch (error) { return value; }
    }

    function openWorkflow(request, reply) {
        const path = reply.path;
        const steps = [{
            type: "input", label: "User input", caption: "POST /bms/chat", detail: request.question,
            data: {input: request, output: {question: request.question, history: request.history}}
        }];
        path.forEach(function (step, index) {
            const data = reply.trace && reply.trace[index];
            if (step === "Model") {
                const before = path[index - 1] || "";
                const after = path[index + 1] || "";
                steps.push({
                    type: "agent", label: "Agent", caption: "Qwen3 via Ollama", data: data,
                    detail: before.startsWith("Tool: ")
                        ? "The agent received the tool results. " + (after.startsWith("Tool: ") ? "It requested another lookup." : "It generated the reply.")
                        : "The agent received the question and chat history. " + (after.startsWith("Tool: ") ? "It requested a Java tool." : "It answered directly.")
                });
            } else if (step.startsWith("Tool: ")) {
                const name = step.slice("Tool: ".length);
                steps.push({type: "tool", label: "Tool call", caption: name, data: data,
                    detail: "LangGraph4j ran the " + name + " Java tool. The result was available to the next Agent step."});
            } else if (step === "Reply") {
                steps.push({type: "reply", label: "Response", caption: "HTTP 200", detail: reply.answer,
                    data: {input: data && data.input, output: {answer: reply.answer, path: path}}});
            }
        });

        nodes.replaceChildren();
        for (const [index, step] of steps.entries()) {
            const item = document.createElement("li");
            const node = document.createElement("button");
            node.type = "button";
            node.className = "help-workflow-node help-workflow-" + step.type;
            node.setAttribute("aria-pressed", "false");
            const title = document.createElement("strong");
            title.textContent = step.label;
            const caption = document.createElement("span");
            caption.textContent = step.caption;
            node.append(title, caption);
            item.appendChild(node);
            nodes.appendChild(item);
            node.addEventListener("click", function () {
                const selected = nodes.querySelector('[aria-pressed="true"]');
                if (selected) selected.setAttribute("aria-pressed", "false");
                node.setAttribute("aria-pressed", "true");
                stepTitle.textContent = "Step " + (index + 1) + " · " + step.label;
                stepDetail.textContent = step.detail;
                stepInput.textContent = formatPayload(step.data && step.data.input) ?? "No input captured";
                stepOutput.textContent = formatPayload(step.data && step.data.output) ?? "No output captured";
            });
        }
        nodes.querySelector("button").click();
        workflow.showModal();
    }

    function showPath(request, reply) {
        if (!Array.isArray(reply.path) || !reply.path.length) return;
        const button = document.createElement("button");
        button.type = "button";
        button.className = "help-chat-path";
        button.setAttribute("aria-haspopup", "dialog");
        button.textContent = "View workflow";
        button.addEventListener("click", function () { openWorkflow(request, reply); });
        log.appendChild(button);
        log.scrollTop = log.scrollHeight;
    }

    launcher.addEventListener("click", function () { setOpen(panel.hidden); });
    close.addEventListener("click", function () { setOpen(false); });
    panel.addEventListener("keydown", function (event) {
        if (event.key === "Escape") setOpen(false);
    });

    form.addEventListener("submit", async function (event) {
        event.preventDefault();
        const question = input.value.trim();
        if (!question || send.disabled) return;
        const token = sessionStorage.getItem("bms-access-token");
        if (!token) {
            signIn.hidden = false;
            signIn.querySelector("a").focus();
            return;
        }

        addMessage(question, true);
        input.value = "";
        send.disabled = true;
        const pending = addMessage("Looking that up…", false);
        const request = { question: question, history: history.slice() };
        try {
            const response = await fetch("/bms/chat", {
                method: "POST",
                headers: { "Content-Type": "application/json", Authorization: "Bearer " + token },
                body: JSON.stringify(request)
            });
            if (response.status === 401 || response.status === 403) {
                signIn.hidden = false;
                pending.textContent = "Please sign in again to continue.";
            } else if (!response.ok) {
                pending.textContent = "Chat is unavailable right now. Try again shortly.";
            } else {
                const reply = await response.json();
                pending.textContent = reply.answer || "The chat returned an empty reply.";
                if (reply.answer && reply.answer.trim()) {
                    history.push({ question: question, answer: reply.answer });
                }
                showPath(request, reply);
            }
        } catch (error) {
            pending.textContent = "Could not reach the chat service. Try again shortly.";
        } finally {
            send.disabled = false;
            if (!panel.hidden && document.activeElement === document.body) input.focus();
        }
    });

    if (new URLSearchParams(location.search).get("chat") === "1") setOpen(true);
})();
