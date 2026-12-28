# Student Review

## F1 – Error Handling

I accept this limitation. Handling serious errors is outside the exercise requirements, and catching `Throwable` may hide serious problems. No change is needed.

## F2 – Null Functions

I accept this finding. Add direct null checks in `filter`, `map` and `forEach`, throwing `NullPointerException` before creating a new Pipe or assigning an operation.

## F3 – Unconfigured Pipe

No change is needed. The architecture assumes that the entire pipeline is configured before adding elements.

## F4 – Interrupted Add

No change is needed. The current behavior matches the architecture: restore the interrupt status and return without retrying.

## Additional Improvement

Remove `worker.setDaemon(false)` from the constructor. Workers inherit the non-daemon status of the main thread under our assumptions.

## Final Decision

Keep the existing implementation with the two improvements above. The remaining limitations are accepted under the stated architecture assumptions.