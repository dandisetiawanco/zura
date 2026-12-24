# Performance status

No frame rate, frame time, memory, thermal or battery measurements are available. Target frame budgets are 8.33 ms at 120 Hz and 16.67 ms at 60 Hz. Gradle now requests 2304 MiB of heap, two workers and in-process Kotlin compilation. Build memory use is unmeasured.

Source changes bound artwork seed and palette caches to 256 and 96 entries, replace the daylist mosaic blur with one cover, and skip shared backdrop recording when sampling is off. Balanced removes chromatic splitting and the inner shadow. These are implementation choices with unmeasured impact.

On a POCO X6, compare both refresh rates across qualities with the same library. Warm up playback, reset gfxinfo, scroll Home, expand the mini player and enter lyrics repeatedly. Capture dumpsys gfxinfo com.ngoprek.zura framestats, dumpsys meminfo com.ngoprek.zura and a Perfetto trace. Compare p50/p95/p99, missed deadlines, PSS and idle rendering with the screen on and app backgrounded. Verify uninterrupted background audio separately.

Player ambient motion now checks foreground state, playback state, animation preferences and glass quality. The frame listener thread is released on stop. Neither change has been profiled.
