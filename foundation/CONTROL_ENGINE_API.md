# Control Engine API · TASK 03.2

`DeviceControlEngine` is an application-internal Kotlin class. It accepts the typed `ActionRequest` model only from in-process code. It does not expose an Activity, Service binding, exported receiver, JSON parser or network endpoint.

`state` is a `StateFlow<ExecutionState>` with `DISCONNECTED`, `CONNECTING`, `READY`, `STOPPED` and `ERROR`. `READY` requires a live `AzizAccessibilityService` reference and an unlocked device. The engine re-evaluates this state on bridge lifecycle changes and screen lock or unlock broadcasts.

`submit(request)` currently returns a structured rejection for every action because execution is outside TASK 03.2. It returns `SERVICE_DISCONNECTED`, `BLOCKED` with `DEVICE_LOCKED`, or `UNSUPPORTED` with `EXECUTION_NOT_ENABLED_PHASE_03_2`. No Android gesture or text API is called.

`diagnose()` checks the current in-process service and lock state without dispatching a gesture. `stop()` moves the engine to `STOPPED` until an explicit diagnostic start is requested.
