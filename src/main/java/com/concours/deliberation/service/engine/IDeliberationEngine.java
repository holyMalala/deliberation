package com.concours.deliberation.service.engine;

import com.concours.deliberation.dto.DeliberationRunResult;
import com.concours.deliberation.service.DeliberationContext;

public interface IDeliberationEngine {
    DeliberationRunResult run(DeliberationContext context) throws Exception;
}