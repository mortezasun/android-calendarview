# Tablet verification for the adaptive review

Prepared on 2026-11-12 for branch `update`, after commit `8bd281c`.

The existing instrumentation workflow remains unchanged. `android-tablet.yml` adds a separate API 29 emulator job with a 1600x2560 pixel window at 240 dpi in portrait orientation. It uses a real resized emulator display, not only the virtual required-size fixture in the adaptive layout tests.

The job requests the `pixel_2` hardware profile before applying the window override. Without a
profile the runner creates a 320x640 pixel AVD, where the 1600x2560 override cannot take effect,
so the suite ran in a compact phone window instead of the intended tablet window and month-title
assertions failed below the fold. The job writes the applied `wm size` and `wm density` values to
the step summary and fails before running tests when either override is missing, so the suites
cannot silently run in the wrong window again. The action executes each line of `script:` as a
separate shell command, so every line in the script must stay self-contained. The API 29 image
ships no `dalvik.vm.heapgrowthlimit`, so app processes fall back to ART's 16 MB default and the
heatmap screen ran out of memory at the tablet size. The script raises the limit to 512m through
`adb root`, restarts the framework because ART creates the heap in zygote at boot, re-applies the
window, and fails before the tests when the property or the applied window is wrong.

The workflow records the exact checked-out commit, builds the sample and both instrumentation APKs, runs all JVM tests plus core/sample lint, and invokes the existing `run-connected-tests.sh` without filtering or skipping tests. Both core and sample connected suites run. Reports and diagnostics are uploaded even after failure when available. A failed build or test remains a failed job.

This is additional verification infrastructure. `Android tablet verification` on `2a9c8a6` ran the
full script and both suites at the applied window with the restarted framework and passed all 60
tests. The Actions workflow, run and job endpoints are readable for this repository, so the outcome
of every run listed in [PROJECT_STATUS.md](PROJECT_STATUS.md) was checked there or on the
corresponding run page. Review the actual job logs and artifacts for the exact candidate revision before closing any finding.

Scope limits: this adds a portrait tablet run at API 29 only. Actual fold/posture delivery, landscape, OS split-screen resizing, newer APIs, large fonts and TalkBack remain acceptance work. Synthetic fold tests still use the sample override. No screenshot or manual visual acceptance is claimed.

Next work: inspect current CI results and fix failures; implement 336/376 dp sample month-width handling; add real calendar selection/month/scroll continuity tests; complete device checks and reconcile verification claims in the project documentation. A merge into master or release is not performed here.

This additional emulator job consumes GitHub Actions runner time. No runtime dependency, published library API, version or tag is changed.
