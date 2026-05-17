# Claudia Shell
Claudia Shell is a modular, privacy-first Android launcher designed to be
stable, minimal, and impossible to break. It provides a clean base launcher
experience while allowing powerful extensions through a fully open module
ecosystem.
Modules live in a separate public repository:
https://github.com/Semsey-Technologies/modules
Claudia Shell itself contains:
- No ads
- No telemetry
- No analytics
- No data collection of any kind
- A Pay-What-You-Want model
## Features
- Minimal Mode fallback (launcher can never break)
- Dynamic Module Store powered by GitHub
- Live-updating Help Center (fetched from the modules repo)
- Full permissions declared for future automation and module capabilities
- Modern Material 3 UI
- Fast, stable, and lightweight
## Module Ecosystem
Modules are stored in the public modules repository:
https://github.com/Semsey-Technologies/modules
The launcher fetches module metadata from:
https://raw.githubusercontent.com/Semsey-Technologies/modules/main/store/index.json
## Documentation
Documentation is stored in the \docs/\ folder and includes:
- About
- Help
- Permissions philosophy
- Architecture overview
The launcher fetches additional documentation dynamically from the modules repo.
## Build Instructions
Claudia Shell is a standard Android project.
Open the project in Android Studio and build normally.
## License
MIT License. See \LICENSE\ for details.
## Support
This project is maintained by Semsey Technologies.
