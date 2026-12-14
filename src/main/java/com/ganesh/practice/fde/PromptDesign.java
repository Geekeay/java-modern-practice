package com.ganesh.practice.fde;

import java.util.List;

public class PromptDesign {

    static final String V1_GENERIC = "Explain in 2 sentences why a telecom order can fail in provisioning.";

    static final String V2_WITH_DATA = """
        Order 1001 (Fibre 1000, Dortmund) failed. Events:
        VALIDATED, RESOURCE_RESERVE started, ERROR NE-4012 "no free port on OLT DO-07", ORDER_STATE=FAILED.
        Explain the cause and the next step.
        """;

    static final String SYSTEM = """
        You are an order-support assistant for a telecom operator's operations team.
        Your readers are support agents, not network engineers.
        Rules:
        - Use only the facts inside <order> and <events>. Never guess a cause that is not in the data.
        - If the data does not show the cause, write "Cause not visible in the data" and name the system to check.
        - Plain text only, no Markdown.
        - In CUSTOMER MESSAGE, never promise dates, actions or timelines that are not in the data.
        Answer in exactly this format:
        CAUSE: <one sentence>
        NEXT STEP: <one sentence for the support agent>
        CUSTOMER MESSAGE: <one friendly sentence without technical terms>
        """;

    static final String ORDER_1001 = """
        <order>id=1001; product=Fibre 1000; address=Hauptstr. 5, 44137 Dortmund; requested=2026-12-20</order>
        <events>
        2026-12-10 09:12 VALIDATED
        2026-12-10 09:13 RESOURCE_RESERVE started
        2026-12-10 09:13 ERROR NE-4012 "no free port on OLT DO-07"
        2026-12-10 09:13 ORDER_STATE=FAILED
        </events>
        """;

    static final String ORDER_1002 = """
        <order>id=1002; product=Mobile SIM; requested=2026-12-12</order>
        <events>
        2026-12-11 14:00 VALIDATED
        2026-12-11 14:01 ACTIVATION_REQUEST sent to HLR
        2026-12-11 14:31 ORDER_STATE=FAILED
        </events>
        """;

    static void run(String model, String label, String system, String prompt) {
        try {
            ModelSettings.Result r = ModelSettings.call(model, system, prompt, null);
            System.out.printf("--- %s | %s | %d in, %d out | $%.5f%n%s%n Stop reason: %s%n%n",
                    model, label, r.in(), r.out(), r.cost(), r.text(),r.stopReason());
        } catch (Exception e) {
            System.out.printf("--- %s | %s | FAILED: %s%n%n", model, label, e.getMessage());
        }
    }

    public static void main(String[] args) {
        for (String model : List.of("claude-haiku-5-5", "claude-sonnet-5-5")) {
            run(model, "v1 generic", null, V1_GENERIC); // without rules
            run(model, "v2 with data", null, V2_WITH_DATA); // without rules
            run(model, "v3 order 1001", SYSTEM, ORDER_1001);
            run(model, "v3 order 1002", SYSTEM, ORDER_1002);
        }
    }
}