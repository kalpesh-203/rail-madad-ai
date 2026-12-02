package com.railmadad.service;

import com.railmadad.ai.AiOrchestratorService;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class AiTriageRunner {
    private final AiOrchestratorService ai;

    public AiTriageRunner(AiOrchestratorService ai) {
        this.ai = ai;
    }

    @Async
    public void run(Long id) {
        try {
            ai.analyze(id);
        } catch (Exception ignored) {}
    }
}
