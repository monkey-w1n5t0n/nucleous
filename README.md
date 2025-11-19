# Project Nucleus

A distributed, local-first operating system built in Clojure.

## Architecture

Project Nucleus is a monorepo containing multiple modules:

- **Kernel**: JVM-based core with Datahike (database) and O'Doyle (rules engine)
- **Desktop**: HumbleUI-based desktop interface (GraalVM compatible)
- **CLI**: Command-line interface
- **Shared**: Common specifications and protocols

## Project Structure

```
/
├── deps.edn                  # Root dependency configuration
├── bb.edn                    # Babashka task definitions
├── test_structure.clj        # Spec verification script
├── verify_structure.sh       # Structure verification script
└── modules/
    ├── shared/               # Shared specifications and protocols
    │   ├── deps.edn
    │   └── src/nucleus/shared/
    │       └── spec.cljc     # Core spec definitions
    ├── kernel/               # Core kernel module
    │   ├── deps.edn
    │   └── src/nucleus/kernel/
    ├── desktop/              # Desktop UI module
    │   ├── deps.edn
    │   └── src/nucleus/desktop/
    └── cli/                  # CLI module
        ├── deps.edn
        └── src/nucleus/cli/
```

## Core Specifications

The `nucleus.shared.spec` namespace defines:

### Primitives
- `::id` - UUID identifier
- `::timestamp` - Integer timestamp
- `::non-empty-string` - Non-empty string

### Entities
- **Todo**: `:todo/id`, `:todo/text`, `:todo/done?`, `:todo/created-at`
- **File**: `:file/hash`, `:file/path`, `:file/tags`

### Protocols
- **Command**: `::type` and `::payload` for system commands
- **Event**: `::tx-data` for database transactions

## Prerequisites

Project Nucleus requires the following tools to be installed:

- **Java**: OpenJDK 21+ (tested with OpenJDK 21.0.8)
- **Clojure CLI**: 1.12.3+ (tested with 1.12.3.1577)
- **Babashka**: 1.12+ (tested with 1.12.209)

### Verify Installation

Check that all required tools are installed:

```bash
java -version        # Should show OpenJDK 21+
clojure --version    # Should show Clojure CLI 1.12.3+
bb --version         # Should show babashka v1.12+
```

### Installing Prerequisites

**Java (OpenJDK 21):**
```bash
# Ubuntu/Debian
apt-get update && apt-get install -y openjdk-21-jdk

# macOS
brew install openjdk@21
```

**Clojure CLI:**
```bash
# Linux
curl -L -O https://github.com/clojure/brew-install/releases/latest/download/linux-install.sh
chmod +x linux-install.sh
./linux-install.sh

# macOS
brew install clojure/tools/clojure
```

**Babashka:**
```bash
# Linux
curl -sLO https://raw.githubusercontent.com/babashka/babashka/master/install
chmod +x install
./install

# macOS
brew install borkdude/brew/babashka
```

## Getting Started

### Verification

Run the structure verification script:
```bash
./verify_structure.sh
```

To verify specs with Clojure:
```bash
clojure -Sdeps '{:paths ["modules/shared/src"] :deps {org.clojure/clojure {:mvn/version "1.12.0"} org.clojure/spec.alpha {:mvn/version "0.5.238"}}}' test_structure.clj
```

Or use Babashka:
```bash
bb verify
```

### Development

#### Available Babashka Tasks

List all available tasks:
```bash
bb tasks
```

Start a REPL for a specific module:
```bash
bb repl:shared   # Shared module
bb repl:kernel   # Kernel module
bb repl:desktop  # Desktop module
bb repl:cli      # CLI module
```

Run tests:
```bash
bb test          # Run all module tests
```

**Note:** REPL tasks require network connectivity on first run to download Maven dependencies.

## Project Dependencies

### Library Dependencies

- **Clojure**: 1.12.0 (all modules)
- **Spec Alpha**: 0.5.238 (shared module)
- **Datahike**: 0.6.1569 (kernel module - database)
- **O'Doyle**: Latest from GitHub (kernel module - rules engine)
- **HumbleUI**: 0.17.1 (desktop module - UI framework)

Dependencies are automatically downloaded by the Clojure CLI when running tasks or starting REPLs.

## Status

✅ Project initialized and ready for development
