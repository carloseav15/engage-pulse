# EngagePulse

EngagePulse is a Kotlin + Jetpack Compose portfolio app focused on content feeds at scale, offline-first caching, and experiment-driven UI iteration.

## Experiments (A/B)

The current experiment system is a local, deterministic assignment that stores a UUID in DataStore and maps users into Variant A or B. The Home feed uses it to label the favorite action as either **Save** (Variant A) or **Like** (Variant B), while both map to the same underlying favorite toggle.

### How this would integrate with real remote config/experimentation

In production, the `ExperimentManager` would be backed by a remote config or experimentation service (e.g., Firebase Remote Config, Optimizely, LaunchDarkly). The flow would look like:

1. Fetch experiment assignments from the remote service on app start or when the user logs in.
2. Cache assignments locally (DataStore or Room) for offline behavior.
3. Fall back to default variants if remote data is unavailable.
4. Log exposure events (e.g., `experiment_exposed`) and outcome metrics (e.g., `favorite_toggled`).
5. Allow server-side overrides and gradual rollout per user segment.

The current local implementation makes it easy to swap in a remote provider by replacing the `ExperimentManager` data source while keeping the same `variantFlow` API.
