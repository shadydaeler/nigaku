# Nigaku

Nigaku is an Android app for discovering, organizing, reading, and watching anime and manga. It is a fork of [Animetail](https://github.com/Animetailapp/Animetail), which builds on the Mihon and Aniyomi projects, and brings their manga and anime workflows together in one app.

The app supports source-based browsing, library and history management, downloads, manga reading, anime playback, and progress tracking. The exact features available depend on the installed sources and integrations. Nigaku does not host the media provided by those sources.

## Direction

The project is moving toward a considered redesign of its Android interface. The goal is to make artwork and reading or watching content easier to focus on, improve navigation and touch feedback, and make the reader and player more comfortable to use. Apple’s attention to hierarchy, motion, and materials is a design reference; Nigaku will continue to use Android conventions and Compose.

The redesign is planned as a presentation-layer effort. It should preserve existing anime and manga behavior, user data, preferences, backups, source integrations, navigation, and reader and player controls. The design principles and proposed migration roadmap are documented here:

- [Design principles](./docs/APPLE_DESIGN_PRINCIPLES.md)
- [UI migration plan](./docs/APPLE_DESIGN_UI_MIGRATION_PLAN.md)

These documents describe direction and proposed work. They are not a claim that every planned screen or interaction is already implemented. Current behavior is defined by the code in this repository.

## Development

Nigaku is an Android project built with Kotlin, Jetpack Compose, and Gradle. To work on the code, open the repository in Android Studio and use its Gradle sync and build tools. Read the [contribution guide](./CONTRIBUTING.md), [AI workflow](./docs/AI_WORKFLOW.md), and [architecture map](./docs/ARCHITECTURE.md) before making changes.

## Credits

Nigaku builds on work from the Mihon and Aniyomi projects and their contributors, as well as the contributors to this repository. See the project source and dependency licenses for attribution.

## Disclaimer

Nigaku is not affiliated with content providers. It does not host or distribute media; sources and integrations may provide access to content independently.

## License

Nigaku retains the Apache License, Version 2.0, used by Animetail. Copyright notices and license terms remain in effect. See [LICENSE](./LICENSE) for the full text.

```text
Copyright © 2015 Javier Tomás
Copyright © 2024 Mihon Open Source Project
Copyright © 2024 Aniyomi Open Source Project
Copyright © 2024 The Animetail Open Source Project

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

http://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS,
WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
See the License for the specific language governing permissions and
limitations under the License.
```
