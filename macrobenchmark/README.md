# Navigation and scrolling

Use the `benchmark` build on a physical phone with English labels, the default bottom
tabs, and Anime as the starting screen. Finish onboarding and populate both libraries,
Updates, and Anime Extensions with more than a screen of content. Keep the dataset,
refresh rate, and grid settings consistent between runs.

Run `NavigationBenchmark` from Android Studio or use
`./gradlew :macrobenchmark:connectedBenchmarkAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=tachiyomi.macrobenchmark.NavigationBenchmark`.
Each scenario captures three iterations with full ART compilation. The navigation
case follows the bottom tabs back to Anime. Scrolling cases exercise slow and fast
gestures in both directions. Compare frame timing percentiles and the captured traces.

# Baseline profiles

The baseline profile for this app is located at [`app/src/main/baseline-prof.txt`](../app/src/main/baseline-prof.txt).
It contains rules that enable AOT compilation of the critical user path taken during app launch.
For more information on baseline profiles, read [this document](https://developer.android.com/studio/profile/baselineprofiles).

> Note: The baseline profile needs to be re-generated for release builds that touch code which changes app startup.

To generate the baseline profile, select the `benchmark` build variant and run the
`BaselineProfileGenerator` benchmark test on an AOSP Android Emulator.
Then copy the resulting baseline profile from the emulator to [`app/src/main/baseline-prof.txt`](../app/src/main/baseline-prof.txt).
