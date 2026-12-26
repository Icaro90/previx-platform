# Collaboration model

Planner, Designer, Builder and Fixer are the only permanent roles. Requirements analysis is invoked when needed by Planner or Designer.

Every execution has a feature label. Task titles include the label, while `Tn` IDs remain stable for dependencies. Each run creates a Planner task and a dependent Designer architecture checkpoint. Before Planner completes, it must persist a review request to Designer through the Communication Hub. Builder tasks depend on the checkpoint and remain unavailable until Designer completes it.

Designer reports whether changes or human decisions are needed. A blocked human decision is recorded with `noventa task decision <EXECUTION-ID> <DESIGNER-TASK-ID> "<decisão>"`, which stores the sender as `user` before unblocking dependent tasks. Task commands always identify both the execution and local task ID, because IDs such as `T1` repeat across executions. For material current-state constraints, Designer researches official documentation, standards or other primary sources and records URL, access date and how each source informs the decision. If browsing is unavailable, the report says so.

Every Builder task creates a dependent Fixer validation task. Fixer runs relevant tests and checks acceptance criteria independently, then records an evidence-backed pass or fail. A fail automatically creates a Builder correction task and a new Fixer revalidation task. `maxCorrectionCycles` bounds the loop; exhaustion leaves the execution blocked for Planner and human intervention.

Before completing a task, each agent removes only disposable files or processes it created solely for a test or validation and that no longer have a use. Fixer checks for temporary databases, scratch scripts, ad hoc logs, downloads and test servers before recording a pass. Agents preserve source code, documentation, SDD, test code and fixtures, reports, project outputs and evidence needed for review. If ownership or continued use is unclear, keep the item and report why it remains.

Builder can directly ask Planner about business rules or Designer about architecture, security, integration or technical contracts. The affected task pauses; Planner/Designer update SDD and register the follow-up task before Builder resumes. A message from an agent is never human approval.
