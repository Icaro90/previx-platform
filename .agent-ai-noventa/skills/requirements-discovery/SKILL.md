# Requirements discovery

## Use when
Planner or Designer finds missing information that could materially change product behavior, scope, acceptance, architecture, security or integration. A clear small request with an evident implementation does not need a discovery interview.

## Procedure
1. Separate confirmed facts, assumptions and unknowns. Inspect repository instructions, existing behavior and SDD before asking anything.
2. Resolve routine choices from established project patterns and evidence. Do not ask the user to choose an implementation detail the responsible role can decide.
3. Route business rules, product scope, priorities and acceptance to Planner. Route architecture, security, integration and technical contracts to Designer.
4. Ask the user only when the responsible role cannot safely decide and the alternatives have materially different outcomes. State one concrete question, viable options, consequences and a recommendation.
5. Record a required user decision with `noventa task ask`; keep the affected task blocked. Otherwise document the rationale and proceed.

## Output
Update the relevant SDD section with confirmed requirements, decisions and remaining assumptions. Keep the question set as small as the evidence allows.
