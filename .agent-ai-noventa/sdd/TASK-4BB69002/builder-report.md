# Builder report — Due counter

## Change

- `frontend/src/app/App.jsx` now sums `families[].overdue` from the due summary returned by the backend.
- The Vencimentos navigation item shows the resulting badge after a valid summary is loaded, including a legitimate zero.
- The badge is hidden while the summary is loading or unavailable. On API error or an invalid summary shape, the accessible button name says the count is unavailable.
- The badge is decorative for assistive technology because the button's accessible name includes the count and meaning.

## Validation

- `npm test` in `frontend/`: passed, 34/34 tests.
- `npm run build` in `frontend/`: could not run because Vite is not installed in this worktree (`vite` is not recognized).
- `npm ci --offline` was attempted; it could not install because `yallist@3.1.1` was not in the local npm cache. No network install was attempted.

## Review handoff

The change is ready for independent Fixer validation. T4 is the automatically generated Fixer task. T5 is the duplicate pending Fixer identified during planning and must not be run.
