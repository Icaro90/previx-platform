# Execution providers

There are no external execution providers in v1.0.0.

The internal `AgentRuntime` interface is a provider-neutral port. The current `ManualAgentRuntime` prepares local session handoffs and does not execute an AI model.

The intended first validation is manual use with GPT Codex for Desktop. Devin CLI is a possible later adapter. Both must preserve the same agent role files, communication protocol, task contracts and SDD artifacts. Do not claim an adapter works until its actual capabilities and integration tests have been verified.
